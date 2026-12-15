package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.data.AnimatedElement
import com.example.data.AnimationEasing
import com.example.data.AnimationSceneSpec
import com.example.data.AnimationShape
import com.example.data.AnimeScenery
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

fun DrawScope.drawAnimeScene(
    scene: AnimationSceneSpec,
    rawProgress: Float,
    manualYawDeg: Float = 0f,
    manualPitchDeg: Float = 0f
) {
    val steppedProgress = if (scene.useAnime24Fps) {
        val totalFrames = (scene.durationMs / 1000f * 24f).coerceAtLeast(24f)
        floor(rawProgress * totalFrames) / totalFrames
    } else {
        rawProgress
    }

    // Sakuga impact burst peaks twice per cycle at high-tension strike moments
    val rawBurst = abs(sin(steppedProgress * 2f * PI.toFloat())).pow(8f)
    val impactIntensity = if (scene.enableImpactFlashes && rawBurst > 0.35f) {
        ((rawBurst - 0.35f) / 0.65f).coerceIn(0f, 1f)
    } else {
        0f
    }

    val shakeYaw = if (impactIntensity > 0f) sin(steppedProgress * 120f) * 1.4f * impactIntensity else 0f
    val shakePitch = if (impactIntensity > 0f) cos(steppedProgress * 95f) * 0.9f * impactIntensity else 0f

    val smoothWave = 0.5f - 0.5f * cos(steppedProgress * 2f * PI.toFloat())
    val cameraZoom = animeLerp(scene.cameraZoomStart, scene.cameraZoomEnd, smoothWave) + impactIntensity * 0.04f

    val autoYawDeg = if (scene.enable3dRig) sin(steppedProgress * 2f * PI.toFloat()) * 14f else 0f
    val autoPitchDeg = if (scene.enable3dRig) -7.5f + cos(steppedProgress * 2f * PI.toFloat()) * 3.2f else -5f
    val camera = Camera3D(
        yawRad = ((autoYawDeg + manualYawDeg + shakeYaw) * PI / 180.0).toFloat(),
        pitchRad = ((autoPitchDeg + manualPitchDeg + shakePitch) * PI / 180.0).toFloat(),
        zoom = cameraZoom
    )

    // 1. Sky Dome, Sun/Horizon Glow & Perspective Ground Plane
    draw3dSkyAndAtmosphere(scene.skyPalette, scene.scenery, smoothWave, steppedProgress, camera)
    draw3dFloorPlane(scene.scenery, scene.skyPalette, steppedProgress, camera, scene.showReflections)

    // 2. Compute Curved 3D Poses with Velocity Banking & Pitch
    val poses = scene.elements.map { el ->
        computeElementPose(el, steppedProgress, camera, size)
    }

    // 3. Build Unified 3D World + Sculpted Cel-Shaded 3D Character Meshes
    val meshBuilder = MeshBuilder()
    build3dWorldMeshes(meshBuilder, scene.scenery, scene.skyPalette, steppedProgress)
    poses.forEach { pose ->
        build3dActorMeshes(
            builder = meshBuilder,
            el = pose.el,
            worldPos = pose.worldPos,
            scaleFactor = pose.scaleFactor,
            rotDeg = pose.rotation,
            rawProgress = steppedProgress,
            baseColor = pose.baseColor,
            bankRollRad = pose.bankRollRad,
            pitchRad = pose.pitchRad
        )
    }

    val lighting = studioLightingFor(scene.skyPalette, scene.scenery, scene.enableCelShading)

    // 4. Planar 3D Mirror Floor Reflection Pass + Soft Contact Shadows (skipped on opaque rolling ocean swells)
    if (scene.showReflections && scene.scenery != AnimeScenery.GRAND_LINE_OCEAN) {
        render3dMeshes(
            triangles = meshBuilder.tris,
            camera = camera,
            lighting = lighting,
            alphaScale = 0.24f,
            applyMirrorFloorY = 0.28f
        )
        poses.forEach { pose ->
            draw3dFloorShadowAndReflection(pose, camera)
        }
    }

    // 5. Continuous Curved Contrail Ribbons & Main Cel-Shaded 3D Mesh Pass
    poses.forEach { pose ->
        draw3dMotionTrail(pose, steppedProgress, camera)
    }
    render3dMeshes(meshBuilder.tris, camera, lighting)

    // 6. One Piece Sakuga VFX: Haki Lightning Arcs + Impact Flashes + Depth Particles + Speed Lines
    if (scene.enableHakiLightning) {
        poses.filter {
            it.el.shape in listOf(
                AnimationShape.PIRATE_SHIP,
                AnimationShape.STRAW_BRAWLER,
                AnimationShape.THREE_SWORD_SAMURAI,
                AnimationShape.FLAME_DRAGON,
                AnimationShape.RONIN,
                AnimationShape.SKY_FALCON,
                AnimationShape.SPIRIT_FOX,
                AnimationShape.ASTRAL_CORE,
                AnimationShape.ENERGY_SLASH
            )
        }.take(2).forEach { hero ->
            draw3dHakiLightning(hero.worldPos, hero.baseColor, steppedProgress, camera, hero.radiusPx)
        }
    }
    if (impactIntensity > 0.05f && poses.isNotEmpty()) {
        val focalPose = poses.maxByOrNull { it.el.sizeDp } ?: poses.first()
        drawAnimeImpactFlash(focalPose.worldPos, impactIntensity, focalPose.baseColor, camera)
    }

    draw3dVfx(scene.vfxType, steppedProgress, camera)
    if (scene.showSpeedLines || impactIntensity > 0.52f) {
        drawAnimeSpeedLines(steppedProgress)
    }

    // 7. Cinema widescreen letterbox bars & subtle studio vignette
    drawCinemaVignetteAndBars(scene.cinemaBars)
}

