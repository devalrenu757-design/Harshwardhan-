package com.example.data

object FalconPresets {

    val defaultWorkspaceSpec = WorkspaceAppSpec(
        id = "preset_focus_pulse",
        appName = "Focus Pulse",
        tagline = "AI-assisted clarity & productivity studio",
        themeColorHex = "#6366F1",
        accentSecondaryHex = "#22D3EE",
        backdropStyle = WorkspaceBackdropStyle.AURORA,
        screens = listOf(
            WorkspaceScreen(
                name = "Studio",
                widgets = listOf(
                    WorkspaceWidget(
                        id = "h1",
                        type = WorkspaceWidgetType.HERO_CARD,
                        title = "Morning Precision Brief",
                        subtitle = "3 high-leverage priorities ready for deep focus",
                        badge = "AI READY",
                        value = "92% Score"
                    ),
                    WorkspaceWidget(
                        id = "c1",
                        type = WorkspaceWidgetType.CHART,
                        title = "Weekly Focus Velocity",
                        subtitle = "Hours of uninterrupted flow",
                        value = "+18%",
                        chartPoints = listOf(3.2f, 4.5f, 3.8f, 5.4f, 6.1f, 5.8f, 7.2f),
                        chartLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    ),
                    WorkspaceWidget(
                        id = "ai1",
                        type = WorkspaceWidgetType.AI_INSIGHT,
                        title = "Smart Recommendation",
                        subtitle = "Schedule creative design between 9:00–11:30 AM when your streak peaks.",
                        badge = "INSIGHT"
                    ),
                    WorkspaceWidget(
                        id = "chk1",
                        type = WorkspaceWidgetType.CHECKLIST,
                        title = "Today's Execution Plan",
                        items = listOf(
                            "Finalize visual architecture review",
                            "Run 25-minute deep sprint session",
                            "Log evening reflection & plan tomorrow"
                        )
                    ),
                    WorkspaceWidget(
                        id = "inp1",
                        type = WorkspaceWidgetType.INPUT,
                        title = "Ask Focus Pulse",
                        subtitle = "Add a goal or task idea…"
                    ),
                    WorkspaceWidget(
                        id = "btn1",
                        type = WorkspaceWidgetType.BUTTON,
                        title = "Launch Deep Focus Session",
                        value = "Deep Focus session started — notifications silenced for 25 min."
                    )
                )
            ),
            WorkspaceScreen(
                name = "Metrics",
                widgets = listOf(
                    WorkspaceWidget(
                        id = "m1",
                        type = WorkspaceWidgetType.METRIC,
                        title = "Active Streak",
                        subtitle = "Consecutive focus days",
                        value = "12 Days",
                        badge = "+3"
                    ),
                    WorkspaceWidget(
                        id = "m2",
                        type = WorkspaceWidgetType.METRIC,
                        title = "Completion Rate",
                        subtitle = "Tasks finished on schedule",
                        value = "94%",
                        badge = "TOP 5%"
                    ),
                    WorkspaceWidget(
                        id = "p1",
                        type = WorkspaceWidgetType.PROGRESS,
                        title = "Monthly Milestone",
                        subtitle = "18 of 20 sprints completed",
                        value = "90"
                    ),
                    WorkspaceWidget(
                        id = "b1",
                        type = WorkspaceWidgetType.BANNER,
                        title = "Flow State Detected",
                        subtitle = "Your consistency improved by 24% compared to last week."
                    )
                )
            ),
            WorkspaceScreen(
                name = "Controls",
                widgets = listOf(
                    WorkspaceWidget(
                        id = "t1",
                        type = WorkspaceWidgetType.TOGGLE_ROW,
                        title = "Smart Break Reminders",
                        subtitle = "Gentle chime every 50 minutes",
                        value = "true"
                    ),
                    WorkspaceWidget(
                        id = "t2",
                        type = WorkspaceWidgetType.TOGGLE_ROW,
                        title = "Ambient Soundscape",
                        subtitle = "Soft focus rain & lo-fi synth",
                        value = "false"
                    ),
                    WorkspaceWidget(
                        id = "t3",
                        type = WorkspaceWidgetType.TOGGLE_ROW,
                        title = "Auto-Summarize Day",
                        subtitle = "Generate evening recap card at 8 PM",
                        value = "true"
                    )
                )
            )
        ),
        kotlinComposeCode = """
@Composable
fun FocusPulseApp() {
    var activeTab by remember { mutableIntStateOf(0) }
    var smartBreaks by remember { mutableStateOf(true) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("Studio", "Metrics", "Controls").forEachIndexed { idx, label ->
                    NavigationBarItem(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Morning Precision Brief", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(progress = { 0.90f }, modifier = Modifier.fillMaxWidth())
        }
    }
}
        """.trimIndent()
    )

