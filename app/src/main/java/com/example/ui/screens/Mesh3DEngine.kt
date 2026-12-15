package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.VertexMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    companion object {
        val Zero = Vec3(0f, 0f, 0f)
    }

    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun length(): Float = sqrt(x * x + y * y + z * z).coerceAtLeast(1e-5f)
    fun normalized(): Vec3 {
        val l = length()
        return Vec3(x / l, y / l, z / l)
    }

    fun rotateX(rad: Float): Vec3 {
        if (rad == 0f) return this
        val c = cos(rad)
        val s = sin(rad)
        return Vec3(x, y * c - z * s, y * s + z * c)
    }

    fun rotateY(rad: Float): Vec3 {
        if (rad == 0f) return this
        val c = cos(rad)
        val s = sin(rad)
        return Vec3(x * c + z * s, y, -x * s + z * c)
    }

    fun rotateZ(rad: Float): Vec3 {
        if (rad == 0f) return this
        val c = cos(rad)
        val s = sin(rad)
        return Vec3(x * c - y * s, x * s + y * c, z)
    }
}

data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val scale: Float,
    val camZ: Float
)

data class Camera3D(
    val yawRad: Float,
    val pitchRad: Float,
    val zoom: Float,
    val pivotZ: Float = 3.2f,
    val fov: Float = 3.3f
) {
    fun transformPointToCamera(p: Vec3): Vec3 {
        val dz = p.z - pivotZ
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val rx = p.x * cosY - dz * sinY
        val rz1 = p.x * sinY + dz * cosY

        val cosX = cos(pitchRad)
        val sinX = sin(pitchRad)
        val ry = p.y * cosX - rz1 * sinX
        val rz2 = p.y * sinX + rz1 * cosX

        return Vec3(rx, ry, rz2 + pivotZ)
    }

    fun transformNormalToCamera(n: Vec3): Vec3 {
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val rx = n.x * cosY - n.z * sinY
        val rz1 = n.x * sinY + n.z * cosY

        val cosX = cos(pitchRad)
        val sinX = sin(pitchRad)
        val ry = n.y * cosX - rz1 * sinX
        val rz2 = n.y * sinX + rz1 * cosX

        return Vec3(rx, ry, rz2).normalized()
    }

    fun projectCameraPoint(cam: Vec3, canvasSize: Size): ProjectedPoint {
        val safeZ = cam.z.coerceAtLeast(0.45f)
        val persp = (fov / safeZ) * zoom
        val unit = minOf(canvasSize.width, canvasSize.height) * 0.52f
        val sx = canvasSize.width * 0.5f + cam.x * persp * unit
        val sy = canvasSize.height * 0.5f + cam.y * persp * unit
        return ProjectedPoint(sx, sy, persp, safeZ)
    }

    fun project(p: Vec3, canvasSize: Size): ProjectedPoint =
        projectCameraPoint(transformPointToCamera(p), canvasSize)
}

data class MeshTri(
    val v0: Vec3,
    val v1: Vec3,
    val v2: Vec3,
    val n0: Vec3,
    val n1: Vec3,
    val n2: Vec3,
    val c0: Color,
    val c1: Color = c0,
    val c2: Color = c0,
    val emissive: Float = 0f,
    val shininess: Float = 28f,
    val doubleSided: Boolean = false,
    val inkContour: Boolean = false
)

data class StudioLighting(
    val keyDir: Vec3 = Vec3(-0.45f, -0.72f, -0.52f).normalized(),
    val keyColor: Color = Color(0xFFFFF8E8),
    val rimDir: Vec3 = Vec3(0.55f, -0.35f, 0.75f).normalized(),
    val rimColor: Color = Color(0xFF7DD3FC),
    val skyAmbient: Color = Color(0xFF334155),
    val groundBounce: Color = Color(0xFF0F172A),
    val fogColor: Color = Color(0xFF132245),
    val fogStartZ: Float = 4.6f,
    val fogEndZ: Float = 9.4f,
    val celShading: Boolean = true,
    val inkOutline: Boolean = true,
    val outlineColor: Color = Color(0xFF090C18)
)

class MeshBuilder(val tris: MutableList<MeshTri> = mutableListOf()) {