private data class Element3DPose(
    val el: AnimatedElement,
    val worldPos: Vec3,
    val projected: ProjectedPoint,
    val t: Float,
    val scaleFactor: Float,
    val rotation: Float,
    val bankRollRad: Float,
    val pitchRad: Float,
    val alpha: Float,
    val radiusPx: Float,
    val baseColor: Color
)

private fun evaluateCurvedWorldPos(el: AnimatedElement, rawProgress: Float): Pair<Vec3, Float> {
    val wave = 0.5f - 0.5f * cos(rawProgress * 2f * PI.toFloat())
    val t = when (el.easing) {
        AnimationEasing.LINEAR -> rawProgress
        AnimationEasing.EASE_IN_OUT -> wave
        AnimationEasing.PULSE -> wave
        AnimationEasing.BOUNCE -> abs(sin(rawProgress * PI.toFloat() * 2f))
    }

    val nx = animeLerp(el.startX, el.endX, t)
    val ny = animeLerp(el.startY, el.endY, t)
    val nz = animeLerp(el.startZ, el.endZ, t)

    val isMoving = abs(el.endX - el.startX) > 0.06f || abs(el.endY - el.startY) > 0.06f
    val arcCurve = if (isMoving) sin(t * PI.toFloat()) else 0f
    val arcLiftY = when (el.shape) {
        AnimationShape.SKY_FALCON, AnimationShape.BIRD, AnimationShape.FLAME_DRAGON -> -0.22f * arcCurve
        AnimationShape.PIRATE_SHIP -> sin(rawProgress * 4f * PI.toFloat()) * 0.045f
        AnimationShape.RONIN, AnimationShape.SPIRIT_FOX, AnimationShape.STRAW_BRAWLER, AnimationShape.THREE_SWORD_SAMURAI -> -0.11f * arcCurve
        AnimationShape.ENERGY_SLASH -> -0.14f * arcCurve
        else -> 0f
    }
    val arcDepthZ = when (el.shape) {
        AnimationShape.SKY_FALCON, AnimationShape.SPIRIT_FOX, AnimationShape.FLAME_DRAGON -> -0.24f * arcCurve
        else -> 0f
    }

    val wx = (nx - 0.5f) * 2.15f
    val wy = (ny - 0.5f) * 1.38f + arcLiftY
    val wz = (3.2f + nz * 1.55f + arcDepthZ).coerceIn(1.3f, 8.2f)
    return Vec3(wx, wy, wz) to t
}

private fun DrawScope.computeElementPose(
    el: AnimatedElement,
    rawProgress: Float,
    camera: Camera3D,
    canvasSize: Size
): Element3DPose {
    val (worldPos, t) = evaluateCurvedWorldPos(el, rawProgress)
    val dt = 0.015f
    val (prevPos, _) = evaluateCurvedWorldPos(el, (rawProgress - dt).let { if (it < 0f) it + 1f else it })
    val (nextPos, _) = evaluateCurvedWorldPos(el, (rawProgress + dt) % 1f)
    val vel = nextPos - prevPos

    val isDynamicMover = abs(el.endX - el.startX) > 0.08f || abs(el.endY - el.startY) > 0.08f
    val bankRollRad = when {
        el.shape == AnimationShape.PIRATE_SHIP -> sin(rawProgress * 4f * PI.toFloat()) * 0.09f
        isDynamicMover && (el.shape == AnimationShape.SKY_FALCON || el.shape == AnimationShape.BIRD || el.shape == AnimationShape.SPIRIT_FOX || el.shape == AnimationShape.FLAME_DRAGON) ->
            (-vel.x * 2.6f).coerceIn(-0.48f, 0.48f)
        isDynamicMover && (el.shape == AnimationShape.RONIN || el.shape == AnimationShape.STRAW_BRAWLER || el.shape == AnimationShape.THREE_SWORD_SAMURAI) ->
            (-vel.x * 1.6f).coerceIn(-0.32f, 0.32f)
        else -> 0f
    }

    val pitchRad = if (isDynamicMover && (el.shape == AnimationShape.SKY_FALCON || el.shape == AnimationShape.BIRD || el.shape == AnimationShape.SHOOTING_STAR || el.shape == AnimationShape.FLAME_DRAGON)) {
        atan2(-vel.y, abs(vel.x).coerceAtLeast(0.03f)).coerceIn(-0.42f, 0.42f)
    } else {
        0f
    }

    val projected = camera.project(worldPos, canvasSize)
    val scaleFactor = animeLerp(el.startScale, el.endScale, t)
    val rotation = animeLerp(el.startRotation, el.endRotation, rawProgress)
    val alpha = animeLerp(el.opacityStart, el.opacityEnd, t).coerceIn(0f, 1f)
    val radiusPx = ((el.sizeDp.dp.toPx() * scaleFactor * projected.scale) / 2f).coerceIn(8f, 220f)
    val baseColor = parseHexColorOrDefault(el.colorHex, Color(0xFF38BDF8)).copy(alpha = alpha)

    return Element3DPose(
        el = el,
        worldPos = worldPos,
        projected = projected,
        t = t,
        scaleFactor = scaleFactor,
        rotation = rotation,
        bankRollRad = bankRollRad,
        pitchRad = pitchRad,
        alpha = alpha,
        radiusPx = radiusPx,
        baseColor = baseColor
    )
}

