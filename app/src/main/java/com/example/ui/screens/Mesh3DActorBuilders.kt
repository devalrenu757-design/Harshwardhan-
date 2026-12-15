package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import com.example.data.AnimatedElement
import com.example.data.AnimationShape
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun build3dActorMeshes(
    builder: MeshBuilder,
    el: AnimatedElement,
    worldPos: Vec3,
    scaleFactor: Float,
    rotDeg: Float,
    rawProgress: Float,
    baseColor: Color,
    bankRollRad: Float = 0f,
    pitchRad: Float = 0f
) {
    val unitR = (el.sizeDp / 145f) * scaleFactor
    val rotYRad = (rotDeg * PI / 180.0).toFloat()

    fun transformLocalPos(local: Vec3): Vec3 =
        (local * unitR).rotateZ(bankRollRad).rotateX(pitchRad).rotateY(rotYRad) + worldPos

    fun transformLocalNorm(n: Vec3): Vec3 =
        n.rotateZ(bankRollRad).rotateX(pitchRad).rotateY(rotYRad).normalized()

    val temp = MeshBuilder()
    val darker = Color(
        (baseColor.red * 0.52f).coerceIn(0f, 1f),
        (baseColor.green * 0.55f).coerceIn(0f, 1f),
        (baseColor.blue * 0.68f).coerceIn(0f, 1f),
        baseColor.alpha
    )
    val lighter = lerpColor(baseColor, Color.White.copy(alpha = baseColor.alpha), 0.42f)
    val accentGold = Color(0xFFFBBF24).copy(alpha = baseColor.alpha)
    val accentCyan = Color(0xFF38BDF8).copy(alpha = baseColor.alpha)
    val accentCrimson = Color(0xFFF43F5E).copy(alpha = baseColor.alpha)

    when (el.shape) {
        AnimationShape.PIRATE_SHIP -> {
            // One Piece-style 3D Pirate Galleon with curved wooden hull, figurehead, billowing sails & Jolly flag
            val swellTilt = sin(rawProgress * 2f * PI.toFloat()) * 0.08f
            val hullCol = Color(0xFF7C3F1D).copy(alpha = baseColor.alpha)
            val hullTrim = Color(0xFFFBBF24).copy(alpha = baseColor.alpha)
            val deckCol = Color(0xFFA1622B).copy(alpha = baseColor.alpha)

            // Curved galleon hull via smooth grid (length along Z, bow at -Z, stern at +Z)
            val lenSegs = 8
            val radSegs = 6
            val hullPos = Array(radSegs + 1) { r ->
                val v = r.toFloat() / radSegs // 0 = port gunwale, 0.5 = keel, 1 = starboard gunwale
                val ang = (v - 0.5f) * PI.toFloat()
                Array(lenSegs + 1) { l ->
                    val u = l.toFloat() / lenSegs // 0 = bow (-Z), 1 = stern (+Z)
                    val z = -0.95f + u * 1.90f
                    val beam = sin(u * PI.toFloat()).coerceAtLeast(0.18f) * 0.48f * (0.75f + u * 0.35f)
                    val sternLift = if (u > 0.65f) -(u - 0.65f) * 0.55f else 0f
                    val bowLift = if (u < 0.25f) -(0.25f - u) * 0.45f else 0f
                    val x = sin(ang) * beam
                    val y = 0.26f - (1f - cos(ang)) * 0.30f + sternLift + bowLift
                    Vec3(x, y, z).rotateX(swellTilt)
                }
            }
            val hullColors = Array(radSegs + 1) { r ->
                Array(lenSegs + 1) { l ->
                    if (r == 0 || r == radSegs) hullTrim else if (l > lenSegs - 3) deckCol else hullCol
                }
            }
            temp.addSmoothGrid(hullPos, hullColors, shininess = 32f, doubleSided = true)

            // Raised stern cabin + glowing golden stern windows + bowsprit & sculpted golden figurehead
            temp.addBox(Vec3(0f, 0.02f, 0.68f).rotateX(swellTilt), Vec3(0.34f, 0.14f, 0.26f), hullCol)
            temp.addBox(Vec3(0f, 0.04f, 0.95f).rotateX(swellTilt), Vec3(0.24f, 0.06f, 0.02f), accentGold, emissive = 0.85f)
            temp.addCylinder(Vec3(0f, -0.04f, -0.82f).rotateX(swellTilt), Vec3(0f, -0.22f, -1.32f).rotateX(swellTilt), 0.042f, 0.018f, 8, deckCol)
            temp.addUvSphere(Vec3(0f, -0.06f, -0.98f).rotateX(swellTilt), 0.14f, 0.14f, 0.16f, 8, 10, accentGold, emissive = 0.18f)

            // Main Mast + Fore Mast + Crow's Nest
            temp.addCylinder(Vec3(0f, 0.04f, -0.05f).rotateX(swellTilt), Vec3(0f, -1.25f, -0.05f).rotateX(swellTilt), 0.048f, 0.032f, 8, deckCol)
            temp.addCylinder(Vec3(0f, 0.06f, -0.58f).rotateX(swellTilt), Vec3(0f, -0.92f, -0.58f).rotateX(swellTilt), 0.038f, 0.024f, 8, deckCol)
            temp.addBeveledColumn(Vec3(0f, -0.98f, -0.05f).rotateX(swellTilt), 0.12f, 0.10f, 8, hullCol)

            // Billowing curved 3D sails (main + fore) via addSmoothGrid
            fun addBillowingSail(zCenter: Float, yTop: Float, yBot: Float, halfW: Float, sailColor: Color) {
                val sRows = 5
                val sCols = 5
                val sPos = Array(sRows + 1) { r ->
                    val v = r.toFloat() / sRows
                    val y = yTop + (yBot - yTop) * v
                    val windBulge = -sin(v * PI.toFloat()) * 0.22f
                    Array(sCols + 1) { c ->
                        val u = (c.toFloat() / sCols) - 0.5f
                        val sideCurve = cos(u * PI.toFloat()) * windBulge
                        Vec3(u * 2f * halfW, y, zCenter + sideCurve).rotateX(swellTilt)
                    }
                }
                val sCol = Array(sRows + 1) { r ->
                    Array(sCols + 1) { c ->
                        if (r == 2 && (c == 2 || c == 3)) baseColor else sailColor
                    }
                }
                temp.addSmoothGrid(sPos, sCol, shininess = 24f, doubleSided = true)
            }
            val sailWhite = Color(0xFFF8FAFC).copy(alpha = baseColor.alpha)
            addBillowingSail(-0.06f, -0.92f, -0.22f, 0.58f, sailWhite)
            addBillowingSail(-0.59f, -0.82f, -0.26f, 0.42f, sailWhite)

            // Waving crimson Jolly Roger pennant at masthead
            val flagWave = sin(rawProgress * 6f * PI.toFloat()) * 0.08f
            val fPos = Array(2) { r ->
                Array(5) { c ->
                    val u = c / 4f
                    Vec3(sin(u * 3f + rawProgress * 12f) * 0.06f * u, -1.24f + r * 0.14f + flagWave * u, -0.04f + u * 0.38f).rotateX(swellTilt)
                }
            }
            val fCol = Array(2) { Array(5) { c -> if (c == 2) Color(0xFF111827) else accentCrimson } }
            temp.addSmoothGrid(fPos, fCol, emissive = 0.25f, doubleSided = true)
        }

        AnimationShape.STRAW_BRAWLER -> {
            // One Piece-style Straw-Hat Hero launching an Haki-charged stretching punch lunge
            val punchPhase = 0.5f - 0.5f * cos(rawProgress * 4f * PI.toFloat())
            val bodyLean = 0.26f
            val skin = Color(0xFFFDBA74).copy(alpha = baseColor.alpha)
            val redVest = Color(0xFFEF4444).copy(alpha = baseColor.alpha)
            val strawGold = Color(0xFFFACC15).copy(alpha = baseColor.alpha)
            val coatBlack = Color(0xFF0F172A).copy(alpha = baseColor.alpha)

            // Torso in red vest + golden waist sash + blue shorts
            temp.addCylinder(Vec3(0f, -0.26f, 0f).rotateX(bodyLean), Vec3(0f, 0.18f, 0f).rotateX(bodyLean), 0.21f, 0.16f, 12, redVest)
            temp.addTorus(Vec3(0f, 0.14f, 0.03f), 0.175f, 0.045f, 18, 6, rotX = 0f, color = strawGold)
            // Dynamic splayed action legs
            temp.addCylinder(Vec3(-0.12f, 0.16f, 0.04f), Vec3(-0.24f, 0.68f, 0.22f), 0.09f, 0.065f, 8, Color(0xFF1D4ED8))
            temp.addCylinder(Vec3(0.12f, 0.16f, 0.04f), Vec3(0.20f, 0.68f, -0.24f), 0.09f, 0.065f, 8, Color(0xFF1D4ED8))

            // Head + iconic wide-brimmed Straw Hat with crimson ribbon band
            val headC = Vec3(0f, -0.44f, -0.10f)
            temp.addUvSphere(headC, 0.15f, 0.16f, 0.15f, 10, 12, skin)
            temp.addUvSphere(headC + Vec3(0f, -0.07f, 0.02f), 0.16f, 0.12f, 0.16f, 8, 12, strawGold)
            temp.addTorus(headC + Vec3(0f, -0.05f, 0.02f), 0.17f, 0.028f, 18, 6, rotX = 0f, color = accentCrimson)
            temp.addCone(headC + Vec3(0f, -0.04f, 0.02f), headC + Vec3(0f, -0.14f, 0.02f), 0.36f, 20, strawGold)

            // Stretching Haki-charged Punch Arm (-Z) + oversized Haki Fist + Shockwave Ring!
            val reach = 0.65f + punchPhase * 0.78f
            val rShoulder = Vec3(0.22f, -0.20f, -0.05f)
            val fistPos = Vec3(0.20f, -0.18f, -reach)
            val hakiObsidian = Color(0xFF18181B).copy(alpha = baseColor.alpha)
            temp.addCylinder(rShoulder, (rShoulder + fistPos) * 0.5f, 0.065f, 0.085f, 10, skin)
            temp.addCylinder((rShoulder + fistPos) * 0.5f, fistPos, 0.085f, 0.135f, 10, hakiObsidian, emissive = 0.25f)
            temp.addUvSphere(fistPos, 0.22f + punchPhase * 0.08f, 0.21f, 0.24f, 10, 14, hakiObsidian, emissive = 0.35f, shininess = 72f)
            temp.addTorus(fistPos + Vec3(0f, 0f, -0.08f), 0.32f + punchPhase * 0.28f, 0.032f, 24, 6, rotX = 1.57f, color = accentCrimson, emissive = 0.88f)

            // Trailing Captain's Coat billowing dramatically behind via smooth grid
            val cRows = 8
            val cCols = 4
            val cPos = Array(cRows + 1) { r ->
                val u = r.toFloat() / cRows
                val flutter = sin(rawProgress * 8f * PI.toFloat() - u * 4.5f) * 0.14f * u
                Array(cCols + 1) { c ->
                    val v = (c.toFloat() / cCols) - 0.5f
                    Vec3(v * (0.42f + u * 0.44f) + flutter, -0.28f + u * 0.64f, 0.10f + u * 0.92f)
                }
            }
            val cCol = Array(cRows + 1) { r ->
                val u = r.toFloat() / cRows
                Array(cCols + 1) { if (r == 0) accentGold else lerpColor(coatBlack, accentCrimson, u * 0.35f) }
            }
            temp.addSmoothGrid(cPos, cCol, shininess = 32f, doubleSided = true)
        }

        AnimationShape.THREE_SWORD_SAMURAI -> {
            // One Piece-style Three-Sword Samurai unleashing triple emerald-crimson sword aura
            val slashSpin = sin(rawProgress * 4f * PI.toFloat()) * 0.38f
            val emeraldCoat = Color(0xFF065F46).copy(alpha = baseColor.alpha)
            val auraGreen = Color(0xFF34D399).copy(alpha = baseColor.alpha)

            temp.addCylinder(Vec3(0f, -0.28f, 0f), Vec3(0f, 0.18f, 0f), 0.21f, 0.15f, 12, emeraldCoat)
            temp.addTorus(Vec3(0f, 0.14f, 0f), 0.17f, 0.042f, 18, 6, rotX = 0f, color = accentCrimson)
            temp.addUvSphere(Vec3(0f, -0.44f, 0f), 0.145f, 0.155f, 0.145f, 10, 12, Color(0xFF1E293B))
            temp.addUvSphere(Vec3(0f, -0.52f, 0f), 0.16f, 0.09f, 0.16f, 8, 12, auraGreen, emissive = 0.25f)

            // Striding legs
            temp.addCylinder(Vec3(-0.12f, 0.16f, 0f), Vec3(-0.22f, 0.70f, 0.18f), 0.085f, 0.06f, 8, Color(0xFF0F172A))
            temp.addCylinder(Vec3(0.12f, 0.16f, 0f), Vec3(0.22f, 0.70f, -0.18f), 0.085f, 0.06f, 8, Color(0xFF0F172A))

            // 3 Glowing Katanas (Left hand, Right hand, and horizontal Jaw blade!)
            val lHand = Vec3(-0.36f, -0.06f, -0.16f)
            val rHand = Vec3(0.36f, -0.06f, -0.16f)
            temp.addCylinder(Vec3(-0.22f, -0.22f, 0f), lHand, 0.065f, 0.05f, 8, emeraldCoat)
            temp.addCylinder(Vec3(0.22f, -0.22f, 0f), rHand, 0.065f, 0.05f, 8, emeraldCoat)
            temp.addCylinder(lHand, lHand + Vec3(-0.56f, -0.34f + slashSpin, -0.64f), 0.024f, 0.005f, 6, auraGreen, emissive = 0.92f)
            temp.addCylinder(rHand, rHand + Vec3(0.56f, -0.34f - slashSpin, -0.64f), 0.024f, 0.005f, 6, auraGreen, emissive = 0.92f)
            // Third blade clenched horizontally across mouth!
            temp.addCylinder(Vec3(-0.55f, -0.37f, -0.18f), Vec3(0.55f, -0.37f, -0.18f), 0.022f, 0.006f, 6, Color.White, emissive = 0.96f)

            // Sweeping emerald-purple haki slash arc
            temp.addTorus(Vec3(0f, -0.12f, -0.32f), 0.88f, 0.036f, 28, 6, rotX = 0.45f + slashSpin, rotZ = 0.4f, color = auraGreen, emissive = 0.82f)
        }

        AnimationShape.FLAME_DRAGON -> {
            // Majestic Wano-style undulating Eastern Flame Dragon with horned head, mane & flame-cloud rings
            val segCount = 14
            val phase = rawProgress * 2f * PI.toFloat()
            val spine = (0 until segCount).map { i ->
                val u = i.toFloat() / (segCount - 1)
                Vec3(
                    x = sin(u * 4.5f - phase * 2f) * 0.42f,
                    y = -0.28f + cos(u * 3.8f - phase * 2f) * 0.24f + u * 0.25f,
                    z = -0.82f + u * 1.78f
                )
            }
            for (i in 0 until segCount - 1) {
                val u = i.toFloat() / (segCount - 1)
                val r0 = (0.20f * (1f - u * 0.65f)).coerceAtLeast(0.05f)
                val r1 = (0.20f * (1f - (u + 0.07f) * 0.65f)).coerceAtLeast(0.04f)
                val segCol = lerpColor(baseColor, accentGold, u * 0.45f)
                temp.addCylinder(spine[i], spine[i + 1], r0, r1, 10, segCol, emissive = 0.16f)
                if (i % 2 == 0) {
                    // Glowing dorsal flame fin
                    temp.addCone(spine[i], spine[i] + Vec3(0f, -0.22f * (1f - u * 0.4f), 0.08f), 0.06f, 5, accentCrimson, emissive = 0.72f)
                }
            }
            // Horned dragon head + glowing fiery eyes + whiskers
            val head = spine.first()
            temp.addUvSphere(head, 0.22f, 0.19f, 0.28f, 10, 12, baseColor, emissive = 0.20f)
            temp.addCone(head + Vec3(0f, 0.02f, -0.18f), head + Vec3(0f, 0.04f, -0.44f), 0.12f, 8, lighter)
            temp.addCone(head + Vec3(-0.11f, -0.12f, 0.02f), head + Vec3(-0.28f, -0.44f, 0.26f), 0.055f, 6, accentGold, emissive = 0.35f)
            temp.addCone(head + Vec3(0.11f, -0.12f, 0.02f), head + Vec3(0.28f, -0.44f, 0.26f), 0.055f, 6, accentGold, emissive = 0.35f)
            // Swirling Wano flame-cloud halo
            temp.addTorus(spine[3], 0.44f, 0.045f, 24, 6, rotX = 1.2f, rotY = phase, color = accentCrimson, emissive = 0.78f)
        }

        AnimationShape.SKY_FALCON, AnimationShape.BIRD -> {
            val flap = sin(rawProgress * 6f * PI.toFloat())
            temp.addUvSphere(Vec3.Zero, 0.25f, 0.21f, 0.68f, 12, 16, baseColor, shininess = 56f) { u, _ ->
                lerpColor(lighter, darker, (u * 0.9f).coerceIn(0f, 1f))
            }
            temp.addCylinder(Vec3(0f, -0.06f, -0.45f), Vec3(0f, -0.14f, -0.68f), 0.16f, 0.13f, 10, baseColor)
            temp.addUvSphere(Vec3(0f, -0.16f, -0.72f), 0.15f, 0.14f, 0.18f, 10, 12, lighter)
            temp.addCone(Vec3(0f, -0.25f, -0.68f), Vec3(0f, -0.34f, -0.48f), 0.06f, 6, accentCyan, emissive = 0.35f)
            temp.addCone(Vec3(0f, -0.15f, -0.87f), Vec3(0f, -0.17f, -1.12f), 0.065f, 8, accentGold, emissive = 0.25f)

            val spanSegs = 8
            val chordSegs = 4
            for (side in listOf(-1f, 1f)) {
                val wPos = Array(chordSegs + 1) { Array(spanSegs + 1) { Vec3.Zero } }
                val wCol = Array(chordSegs + 1) { Array(spanSegs + 1) { baseColor } }
                for (c in 0..chordSegs) {
                    val v = c.toFloat() / chordSegs
                    for (s in 0..spanSegs) {
                        val u = s.toFloat() / spanSegs
                        val wingSpan = 1.48f * u
                        val chord = (0.56f * (1f - u * 0.72f)).coerceAtLeast(0.10f)
                        val sweepBack = u * u * 0.62f + v * chord
                        val camberLift = -sin(v * PI.toFloat()) * 0.065f * (1f - u * 0.5f)
                        val flapAngle = flap * (0.48f * u + 0.16f * u * u) - 0.12f * sin(u * PI.toFloat())
                        wPos[c][s] = Vec3(side * (0.16f + wingSpan * cos(flapAngle)), -0.04f - wingSpan * sin(flapAngle) + camberLift, -0.24f + sweepBack)
                        wCol[c][s] = lerpColor(lighter, darker, (u * 0.72f + v * 0.28f).coerceIn(0f, 1f))
                    }
                }
                temp.addSmoothGrid(wPos, wCol, shininess = 48f, doubleSided = true)
            }

            val tailPos = Array(3) { r ->
                Array(5) { c ->
                    val u = r / 2f
                    val v = (c - 2) / 2f
                    Vec3(v * (0.12f + u * 0.28f), 0.04f + u * 0.06f, 0.56f + u * 0.44f - abs(v) * 0.08f)
                }
            }
            val tailCol = Array(3) { r -> Array(5) { lerpColor(baseColor, darker, r / 2f) } }
            temp.addSmoothGrid(tailPos, tailCol, shininess = 40f, doubleSided = true)
        }

        AnimationShape.RONIN -> {
            val stride = sin(rawProgress * 6f * PI.toFloat()) * 0.52f
            val bodyBob = abs(cos(rawProgress * 6f * PI.toFloat())) * 0.04f
            temp.addCylinder(Vec3(0f, -0.32f + bodyBob, 0f), Vec3(0f, 0.16f + bodyBob, 0f), 0.22f, 0.16f, 12, Color(0xFF1E293B))
            temp.addTorus(Vec3(0f, 0.12f + bodyBob, 0f), 0.175f, 0.042f, 18, 6, rotX = 0f, color = baseColor, emissive = 0.22f)
            temp.addUvSphere(Vec3(-0.26f, -0.28f + bodyBob, 0f), 0.12f, 0.08f, 0.15f, 8, 10, baseColor, rotZ = -0.35f)
            temp.addUvSphere(Vec3(0.26f, -0.28f + bodyBob, 0f), 0.12f, 0.08f, 0.15f, 8, 10, baseColor, rotZ = 0.35f)

            temp.addUvSphere(Vec3(0f, -0.50f + bodyBob, 0f), 0.15f, 0.16f, 0.15f, 10, 12, Color(0xFF334155))
            temp.addBox(Vec3(0f, -0.50f + bodyBob, -0.135f), Vec3(0.095f, 0.022f, 0.025f), accentCyan, emissive = 0.9f)
            temp.addCone(Vec3(0f, -0.54f + bodyBob, 0f), Vec3(0f, -0.82f + bodyBob, 0f), 0.48f, 20, Color(0xFFEAB308), shininess = 42f)

            val lKnee = Vec3(-0.12f, 0.40f + bodyBob, sin(stride) * 0.18f)
            val lFoot = Vec3(-0.14f, 0.72f, sin(stride) * 0.32f)
            val rKnee = Vec3(0.12f, 0.40f + bodyBob, -sin(stride) * 0.18f)
            val rFoot = Vec3(0.14f, 0.72f, -sin(stride) * 0.32f)
            temp.addCylinder(Vec3(-0.11f, 0.15f + bodyBob, 0f), lKnee, 0.09f, 0.072f, 8, Color(0xFF0F172A))
            temp.addCylinder(lKnee, lFoot, 0.070f, 0.052f, 8, Color(0xFF1E293B))
            temp.addCylinder(Vec3(0.11f, 0.15f + bodyBob, 0f), rKnee, 0.09f, 0.072f, 8, Color(0xFF0F172A))
            temp.addCylinder(rKnee, rFoot, 0.070f, 0.052f, 8, Color(0xFF1E293B))

            val handPos = Vec3(0.32f, 0.04f + bodyBob, -0.22f)
            temp.addCylinder(Vec3(0.24f, -0.24f + bodyBob, 0f), handPos, 0.068f, 0.050f, 8, Color(0xFF1E293B))
            val bladeMid = handPos + Vec3(0.16f, -0.18f, -0.38f)
            val bladeTip = handPos + Vec3(0.28f, -0.44f, -0.78f)
            temp.addCylinder(handPos, bladeMid, 0.022f, 0.016f, 6, accentCyan, emissive = 0.92f)
            temp.addCylinder(bladeMid, bladeTip, 0.016f, 0.004f, 6, Color.White, emissive = 0.96f)

            val capeRows = 9
            val capeCols = 4
            val cPos = Array(capeRows + 1) { r ->
                val u = r.toFloat() / capeRows
                val wave = sin(rawProgress * 6f * PI.toFloat() - u * 4.5f) * 0.14f * u
                val lift = cos(rawProgress * 4f * PI.toFloat() - u * 3f) * 0.06f * u
                Array(capeCols + 1) { c ->
                    val v = (c.toFloat() / capeCols) - 0.5f
                    Vec3(v * (0.28f + u * 0.34f) + wave, -0.30f + u * 0.52f + lift + bodyBob, 0.14f + u * 0.86f)
                }
            }
            val cCol = Array(capeRows + 1) { r ->
                val u = r.toFloat() / capeRows
                Array(capeCols + 1) { lerpColor(baseColor, darker, u * 0.65f) }
            }
            temp.addSmoothGrid(cPos, cCol, emissive = 0.22f, shininess = 28f, doubleSided = true)
        }

        AnimationShape.SPIRIT_FOX -> {
            val run = sin(rawProgress * 6f * PI.toFloat()) * 0.42f
            val tailSway = sin(rawProgress * 4f * PI.toFloat()) * 0.25f
            temp.addUvSphere(Vec3(0f, 0.05f, 0f), 0.23f, 0.20f, 0.46f, 12, 16, baseColor, shininess = 40f)
            temp.addUvSphere(Vec3(0f, -0.02f, -0.30f), 0.21f, 0.20f, 0.18f, 10, 12, lighter, emissive = 0.12f)
            temp.addUvSphere(Vec3(0f, -0.17f, -0.45f), 0.18f, 0.17f, 0.21f, 10, 12, baseColor)
            temp.addCone(Vec3(0f, -0.13f, -0.58f), Vec3(0f, -0.11f, -0.82f), 0.085f, 8, baseColor)
            temp.addCone(Vec3(-0.11f, -0.29f, -0.42f), Vec3(-0.17f, -0.54f, -0.37f), 0.065f, 7, Color(0xFFFB7185))
            temp.addCone(Vec3(0.11f, -0.29f, -0.42f), Vec3(0.17f, -0.54f, -0.37f), 0.065f, 7, Color(0xFFFB7185))

            temp.addCylinder(Vec3(-0.14f, 0.16f, -0.22f), Vec3(-0.14f, 0.52f, -0.22f + run * 0.22f), 0.055f, 0.036f, 8, darker)
            temp.addCylinder(Vec3(0.14f, 0.16f, -0.22f), Vec3(0.14f, 0.52f, -0.22f - run * 0.22f), 0.055f, 0.036f, 8, darker)
            temp.addCylinder(Vec3(-0.14f, 0.16f, 0.24f), Vec3(-0.14f, 0.52f, 0.24f - run * 0.22f), 0.055f, 0.036f, 8, darker)
            temp.addCylinder(Vec3(0.14f, 0.16f, 0.24f), Vec3(0.14f, 0.52f, 0.24f + run * 0.22f), 0.055f, 0.036f, 8, darker)

            for (tIdx in -3..3) {
                val angle = tIdx * 0.26f + tailSway + sin(rawProgress * 6f * PI.toFloat() + tIdx) * 0.08f
                val base = Vec3(0f, 0.02f, 0.38f)
                val mid = base + Vec3(sin(angle) * 0.36f, -0.18f - abs(tIdx) * 0.03f, 0.32f)
                val tip = mid + Vec3(sin(angle * 1.15f) * 0.32f, -0.34f, 0.16f)
                temp.addCylinder(base, mid, 0.055f, 0.095f, 8, baseColor, emissive = 0.28f)
                temp.addCone(mid, tip, 0.095f, 8, Color(0xFFFB7185).copy(alpha = baseColor.alpha), emissive = 0.55f)
            }
        }

        AnimationShape.PLANET, AnimationShape.ASTRAL_CORE, AnimationShape.MOON_BLOOM, AnimationShape.CIRCLE -> {
            val isMoon = el.shape == AnimationShape.MOON_BLOOM
            val spin = rawProgress * 2f * PI.toFloat()
            temp.addUvSphere(
                center = Vec3.Zero,
                rx = 0.58f,
                rings = 16,
                sectors = 24,
                color = baseColor,
                emissive = if (isMoon) 0.42f else 0.18f,
                shininess = 62f,
                rotY = spin * 0.35f,
                colorShader = { u, v ->
                    if (isMoon) {
                        val crater = sin(u * 18f) * cos(v * 14f) * 0.14f
                        lerpColor(baseColor, lighter, (0.35f + crater).coerceIn(0f, 1f))
                    } else {
                        val band = 0.5f + 0.5f * sin(u * 20f + sin(v * 6f) * 0.6f)
                        lerpColor(darker, lighter, band * 0.85f)
                    }
                }
            )
            if (el.shape == AnimationShape.PLANET || el.shape == AnimationShape.ASTRAL_CORE) {
                temp.addTorus(Vec3.Zero, 0.94f, 0.048f, 30, 8, rotX = 0.44f, rotZ = -0.22f, color = accentCyan, emissive = 0.45f)
                temp.addTorus(Vec3.Zero, 1.14f, 0.024f, 32, 8, rotX = 0.44f, rotZ = -0.22f, color = lighter, emissive = 0.32f)
                val ma = rawProgress * 2f * PI.toFloat()
                val moonPos = Vec3(cos(ma) * 1.24f, sin(ma) * 0.34f, sin(ma) * 1.24f)
                temp.addUvSphere(moonPos, 0.13f, rings = 10, sectors = 12, color = accentGold, emissive = 0.35f)
            }
        }

        AnimationShape.MAGIC_CIRCLE -> {
            val spin = rawProgress * 2f * PI.toFloat()
            temp.addTorus(Vec3.Zero, 0.86f, 0.042f, 30, 8, rotX = 0.25f, rotY = spin, color = baseColor, emissive = 0.68f)
            temp.addTorus(Vec3.Zero, 0.58f, 0.030f, 26, 8, rotX = 0.25f, rotY = -spin, color = Color.White.copy(alpha = baseColor.alpha), emissive = 0.72f)
            for (i in 0 until 6) {
                val a = spin + i * (PI.toFloat() / 3f)
                val shardCenter = Vec3(cos(a) * 0.74f, sin(a * 2f) * 0.08f, sin(a) * 0.74f)
                temp.addCone(shardCenter, shardCenter + Vec3(0f, -0.18f, 0f), 0.06f, 5, baseColor, emissive = 0.65f)
                temp.addCone(shardCenter, shardCenter + Vec3(0f, 0.14f, 0f), 0.06f, 5, darker, emissive = 0.45f)
            }
        }

        AnimationShape.TORII_GATE -> {
            temp.addBeveledColumn(Vec3(-0.46f, 0.50f, 0f), 0.13f, 0.22f, 8, Color(0xFF1E293B))
            temp.addBeveledColumn(Vec3(0.46f, 0.50f, 0f), 0.13f, 0.22f, 8, Color(0xFF1E293B))
            temp.addCylinder(Vec3(-0.46f, 0.42f, 0f), Vec3(-0.44f, -0.48f, 0f), 0.085f, 0.072f, 12, baseColor)
            temp.addCylinder(Vec3(0.46f, 0.44f, 0f), Vec3(0.44f, -0.48f, 0f), 0.085f, 0.072f, 12, baseColor)
            temp.addBox(Vec3(0f, -0.26f, 0f), Vec3(0.68f, 0.055f, 0.065f), baseColor)
            temp.addBox(Vec3(0f, -0.48f, 0f), Vec3(0.86f, 0.065f, 0.11f), Color(0xFF1E293B))
            temp.addBox(Vec3(-0.64f, -0.53f, 0f), Vec3(0.25f, 0.045f, 0.11f), baseColor, rotZ = -0.18f)
            temp.addBox(Vec3(0.64f, -0.53f, 0f), Vec3(0.25f, 0.045f, 0.11f), baseColor, rotZ = 0.18f)
            temp.addBox(Vec3(0f, -0.37f, -0.05f), Vec3(0.085f, 0.105f, 0.03f), accentGold, emissive = 0.42f)
        }

        AnimationShape.LANTERN -> {
            val sway = sin(rawProgress * 2f * PI.toFloat()) * 0.12f
            temp.addUvSphere(Vec3.Zero, 0.34f, 0.44f, 0.34f, 10, 14, baseColor, emissive = 0.78f, rotZ = sway)
            temp.addBeveledColumn(Vec3(0f, -0.44f, 0f), 0.24f, 0.10f, 10, Color(0xFF1E293B))
            temp.addBeveledColumn(Vec3(0f, 0.42f, 0f), 0.22f, 0.09f, 10, Color(0xFF1E293B))
            temp.addCone(Vec3(0f, 0.46f, 0f), Vec3(sin(sway) * 0.15f, 0.72f, 0f), 0.05f, 6, accentGold, emissive = 0.45f)
        }

        AnimationShape.TRIANGLE -> {
            val spin = rawProgress * 2f * PI.toFloat()
            temp.addCone(Vec3.Zero, Vec3(0f, -0.78f, 0f), 0.54f, 6, baseColor, emissive = 0.28f, shininess = 72f)
            temp.addCone(Vec3.Zero, Vec3(0f, 0.78f, 0f), 0.54f, 6, darker, emissive = 0.18f, shininess = 72f)
            temp.addTorus(Vec3.Zero, 0.62f, 0.025f, 24, 6, rotX = 0.3f, color = Color.White.copy(alpha = baseColor.alpha), emissive = 0.65f)
            temp.tris.replaceAll { tri ->
                tri.copy(
                    v0 = tri.v0.rotateY(spin).rotateX(0.32f),
                    v1 = tri.v1.rotateY(spin).rotateX(0.32f),
                    v2 = tri.v2.rotateY(spin).rotateX(0.32f),
                    n0 = tri.n0.rotateY(spin).rotateX(0.32f),
                    n1 = tri.n1.rotateY(spin).rotateX(0.32f),
                    n2 = tri.n2.rotateY(spin).rotateX(0.32f)
                )
            }
        }

        AnimationShape.ROUNDED_RECT -> {
            val spin = rawProgress * 2f * PI.toFloat()
            temp.addBeveledColumn(Vec3.Zero, 0.52f, 1.05f, 8, baseColor, shininess = 68f, rotX = 0.35f, rotY = spin)
            temp.addTorus(Vec3.Zero, 0.56f, 0.038f, 24, 6, rotX = 0.35f, rotY = spin, color = accentCyan, emissive = 0.65f)
        }

        AnimationShape.STAR -> {
            val frontApex = Vec3(0f, 0f, -0.28f)
            val backApex = Vec3(0f, 0f, 0.28f)
            val ringPts = (0 until 10).map { i ->
                val rad = if (i % 2 == 0) 0.72f else 0.32f
                val a = (i * PI / 5.0) - PI / 2.0
                Vec3((rad * cos(a)).toFloat(), (rad * sin(a)).toFloat(), 0f)
            }
            for (i in 0 until 10) {
                val pA = ringPts[i]
                val pB = ringPts[(i + 1) % 10]
                temp.addTri(frontApex, pA, pB, baseColor, emissive = 0.32f, shininess = 64f, doubleSided = true)
                temp.addTri(backApex, pB, pA, darker, emissive = 0.22f, shininess = 64f, doubleSided = true)
            }
        }

        AnimationShape.HEART -> {
            temp.addUvSphere(Vec3(-0.24f, -0.16f, 0f), 0.32f, 0.32f, 0.28f, 10, 14, baseColor, emissive = 0.22f)
            temp.addUvSphere(Vec3(0.24f, -0.16f, 0f), 0.32f, 0.32f, 0.28f, 10, 14, baseColor, emissive = 0.22f)
            temp.addCone(Vec3(0f, -0.05f, 0f), Vec3(0f, 0.68f, 0f), 0.46f, 14, baseColor, emissive = 0.16f)
        }

        AnimationShape.RING -> {
            temp.addTorus(Vec3.Zero, 0.70f, 0.14f, 28, 10, rotX = 0.55f, color = baseColor, emissive = 0.38f)
        }

        AnimationShape.CLOUD -> {
            temp.addUvSphere(Vec3(0f, -0.08f, 0f), 0.42f, 0.34f, 0.36f, 10, 14, baseColor, emissive = 0.16f)
            temp.addUvSphere(Vec3(-0.34f, 0.06f, 0.04f), 0.30f, 0.25f, 0.28f, 8, 12, baseColor, emissive = 0.16f)
            temp.addUvSphere(Vec3(0.34f, 0.08f, -0.04f), 0.28f, 0.24f, 0.26f, 8, 12, baseColor, emissive = 0.16f)
        }

        AnimationShape.ENERGY_SLASH -> {
            val segs = 14
            val pos = Array(2) { r ->
                Array(segs + 1) { s ->
                    val u = s.toFloat() / segs
                    val a = (-0.82f + u * 1.64f) * PI.toFloat() * 0.55f
                    val rOut = 0.92f
                    val w = sin(u * PI.toFloat()) * 0.26f
                    val rad = if (r == 0) rOut else (rOut - w)
                    Vec3(sin(a) * rad, -cos(a) * rad * 0.65f, if (r == 0) -0.06f else 0.06f)
                }
            }
            val cols = Array(2) { r ->
                Array(segs + 1) { if (r == 0) Color.White.copy(alpha = baseColor.alpha) else baseColor }
            }
            temp.addSmoothGrid(pos, cols, emissive = 0.85f, doubleSided = true)
        }

        AnimationShape.SHOOTING_STAR -> {
            temp.addUvSphere(Vec3.Zero, 0.22f, rings = 10, sectors = 12, color = Color.White, emissive = 0.95f)
            temp.addCone(Vec3.Zero, Vec3(-1.35f, -0.45f, 0.35f), 0.18f, 10, baseColor, emissive = 0.78f)
        }
    }

    temp.tris.forEach { tri ->
        builder.tris.add(
            tri.copy(
                v0 = transformLocalPos(tri.v0),
                v1 = transformLocalPos(tri.v1),
                v2 = transformLocalPos(tri.v2),
                n0 = transformLocalNorm(tri.n0),
                n1 = transformLocalNorm(tri.n1),
                n2 = transformLocalNorm(tri.n2),
                inkContour = tri.emissive < 0.45f
            )
        )
    }
}
