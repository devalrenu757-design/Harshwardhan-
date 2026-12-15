package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.AnimeScenery
import com.example.data.AnimeSkyPalette
import com.example.data.AnimeVfxType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun studioLightingFor(
    palette: AnimeSkyPalette,
    scenery: AnimeScenery,
    enableCelShading: Boolean = true
): StudioLighting = when {
    scenery == AnimeScenery.STUDIO_STAGE -> StudioLighting(
        keyDir = Vec3(-0.48f, -0.74f, -0.46f).normalized(),
        keyColor = Color(0xFFFFFFFF),
        rimDir = Vec3(0.55f, -0.35f, 0.75f).normalized(),
        rimColor = Color(0xFF38BDF8),
        skyAmbient = Color(0xFF334155),
        groundBounce = Color(0xFF0F172A),
        fogColor = Color(0xFF132245),
        fogStartZ = 4.2f,
        fogEndZ = 8.6f,
        celShading = enableCelShading,
        inkOutline = enableCelShading
    )
    palette == AnimeSkyPalette.SUNSET -> StudioLighting(
        keyDir = Vec3(0.45f, -0.60f, -0.58f).normalized(),
        keyColor = Color(0xFFFFD580),
        rimDir = Vec3(-0.55f, -0.45f, 0.70f).normalized(),
        rimColor = Color(0xFFF472B6),
        skyAmbient = Color(0xFF4C1D4B),
        groundBounce = Color(0xFF1E1024),
        fogColor = Color(0xFFAA3A2E),
        fogStartZ = 4.6f,
        fogEndZ = 9.4f,
        celShading = enableCelShading,
        inkOutline = enableCelShading
    )
    palette == AnimeSkyPalette.SAKURA_DAWN -> StudioLighting(
        keyDir = Vec3(-0.35f, -0.70f, -0.62f).normalized(),
        keyColor = Color(0xFFFCE7F3),
        rimDir = Vec3(0.60f, -0.40f, 0.65f).normalized(),
        rimColor = Color(0xFFF472B6),
        skyAmbient = Color(0xFF581C4C),
        groundBounce = Color(0xFF1F102E),
        fogColor = Color(0xFFB83D82),
        fogStartZ = 4.5f,
        fogEndZ = 9.2f,
        celShading = enableCelShading,
        inkOutline = enableCelShading
    )
    palette == AnimeSkyPalette.CYBER_STORM -> StudioLighting(
        keyDir = Vec3(-0.50f, -0.75f, -0.42f).normalized(),
        keyColor = Color(0xFFA5F3FC),
        rimDir = Vec3(0.62f, -0.35f, 0.70f).normalized(),
        rimColor = Color(0xFFF43F5E),
        skyAmbient = Color(0xFF164E63),
        groundBounce = Color(0xFF080E20),
        fogColor = Color(0xFF0B3F5E),
        fogStartZ = 4.4f,
        fogEndZ = 8.8f,
        celShading = enableCelShading,
        inkOutline = enableCelShading
    )
    palette == AnimeSkyPalette.EMERALD_WIND -> StudioLighting(
        keyDir = Vec3(-0.42f, -0.75f, -0.50f).normalized(),
        keyColor = Color(0xFFD1FAE5),
        rimDir = Vec3(0.55f, -0.38f, 0.72f).normalized(),
        rimColor = Color(0xFF34D399),
        skyAmbient = Color(0xFF115E59),
        groundBounce = Color(0xFF062022),
        fogColor = Color(0xFF0E685C),
        fogStartZ = 4.6f,
        fogEndZ = 9.2f,
        celShading = enableCelShading,
        inkOutline = enableCelShading
    )
    else -> StudioLighting(
        fogColor = Color(0xFF17316E),
        fogStartZ = 4.6f,
        fogEndZ = 9.4f,
        celShading = enableCelShading,
        inkOutline = enableCelShading
    )
}