private fun DrawScope.draw3dFloorShadowAndReflection(pose: Element3DPose, camera: Camera3D) {
    val floorY = 0.28f
    if (pose.worldPos.y > floorY + 0.08f) return
    val heightAboveFloor = (floorY - pose.worldPos.y).coerceAtLeast(0.02f)
    val shadowProj = camera.project(Vec3(pose.worldPos.x, floorY, pose.worldPos.z), size)
    val shadowScale = (1f - heightAboveFloor * 0.42f).coerceIn(0.32f, 1f)
    val rx = pose.radiusPx * 1.05f * shadowScale
    val ry = rx * 0.26f

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.46f * pose.alpha * shadowScale), Color.Transparent),
            center = Offset(shadowProj.x, shadowProj.y),
            radius = rx.coerceAtLeast(4f)
        ),
        topLeft = Offset(shadowProj.x - rx, shadowProj.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(pose.baseColor.copy(alpha = 0.24f * pose.alpha * shadowScale), Color.Transparent),
            center = Offset(shadowProj.x, shadowProj.y),
            radius = (rx * 1.15f).coerceAtLeast(4f)
        ),
        topLeft = Offset(shadowProj.x - rx * 1.15f, shadowProj.y - ry * 1.15f),
        size = Size(rx * 2.3f, ry * 2.3f)
    )
}

private fun DrawScope.draw3dMotionTrail(
    pose: Element3DPose,
    rawProgress: Float,
    camera: Camera3D
) {
    val el = pose.el
    val isMoving = abs(el.endX - el.startX) > 0.06f || abs(el.endY - el.startY) > 0.06f || abs(el.endZ - el.startZ) > 0.1f
    if (!isMoving) return

    val steps = 10
    val pts = (0..steps).map { idx ->
        val dt = idx * 0.008f
        val prevProgress = (rawProgress - dt).let { if (it < 0f) it + 1f else it }
        val (wp, _) = evaluateCurvedWorldPos(el, prevProgress)
        camera.project(wp, size)
    }

    for (i in 0 until steps) {
        val fade = 1f - (i.toFloat() / steps)
        val pA = pts[i]
        val pB = pts[i + 1]
        drawLine(
            color = pose.baseColor.copy(alpha = pose.alpha * 0.34f * fade * fade),
            start = Offset(pA.x, pA.y),
            end = Offset(pB.x, pB.y),
            strokeWidth = (pose.radiusPx * 0.34f * fade).coerceIn(1.5f, 14f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawAnimeSpeedLines(progress: Float) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val maxR = size.width * 0.78f
    for (i in 0 until 24) {
        val angle = (i * 15.0 + progress * 45.0) * PI / 180.0
        val innerR = maxR * (0.48f + (i % 3) * 0.08f)
        drawLine(
            color = Color.White.copy(alpha = if (i % 2 == 0) 0.22f else 0.12f),
            start = Offset(cx + (innerR * cos(angle)).toFloat(), cy + (innerR * sin(angle)).toFloat()),
            end = Offset(cx + (maxR * cos(angle)).toFloat(), cy + (maxR * sin(angle)).toFloat()),
            strokeWidth = if (i % 2 == 0) 2.5f else 1.5f
        )
    }
}

private fun DrawScope.drawCinemaVignetteAndBars(cinemaBars: Boolean) {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color(0xFF02040A).copy(alpha = 0.36f)),
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = maxOf(size.width, size.height) * 0.68f
        ),
        size = size
    )
    if (cinemaBars) {
        val barH = size.height * 0.075f
        drawRect(color = Color(0xFF03050A), topLeft = Offset.Zero, size = Size(size.width, barH))
        drawRect(
            color = Color(0xFF03050A),
            topLeft = Offset(0f, size.height - barH),
            size = Size(size.width, barH)
        )
    }
}

private fun animeLerp(start: Float, end: Float, fraction: Float): Float = start + (end - start) * fraction
