package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import com.example.data.AnimeScenery
import com.example.data.AnimeSkyPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

internal fun lerpColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = a.alpha + (b.alpha - a.alpha) * k
    )
}

fun build3dWorldMeshes(
    builder: MeshBuilder,
    scenery: AnimeScenery,
    palette: AnimeSkyPalette,
    progress: Float
) {
    val floorY = 0.28f
    when (scenery) {
        AnimeScenery.GRAND_LINE_OCEAN -> {
            // Animated 24 x 14 Grand Line 3D rolling ocean swells with whitecap sea-foam crests
            val cols = 24
            val rows = 14
            val xMin = -3.0f
            val xMax = 3.0f
            val zMin = 1.6f
            val zMax = 8.6f
            val phase = progress * 2f * PI.toFloat()

            val troughCol = when (palette) {
                AnimeSkyPalette.SUNSET -> Color(0xFF1D244D)
                AnimeSkyPalette.SAKURA_DAWN -> Color(0xFF28194A)
                AnimeSkyPalette.CYBER_STORM -> Color(0xFF082038)
                else -> Color(0xFF0B254A)
            }
            val crestCol = when (palette) {
                AnimeSkyPalette.SUNSET -> Color(0xFF0EA5E9)
                AnimeSkyPalette.SAKURA_DAWN -> Color(0xFF38BDF8)
                AnimeSkyPalette.EMERALD_WIND -> Color(0xFF14B8A6)
                else -> Color(0xFF0284C7)
            }
            val foamCol = when (palette) {
                AnimeSkyPalette.SUNSET -> Color(0xFFFFEDD5)
                AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFFCE7F3)
                else -> Color(0xFFE0F2FE)
            }

            fun waveHeight(x: Float, z: Float): Float {
                val w1 = sin(x * 2.1f + z * 1.4f - phase * 2f) * 0.085f
                val w2 = cos(x * 3.4f - z * 1.9f + phase) * 0.045f
                val w3 = sin(z * 2.8f - phase * 2f) * 0.035f
                return w1 + w2 + w3
            }

            val positions = Array(rows + 1) { r ->
                Array(cols + 1) { c ->
                    val fx = c.toFloat() / cols
                    val fz = r.toFloat() / rows
                    val wx = xMin + (xMax - xMin) * fx
                    val wz = zMin + (zMax - zMin) * fz
                    val h = waveHeight(wx, wz)
                    Vec3(wx, floorY - 0.02f - h, wz)
                }
            }
            val colors = Array(rows + 1) { r ->
                Array(cols + 1) { c ->
                    val h = floorY - positions[r][c].y
                    val normH = ((h + 0.14f) / 0.30f).coerceIn(0f, 1f)
                    when {
                        normH > 0.78f -> lerpColor(crestCol, foamCol, (normH - 0.78f) / 0.22f)
                        else -> lerpColor(troughCol, crestCol, normH / 0.78f)
                    }
                }
            }
            builder.addSmoothGrid(positions, colors, shininess = 48f, doubleSided = true)

            // Distant Grand Line sea-stack islands / Red Line cliffs on the horizon
            val seaStacks = listOf(
                Triple(-1.85f, 7.6f, 0.95f),
                Triple(1.78f, 7.8f, 1.15f),
                Triple(-0.92f, 8.2f, 0.58f)
            )
            seaStacks.forEach { (ix, iz, ih) ->
                val rockColor = when (palette) {
                    AnimeSkyPalette.SUNSET -> Color(0xFF7C2D48)
                    AnimeSkyPalette.SAKURA_DAWN -> Color(0xFF5B2358)
                    else -> Color(0xFF1E3A5F)
                }
                builder.addCone(Vec3(ix, floorY + 0.08f, iz), Vec3(ix, floorY - ih, iz), 0.52f, 9, rockColor)
                builder.addCone(Vec3(ix + 0.22f, floorY + 0.08f, iz + 0.12f), Vec3(ix + 0.24f, floorY - ih * 0.65f, iz + 0.12f), 0.34f, 8, rockColor)
            }
        }

        AnimeScenery.MOUNTAINS -> {
            // High-detail smooth-shaded 3D heightmap terrain (22 x 12)
            val cols = 22
            val rows = 12
            val xMin = -2.8f
            val xMax = 2.8f
            val zMin = 4.0f
            val zMax = 8.8f

            fun terrainHeight(x: Float, z: Float): Float {
                val edgeFade = ((z - zMin) / (zMax - zMin)).coerceIn(0f, 1f)
                val p1 = exp(-((x + 1.25f) * (x + 1.25f) * 1.1f + (z - 6.7f) * (z - 6.7f) * 0.52f)) * 1.18f
                val p2 = exp(-((x - 0.08f) * (x - 0.08f) * 0.9f + (z - 7.3f) * (z - 7.3f) * 0.48f)) * 1.42f
                val p3 = exp(-((x - 1.32f) * (x - 1.32f) * 1.2f + (z - 6.3f) * (z - 6.3f) * 0.58f)) * 1.08f
                val ridge = (0.14f + 0.11f * sin(x * 2.5f + z * 0.85f) + 0.05f * cos(x * 5.2f - z * 1.4f)) * edgeFade
                return (p1 + p2 + p3 + ridge).coerceAtLeast(0.01f)
            }

            val forestCol = Color(0xFF133A3B)
            val cliffCol = when (palette) {
                AnimeSkyPalette.SUNSET -> Color(0xFF7D3152)
                AnimeSkyPalette.SAKURA_DAWN -> Color(0xFF6B2D62)
                AnimeSkyPalette.EMERALD_WIND -> Color(0xFF1A625D)
                else -> Color(0xFF284276)
            }
            val snowCol = when (palette) {
                AnimeSkyPalette.SUNSET -> Color(0xFFFFF1E6)
                AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFFDF2F8)
                else -> Color(0xFFF1F5F9)
            }

            fun terrainColor(h: Float): Color = when {
                h > 0.82f -> lerpColor(cliffCol, snowCol, ((h - 0.82f) / 0.25f))
                h > 0.34f -> lerpColor(forestCol, cliffCol, ((h - 0.34f) / 0.48f))
                else -> forestCol
            }

            val positions = Array(rows + 1) { r ->
                Array(cols + 1) { c ->
                    val fx = c.toFloat() / cols
                    val fz = r.toFloat() / rows
                    val wx = xMin + (xMax - xMin) * fx
                    val wz = zMin + (zMax - zMin) * fz
                    val h = terrainHeight(wx, wz)
                    Vec3(wx, floorY - h, wz)
                }
            }
            val colors = Array(rows + 1) { r ->
                Array(cols + 1) { c ->
                    val p = positions[r][c]
                    terrainColor(floorY - p.y)
                }
            }
            builder.addSmoothGrid(positions, colors, shininess = 14f, doubleSided = true)

            val trees = listOf(
                Vec3(-1.62f, floorY, 4.45f) to 1.0f,
                Vec3(-1.35f, floorY, 4.18f) to 0.85f,
                Vec3(-1.02f, floorY, 4.02f) to 1.1f,
                Vec3(-0.72f, floorY, 4.30f) to 0.78f,
                Vec3(0.84f, floorY, 4.12f) to 0.92f,
                Vec3(1.18f, floorY, 4.26f) to 1.12f,
                Vec3(1.52f, floorY, 4.42f) to 0.86f
            )
            trees.forEach { (tp, s) ->
                builder.addCylinder(tp, tp + Vec3(0f, -0.10f * s, 0f), 0.022f * s, 0.015f * s, 6, Color(0xFF4A2E1B))
                builder.addCone(tp + Vec3(0f, -0.07f * s, 0f), tp + Vec3(0f, -0.24f * s, 0f), 0.095f * s, 8, Color(0xFF14532D))
                builder.addCone(tp + Vec3(0f, -0.16f * s, 0f), tp + Vec3(0f, -0.32f * s, 0f), 0.074f * s, 8, Color(0xFF15803D))
                builder.addCone(tp + Vec3(0f, -0.24f * s, 0f), tp + Vec3(0f, -0.39f * s, 0f), 0.050f * s, 8, Color(0xFF22C55E))
            }
        }

        AnimeScenery.CYBER_CITY -> {
            data class Building3D(val x: Float, val z: Float, val w: Float, val d: Float, val h: Float, val accent: Color)
            val buildings = listOf(
                Building3D(-1.55f, 5.9f, 0.36f, 0.36f, 1.15f, Color(0xFF22D3EE)),
                Building3D(-1.02f, 4.85f, 0.32f, 0.32f, 1.42f, Color(0xFFF43F5E)),
                Building3D(-0.46f, 6.2f, 0.40f, 0.38f, 1.62f, Color(0xFF38BDF8)),
                Building3D(0.14f, 6.65f, 0.36f, 0.36f, 1.46f, Color(0xFF818CF8)),
                Building3D(0.68f, 5.15f, 0.34f, 0.34f, 1.38f, Color(0xFFA78BFA)),
                Building3D(1.18f, 4.75f, 0.30f, 0.30f, 1.50f, Color(0xFF22D3EE)),
                Building3D(1.62f, 5.95f, 0.36f, 0.34f, 1.10f, Color(0xFFF43F5E))
            )
            buildings.forEach { b ->
                val center = Vec3(b.x, floorY - b.h * 0.5f, b.z)
                builder.addBox(center, Vec3(b.w * 0.5f, b.h * 0.5f, b.d * 0.5f), Color(0xFF131F40), shininess = 54f)
                val roofY = floorY - b.h
                builder.addBeveledColumn(Vec3(b.x, roofY - 0.05f, b.z), b.w * 0.36f, 0.10f, 8, Color(0xFF233866), shininess = 62f)
                builder.addBox(Vec3(b.x, roofY + 0.12f, b.z), Vec3(b.w * 0.52f, 0.022f, b.d * 0.52f), b.accent, emissive = 0.80f)
                builder.addCylinder(Vec3(b.x, roofY - 0.10f, b.z), Vec3(b.x, roofY - 0.34f, b.z), 0.015f, 0.004f, 6, b.accent, emissive = 0.85f)

                val rows = (b.h / 0.17f).toInt().coerceIn(3, 8)
                for (r in 1 until rows) {
                    val wy = floorY - r * 0.16f
                    if (r % 2 == 0) {
                        builder.addBox(Vec3(b.x, wy, b.z - b.d * 0.505f), Vec3(b.w * 0.36f, 0.016f, 0.008f), b.accent.copy(alpha = 0.9f), emissive = 0.72f)
                    } else {
                        builder.addBox(Vec3(b.x - b.w * 0.18f, wy, b.z - b.d * 0.505f), Vec3(b.w * 0.12f, 0.014f, 0.008f), Color(0xFFE0F2FE), emissive = 0.6f)
                        builder.addBox(Vec3(b.x + b.w * 0.18f, wy, b.z - b.d * 0.505f), Vec3(b.w * 0.12f, 0.014f, 0.008f), Color(0xFFE0F2FE), emissive = 0.6f)
                    }
                }
            }
            builder.addBox(Vec3(-0.74f, floorY - 0.78f, 5.45f), Vec3(0.40f, 0.035f, 0.08f), Color(0xFF1E293B))
            builder.addBox(Vec3(-0.74f, floorY - 0.75f, 5.45f), Vec3(0.38f, 0.012f, 0.09f), Color(0xFF38BDF8), emissive = 0.7f)
            builder.addBox(Vec3(0.92f, floorY - 0.92f, 4.95f), Vec3(0.36f, 0.035f, 0.08f), Color(0xFF1E293B))
            builder.addBox(Vec3(0.92f, floorY - 0.89f, 4.95f), Vec3(0.34f, 0.012f, 0.09f), Color(0xFFF43F5E), emissive = 0.7f)

            for (i in 0 until 4) {
                val laneX = if (i % 2 == 0) -0.18f else 0.18f
                val tPos = ((progress * 1.5f + i * 0.25f) % 1f)
                val zPos = if (i % 2 == 0) 2.2f + tPos * 5.2f else 7.4f - tPos * 5.2f
                val yPos = floorY - 0.22f - (i % 2) * 0.16f
                val col = if (i % 2 == 0) Color(0xFF22D3EE) else Color(0xFFF43F5E)
                builder.addCylinder(Vec3(laneX, yPos, zPos - 0.18f), Vec3(laneX, yPos, zPos + 0.18f), 0.022f, 0.008f, 6, col, emissive = 0.92f)
            }
        }

        AnimeScenery.SHRINE -> {
            val cols = 14
            val rows = 8
            val positions = Array(rows + 1) { r ->
                Array(cols + 1) { c ->
                    val fx = c.toFloat() / cols
                    val fz = r.toFloat() / rows
                    val wx = -2.6f + fx * 5.2f
                    val wz = 4.6f + fz * 3.8f
                    val moundL = exp(-((wx + 1.25f) * (wx + 1.25f) * 0.9f + (wz - 6.8f) * (wz - 6.8f) * 0.5f)) * 0.72f
                    val moundR = exp(-((wx - 1.25f) * (wx - 1.25f) * 0.9f + (wz - 6.9f) * (wz - 6.9f) * 0.5f)) * 0.76f
                    val h = (moundL + moundR + fz * 0.16f).coerceAtLeast(0.01f)
                    Vec3(wx, floorY - h, wz)
                }
            }
            val colors = Array(rows + 1) { r ->
                Array(cols + 1) { c ->
                    val h = (floorY - positions[r][c].y).coerceIn(0f, 1f)
                    lerpColor(Color(0xFF1E1338), Color(0xFF4C225E), h * 1.1f)
                }
            }
            builder.addSmoothGrid(positions, colors, shininess = 12f, doubleSided = true)

            for (i in 0..5) {
                val pz = 2.25f + i * 0.72f
                builder.addBeveledColumn(Vec3(0f, floorY - 0.012f, pz), 0.28f, 0.024f, 6, Color(0xFF64748B), shininess = 24f)
            }

            for (i in 0..2) {
                val lz = 2.55f + i * 1.15f
                for (side in listOf(-0.70f, 0.70f)) {
                    builder.addBeveledColumn(Vec3(side, floorY - 0.035f, lz), 0.075f, 0.07f, 6, Color(0xFF475569))
                    builder.addCylinder(Vec3(side, floorY - 0.07f, lz), Vec3(side, floorY - 0.23f, lz), 0.028f, 0.022f, 8, Color(0xFF64748B))
                    builder.addBox(Vec3(side, floorY - 0.27f, lz), Vec3(0.044f, 0.042f, 0.044f), Color(0xFFFDE047), emissive = 0.85f)
                    builder.addCone(Vec3(side, floorY - 0.31f, lz), Vec3(side, floorY - 0.40f, lz), 0.092f, 8, Color(0xFF334155))
                }
            }

            val sakuraTrees = listOf(Vec3(-1.22f, floorY, 4.45f), Vec3(1.24f, floorY, 4.65f))
            sakuraTrees.forEach { st ->
                builder.addCylinder(st, st + Vec3(0.04f, -0.36f, 0f), 0.052f, 0.030f, 8, Color(0xFF4A2C2A))
                builder.addCylinder(st + Vec3(0.02f, -0.22f, 0f), st + Vec3(-0.14f, -0.38f, 0.05f), 0.026f, 0.015f, 6, Color(0xFF4A2C2A))
                builder.addUvSphere(st + Vec3(0.06f, -0.46f, 0f), 0.28f, 0.18f, 0.25f, 10, 14, Color(0xFFF472B6), emissive = 0.15f)
                builder.addUvSphere(st + Vec3(-0.14f, -0.40f, 0.09f), 0.19f, 0.14f, 0.18f, 8, 12, Color(0xFFFBCFE8), emissive = 0.18f)
                builder.addUvSphere(st + Vec3(0.20f, -0.38f, -0.07f), 0.18f, 0.13f, 0.18f, 8, 12, Color(0xFFEC4899), emissive = 0.14f)
            }
        }

        AnimeScenery.CLOUDS -> {
            val islands = listOf(
                Triple(-1.10f, -0.04f, 5.1f),
                Triple(1.12f, -0.15f, 5.8f),
                Triple(0.06f, 0.04f, 6.7f)
            )
            islands.forEachIndexed { idx, (ix, iy, iz) ->
                val bob = sin(progress * 2f * PI.toFloat() + idx * 1.9f) * 0.045f
                val topCenter = Vec3(ix, iy + bob, iz)
                builder.addBeveledColumn(topCenter, 0.34f, 0.08f, 10, Color(0xFF10B981), shininess = 28f)
                builder.addCone(topCenter + Vec3(0f, 0.04f, 0f), topCenter + Vec3(0f, 0.46f, 0f), 0.30f, 9, Color(0xFF475569))
                builder.addCone(topCenter - Vec3(0.08f, 0.03f, 0f), topCenter + Vec3(-0.08f, -0.22f, 0f), 0.055f, 6, Color(0xFF38BDF8), emissive = 0.55f)
                builder.addCylinder(
                    topCenter + Vec3(0.14f, 0.02f, -0.18f),
                    topCenter + Vec3(0.16f, 0.52f, -0.18f),
                    0.028f,
                    0.015f,
                    6,
                    Color(0xFF7DD3FC),
                    emissive = 0.65f
                )
            }

            val cloudCol = if (palette == AnimeSkyPalette.SUNSET) Color(0xFFFDBA74) else Color(0xFFE0F2FE)
            for (i in 0 until 6) {
                val cx = (((i * 0.62f + progress * 0.35f) % 3.0f) - 1.5f)
                val cz = 3.8f + (i % 3) * 1.15f
                val cy = 0.16f + (i % 2) * 0.08f
                builder.addUvSphere(Vec3(cx, cy, cz), 0.25f, 0.14f, 0.20f, 10, 14, cloudCol, emissive = 0.16f)
                builder.addUvSphere(Vec3(cx + 0.18f, cy + 0.03f, cz + 0.04f), 0.18f, 0.11f, 0.15f, 8, 12, cloudCol, emissive = 0.16f)
                builder.addUvSphere(Vec3(cx - 0.17f, cy + 0.04f, cz - 0.03f), 0.16f, 0.10f, 0.14f, 8, 12, cloudCol, emissive = 0.16f)
            }
        }

        AnimeScenery.STUDIO_STAGE -> {
            val pedestalCenter = Vec3(0f, floorY, 3.2f)
            val rimColor = when (palette) {
                AnimeSkyPalette.SUNSET -> Color(0xFFFBBF24)
                AnimeSkyPalette.SAKURA_DAWN -> Color(0xFFF472B6)
                AnimeSkyPalette.EMERALD_WIND -> Color(0xFF34D399)
                else -> Color(0xFF38BDF8)
            }
            builder.addBeveledColumn(pedestalCenter + Vec3(0f, 0.05f, 0f), 1.06f, 0.07f, 24, Color(0xFF0F172A), shininess = 72f)
            builder.addBeveledColumn(pedestalCenter - Vec3(0f, 0.01f, 0f), 0.88f, 0.08f, 24, Color(0xFF1E293B), shininess = 68f)
            builder.addTorus(pedestalCenter - Vec3(0f, 0.045f, 0f), 0.86f, 0.018f, 32, 8, rotX = 0f, color = rimColor, emissive = 0.72f)
            for (side in listOf(-1.35f, 1.35f)) {
                val sign = if (side < 0f) -1f else 1f
                builder.addCylinder(Vec3(side, floorY, 4.7f), Vec3(side, -0.78f, 4.7f), 0.032f, 0.026f, 8, Color(0xFF334155))
                builder.addBox(Vec3(side * 0.96f, -0.38f, 4.62f), Vec3(0.03f, 0.42f, 0.16f), Color(0xFF1E293B), rotY = -sign * 0.45f)
                builder.addBox(Vec3(side * 0.94f, -0.38f, 4.59f), Vec3(0.012f, 0.36f, 0.12f), rimColor, rotY = -sign * 0.45f, emissive = 0.82f)
            }
        }
    }
}
