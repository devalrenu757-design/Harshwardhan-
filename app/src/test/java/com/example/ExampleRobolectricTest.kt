package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.FalconAiService
import com.example.data.AnimeScenery
import com.example.data.AnimeSkyPalette
import com.example.data.AnimeVfxType
import com.example.data.FalconPresets
import com.example.data.WorkspaceBackdropStyle
import com.example.data.WorkspaceWidgetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Falcon AI", appName)
    }

    @Test
    fun `workspace json parsing supports flagship widgets`() {
        val json = """
            {
              "appName": "Aura Notes",
              "tagline": "Smart idea studio",
              "themeColorHex": "#4285F4",
              "accentSecondaryHex": "#8AB4F8",
              "backdropStyle": "AURORA",
              "screens": [
                {
                  "name": "Home",
                  "widgets": [
                    {
                      "id": "w1",
                      "type": "HERO_CARD",
                      "title": "Welcome",
                      "subtitle": "Ready",
                      "badge": "AI"
                    },
                    {
                      "id": "w2",
                      "type": "CHART",
                      "title": "Activity",
                      "chartPoints": [1.0, 2.5, 4.0],
                      "chartLabels": ["Mon", "Tue", "Wed"]
                    }
                  ]
                }
              ],
              "kotlinComposeCode": "@Composable fun App() {}"
            }
        """.trimIndent()

        val spec = FalconAiService.parseWorkspaceJson(json)
        assertEquals("Aura Notes", spec.appName)
        assertEquals(WorkspaceBackdropStyle.AURORA, spec.backdropStyle)
        assertEquals(WorkspaceWidgetType.HERO_CARD, spec.screens[0].widgets[0].type)
        assertEquals(3, spec.screens[0].widgets[1].chartPoints.size)
    }

    @Test
    fun `anime scene json round trip preserves studio properties`() {
        val original = FalconPresets.animationPresets.first()
        val serialized = FalconAiService.animationToJson(original)
        val parsed = FalconAiService.parseAnimationJson(serialized)

        assertEquals(original.title, parsed.title)
        assertEquals(AnimeSkyPalette.SUNSET, parsed.skyPalette)
        assertEquals(AnimeScenery.GRAND_LINE_OCEAN, parsed.scenery)
        assertEquals(AnimeVfxType.EMBERS, parsed.vfxType)
        assertTrue(parsed.cinemaBars)
        assertTrue(parsed.enable3dRig)
        assertTrue(parsed.showReflections)
        assertTrue(parsed.enableCelShading)
        assertTrue(parsed.enableHakiLightning)
        assertTrue(parsed.enableImpactFlashes)
        assertEquals(original.elements.size, parsed.elements.size)
        assertEquals(original.elements[2].startZ, parsed.elements[2].startZ, 0.01f)

        val studioPreset = FalconPresets.animationPresets.first { it.scenery == AnimeScenery.STUDIO_STAGE }
        val studioParsed = FalconAiService.parseAnimationJson(FalconAiService.animationToJson(studioPreset))
        assertEquals(AnimeScenery.STUDIO_STAGE, studioParsed.scenery)
    }

    @Test
    fun `every 3d world and 3d actor produces valid 3d triangle meshes`() {
        val camera = com.example.ui.screens.Camera3D(yawRad = 0.5f, pitchRad = -0.2f, zoom = 1.0f)
        val size = androidx.compose.ui.geometry.Size(800f, 600f)

        AnimeScenery.entries.forEach { scenery ->
            val builder = com.example.ui.screens.MeshBuilder()
            com.example.ui.screens.build3dWorldMeshes(builder, scenery, AnimeSkyPalette.MOONLIT, 0.35f)
            assertTrue("Expected triangles for scenery $scenery", builder.tris.isNotEmpty())
        }

        com.example.data.AnimationShape.entries.forEach { shape ->
            val builder = com.example.ui.screens.MeshBuilder()
            val el = com.example.data.AnimatedElement(
                label = shape.label,
                shape = shape,
                colorHex = "#38BDF8",
                startX = 0.3f, startY = 0.4f,
                endX = 0.7f, endY = 0.5f
            )
            com.example.ui.screens.build3dActorMeshes(
                builder = builder,
                el = el,
                worldPos = com.example.ui.screens.Vec3(0f, 0f, 3.2f),
                scaleFactor = 1.0f,
                rotDeg = 25f,
                rawProgress = 0.4f,
                baseColor = androidx.compose.ui.graphics.Color.Cyan
            )
            assertTrue("Expected 3D triangles for shape $shape", builder.tris.isNotEmpty())
            val pt = camera.project(builder.tris.first().v0, size)
            assertTrue(pt.camZ > 0.4f)
        }
    }

    @Test
    fun `3d camera projection and vector math work accurately`() {
        val camera = com.example.ui.screens.Camera3D(yawRad = 0f, pitchRad = 0f, zoom = 1.0f)
        val size = androidx.compose.ui.geometry.Size(800f, 600f)
        val center = camera.project(com.example.ui.screens.Vec3(0f, 0f, 3.2f), size)
        assertEquals(400f, center.x, 0.1f)
        assertEquals(300f, center.y, 0.1f)

        val orbiter = com.example.ui.screens.Camera3D(yawRad = (Math.PI / 2).toFloat(), pitchRad = 0f, zoom = 1.0f)
        val rotatedPt = orbiter.transformPointToCamera(com.example.ui.screens.Vec3(1f, 0f, 3.2f))
        assertEquals(0f, rotatedPt.x, 0.01f)
        assertEquals(4.2f, rotatedPt.z, 0.01f)
    }

    @Test
    fun `smooth grid beveled columns and banked actors produce valid normals and vertex colors`() {
        val builder = com.example.ui.screens.MeshBuilder()
        val pos = Array(3) { r ->
            Array(3) { c ->
                com.example.ui.screens.Vec3((c - 1).toFloat(), (r + c) * 0.1f, 4f + r.toFloat())
            }
        }
        val cols = Array(3) { r ->
            Array(3) { c ->
                if (r == 0) androidx.compose.ui.graphics.Color.Cyan else androidx.compose.ui.graphics.Color.Blue
            }
        }
        builder.addSmoothGrid(pos, cols)
        assertEquals(8, builder.tris.size)
        assertTrue(builder.tris.any { it.c0 != it.c1 })

        val colBuilder = com.example.ui.screens.MeshBuilder()
        colBuilder.addBeveledColumn(
            center = com.example.ui.screens.Vec3.Zero,
            radius = 0.5f,
            height = 1.0f,
            segments = 8,
            color = androidx.compose.ui.graphics.Color.White
        )
        assertTrue(colBuilder.tris.size >= 64)

        val falcon = com.example.data.AnimatedElement(
            label = "Banked Falcon",
            shape = com.example.data.AnimationShape.SKY_FALCON,
            colorHex = "#38BDF8",
            startX = 0.2f,
            startY = 0.5f,
            endX = 0.8f,
            endY = 0.3f
        )
        val actorBuilder = com.example.ui.screens.MeshBuilder()
        com.example.ui.screens.build3dActorMeshes(
            builder = actorBuilder,
            el = falcon,
            worldPos = com.example.ui.screens.Vec3(0f, -0.1f, 3.2f),
            scaleFactor = 1.0f,
            rotDeg = 12f,
            rawProgress = 0.3f,
            baseColor = androidx.compose.ui.graphics.Color.Cyan,
            bankRollRad = 0.35f,
            pitchRad = -0.22f
        )
        assertTrue(actorBuilder.tris.size > 150)
        assertTrue(actorBuilder.tris.all { it.n0.length() > 0.99f })
    }
}