    fun addTri(
        v0: Vec3,
        v1: Vec3,
        v2: Vec3,
        color: Color,
        emissive: Float = 0f,
        shininess: Float = 22f,
        doubleSided: Boolean = false
    ) {
        val n = (v1 - v0).cross(v2 - v0).normalized()
        tris.add(MeshTri(v0, v1, v2, n, n, n, color, color, color, emissive, shininess, doubleSided))
    }

    fun addSmoothTri(
        v0: Vec3,
        v1: Vec3,
        v2: Vec3,
        n0: Vec3,
        n1: Vec3,
        n2: Vec3,
        c0: Color,
        c1: Color = c0,
        c2: Color = c0,
        emissive: Float = 0f,
        shininess: Float = 36f,
        doubleSided: Boolean = false
    ) {
        tris.add(MeshTri(v0, v1, v2, n0, n1, n2, c0, c1, c2, emissive, shininess, doubleSided))
    }

    fun addQuad(
        a: Vec3,
        b: Vec3,
        c: Vec3,
        d: Vec3,
        color: Color,
        emissive: Float = 0f,
        shininess: Float = 24f,
        doubleSided: Boolean = false
    ) {
        addTri(a, b, c, color, emissive, shininess, doubleSided)
        addTri(a, c, d, color, emissive, shininess, doubleSided)
    }