    val animationPresets: List<AnimationSceneSpec> = listOf(
        AnimationSceneSpec(
            id = "one_piece_grand_line",
            title = "Grand Line Voyage",
            description = "Cel-shaded 3D pirate galleon riding rolling swells with Straw-Hat Hero & Haki sparks",
            backgroundHex = "#0B1633",
            durationMs = 4600,
            skyPalette = AnimeSkyPalette.SUNSET,
            scenery = AnimeScenery.GRAND_LINE_OCEAN,
            vfxType = AnimeVfxType.EMBERS,
            showSpeedLines = true,
            cinemaBars = true,
            cameraZoomStart = 1.0f,
            cameraZoomEnd = 1.12f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            enableCelShading = true,
            enableHakiLightning = true,
            enableImpactFlashes = true,
            elements = listOf(
                AnimatedElement(
                    label = "Setting Sun",
                    shape = AnimationShape.MOON_BLOOM,
                    colorHex = "#FBBF24",
                    startX = 0.78f, startY = 0.24f,
                    endX = 0.78f, endY = 0.22f,
                    startZ = 1.25f, endZ = 1.25f,
                    startScale = 0.96f, endScale = 1.06f,
                    sizeDp = 78f,
                    easing = AnimationEasing.PULSE
                ),
                AnimatedElement(
                    label = "Pirate Galleon",
                    shape = AnimationShape.PIRATE_SHIP,
                    colorHex = "#F43F5E",
                    startX = 0.26f, startY = 0.56f,
                    endX = 0.66f, endY = 0.53f,
                    startZ = 0.55f, endZ = 0.05f,
                    startScale = 0.95f, endScale = 1.16f,
                    startRotation = -18f, endRotation = 10f,
                    sizeDp = 108f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "Straw-Hat Hero",
                    shape = AnimationShape.STRAW_BRAWLER,
                    colorHex = "#EF4444",
                    startX = 0.28f, startY = 0.44f,
                    endX = 0.74f, endY = 0.40f,
                    startZ = 0.15f, endZ = -0.25f,
                    startScale = 0.85f, endScale = 1.14f,
                    sizeDp = 72f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "Sky Falcon",
                    shape = AnimationShape.SKY_FALCON,
                    colorHex = "#38BDF8",
                    startX = 0.14f, startY = 0.30f,
                    endX = 0.86f, endY = 0.22f,
                    startZ = 0.8f, endZ = 0.2f,
                    startScale = 0.75f, endScale = 1.05f,
                    sizeDp = 64f,
                    easing = AnimationEasing.EASE_IN_OUT
                )
            )
        ),
        AnimationSceneSpec(
            id = "one_piece_haki_clash",
            title = "Haki Impact Clash",
            description = "Conqueror's Haki lightning, stretching punch impact frames & shockwaves",
            backgroundHex = "#1A0A22",
            durationMs = 3400,
            skyPalette = AnimeSkyPalette.CYBER_STORM,
            scenery = AnimeScenery.MOUNTAINS,
            vfxType = AnimeVfxType.EMBERS,
            showSpeedLines = true,
            cinemaBars = true,
            cameraZoomStart = 1.02f,
            cameraZoomEnd = 1.16f,
            useAnime24Fps = true,
            enable3dRig = true,
            showReflections = true,
            enableCelShading = true,
            enableHakiLightning = true,
            enableImpactFlashes = true,
            elements = listOf(
                AnimatedElement(
                    label = "Haki Shockwave",
                    shape = AnimationShape.MAGIC_CIRCLE,
                    colorHex = "#F43F5E",
                    startX = 0.54f, startY = 0.48f,
                    endX = 0.54f, endY = 0.48f,
                    startZ = 0.10f, endZ = -0.15f,
                    startScale = 0.85f, endScale = 1.32f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 115f,
                    easing = AnimationEasing.BOUNCE
                ),
                AnimatedElement(
                    label = "Straw-Hat Hero",
                    shape = AnimationShape.STRAW_BRAWLER,
                    colorHex = "#F43F5E",
                    startX = 0.20f, startY = 0.52f,
                    endX = 0.62f, endY = 0.44f,
                    startZ = 0.45f, endZ = -0.28f,
                    startScale = 0.92f, endScale = 1.24f,
                    sizeDp = 92f,
                    easing = AnimationEasing.BOUNCE
                ),
                AnimatedElement(
                    label = "Haki Slash",
                    shape = AnimationShape.ENERGY_SLASH,
                    colorHex = "#FBBF24",
                    startX = 0.34f, startY = 0.48f,
                    endX = 0.82f, endY = 0.36f,
                    startZ = 0.1f, endZ = -0.35f,
                    sizeDp = 96f,
                    easing = AnimationEasing.BOUNCE
                )
            )
        ),
        AnimationSceneSpec(
            id = "one_piece_wano_triple_slash",
            title = "Triple Slash Wano",
            description = "Three-Sword Samurai & Flame Dragon clashing under sakura moon",
            backgroundHex = "#1E0E2A",
            durationMs = 4200,
            skyPalette = AnimeSkyPalette.SAKURA_DAWN,
            scenery = AnimeScenery.SHRINE,
            vfxType = AnimeVfxType.SAKURA,
            showSpeedLines = true,
            cinemaBars = true,
            cameraZoomStart = 1.0f,
            cameraZoomEnd = 1.12f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            enableCelShading = true,
            enableHakiLightning = true,
            enableImpactFlashes = true,
            elements = listOf(
                AnimatedElement(
                    label = "Wano Moon",
                    shape = AnimationShape.MOON_BLOOM,
                    colorHex = "#FDE68A",
                    startX = 0.50f, startY = 0.24f,
                    endX = 0.50f, endY = 0.23f,
                    startZ = 1.3f, endZ = 1.3f,
                    sizeDp = 82f,
                    easing = AnimationEasing.PULSE
                ),
                AnimatedElement(
                    label = "Flame Dragon",
                    shape = AnimationShape.FLAME_DRAGON,
                    colorHex = "#38BDF8",
                    startX = 0.82f, startY = 0.28f,
                    endX = 0.20f, endY = 0.38f,
                    startZ = 0.85f, endZ = 0.15f,
                    startScale = 0.86f, endScale = 1.18f,
                    sizeDp = 96f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "3-Sword Samurai",
                    shape = AnimationShape.THREE_SWORD_SAMURAI,
                    colorHex = "#34D399",
                    startX = 0.24f, startY = 0.58f,
                    endX = 0.72f, endY = 0.50f,
                    startZ = 0.45f, endZ = -0.25f,
                    startScale = 0.92f, endScale = 1.22f,
                    sizeDp = 88f,
                    easing = AnimationEasing.BOUNCE
                )
            )
        ),
        AnimationSceneSpec(
            id = "anime_sunset_falcon",
            title = "3D Sunset Falcon",
            description = "Cel-shaded 3D falcon sweeping over Wano peaks and a mirror lake",
            backgroundHex = "#1A0E24",
            durationMs = 4600,
            skyPalette = AnimeSkyPalette.SUNSET,
            scenery = AnimeScenery.MOUNTAINS,
            vfxType = AnimeVfxType.EMBERS,
            showSpeedLines = false,
            cinemaBars = true,
            cameraZoomStart = 1.0f,
            cameraZoomEnd = 1.11f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            elements = listOf(
                AnimatedElement(
                    label = "3D Sunset Sun",
                    shape = AnimationShape.MOON_BLOOM,
                    colorHex = "#FBBF24",
                    startX = 0.74f, startY = 0.28f,
                    endX = 0.74f, endY = 0.25f,
                    startZ = 1.1f, endZ = 1.1f,
                    startScale = 0.96f, endScale = 1.06f,
                    sizeDp = 78f,
                    easing = AnimationEasing.PULSE
                ),
                AnimatedElement(
                    label = "Meteor Streak",
                    shape = AnimationShape.SHOOTING_STAR,
                    colorHex = "#FDE68A",
                    startX = 0.88f, startY = 0.14f,
                    endX = 0.16f, endY = 0.42f,
                    startZ = 0.8f, endZ = 0.1f,
                    opacityStart = 0.25f, opacityEnd = 1.0f,
                    sizeDp = 44f,
                    easing = AnimationEasing.LINEAR
                ),
                AnimatedElement(
                    label = "3D Sky Falcon",
                    shape = AnimationShape.SKY_FALCON,
                    colorHex = "#38BDF8",
                    startX = 0.14f, startY = 0.56f,
                    endX = 0.82f, endY = 0.34f,
                    startZ = 0.95f, endZ = -0.35f,
                    startScale = 0.80f, endScale = 1.24f,
                    startRotation = -14f, endRotation = 7f,
                    sizeDp = 84f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "Wind Slash",
                    shape = AnimationShape.ENERGY_SLASH,
                    colorHex = "#F97316",
                    startX = 0.22f, startY = 0.54f,
                    endX = 0.76f, endY = 0.38f,
                    startZ = 0.45f, endZ = -0.25f,
                    opacityStart = 0.35f, opacityEnd = 0.95f,
                    sizeDp = 72f,
                    easing = AnimationEasing.EASE_IN_OUT
                )
            )
        ),
        AnimationSceneSpec(
            id = "studio_3d_showcase",
            title = "3D Studio Odyssey",
            description = "Pixar/Blender-style 3D studio stage with orbiting astral core & crystal prisms",
            backgroundHex = "#060D1E",
            durationMs = 4800,
            skyPalette = AnimeSkyPalette.MOONLIT,
            scenery = AnimeScenery.STUDIO_STAGE,
            vfxType = AnimeVfxType.STARS,
            showSpeedLines = false,
            cinemaBars = true,
            cameraZoomStart = 1.0f,
            cameraZoomEnd = 1.08f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            elements = listOf(
                AnimatedElement(
                    label = "3D Holo Ring",
                    shape = AnimationShape.MAGIC_CIRCLE,
                    colorHex = "#38BDF8",
                    startX = 0.50f, startY = 0.58f,
                    endX = 0.50f, endY = 0.58f,
                    startZ = 0.15f, endZ = 0.15f,
                    startScale = 1.0f, endScale = 1.12f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 122f,
                    easing = AnimationEasing.LINEAR
                ),
                AnimatedElement(
                    label = "3D Astral Planet",
                    shape = AnimationShape.PLANET,
                    colorHex = "#6366F1",
                    startX = 0.50f, startY = 0.40f,
                    endX = 0.50f, endY = 0.36f,
                    startZ = 0.10f, endZ = -0.15f,
                    startScale = 0.96f, endScale = 1.08f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 82f,
                    easing = AnimationEasing.PULSE
                ),
                AnimatedElement(
                    label = "3D Crystal Left",
                    shape = AnimationShape.TRIANGLE,
                    colorHex = "#22D3EE",
                    startX = 0.24f, startY = 0.48f,
                    endX = 0.76f, endY = 0.40f,
                    startZ = -0.25f, endZ = 0.75f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 50f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "3D Monolith",
                    shape = AnimationShape.ROUNDED_RECT,
                    colorHex = "#FBBF24",
                    startX = 0.76f, startY = 0.42f,
                    endX = 0.24f, endY = 0.50f,
                    startZ = 0.75f, endZ = -0.25f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 48f,
                    easing = AnimationEasing.EASE_IN_OUT
                )
            )
        ),
        AnimationSceneSpec(
            id = "anime_neon_ronin",
            title = "3D Neon Ronin",
            description = "Cyberpunk samurai dashing across 3D wet neon streets & extruded skyline",
            backgroundHex = "#080D1E",
            durationMs = 3600,
            skyPalette = AnimeSkyPalette.CYBER_STORM,
            scenery = AnimeScenery.CYBER_CITY,
            vfxType = AnimeVfxType.RAIN,
            showSpeedLines = true,
            cinemaBars = true,
            cameraZoomStart = 1.0f,
            cameraZoomEnd = 1.14f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            elements = listOf(
                AnimatedElement(
                    label = "3D Neon Seal",
                    shape = AnimationShape.MAGIC_CIRCLE,
                    colorHex = "#22D3EE",
                    startX = 0.50f, startY = 0.54f,
                    endX = 0.50f, endY = 0.54f,
                    startZ = 0.5f, endZ = 0.2f,
                    startScale = 0.9f, endScale = 1.15f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 112f,
                    easing = AnimationEasing.LINEAR
                ),
                AnimatedElement(
                    label = "3D Ronin",
                    shape = AnimationShape.RONIN,
                    colorHex = "#F43F5E",
                    startX = 0.20f, startY = 0.56f,
                    endX = 0.72f, endY = 0.50f,
                    startZ = 0.65f, endZ = -0.25f,
                    startScale = 0.92f, endScale = 1.18f,
                    sizeDp = 86f,
                    easing = AnimationEasing.BOUNCE
                ),
                AnimatedElement(
                    label = "Katana Slash",
                    shape = AnimationShape.ENERGY_SLASH,
                    colorHex = "#38BDF8",
                    startX = 0.32f, startY = 0.50f,
                    endX = 0.84f, endY = 0.36f,
                    startZ = 0.2f, endZ = -0.3f,
                    startRotation = -25f, endRotation = 18f,
                    sizeDp = 96f,
                    easing = AnimationEasing.BOUNCE
                )
            )
        ),
        AnimationSceneSpec(
            id = "anime_sakura_blossom",
            title = "Moonlit Blossom 3D",
            description = "3D spirit fox, extruded torii gate, and glowing lanterns in sakura dawn",
            backgroundHex = "#1E1028",
            durationMs = 4400,
            skyPalette = AnimeSkyPalette.SAKURA_DAWN,
            scenery = AnimeScenery.SHRINE,
            vfxType = AnimeVfxType.SAKURA,
            showSpeedLines = false,
            cinemaBars = true,
            cameraZoomStart = 1.02f,
            cameraZoomEnd = 1.08f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            elements = listOf(
                AnimatedElement(
                    label = "Full Moon 3D",
                    shape = AnimationShape.MOON_BLOOM,
                    colorHex = "#FDE68A",
                    startX = 0.50f, startY = 0.26f,
                    endX = 0.50f, endY = 0.25f,
                    startZ = 1.3f, endZ = 1.3f,
                    startScale = 0.96f, endScale = 1.04f,
                    sizeDp = 86f,
                    easing = AnimationEasing.PULSE
                ),
                AnimatedElement(
                    label = "3D Torii Gate",
                    shape = AnimationShape.TORII_GATE,
                    colorHex = "#FB7185",
                    startX = 0.50f, startY = 0.54f,
                    endX = 0.50f, endY = 0.54f,
                    startZ = 0.55f, endZ = 0.55f,
                    sizeDp = 94f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "3D Spirit Fox",
                    shape = AnimationShape.SPIRIT_FOX,
                    colorHex = "#F8FAFC",
                    startX = 0.20f, startY = 0.60f,
                    endX = 0.80f, endY = 0.55f,
                    startZ = 0.25f, endZ = -0.15f,
                    startScale = 0.9f, endScale = 1.12f,
                    sizeDp = 66f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "3D Lantern L",
                    shape = AnimationShape.LANTERN,
                    colorHex = "#FBBF24",
                    startX = 0.20f, startY = 0.38f,
                    endX = 0.22f, endY = 0.24f,
                    startZ = -0.15f, endZ = 0.2f,
                    sizeDp = 38f,
                    easing = AnimationEasing.EASE_IN_OUT
                ),
                AnimatedElement(
                    label = "3D Lantern R",
                    shape = AnimationShape.LANTERN,
                    colorHex = "#FB923C",
                    startX = 0.82f, startY = 0.44f,
                    endX = 0.78f, endY = 0.28f,
                    startZ = 0.2f, endZ = -0.15f,
                    sizeDp = 36f,
                    easing = AnimationEasing.EASE_IN_OUT
                )
            )
        ),
        AnimationSceneSpec(
            id = "anime_astral_starfall",
            title = "Astral Starfall 3D",
            description = "Tilted 3D arcane seal, pulsing astral core & meteors above a 3D cloud sea",
            backgroundHex = "#071024",
            durationMs = 4200,
            skyPalette = AnimeSkyPalette.MOONLIT,
            scenery = AnimeScenery.CLOUDS,
            vfxType = AnimeVfxType.STARS,
            showSpeedLines = false,
            cinemaBars = true,
            cameraZoomStart = 1.0f,
            cameraZoomEnd = 1.09f,
            useAnime24Fps = false,
            enable3dRig = true,
            showReflections = true,
            elements = listOf(
                AnimatedElement(
                    label = "3D Arcane Seal",
                    shape = AnimationShape.MAGIC_CIRCLE,
                    colorHex = "#A78BFA",
                    startX = 0.50f, startY = 0.48f,
                    endX = 0.50f, endY = 0.48f,
                    startZ = 0.1f, endZ = 0.1f,
                    startScale = 0.92f, endScale = 1.12f,
                    startRotation = 0f, endRotation = 360f,
                    sizeDp = 124f,
                    easing = AnimationEasing.LINEAR
                ),
                AnimatedElement(
                    label = "3D Astral Core",
                    shape = AnimationShape.ASTRAL_CORE,
                    colorHex = "#38BDF8",
                    startX = 0.50f, startY = 0.46f,
                    endX = 0.50f, endY = 0.44f,
                    startZ = -0.1f, endZ = -0.2f,
                    startScale = 0.85f, endScale = 1.2f,
                    sizeDp = 66f,
                    easing = AnimationEasing.PULSE
                ),
                AnimatedElement(
                    label = "3D Meteor",
                    shape = AnimationShape.SHOOTING_STAR,
                    colorHex = "#FBBF24",
                    startX = 0.14f, startY = 0.22f,
                    endX = 0.88f, endY = 0.58f,
                    startZ = 0.9f, endZ = -0.25f,
                    sizeDp = 46f,
                    easing = AnimationEasing.LINEAR
                )
            )
        )
    )
}
