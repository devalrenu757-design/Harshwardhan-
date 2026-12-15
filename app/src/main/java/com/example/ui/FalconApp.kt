package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.FalconMode
import com.example.ui.screens.AnimateModeScreen
import com.example.ui.screens.DoctorModeScreen
import com.example.ui.screens.GeneralModeScreen
import com.example.ui.screens.NatureModeScreen
import com.example.ui.screens.WorkspaceModeScreen
import com.example.ui.theme.AnimateAccent
import com.example.ui.theme.AnimateAccentLight
import com.example.ui.theme.DoctorAccent
import com.example.ui.theme.DoctorAccentLight
import com.example.ui.theme.FalconAiTheme
import com.example.ui.theme.GeneralAccent
import com.example.ui.theme.GeneralAccentLight
import com.example.ui.theme.NatureAccent
import com.example.ui.theme.NatureAccentLight
import com.example.ui.theme.WorkspaceAccent
import com.example.ui.theme.WorkspaceAccentLight

private data class ModeNavMeta(
    val mode: FalconMode,
    val labelRes: Int,
    val subtitleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val darkAccent: Color,
    val lightAccent: Color
)

private val modeNavItems = listOf(
    ModeNavMeta(
        mode = FalconMode.GENERAL,
        labelRes = R.string.mode_general,
        subtitleRes = R.string.mode_general_subtitle,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        darkAccent = GeneralAccent,
        lightAccent = GeneralAccentLight
    ),
    ModeNavMeta(
        mode = FalconMode.NATURE,
        labelRes = R.string.mode_nature,
        subtitleRes = R.string.mode_nature_subtitle,
        selectedIcon = Icons.Filled.Eco,
        unselectedIcon = Icons.Outlined.Eco,
        darkAccent = NatureAccent,
        lightAccent = NatureAccentLight
    ),
    ModeNavMeta(
        mode = FalconMode.DOCTOR,
        labelRes = R.string.mode_doctor,
        subtitleRes = R.string.mode_doctor_subtitle,
        selectedIcon = Icons.Filled.MedicalServices,
        unselectedIcon = Icons.Outlined.MedicalServices,
        darkAccent = DoctorAccent,
        lightAccent = DoctorAccentLight
    ),
    ModeNavMeta(
        mode = FalconMode.WORKSPACE,
        labelRes = R.string.mode_workspace,
        subtitleRes = R.string.mode_workspace_subtitle,
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        darkAccent = WorkspaceAccent,
        lightAccent = WorkspaceAccentLight
    ),
    ModeNavMeta(
        mode = FalconMode.ANIMATE,
        labelRes = R.string.mode_animate,
        subtitleRes = R.string.mode_animate_subtitle,
        selectedIcon = Icons.Filled.Animation,
        unselectedIcon = Icons.Outlined.Animation,
        darkAccent = AnimateAccent,
        lightAccent = AnimateAccentLight
    )
)