    /**
     * Renders a sleek 3D grid surface (rows x cols) with smooth averaged vertex normals
     * and smooth per-vertex color interpolation (ideal for terrains, curved wings, and cloaks).
     */
    fun addSmoothGrid(
        positions: Array<Array<Vec3>>,
        colors: Array<Array<Color>>,
        emissive: Float = 0f,
        shininess: Float = 20f,
        doubleSided: Boolean = true
    ) {
        val rows = positions.size - 1
        val cols = positions[0].size - 1
        val normals = Array(rows + 1) { Array(cols + 1) { Vec3.Zero } }

        for (r in 0..rows) {
            for (c in 0..cols) {
                val pL = positions[r][(c - 1).coerceAtLeast(0)]
                val pR = positions[r][(c + 1).coerceAtMost(cols)]
                val pU = positions[(r - 1).coerceAtLeast(0)][c]
                val pD = positions[(r + 1).coerceAtMost(rows)][c]
                val dx = pR - pL
                val dz = pD - pU
                var n = dz.cross(dx)
                if (n.length() < 1e-4f) n = Vec3(0f, -1f, 0f)
                normals[r][c] = n.normalized()
            }
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p00 = positions[r][c]
                val p10 = positions[r + 1][c]
                val p11 = positions[r + 1][c + 1]
                val p01 = positions[r][c + 1]
                val n00 = normals[r][c]
                val n10 = normals[r + 1][c]
                val n11 = normals[r + 1][c + 1]
                val n01 = normals[r][c + 1]
                val c00 = colors[r][c]
                val c10 = colors[r + 1][c]
                val c11 = colors[r + 1][c + 1]
                val c01 = colors[r][c + 1]

                addSmoothTri(p00, p10, p01, n00, n10, n01, c00, c10, c01, emissive, shininess, doubleSided)
                addSmoothTri(p01, p10, p11, n01, n10, n11, c01, c10, c11, emissive, shininess, doubleSided)
            }
        }
    }

    fun addBox(
        center: Vec3,
        halfExtents: Vec3,
        color: Color,
        rotX: Float = 0f,
        rotY: Float = 0f,
        rotZ: Float = 0f,
        emissive: Float = 0f,
        shininess: Float = 32f
    ) {
        val hx = halfExtents.x
        val hy = halfExtents.y
        val hz = halfExtents.z
        val raw = listOf(
            Vec3(-hx, -hy, -hz), Vec3(hx, -hy, -hz), Vec3(hx, hy, -hz), Vec3(-hx, hy, -hz),
            Vec3(-hx, -hy, hz), Vec3(hx, -hy, hz), Vec3(hx, hy, hz), Vec3(-hx, hy, hz)
        ).map { it.rotateZ(rotZ).rotateX(rotX).rotateY(rotY) + center }

        addQuad(raw[0], raw[3], raw[2], raw[1], color, emissive, shininess) // front -Z
        addQuad(raw[5], raw[6], raw[7], raw[4], color, emissive, shininess) // back +Z
        addQuad(raw[4], raw[7], raw[3], raw[0], color, emissive, shininess) // left -X
        addQuad(raw[1], raw[2], raw[6], raw[5], color, emissive, shininess) // right +X
        addQuad(raw[4], raw[0], raw[1], raw[5], color, emissive, shininess) // top -Y
        addQuad(raw[3], raw[7], raw[6], raw[2], color, emissive, shininess) // bottom +Y
    }

    /**
     * Adds an octagonal chamfered studio monolith / beveled block with crisp specular catch-lights.
     */
    fun addBeveledColumn(
        center: Vec3,
        radius: Float,
        height: Float,
        segments: Int = 8,
        color: Color,
        emissive: Float = 0f,
        shininess: Float = 56f,
        rotX: Float = 0f,
        rotY: Float = 0f,
        rotZ: Float = 0f
    ) {
        val hy = height * 0.5f
        val bevel = radius * 0.84f
        val topCenter = Vec3(0f, -hy, 0f).rotateZ(rotZ).rotateX(rotX).rotateY(rotY) + center
        val botCenter = Vec3(0f, hy, 0f).rotateZ(rotZ).rotateX(rotX).rotateY(rotY) + center

        fun ring(y: Float, r: Float): List<Vec3> = (0 until segments).map { i ->
            val a = (i.toFloat() / segments) * 2f * PI.toFloat() + (PI.toFloat() / segments)
            Vec3(cos(a) * r, y, sin(a) * r).rotateZ(rotZ).rotateX(rotX).rotateY(rotY) + center
        }

        val rTopIn = ring(-hy, bevel)
        val rTopOut = ring(-hy * 0.86f, radius)
        val rBotOut = ring(hy * 0.86f, radius)
        val rBotIn = ring(hy, bevel)

        for (i in 0 until segments) {
            val n = (i + 1) % segments
            addTri(topCenter, rTopIn[n], rTopIn[i], color, emissive, shininess, doubleSided = true)
            addQuad(rTopIn[i], rTopIn[n], rTopOut[n], rTopOut[i], color, emissive, shininess, doubleSided = true)
            addQuad(rTopOut[i], rTopOut[n], rBotOut[n], rBotOut[i], color, emissive, shininess, doubleSided = true)
            addQuad(rBotOut[i], rBotOut[n], rBotIn[n], rBotIn[i], color, emissive, shininess, doubleSided = true)
            addTri(botCenter, rBotIn[i], rBotIn[n], color, emissive, shininess, doubleSided = true)
        }
    }

    fun addUvSphere(
        center: Vec3,
        rx: Float,
        ry: Float = rx,
        rz: Float = rx,
        rings: Int = 12,
        sectors: Int = 18,
        color: Color,
        emissive: Float = 0f,
        shininess: Float = 48f,
        rotX: Float = 0f,
        rotY: Float = 0f,
        rotZ: Float = 0f,
        colorShader: ((Float, Float) -> Color)? = null
    ) {
        fun spherePoint(i: Int, j: Int): Triple<Vec3, Vec3, Color> {
            val u = i.toFloat() / rings
            val v = j.toFloat() / sectors
            val phi = u * PI.toFloat()
            val theta = v * 2f * PI.toFloat()
            val nx = sin(phi) * cos(theta)
            val ny = -cos(phi)
            val nz = sin(phi) * sin(theta)
            val localPos = Vec3(nx * rx, ny * ry, nz * rz).rotateZ(rotZ).rotateX(rotX).rotateY(rotY)
            val localNorm = Vec3(nx / rx, ny / ry, nz / rz).normalized().rotateZ(rotZ).rotateX(rotX).rotateY(rotY).normalized()
            val col = colorShader?.invoke(u, v) ?: color
            return Triple(localPos + center, localNorm, col)
        }

        for (i in 0 until rings) {
            for (j in 0 until sectors) {
                val (p00, n00, c00) = spherePoint(i, j)
                val (p10, n10, c10) = spherePoint(i + 1, j)
                val (p11, n11, c11) = spherePoint(i + 1, j + 1)
                val (p01, n01, c01) = spherePoint(i, j + 1)
                if (i > 0) {
                    addSmoothTri(p00, p10, p01, n00, n10, n01, c00, c10, c01, emissive, shininess)
                }
                if (i < rings - 1) {
                    addSmoothTri(p10, p11, p01, n10, n11, n01, c10, c11, c01, emissive, shininess)
                }
            }
        }
    }

    fun addCylinder(
        p0: Vec3,
        p1: Vec3,
        r0: Float,
        r1: Float,
        segments: Int = 10,
        color: Color,
        emissive: Float = 0f,
        shininess: Float = 28f,
        capEnds: Boolean = true
    ) {
        val axis = (p1 - p0)
        val axisDir = axis.normalized()
        val ref = if (abs(axisDir.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        val u = axisDir.cross(ref).normalized()
        val v = axisDir.cross(u).normalized()

        val ring0 = ArrayList<Pair<Vec3, Vec3>>(segments)
        val ring1 = ArrayList<Pair<Vec3, Vec3>>(segments)
        for (i in 0 until segments) {
            val a = (i.toFloat() / segments) * 2f * PI.toFloat()
            val dir = (u * cos(a) + v * sin(a)).normalized()
            ring0.add((p0 + dir * r0) to dir)
            ring1.add((p1 + dir * r1) to dir)
        }

        for (i in 0 until segments) {
            val next = (i + 1) % segments
            val (a0, na0) = ring0[i]
            val (b0, nb0) = ring0[next]
            val (a1, na1) = ring1[i]
            val (b1, nb1) = ring1[next]
            addSmoothTri(a0, a1, b0, na0, na1, nb0, color, color, color, emissive, shininess, doubleSided = true)
            addSmoothTri(b0, a1, b1, nb0, na1, nb1, color, color, color, emissive, shininess, doubleSided = true)
            if (capEnds && r0 > 0.002f) {
                addTri(p0, b0, a0, color, emissive, shininess, doubleSided = true)
            }
            if (capEnds && r1 > 0.002f) {
                addTri(p1, a1, b1, color, emissive, shininess, doubleSided = true)
            }
        }
    }

    fun addCone(
        baseCenter: Vec3,
        tipPos: Vec3,
        radius: Float,
        segments: Int = 12,
        color: Color,
        emissive: Float = 0f,
        shininess: Float = 26f
    ) {
        val axis = (tipPos - baseCenter).normalized()
        val ref = if (abs(axis.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        val u = axis.cross(ref).normalized()
        val v = axis.cross(u).normalized()

        val ring = ArrayList<Vec3>(segments)
        for (i in 0 until segments) {
            val a = (i.toFloat() / segments) * 2f * PI.toFloat()
            ring.add(baseCenter + (u * cos(a) + v * sin(a)) * radius)
        }
        for (i in 0 until segments) {
            val next = (i + 1) % segments
            addTri(ring[i], tipPos, ring[next], color, emissive, shininess, doubleSided = true)
            addTri(baseCenter, ring[next], ring[i], color, emissive, shininess, doubleSided = true)
        }
    }

    fun addTorus(
        center: Vec3,
        majorR: Float,
        minorR: Float,
        majorSegs: Int = 26,
        minorSegs: Int = 8,
        rotX: Float = 1.1f,
        rotY: Float = 0f,
        rotZ: Float = 0f,
        color: Color,
        emissive: Float = 0.2f,
        shininess: Float = 56f
    ) {
        fun torusPt(i: Int, j: Int): Pair<Vec3, Vec3> {
            val u = (i.toFloat() / majorSegs) * 2f * PI.toFloat()
            val v = (j.toFloat() / minorSegs) * 2f * PI.toFloat()
            val cu = cos(u)
            val su = sin(u)
            val cv = cos(v)
            val sv = sin(v)
            val r = majorR + minorR * cv
            val localP = Vec3(r * cu, minorR * sv, r * su).rotateZ(rotZ).rotateX(rotX).rotateY(rotY)
            val localN = Vec3(cu * cv, sv, su * cv).rotateZ(rotZ).rotateX(rotX).rotateY(rotY).normalized()
            return (localP + center) to localN
        }

        for (i in 0 until majorSegs) {
            for (j in 0 until minorSegs) {
                val (p00, n00) = torusPt(i, j)
                val (p10, n10) = torusPt(i + 1, j)
                val (p11, n11) = torusPt(i + 1, j + 1)
                val (p01, n01) = torusPt(i, j + 1)
                addSmoothTri(p00, p10, p01, n00, n10, n01, color, color, color, emissive, shininess, doubleSided = true)
                addSmoothTri(p10, p11, p01, n10, n11, n01, color, color, color, emissive, shininess, doubleSided = true)
            }
        }
    }
}

private data class RenderTri(
    val p0: Offset,
    val p1: Offset,
    val p2: Offset,
    val c0: Color,
    val c1: Color,
    val c2: Color,
    val avgZ: Float
)

fun DrawScope.render3dMeshes(
    triangles: List<MeshTri>,
    camera: Camera3D,
    lighting: StudioLighting,
    alphaScale: Float = 1f,
    applyMirrorFloorY: Float? = null
) {
    if (triangles.isEmpty()) return

    val camKeyDir = camera.transformNormalToCamera(lighting.keyDir)
    val camRimDir = camera.transformNormalToCamera(lighting.rimDir)
    val viewDir = Vec3(0f, 0f, -1f)

    fun shadeVertex(camZ: Float, camNorm: Vec3, base: Color, tri: MeshTri): Color {
        var n = camNorm
        if (tri.doubleSided && n.z > 0f) {
            n = n * -1f
        }
        val rawKeyDiff = max(0f, n.dot(camKeyDir))
        val rawRimDiff = max(0f, n.dot(camRimDir)) * 0.55f
        val hemi = ((1f - n.y) * 0.5f).coerceIn(0f, 1f)
        val fresnel = (1f - abs(n.dot(viewDir))).coerceIn(0f, 1f).pow(2.4f)

        val halfVec = (camKeyDir + viewDir).normalized()
        val rawSpec = if (rawKeyDiff > 0f) {
            max(0f, n.dot(halfVec)).pow(tri.shininess) * 0.52f
        } else {
            0f
        }

        val keyDiff: Float
        val rimStrength: Float
        val spec: Float
        if (lighting.celShading) {
            // Toei / One Piece Wano stepped anime cel-shading bands
            keyDiff = when {
                rawKeyDiff > 0.58f -> 1.04f
                rawKeyDiff > 0.20f -> 0.72f
                else -> 0.30f
            }
            rimStrength = if (fresnel > 0.24f) 0.54f else rawRimDiff * 0.45f
            spec = if (rawSpec > 0.22f) 0.48f else 0f
        } else {
            keyDiff = rawKeyDiff
            rimStrength = rawRimDiff + fresnel * 0.36f
            spec = rawSpec
        }

        val ambR = lerpF(lighting.groundBounce.red, lighting.skyAmbient.red, hemi) * 0.80f
        val ambG = lerpF(lighting.groundBounce.green, lighting.skyAmbient.green, hemi) * 0.80f
        val ambB = lerpF(lighting.groundBounce.blue, lighting.skyAmbient.blue, hemi) * 0.80f

        var r = (base.red * (ambR + tri.emissive + keyDiff * lighting.keyColor.red * 0.94f) +
            rimStrength * lighting.rimColor.red * 0.40f + spec * lighting.keyColor.red).coerceIn(0f, 1f)
        var g = (base.green * (ambG + tri.emissive + keyDiff * lighting.keyColor.green * 0.94f) +
            rimStrength * lighting.rimColor.green * 0.40f + spec * lighting.keyColor.green).coerceIn(0f, 1f)
        var b = (base.blue * (ambB + tri.emissive + keyDiff * lighting.keyColor.blue * 0.94f) +
            rimStrength * lighting.rimColor.blue * 0.40f + spec * lighting.keyColor.blue).coerceIn(0f, 1f)

        // Exponential atmospheric aerial perspective fog into horizon
        val fogFactor = ((camZ - lighting.fogStartZ) / (lighting.fogEndZ - lighting.fogStartZ)).coerceIn(0f, 0.78f)
        if (fogFactor > 0.005f) {
            r = lerpF(r, lighting.fogColor.red, fogFactor)
            g = lerpF(g, lighting.fogColor.green, fogFactor)
            b = lerpF(b, lighting.fogColor.blue, fogFactor)
        }

        return Color(r, g, b, (base.alpha * alphaScale).coerceIn(0f, 1f))
    }

    val renderList = ArrayList<RenderTri>(triangles.size + triangles.size / 3)
    for (tri in triangles) {
        val w0 = if (applyMirrorFloorY != null) Vec3(tri.v0.x, applyMirrorFloorY * 2f - tri.v0.y, tri.v0.z) else tri.v0
        val w1 = if (applyMirrorFloorY != null) Vec3(tri.v1.x, applyMirrorFloorY * 2f - tri.v1.y, tri.v1.z) else tri.v1
        val w2 = if (applyMirrorFloorY != null) Vec3(tri.v2.x, applyMirrorFloorY * 2f - tri.v2.y, tri.v2.z) else tri.v2

        if (applyMirrorFloorY != null) {
            if (tri.v0.y > applyMirrorFloorY && tri.v1.y > applyMirrorFloorY && tri.v2.y > applyMirrorFloorY) continue
        }

        val c0 = camera.transformPointToCamera(w0)
        val c1 = camera.transformPointToCamera(w1)
        val c2 = camera.transformPointToCamera(w2)
        if (c0.z < 0.48f || c1.z < 0.48f || c2.z < 0.48f) continue

        val p0 = camera.projectCameraPoint(c0, size)
        val p1 = camera.projectCameraPoint(c1, size)
        val p2 = camera.projectCameraPoint(c2, size)

        val avgZ = (c0.z + c1.z + c2.z) / 3f
        if (!tri.doubleSided && applyMirrorFloorY == null) {
            val cross2D = (p1.x - p0.x) * (p2.y - p0.y) - (p1.y - p0.y) * (p2.x - p0.x)
            if (cross2D >= 0f) {
                // Inverted-hull anime ink outline from back-facing silhouette triangles
                if (lighting.inkOutline && tri.inkContour && tri.emissive < 0.45f) {
                    val cx = (p0.x + p1.x + p2.x) / 3f
                    val cy = (p0.y + p1.y + p2.y) / 3f
                    val px = (2.6f * (3.2f / avgZ)).coerceIn(1.3f, 3.6f)
                    fun expand(o: ProjectedPoint): Offset {
                        val dx = o.x - cx
                        val dy = o.y - cy
                        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1e-3f)
                        return Offset(o.x + (dx / len) * px, o.y + (dy / len) * px)
                    }
                    val inkCol = lighting.outlineColor.copy(alpha = (tri.c0.alpha * alphaScale).coerceIn(0f, 1f))
                    renderList.add(RenderTri(expand(p0), expand(p1), expand(p2), inkCol, inkCol, inkCol, avgZ + 0.015f))
                }
                val edge1 = c1 - c0
                val edge2 = c2 - c0
                val faceN = edge1.cross(edge2)
                if (faceN.dot(c0) >= 0f) continue
            }
        }

        val rawN0 = if (applyMirrorFloorY != null) Vec3(tri.n0.x, -tri.n0.y, tri.n0.z) else tri.n0
        val rawN1 = if (applyMirrorFloorY != null) Vec3(tri.n1.x, -tri.n1.y, tri.n1.z) else tri.n1
        val rawN2 = if (applyMirrorFloorY != null) Vec3(tri.n2.x, -tri.n2.y, tri.n2.z) else tri.n2

        val cn0 = camera.transformNormalToCamera(rawN0)
        val cn1 = camera.transformNormalToCamera(rawN1)
        val cn2 = camera.transformNormalToCamera(rawN2)

        renderList.add(
            RenderTri(
                p0 = Offset(p0.x, p0.y),
                p1 = Offset(p1.x, p1.y),
                p2 = Offset(p2.x, p2.y),
                c0 = shadeVertex(c0.z, cn0, tri.c0, tri),
                c1 = shadeVertex(c1.z, cn1, tri.c1, tri),
                c2 = shadeVertex(c2.z, cn2, tri.c2, tri),
                avgZ = avgZ
            )
        )
    }

    if (renderList.isEmpty()) return
    renderList.sortByDescending { it.avgZ }

    val positions = ArrayList<Offset>(renderList.size * 3)
    val colors = ArrayList<Color>(renderList.size * 3)
    val texCoords = ArrayList<Offset>(renderList.size * 3)
    for (rt in renderList) {
        positions.add(rt.p0)
        positions.add(rt.p1)
        positions.add(rt.p2)
        colors.add(rt.c0)
        colors.add(rt.c1)
        colors.add(rt.c2)
        texCoords.add(Offset.Zero)
        texCoords.add(Offset.Zero)
        texCoords.add(Offset.Zero)
    }

    val indices = List(positions.size) { it }
    val vertices = Vertices(
        vertexMode = VertexMode.Triangles,
        positions = positions,
        textureCoordinates = texCoords,
        colors = colors,
        indices = indices
    )

    val paint = Paint().apply {
        color = Color.White
        isAntiAlias = true
    }
    drawIntoCanvas { canvas ->
        canvas.drawVertices(vertices, BlendMode.Dst, paint)
    }
}

private fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t