fun DrawScope.draw3dSkyAndAtmosphere(
    palette: AnimeSkyPalette,
    scenery: AnimeScenery,
    wave: Float,
    progress: Float,
    camera: Camera3D
) {
    val skyColors = when {
        scenery == AnimeScenery.STUDIO_STAGE -> listOf(
            Color(0xFF040814),
            Color(0xFF0B152C),
            Color(0xFF132245),
            Color(0xFF1A2D5A)
        )
        palette == AnimeSkyPalette.SUNSET -> listOf(
            Color(0xFF140B29),
            Color(0xFF5D1F4B),
            Color(0xFFDC4C1E),
            Color(0xFFFBBF24)
        )
        palette == AnimeSkyPalette.MOONLIT -> listOf(
            Color(0xFF030714),
            Color(0xFF0B1739),
            Color(0xFF17316E),
            Color(0xFF38BDF8)
        )
        palette == AnimeSkyPalette.SAKURA_DAWN -> listOf(
            Color(0xFF210E35),
            Color(0xFF6B2158),
            Color(0xFFEC4899),
            Color(0xFFFBCFE8)
        )
        palette == AnimeSkyPalette.CYBER_STORM -> listOf(
            Color(0xFF040712),
            Color(0xFF0E1636),
            Color(0xFF0B5F7A),
            Color(0xFF22D3EE)
        )
        else -> listOf(
            Color(0xFF04181A),
            Color(0xFF0D4444),
            Color(0xFF10B981),
            Color(0xFFA7F3D0)
        )
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = skyColors,
            startY = -size.height * 0.04f * wave,
            endY = size.height * 0.78f
        ),
        size = size
    )

    val horizonProj = camera.project(Vec3(0f, 0.24f, 6.5f), size)
    val glowColor = when (palette) {
        AnimeSkyPalette.SUNSET -> Color(0xFFFDE047)
        AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFF9A8D4)
        AnimeSkyPalette.CYBER_STORM -> Color(0xFF22D3EE)
        AnimeSkyPalette.EMERALD_WIND -> Color(0xFF6EE7B7)
        AnimeSkyPalette.MOONLIT -> Color(0xFF60A5FA)
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.20f),
                glowColor.copy(alpha = 0.34f),
                glowColor.copy(alpha = 0.12f),
                Color.Transparent
            ),
            center = Offset(horizonProj.x, horizonProj.y),
            radius = size.width * 0.72f
        ),
        radius = size.width * 0.72f,
        center = Offset(horizonProj.x, horizonProj.y)
    )

    if (scenery != AnimeScenery.STUDIO_STAGE) {
        for (i in 0 until 26) {
            val sx = ((i * 0.37f) % 2.4f) - 1.2f
            val sy = -0.78f + ((i * 0.19f) % 0.72f)
            val sz = 5.5f + (i % 4) * 1.1f
            val p = camera.project(Vec3(sx, sy, sz), size)
            if (p.y < size.height * 0.62f) {
                val twinkle = 0.3f + 0.7f * abs(sin((progress + i * 0.11f) * PI.toFloat() * 2f))
                drawCircle(
                    color = Color.White.copy(alpha = twinkle * 0.65f),
                    radius = (1.6f * p.scale).coerceIn(0.8f, 3.2f),
                    center = Offset(p.x, p.y)
                )
            }
        }
    }

    val rayColor = glowColor.copy(alpha = 0.12f)
    val sway = sin(progress * 2f * PI.toFloat()) * 0.18f
    for (i in -1..1) {
        val topPt = camera.project(Vec3(0.45f + i * 0.38f + sway, -1.05f, 4.8f), size)
        val botLeft = camera.project(Vec3(-0.35f + i * 0.42f + sway * 0.5f, 0.35f, 4.0f), size)
        val botRight = camera.project(Vec3(0.05f + i * 0.42f + sway * 0.5f, 0.35f, 4.0f), size)
        val path = Path().apply {
            moveTo(topPt.x - 12f, topPt.y)
            lineTo(topPt.x + 28f, topPt.y)
            lineTo(botRight.x, botRight.y)
            lineTo(botLeft.x, botLeft.y)
            close()
        }
        drawPath(path, color = rayColor)
    }
}

