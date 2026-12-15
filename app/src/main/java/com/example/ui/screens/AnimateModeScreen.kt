package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimateGenState
import com.example.data.AnimationEasing
import com.example.data.AnimationSceneSpec
import com.example.data.AnimationShape
import com.example.data.AnimeScenery
import com.example.data.AnimeSkyPalette
import com.example.data.AnimeVfxType
import com.example.data.FalconPresets
import com.example.ui.theme.AnimateAccent
import com.example.ui.theme.AnimateAccentLight

@Composable
fun AnimateModeScreen(
    currentScene: AnimationSceneSpec,
    genState: AnimateGenState,
    savedAnimations: List<AnimationSceneSpec>,
    isWideScreen: Boolean,
    isDarkTheme: Boolean,
    onGenerateAnimation: (String) -> Unit,
    onSelectPreset: (AnimationSceneSpec) -> Unit,
    onUpdateScene: (AnimationSceneSpec) -> Unit,
    onAddQuickElement: (AnimationShape, String) -> Unit,
    onRemoveElement: (String) -> Unit,
    onSaveAnimation: () -> Unit,
    onDeleteSavedAnimation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isDarkTheme) AnimateAccent else AnimateAccentLight
    var promptText by rememberSaveable { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(true) }
    var speedMultiplier by remember { mutableFloatStateOf(1f) }
    var progress by remember { mutableFloatStateOf(0f) }
    var manualYawDeg by remember { mutableFloatStateOf(0f) }
    var manualPitchDeg by remember { mutableFloatStateOf(0f) }
    var selectedElementIdx by remember(currentScene.id, currentScene.elements.size) {
        mutableIntStateOf(0)
    }
    val context = LocalContext.current

    LaunchedEffect(isPlaying, currentScene.durationMs, speedMultiplier) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrameTime = withFrameNanos { it }
        while (isPlaying) {
            val now = withFrameNanos { it }
            val dtMs = (now - lastFrameTime) / 1_000_000f
            lastFrameTime = now
            val cycleMs = (currentScene.durationMs / speedMultiplier).coerceAtLeast(350f)
            progress = (progress + dtMs / cycleMs) % 1f
        }
    }

    val isGenerating = genState is AnimateGenState.Generating

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1160.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimeCinemaStageCard(
                    scene = currentScene,
                    progress = progress,
                    manualYawDeg = manualYawDeg,
                    manualPitchDeg = manualPitchDeg,
                    isPlaying = isPlaying,
                    speedMultiplier = speedMultiplier,
                    accent = accent,
                    onOrbitDrag = { dx, dy ->
                        manualYawDeg = ((manualYawDeg + dx * 0.28f + 540f) % 360f) - 180f
                        manualPitchDeg = (manualPitchDeg + dy * 0.16f).coerceIn(-32f, 42f)
                    },
                    onSetCamera = { yaw, pitch ->
                        manualYawDeg = yaw
                        manualPitchDeg = pitch
                    },
                    onTogglePlay = { isPlaying = !isPlaying },
                    onReset = {
                        progress = 0f
                        manualYawDeg = 0f
                        manualPitchDeg = 0f
                    },
                    onScrub = { isPlaying = false; progress = it },
                    onSpeedChange = { speedMultiplier = it },
                    onUpdateScene = onUpdateScene,
                    onSave = {
                        onSaveAnimation()
                        Toast.makeText(context, "3D Studio scene saved!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                )
                AnimeDirectorControlsColumn(
                    scene = currentScene,
                    genState = genState,
                    isGenerating = isGenerating,
                    promptText = promptText,
                    onPromptChange = { promptText = it },
                    onGenerate = { onGenerateAnimation(promptText) },
                    savedAnimations = savedAnimations,
                    selectedElementIdx = selectedElementIdx,
                    accent = accent,
                    onSelectPreset = {
                        onSelectPreset(it)
                        progress = 0f
                        manualYawDeg = 0f
                        manualPitchDeg = 0f
                        isPlaying = true
                    },
                    onSelectElementIdx = { selectedElementIdx = it },
                    onUpdateScene = onUpdateScene,
                    onAddQuickElement = onAddQuickElement,
                    onRemoveElement = onRemoveElement,
                    onDeleteSavedAnimation = onDeleteSavedAnimation,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimeCinemaStageCard(
                    scene = currentScene,
                    progress = progress,
                    manualYawDeg = manualYawDeg,
                    manualPitchDeg = manualPitchDeg,
                    isPlaying = isPlaying,
                    speedMultiplier = speedMultiplier,
                    accent = accent,
                    onOrbitDrag = { dx, dy ->
                        manualYawDeg = ((manualYawDeg + dx * 0.28f + 540f) % 360f) - 180f
                        manualPitchDeg = (manualPitchDeg + dy * 0.16f).coerceIn(-32f, 42f)
                    },
                    onSetCamera = { yaw, pitch ->
                        manualYawDeg = yaw
                        manualPitchDeg = pitch
                    },
                    onTogglePlay = { isPlaying = !isPlaying },
                    onReset = {
                        progress = 0f
                        manualYawDeg = 0f
                        manualPitchDeg = 0f
                    },
                    onScrub = { isPlaying = false; progress = it },
                    onSpeedChange = { speedMultiplier = it },
                    onUpdateScene = onUpdateScene,
                    onSave = {
                        onSaveAnimation()
                        Toast.makeText(context, "3D Studio scene saved!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                AnimeDirectorControlsColumn(
                    scene = currentScene,
                    genState = genState,
                    isGenerating = isGenerating,
                    promptText = promptText,
                    onPromptChange = { promptText = it },
                    onGenerate = { onGenerateAnimation(promptText) },
                    savedAnimations = savedAnimations,
                    selectedElementIdx = selectedElementIdx,
                    accent = accent,
                    onSelectPreset = {
                        onSelectPreset(it)
                        progress = 0f
                        manualYawDeg = 0f
                        manualPitchDeg = 0f
                        isPlaying = true
                    },
                    onSelectElementIdx = { selectedElementIdx = it },
                    onUpdateScene = onUpdateScene,
                    onAddQuickElement = onAddQuickElement,
                    onRemoveElement = onRemoveElement,
                    onDeleteSavedAnimation = onDeleteSavedAnimation,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AnimeCinemaStageCard(
    scene: AnimationSceneSpec,
    progress: Float,
    manualYawDeg: Float,
    manualPitchDeg: Float,
    isPlaying: Boolean,
    speedMultiplier: Float,
    accent: Color,
    onOrbitDrag: (Float, Float) -> Unit,
    onSetCamera: (Float, Float) -> Unit,
    onTogglePlay: () -> Unit,
    onReset: () -> Unit,
    onScrub: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onUpdateScene: (AnimationSceneSpec) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(scene.title, style = MaterialTheme.typography.titleLarge)
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (scene.useAnime24Fps) "3D • 24 FPS" else "3D STUDIO • 60 FPS",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        scene.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onSave,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("animate_save_button")
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.animate_save))
                }
            }

            // 3D Perspective Studio Cinema Canvas (Supports live touch-drag 3D orbit)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(268.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onOrbitDrag(dragAmount.x, dragAmount.y)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawAnimeScene(
                        scene = scene,
                        rawProgress = progress,
                        manualYawDeg = manualYawDeg,
                        manualPitchDeg = manualPitchDeg
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.48f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 10.dp, vertical = 22.dp)
                ) {
                    Text(
                        text = "Drag 360° 3D Orbit",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Quick 3D Camera Angles & Studio Toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onSetCamera(32f, -18f) },
                    label = { Text("Isometric 3D") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                AssistChip(
                    onClick = { onSetCamera(75f, -6f) },
                    label = { Text("Side Angle") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                AssistChip(
                    onClick = { onSetCamera(-18f, 16f) },
                    label = { Text("Hero Low") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                AssistChip(
                    onClick = { onSetCamera(0f, 0f) },
                    label = { Text("Front") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.enableCelShading,
                    onClick = { onUpdateScene(scene.copy(enableCelShading = !scene.enableCelShading)) },
                    label = { Text("Cel Ink") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.enableHakiLightning,
                    onClick = { onUpdateScene(scene.copy(enableHakiLightning = !scene.enableHakiLightning)) },
                    label = { Text("Haki Sparks") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.enableImpactFlashes,
                    onClick = { onUpdateScene(scene.copy(enableImpactFlashes = !scene.enableImpactFlashes)) },
                    label = { Text("Impact Flash") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.enable3dRig,
                    onClick = { onUpdateScene(scene.copy(enable3dRig = !scene.enable3dRig)) },
                    label = { Text("Auto Orbit") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.showReflections,
                    onClick = { onUpdateScene(scene.copy(showReflections = !scene.showReflections)) },
                    label = { Text("3D Reflections") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.useAnime24Fps,
                    onClick = { onUpdateScene(scene.copy(useAnime24Fps = !scene.useAnime24Fps)) },
                    label = { Text("24fps Anime") },
                    leadingIcon = { Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.cinemaBars,
                    onClick = { onUpdateScene(scene.copy(cinemaBars = !scene.cinemaBars)) },
                    label = { Text("Cinema Bars") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = scene.showSpeedLines,
                    onClick = { onUpdateScene(scene.copy(showSpeedLines = !scene.showSpeedLines)) },
                    label = { Text("Speed Lines") },
                    leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }

            // Timeline & Playback Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onTogglePlay,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF1A1002)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("animate_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = stringResource(
                            if (isPlaying) R.string.animate_pause else R.string.animate_play
                        )
                    )
                }

                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("animate_reset_button")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = stringResource(R.string.animate_reset))
                }

                Slider(
                    value = progress,
                    onValueChange = onScrub,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("animate_scrubber_slider")
                )

                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Speed ${String.format("%.1fx", speedMultiplier)}",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = speedMultiplier,
                    onValueChange = onSpeedChange,
                    valueRange = 0.4f..2.5f,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AnimeDirectorControlsColumn(
    scene: AnimationSceneSpec,
    genState: AnimateGenState,
    isGenerating: Boolean,
    promptText: String,
    onPromptChange: (String) -> Unit,
    onGenerate: () -> Unit,
    savedAnimations: List<AnimationSceneSpec>,
    selectedElementIdx: Int,
    accent: Color,
    onSelectPreset: (AnimationSceneSpec) -> Unit,
    onSelectElementIdx: (Int) -> Unit,
    onUpdateScene: (AnimationSceneSpec) -> Unit,
    onAddQuickElement: (AnimationShape, String) -> Unit,
    onRemoveElement: (String) -> Unit,
    onDeleteSavedAnimation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val paletteHexes = listOf("#38BDF8", "#FBBF24", "#FB7185", "#34D399", "#A78BFA", "#F8FAFC")
    val animeActorShapes = listOf(
        AnimationShape.PIRATE_SHIP,
        AnimationShape.STRAW_BRAWLER,
        AnimationShape.THREE_SWORD_SAMURAI,
        AnimationShape.FLAME_DRAGON,
        AnimationShape.SKY_FALCON,
        AnimationShape.PLANET,
        AnimationShape.TRIANGLE,
        AnimationShape.ROUNDED_RECT,
        AnimationShape.RONIN,
        AnimationShape.SPIRIT_FOX,
        AnimationShape.ENERGY_SLASH,
        AnimationShape.MAGIC_CIRCLE,
        AnimationShape.TORII_GATE,
        AnimationShape.LANTERN,
        AnimationShape.MOON_BLOOM,
        AnimationShape.SHOOTING_STAR,
        AnimationShape.STAR
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI 3D Studio Director
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("AI 3D Anime Director", style = MaterialTheme.typography.titleMedium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = onPromptChange,
                        placeholder = { Text("Describe an anime 3D shot (e.g. Pirate ship in storm with Haki)…") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("animate_prompt_input")
                    )
                    Button(
                        onClick = onGenerate,
                        enabled = !isGenerating && promptText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF1A1002)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("animate_generate_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.animate_generate_button))
                    }
                }

                if (genState is AnimateGenState.Error) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                        Text(genState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }

                Text("3D Studio Presets", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FalconPresets.animationPresets.forEachIndexed { idx, preset ->
                        FilterChip(
                            selected = scene.id == preset.id,
                            onClick = { onSelectPreset(preset) },
                            label = { Text(preset.title) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("animate_preset_$idx")
                        )
                    }
                }

                if (savedAnimations.isNotEmpty()) {
                    Text("Saved Scenes", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        savedAnimations.forEach { saved ->
                            FilterChip(
                                selected = scene.id == saved.id,
                                onClick = { onSelectPreset(saved) },
                                label = { Text(saved.title) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { onDeleteSavedAnimation(saved.id) },
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Delete ${saved.title}", modifier = Modifier.size(14.dp))
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }
            }
        }

        // Atmosphere & 3D Environment
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("3D Environment & Lighting", style = MaterialTheme.typography.titleMedium)

                Text("Lighting & Sky", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimeSkyPalette.entries.forEach { sky ->
                        FilterChip(
                            selected = scene.skyPalette == sky,
                            onClick = { onUpdateScene(scene.copy(skyPalette = sky)) },
                            label = { Text(sky.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text("3D Stage & Scenery", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimeScenery.entries.forEach { bg ->
                        FilterChip(
                            selected = scene.scenery == bg,
                            onClick = { onUpdateScene(scene.copy(scenery = bg)) },
                            label = { Text(bg.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text("3D Depth Particles", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimeVfxType.entries.forEach { vfx ->
                        FilterChip(
                            selected = scene.vfxType == vfx,
                            onClick = { onUpdateScene(scene.copy(vfxType = vfx)) },
                            label = { Text(vfx.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }
        }

        // Layer & 3D Object Tweaker
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("3D Objects & Actors", style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    animeActorShapes.forEach { shape ->
                        AssistChip(
                            onClick = {
                                val nextColor = paletteHexes[scene.elements.size % paletteHexes.size]
                                onAddQuickElement(shape, nextColor)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = accent)
                            },
                            label = { Text(shape.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    scene.elements.forEachIndexed { idx, el ->
                        FilterChip(
                            selected = idx == selectedElementIdx,
                            onClick = { onSelectElementIdx(idx) },
                            label = { Text(el.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                val selectedEl = scene.elements.getOrNull(selectedElementIdx)
                if (selectedEl != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tint & Scale (${selectedEl.sizeDp.toInt()}dp)", style = MaterialTheme.typography.labelLarge)
                        if (scene.elements.size > 1) {
                            IconButton(
                                onClick = { onRemoveElement(selectedEl.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove element",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        paletteHexes.forEach { hex ->
                            val c = parseHexColorOrDefault(hex, accent)
                            val isChosen = selectedEl.colorHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .clickable {
                                        val updatedList = scene.elements.toMutableList()
                                        updatedList[selectedElementIdx] = selectedEl.copy(colorHex = hex)
                                        onUpdateScene(scene.copy(elements = updatedList))
                                    }
                                    .padding(2.dp)
                            ) {
                                if (isChosen) {
                                    Surface(
                                        color = Color.Transparent,
                                        border = BorderStroke(2.5.dp, Color.White),
                                        shape = CircleShape,
                                        modifier = Modifier.fillMaxSize()
                                    ) {}
                                }
                            }
                        }
                    }

                    Slider(
                        value = selectedEl.sizeDp,
                        onValueChange = { newSize ->
                            val updatedList = scene.elements.toMutableList()
                            updatedList[selectedElementIdx] = selectedEl.copy(sizeDp = newSize)
                            onUpdateScene(scene.copy(elements = updatedList))
                        },
                        valueRange = 28f..125f,
                        colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                    )

                    Text("Motion Curve", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimationEasing.entries.forEach { easing ->
                            FilterChip(
                                selected = selectedEl.easing == easing,
                                onClick = {
                                    val updatedList = scene.elements.toMutableList()
                                    updatedList[selectedElementIdx] = selectedEl.copy(easing = easing)
                                    onUpdateScene(scene.copy(elements = updatedList))
                                },
                                label = { Text(easing.label) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }
            }
        }
    }
}
