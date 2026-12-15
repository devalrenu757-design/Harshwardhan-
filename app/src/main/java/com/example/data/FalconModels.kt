package com.example.data

import android.graphics.Bitmap

enum class FalconMode {
    GENERAL,
    NATURE,
    DOCTOR,
    WORKSPACE,
    ANIMATE
}

enum class NatureSubMode {
    DIAGNOSE,
    FACTS
}

enum class NatureTarget(val label: String) {
    PLANT("Plant"),
    ANIMAL("Animal"),
    BIRD("Bird")
}

enum class MessageRole {
    USER,
    MODEL
}

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val mode: FalconMode,
    val role: MessageRole,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val imageBitmap: Bitmap? = null,
    val hasImageBadge: Boolean = false
)

sealed interface ModeUiState {
    data object Idle : ModeUiState
    data object Loading : ModeUiState
    data class Streaming(val text: String) : ModeUiState
    data object Success : ModeUiState
    data class Error(val message: String) : ModeUiState
}

// --- Workspace Mode Models (Gemini / GPT Flagship App Builder) ---

enum class WorkspaceBackdropStyle {
    AURORA,
    MIDNIGHT,
    CLEAN
}

enum class WorkspaceWidgetType {
    HEADER,
    HERO_CARD,
    METRIC,
    CHART,
    AI_INSIGHT,
    BUTTON,
    INPUT,
    CHECKLIST,
    TOGGLE_ROW,
    PROGRESS,
    BANNER
}

data class WorkspaceWidget(
    val id: String,
    val type: WorkspaceWidgetType,
    val title: String,
    val subtitle: String = "",
    val value: String = "",
    val badge: String = "",
    val items: List<String> = emptyList(),
    val chartPoints: List<Float> = emptyList(),
    val chartLabels: List<String> = emptyList()
)

data class WorkspaceScreen(
    val name: String,
    val widgets: List<WorkspaceWidget>
)

data class WorkspaceAppSpec(
    val id: String = java.util.UUID.randomUUID().toString(),
    val appName: String,
    val tagline: String,
    val themeColorHex: String,
    val accentSecondaryHex: String = "#38BDF8",
    val backdropStyle: WorkspaceBackdropStyle = WorkspaceBackdropStyle.AURORA,
    val screens: List<WorkspaceScreen>,
    val kotlinComposeCode: String,
    val rawJson: String = ""
)

sealed interface WorkspaceState {
    data object Idle : WorkspaceState
    data object Building : WorkspaceState
    data class Ready(val spec: WorkspaceAppSpec) : WorkspaceState
    data class Error(val message: String) : WorkspaceState
}

// --- Animate Mode Models (Pro Anime Motion Studio) ---

enum class AnimeSkyPalette(val label: String) {
    SUNSET("Crimson Sunset"),
    MOONLIT("Moonlit Neon"),
    SAKURA_DAWN("Sakura Dawn"),
    CYBER_STORM("Cyber Storm"),
    EMERALD_WIND("Emerald Wind")
}

enum class AnimeScenery(val label: String) {
    GRAND_LINE_OCEAN("Grand Line Sea"),
    MOUNTAINS("Misty Peaks 3D"),
    CYBER_CITY("Neo Skyline 3D"),
    SHRINE("Torii Ridge 3D"),
    CLOUDS("Sky Sea 3D"),
    STUDIO_STAGE("3D Studio")
}

enum class AnimeVfxType(val label: String) {
    SAKURA("Sakura Petals"),
    EMBERS("Embers"),
    RAIN("Anime Rain"),
    STARS("Starlight"),
    NONE("Clean")
}

enum class AnimationShape(val label: String) {
    PIRATE_SHIP("Pirate Ship"),
    STRAW_BRAWLER("Straw-Hat Hero"),
    THREE_SWORD_SAMURAI("3-Sword Samurai"),
    FLAME_DRAGON("Flame Dragon"),
    SKY_FALCON("Sky Falcon"),
    RONIN("3D Ronin"),
    SPIRIT_FOX("Spirit Fox"),
    ASTRAL_CORE("Astral Core"),
    ENERGY_SLASH("Slash Arc"),
    MAGIC_CIRCLE("3D Magic Seal"),
    TORII_GATE("3D Torii"),
    LANTERN("3D Lantern"),
    MOON_BLOOM("3D Moon"),
    SHOOTING_STAR("Meteor"),
    // 3D Geometric / Legacy shapes
    CIRCLE("3D Sphere"),
    ROUNDED_RECT("3D Monolith"),
    STAR("3D Star"),
    TRIANGLE("3D Crystal"),
    RING("3D Halo"),
    BIRD("Falcon"),
    HEART("3D Heart"),
    CLOUD("3D Cloud"),
    PLANET("3D Planet")
}

enum class AnimationEasing(val label: String) {
    EASE_IN_OUT("Smooth"),
    LINEAR("Steady"),
    BOUNCE("Snap"),
    PULSE("Breathe")
}

data class AnimatedElement(
    val id: String = java.util.UUID.randomUUID().toString(),
    val label: String,
    val shape: AnimationShape,
    val colorHex: String,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val startZ: Float = 0.0f,
    val endZ: Float = 0.0f,
    val startScale: Float = 1f,
    val endScale: Float = 1f,
    val startRotation: Float = 0f,
    val endRotation: Float = 0f,
    val opacityStart: Float = 1f,
    val opacityEnd: Float = 1f,
    val sizeDp: Float = 56f,
    val easing: AnimationEasing = AnimationEasing.EASE_IN_OUT
)

data class AnimationSceneSpec(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val backgroundHex: String,
    val durationMs: Int,
    val elements: List<AnimatedElement>,
    val skyPalette: AnimeSkyPalette = AnimeSkyPalette.SUNSET,
    val scenery: AnimeScenery = AnimeScenery.MOUNTAINS,
    val vfxType: AnimeVfxType = AnimeVfxType.EMBERS,
    val showSpeedLines: Boolean = false,
    val cinemaBars: Boolean = true,
    val cameraZoomStart: Float = 1.0f,
    val cameraZoomEnd: Float = 1.08f,
    val useAnime24Fps: Boolean = false,
    val enable3dRig: Boolean = true,
    val showReflections: Boolean = true,
    val enableCelShading: Boolean = true,
    val enableHakiLightning: Boolean = true,
    val enableImpactFlashes: Boolean = true,
    val rawJson: String = ""
)

sealed interface AnimateGenState {
    data object Idle : AnimateGenState
    data object Generating : AnimateGenState
    data class Error(val message: String) : AnimateGenState
}