@Composable
fun FalconApp(viewModel: FalconViewModel = viewModel()) {
    val activeMode by viewModel.activeMode.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    val generalMessages by viewModel.generalMessages.collectAsStateWithLifecycle()
    val natureMessages by viewModel.natureMessages.collectAsStateWithLifecycle()
    val doctorMessages by viewModel.doctorMessages.collectAsStateWithLifecycle()

    val generalState by viewModel.generalState.collectAsStateWithLifecycle()
    val natureState by viewModel.natureState.collectAsStateWithLifecycle()
    val doctorState by viewModel.doctorState.collectAsStateWithLifecycle()

    val natureSubMode by viewModel.natureSubMode.collectAsStateWithLifecycle()
    val natureTarget by viewModel.natureTarget.collectAsStateWithLifecycle()
    val attachedImage by viewModel.attachedImage.collectAsStateWithLifecycle()

    val workspaceState by viewModel.workspaceState.collectAsStateWithLifecycle()
    val savedWorkspaces by viewModel.savedWorkspaces.collectAsStateWithLifecycle()

    val currentAnimation by viewModel.currentAnimation.collectAsStateWithLifecycle()
    val animateGenState by viewModel.animateGenState.collectAsStateWithLifecycle()
    val savedAnimations by viewModel.savedAnimations.collectAsStateWithLifecycle()

    FalconAiTheme(darkTheme = isDarkTheme) {
        val activeMeta = modeNavItems.first { it.mode == activeMode }
        val activeAccent = if (isDarkTheme) activeMeta.darkAccent else activeMeta.lightAccent

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 700.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    FalconTopBar(
                        activeMeta = activeMeta,
                        accent = activeAccent,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = viewModel::toggleTheme
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            modeNavItems.forEach { item ->
                                val selected = item.mode == activeMode
                                val itemAccent = if (isDarkTheme) item.darkAccent else item.lightAccent
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectMode(item.mode) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = itemAccent,
                                        selectedTextColor = itemAccent,
                                        indicatorColor = itemAccent.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier.testTag("nav_${item.mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.background,
                                    activeAccent.copy(alpha = if (isDarkTheme) 0.03f else 0.02f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                ) {
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.size(12.dp))
                            modeNavItems.forEach { item ->
                                val selected = item.mode == activeMode
                                val itemAccent = if (isDarkTheme) item.darkAccent else item.lightAccent
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectMode(item.mode) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = itemAccent,
                                        selectedTextColor = itemAccent,
                                        indicatorColor = itemAccent.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier.testTag("rail_${item.mode.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Crossfade(
                        targetState = activeMode,
                        animationSpec = tween(200),
                        label = "mode_crossfade",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) { mode ->
                        when (mode) {
                            FalconMode.GENERAL -> GeneralModeScreen(
                                messages = generalMessages,
                                uiState = generalState,
                                attachedImage = attachedImage,
                                isDarkTheme = isDarkTheme,
                                onAttachPhotoUri = viewModel::attachImageFromUri,
                                onRemovePhoto = viewModel::clearAttachedImage,
                                onSendPrompt = { viewModel.sendChatPrompt(FalconMode.GENERAL, it) },
                                onClearChat = { viewModel.clearModeChat(FalconMode.GENERAL) }
                            )

                            FalconMode.NATURE -> NatureModeScreen(
                                subMode = natureSubMode,
                                target = natureTarget,
                                messages = natureMessages,
                                uiState = natureState,
                                attachedImage = attachedImage,
                                isDarkTheme = isDarkTheme,
                                onSubModeChange = viewModel::setNatureSubMode,
                                onTargetChange = viewModel::setNatureTarget,
                                onAttachPhotoUri = viewModel::attachImageFromUri,
                                onRemovePhoto = viewModel::clearAttachedImage,
                                onSendPrompt = { viewModel.sendChatPrompt(FalconMode.NATURE, it) },
                                onClearChat = { viewModel.clearModeChat(FalconMode.NATURE) }
                            )

                            FalconMode.DOCTOR -> DoctorModeScreen(
                                messages = doctorMessages,
                                uiState = doctorState,
                                attachedImage = attachedImage,
                                isDarkTheme = isDarkTheme,
                                onAttachPhotoUri = viewModel::attachImageFromUri,
                                onRemovePhoto = viewModel::clearAttachedImage,
                                onSendPrompt = { viewModel.sendChatPrompt(FalconMode.DOCTOR, it) },
                                onClearChat = { viewModel.clearModeChat(FalconMode.DOCTOR) }
                            )

                            FalconMode.WORKSPACE -> WorkspaceModeScreen(
                                workspaceState = workspaceState,
                                savedWorkspaces = savedWorkspaces,
                                isWideScreen = isWideScreen,
                                isDarkTheme = isDarkTheme,
                                onBuildApp = viewModel::buildWorkspaceApp,
                                onLoadWorkspace = viewModel::loadWorkspace,
                                onDeleteWorkspace = viewModel::deleteWorkspace
                            )

                            FalconMode.ANIMATE -> AnimateModeScreen(
                                currentScene = currentAnimation,
                                genState = animateGenState,
                                savedAnimations = savedAnimations,
                                isWideScreen = isWideScreen,
                                isDarkTheme = isDarkTheme,
                                onGenerateAnimation = viewModel::generateAnimation,
                                onSelectPreset = viewModel::selectAnimationPreset,
                                onUpdateScene = viewModel::updateCurrentAnimation,
                                onAddQuickElement = viewModel::addQuickElement,
                                onRemoveElement = viewModel::removeAnimationElement,
                                onSaveAnimation = viewModel::saveCurrentAnimation,
                                onDeleteSavedAnimation = viewModel::deleteSavedAnimation
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FalconTopBar(
    activeMeta: ModeNavMeta,
    accent: Color,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_falcon_logo_1797333947157),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = stringResource(activeMeta.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "${stringResource(R.string.app_tagline)} • ${stringResource(activeMeta.subtitleRes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("toggle_theme_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = stringResource(R.string.action_toggle_theme),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