fun DrawScope.draw3dFloorPlane(
    scenery: AnimeScenery,
    palette: AnimeSkyPalette,
    progress: Float,
    camera: Camera3D,
    showReflections: Boolean
) {
    val floorY = 0.28f
    val horizonLeft = camera.project(Vec3(-5.5f, floorY, 9.5f), size)
    val horizonRight = camera.project(Vec3(5.5f, floorY, 9.5f), size)
    val nearRight = camera.project(Vec3(5.5f, floorY, 0.8f), size)
    val nearLeft = camera.project(Vec3(-5.5f, floorY, 0.8f), size)

    val floorTopColor = when (scenery) {
        AnimeScenery.STUDIO_STAGE -> Color(0xFF0A1428)
        AnimeScenery.CYBER_CITY -> Color(0xFF060B1D)
        AnimeScenery.CLOUDS -> when (palette) {
            AnimeSkyPalette.SUNSET -> Color(0xFF3E183D)
            AnimeSkyPalette.SAKURA_DAWN -> Color(0xFF47194E)
            else -> Color(0xFF0E2144)
        }
        else -> Color(0xFF070E1F)
    }
    val floorBotColor = Color(0xFF02040B)

    val floorPath = Path().apply {
        moveTo(horizonLeft.x, horizonLeft.y)
        lineTo(horizonRight.x, horizonRight.y)
        lineTo(nearRight.x, nearRight.y)
        lineTo(nearLeft.x, nearLeft.y)
        close()
    }
    val horizonY = minOf(horizonLeft.y, horizonRight.y)
    drawPath(
        path = floorPath,
        brush = Brush.verticalGradient(
            colors = listOf(floorTopColor, floorBotColor),
            startY = horizonY,
            endY = size.height
        )
    )
    // Atmospheric mist band along the distant horizon edge
    val hazeColor = when (palette) {
        AnimeSkyPalette.SUNSET -> Color(0xFFF59E0B)
        AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFF472B6)
        AnimeSkyPalette.CYBER_STORM -> Color(0xFF22D3EE)
        AnimeSkyPalette.EMERALD_WIND -> Color(0xFF34D399)
        AnimeSkyPalette.MOONLIT -> Color(0xFF60A5FA)
    }
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, hazeColor.copy(alpha = 0.22f), Color.Transparent),
            startY = (horizonY - 26f).coerceAtLeast(0f),
            endY = horizonY + 34f
        ),
        topLeft = Offset(0f, (horizonY - 26f).coerceAtLeast(0f)),
        size = Size(size.width, 60f)
    )

    if (scenery == AnimeScenery.CYBER_CITY || scenery == AnimeScenery.STUDIO_STAGE) {
        val gridAccent = when {
            scenery == AnimeScenery.CYBER_CITY -> Color(0xFF22D3EE)
            palette == AnimeSkyPalette.SUNSET -> Color(0xFFFBBF24)
            palette == AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFF472B6)
            else -> Color(0xFF38BDF8)
        }
        for (ix in -6..6) {
            val wx = ix * 0.42f
            val farP = camera.project(Vec3(wx, floorY, 9.0f), size)
            val nearP = camera.project(Vec3(wx, floorY, 1.1f), size)
            drawLine(
                color = gridAccent.copy(alpha = if (ix == 0) 0.36f else 0.16f),
                start = Offset(farP.x, farP.y),
                end = Offset(nearP.x, nearP.y),
                strokeWidth = if (ix == 0) 2f else 1.2f
            )
        }
        val scrollOffset = progress % 1f
        for (iz in 0..8) {
            val wz = 1.4f + ((iz + (1f - scrollOffset)) * 0.9f)
            val leftP = camera.project(Vec3(-2.8f, floorY, wz), size)
            val rightP = camera.project(Vec3(2.8f, floorY, wz), size)
            val fade = (1f - (wz - 1.4f) / 8f).coerceIn(0.05f, 0.32f)
            drawLine(
                color = gridAccent.copy(alpha = fade),
                start = Offset(leftP.x, leftP.y),
                end = Offset(rightP.x, rightP.y),
                strokeWidth = (1.8f - wz * 0.12f).coerceAtLeast(0.8f)
            )
        }
    } else if (showReflections) {
        val rippleColor = when (palette) {
            AnimeSkyPalette.SUNSET -> Color(0xFFFDE047)
            AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFFBCFE8)
            AnimeSkyPalette.CYBER_STORM -> Color(0xFF22D3EE)
            AnimeSkyPalette.EMERALD_WIND -> Color(0xFF6EE7B7)
            AnimeSkyPalette.MOONLIT -> Color(0xFF7DD3FC)
        }
        for (i in 0 until 12) {
            val wz = 1.6f + i * 0.62f
            val waveShift = sin(progress * 4f * PI.toFloat() + i) * 0.14f
            val leftP = camera.project(Vec3(-0.9f + waveShift, floorY, wz), size)
            val rightP = camera.project(Vec3(0.9f + waveShift, floorY, wz), size)
            drawLine(
                color = rippleColor.copy(alpha = (0.28f - i * 0.018f).coerceAtLeast(0.05f)),
                start = Offset(leftP.x, leftP.y),
                end = Offset(rightP.x, rightP.y),
                strokeWidth = (2.4f * leftP.scale).coerceIn(1f, 3f),
                cap = StrokeCap.Round
            )
        }
    }
}

fun DrawScope.draw3dVfx(vfxType: AnimeVfxType, progress: Float, camera: Camera3D) {
    if (vfxType == AnimeVfxType.NONE) return
    when (vfxType) {
        AnimeVfxType.NONE -> Unit
        AnimeVfxType.SAKURA -> {
            for (i in 0 until 20) {
                val wx = ((i * 0.29f + progress * (0.6f + (i % 3) * 0.2f)) % 2.4f) - 1.2f
                val wy = ((i * 0.23f + progress * 1.1f) % 1.6f) - 0.85f
                val wz = 1.6f + (i % 5) * 0.95f
                val p = camera.project(Vec3(wx, wy, wz), size)
                val s = (4.5f * p.scale).coerceIn(2f, 11f)
                val alpha = if (wz < 2.2f) 0.55f else 0.85f
                rotate(degrees = progress * 280f + i * 37f, pivot = Offset(p.x, p.y)) {
                    drawOval(
                        color = Color(0xFFFBCFE8).copy(alpha = alpha),
                        topLeft = Offset(p.x - s, p.y - s * 0.55f),
                        size = Size(s * 2f, s * 1.1f)
                    )
                }
            }
        }
        AnimeVfxType.EMBERS -> {
            for (i in 0 until 24) {
                val wx = ((i * 0.31f) % 2.2f) - 1.1f + sin(progress * 5f + i) * 0.08f
                val wy = 0.65f - ((i * 0.17f + progress * 1.25f) % 1.55f)
                val wz = 1.5f + (i % 5) * 0.9f
                val p = camera.project(Vec3(wx, wy, wz), size)
                val r = (3.2f * p.scale).coerceIn(1.5f, 9f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFDE047).copy(alpha = 0.9f), Color(0xFFF97316).copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(p.x, p.y),
                        radius = r * 2.2f
                    ),
                    radius = r * 2.2f,
                    center = Offset(p.x, p.y)
                )
            }
        }
        AnimeVfxType.RAIN -> {
            for (i in 0 until 32) {
                val wx = ((i * 0.19f + progress * 0.4f) % 2.4f) - 1.2f
                val wy = ((i * 0.27f + progress * 2.1f) % 1.6f) - 0.85f
                val wz = 1.6f + (i % 4) * 1.1f
                val p = camera.project(Vec3(wx, wy, wz), size)
                val len = (18f * p.scale).coerceIn(8f, 38f)
                drawLine(
                    color = Color(0xFFA5F3FC).copy(alpha = 0.45f),
                    start = Offset(p.x, p.y),
                    end = Offset(p.x - len * 0.28f, p.y + len),
                    strokeWidth = (1.6f * p.scale).coerceIn(1f, 3f),
                    cap = StrokeCap.Round
                )
            }
        }
        AnimeVfxType.STARS -> {
            for (i in 0 until 20) {
                val wx = ((i * 0.33f) % 2.2f) - 1.1f
                val wy = ((i * 0.21f) % 1.2f) - 0.65f
                val wz = 1.7f + (i % 5) * 0.95f
                val p = camera.project(Vec3(wx, wy, wz), size)
                val pulse = 0.35f + 0.65f * abs(sin((progress + i * 0.13f) * PI.toFloat() * 2f))
                val r = (3.4f * p.scale).coerceIn(1.5f, 8.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = pulse), Color(0xFF38BDF8).copy(alpha = pulse * 0.35f), Color.Transparent),
                        center = Offset(p.x, p.y),
                        radius = r * 2.4f
                    ),
                    radius = r * 2.4f,
                    center = Offset(p.x, p.y)
                )
            }
        }
    }
}

fun DrawScope.draw3dHakiLightning(
    worldCenter: Vec3,
    accentColor: Color,
    progress: Float,
    camera: Camera3D,
    radiusPx: Float
) {
    val frameBucket = (progress * 18f).toInt()
    val bolts = 4
    for (b in 0 until bolts) {
        val baseAngle = (b * (PI.toFloat() * 0.5f)) + frameBucket * 1.15f
        val segs = 5
        val path = Path()
        for (s in 0..segs) {
            val frac = s.toFloat() / segs
            val jitter = sin((frameBucket * 7 + b * 13 + s * 17).toFloat()) * 0.14f
            val r = (0.14f + frac * 0.54f) * (radiusPx / 68f).coerceIn(0.65f, 1.8f)
            val ang = baseAngle + jitter * 2.4f
            val wx = worldCenter.x + cos(ang) * r
            val wy = worldCenter.y + sin(ang) * r * 0.85f + jitter * 0.3f
            val wz = worldCenter.z - 0.10f + sin(frac * PI.toFloat()) * 0.12f
            val pt = camera.project(Vec3(wx, wy, wz), size)
            if (s == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        val boltColor = if (b % 2 == 0) Color(0xFFF43F5E) else accentColor
        drawPath(path, color = Color(0xFF0A0612).copy(alpha = 0.88f), style = Stroke(width = 6.5f, cap = StrokeCap.Round))
        drawPath(path, color = boltColor.copy(alpha = 0.92f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
        drawPath(path, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.3f, cap = StrokeCap.Round))
    }
}

fun DrawScope.drawAnimeImpactFlash(
    worldCenter: Vec3,
    intensity: Float,
    accentColor: Color,
    camera: Camera3D
) {
    if (intensity <= 0.05f) return
    val center = camera.project(worldCenter, size)
    val maxRadius = (size.minDimension * 0.44f) * intensity
    // Expanding shockwave ring + crisp sakuga radial burst spikes
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.52f * intensity),
                accentColor.copy(alpha = 0.28f * intensity),
                Color.Transparent
            ),
            center = Offset(center.x, center.y),
            radius = maxRadius.coerceAtLeast(10f)
        ),
        radius = maxRadius,
        center = Offset(center.x, center.y)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.72f * intensity),
        radius = maxRadius * 0.65f,
        center = Offset(center.x, center.y),
        style = Stroke(width = (5.5f * intensity).coerceAtLeast(1.5f))
    )
    for (i in 0 until 12) {
        val a = (i * (PI / 6.0)).toFloat()
        val r0 = maxRadius * 0.18f
        val r1 = maxRadius * (0.75f + (i % 2) * 0.35f)
        drawLine(
            color = if (i % 2 == 0) Color.White.copy(alpha = 0.82f * intensity) else accentColor.copy(alpha = 0.78f * intensity),
            start = Offset(center.x + cos(a) * r0, center.y + sin(a) * r0),
            end = Offset(center.x + cos(a) * r1, center.y + sin(a) * r1),
            strokeWidth = if (i % 2 == 0) 3.4f * intensity else 2.0f * intensity,
            cap = StrokeCap.Round
        )
    }
}
