package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorkspaceAppSpec
import com.example.data.WorkspaceState
import com.example.data.WorkspaceWidgetType
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun WorkspaceModeScreen(
    workspaceState: WorkspaceState,
    savedWorkspaces: List<WorkspaceAppSpec>,
    isWideScreen: Boolean,
    isDarkTheme: Boolean,
    onBuildApp: (String) -> Unit,
    onLoadWorkspace: (WorkspaceAppSpec) -> Unit,
    onDeleteWorkspace: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Google AI Studio signature surface & blue accent palette
    val studioAccent = if (isDarkTheme) Color(0xFF8AB4F8) else Color(0xFF1A73E8)
    val studioPanelBg = if (isDarkTheme) Color(0xFF131314) else Color(0xFFF8FAFD)
    val studioCardBg = if (isDarkTheme) Color(0xFF1E1F20) else Color(0xFFFFFFFF)
    val studioBorder = if (isDarkTheme) Color(0xFF333537) else Color(0xFFDADCE0)

    var promptText by rememberSaveable { mutableStateOf("") }
    var lastSubmittedPrompt by rememberSaveable { mutableStateOf("AI-assisted clarity & productivity studio") }
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Preview, 1 = Code
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val starterIdeas = listOf(
        "Habit & Focus Coach app",
        "Personal Finance & Budget Tracker",
        "Study Flashcard & Quiz Studio",
        "Daily Fitness & Macro Planner"
    )

    val isBuilding = workspaceState is WorkspaceState.Building

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(studioPanelBg),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isWideScreen) {
            // Authentic Google AI Studio Split Layout: Left Prompt/Steps Pane + Right Preview/Code Canvas
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1240.dp)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StudioPromptPane(
                    promptText = promptText,
                    lastSubmittedPrompt = lastSubmittedPrompt,
                    isBuilding = isBuilding,
                    workspaceState = workspaceState,
                    savedWorkspaces = savedWorkspaces,
                    starterIdeas = starterIdeas,
                    studioAccent = studioAccent,
                    studioCardBg = studioCardBg,
                    studioBorder = studioBorder,
                    onPromptChange = { promptText = it },
                    onBuild = { prompt ->
                        lastSubmittedPrompt = prompt
                        onBuildApp(prompt)
                    },
                    onLoadWorkspace = onLoadWorkspace,
                    onDeleteWorkspace = onDeleteWorkspace,
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                )

                StudioOutputPane(
                    workspaceState = workspaceState,
                    selectedSubTab = selectedSubTab,
                    onSelectTab = { selectedSubTab = it },
                    studioAccent = studioAccent,
                    studioCardBg = studioCardBg,
                    studioBorder = studioBorder,
                    isDarkTheme = isDarkTheme,
                    onCopyCode = { code ->
                        clipboard.setText(AnnotatedString(code))
                        Toast.makeText(context, context.getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioPromptPane(
                    promptText = promptText,
                    lastSubmittedPrompt = lastSubmittedPrompt,
                    isBuilding = isBuilding,
                    workspaceState = workspaceState,
                    savedWorkspaces = savedWorkspaces,
                    starterIdeas = starterIdeas,
                    studioAccent = studioAccent,
                    studioCardBg = studioCardBg,
                    studioBorder = studioBorder,
                    onPromptChange = { promptText = it },
                    onBuild = { prompt ->
                        lastSubmittedPrompt = prompt
                        onBuildApp(prompt)
                    },
                    onLoadWorkspace = onLoadWorkspace,
                    onDeleteWorkspace = onDeleteWorkspace,
                    modifier = Modifier.fillMaxWidth()
                )

                StudioOutputPane(
                    workspaceState = workspaceState,
                    selectedSubTab = selectedSubTab,
                    onSelectTab = { selectedSubTab = it },
                    studioAccent = studioAccent,
                    studioCardBg = studioCardBg,
                    studioBorder = studioBorder,
                    isDarkTheme = isDarkTheme,
                    onCopyCode = { code ->
                        clipboard.setText(AnnotatedString(code))
                        Toast.makeText(context, context.getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StudioPromptPane(
    promptText: String,
    lastSubmittedPrompt: String,
    isBuilding: Boolean,
    workspaceState: WorkspaceState,
    savedWorkspaces: List<WorkspaceAppSpec>,
    starterIdeas: List<String>,
    studioAccent: Color,
    studioCardBg: Color,
    studioBorder: Color,
    onPromptChange: (String) -> Unit,
    onBuild: (String) -> Unit,
    onLoadWorkspace: (WorkspaceAppSpec) -> Unit,
    onDeleteWorkspace: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = studioCardBg,
        border = BorderStroke(1.dp, studioBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // AI Studio Top Badge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = studioAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "AI Studio • App Builder",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Surface(
                    color = studioAccent.copy(alpha = 0.14f),
                    shape = CircleShape
                ) {
                    Text(
                        text = if (isBuilding) "Building…" else "Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = studioAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Build Checklist Status (like Google AI Studio Build progress)
            if (workspaceState is WorkspaceState.Building || workspaceState is WorkspaceState.Ready) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, studioBorder.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Prompt: $lastSubmittedPrompt",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val steps = listOf(
                            "Design app architecture & screens",
                            "Wire interactive state & charts",
                            "Generate Jetpack Compose source"
                        )
                        steps.forEach { step ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isBuilding) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 1.5.dp,
                                        color = studioAccent
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF34A853),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(step, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Prompt Input + Run Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    placeholder = { Text(stringResource(R.string.workspace_hint)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = studioAccent,
                        unfocusedBorderColor = studioBorder
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("workspace_prompt_input")
                )
                Button(
                    onClick = {
                        if (promptText.isNotBlank()) {
                            onBuild(promptText)
                        }
                    },
                    enabled = !isBuilding && promptText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = studioAccent,
                        contentColor = Color(0xFF06162E)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("workspace_build_button")
                ) {
                    if (isBuilding) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF06162E)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Run",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.size(4.dp))
                    Text("Run")
                }
            }

            // Starter Ideas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                starterIdeas.forEachIndexed { idx, idea ->
                    AssistChip(
                        onClick = {
                            onPromptChange(idea)
                            onBuild(idea)
                        },
                        enabled = !isBuilding,
                        label = { Text(idea, style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AddBox,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = studioAccent
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("workspace_idea_$idx")
                    )
                }
            }

            if (savedWorkspaces.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Apps:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    savedWorkspaces.forEach { saved ->
                        val isCurrent = (workspaceState as? WorkspaceState.Ready)?.spec?.id == saved.id
                        FilterChip(
                            selected = isCurrent,
                            onClick = { onLoadWorkspace(saved) },
                            label = { Text(saved.appName, style = MaterialTheme.typography.labelMedium) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { onDeleteWorkspace(saved.id) },
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Delete ${saved.appName}",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioOutputPane(
    workspaceState: WorkspaceState,
    selectedSubTab: Int,
    onSelectTab: (Int) -> Unit,
    studioAccent: Color,
    studioCardBg: Color,
    studioBorder: Color,
    isDarkTheme: Boolean,
    onCopyCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = studioCardBg,
        border = BorderStroke(1.dp, studioBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AI Studio Workbench Tab Header: Preview | Code
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    SegmentedButton(
                        selected = selectedSubTab == 0,
                        onClick = { onSelectTab(0) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = studioAccent.copy(alpha = 0.18f),
                            activeContentColor = studioAccent
                        ),
                        icon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("workspace_tab_preview")
                    ) {
                        Text(stringResource(R.string.workspace_tab_preview))
                    }
                    SegmentedButton(
                        selected = selectedSubTab == 1,
                        onClick = { onSelectTab(1) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = studioAccent.copy(alpha = 0.18f),
                            activeContentColor = studioAccent
                        ),
                        icon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("workspace_tab_code")
                    ) {
                        Text(stringResource(R.string.workspace_tab_code))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                when (workspaceState) {
                    is WorkspaceState.Idle -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = studioAccent, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(stringResource(R.string.workspace_empty_title), style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                stringResource(R.string.workspace_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    is WorkspaceState.Building -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = studioAccent)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Compiling live app preview & Kotlin source…",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    is WorkspaceState.Error -> {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            Text(workspaceState.message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    is WorkspaceState.Ready -> {
                        if (selectedSubTab == 0) {
                            StudioDevicePreviewFrame(
                                spec = workspaceState.spec,
                                fallbackAccent = studioAccent,
                                isDarkTheme = isDarkTheme,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 8.dp)
                            )
                        } else {
                            StudioCodeInspectorPane(
                                spec = workspaceState.spec,
                                accent = studioAccent,
                                onCopyCode = { onCopyCode(workspaceState.spec.kotlinComposeCode) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioDevicePreviewFrame(
    spec: WorkspaceAppSpec,
    fallbackAccent: Color,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = remember(spec.themeColorHex) {
        parseHexColorOrDefault(spec.themeColorHex, fallbackAccent)
    }
    val secondaryColor = remember(spec.accentSecondaryHex) {
        parseHexColorOrDefault(spec.accentSecondaryHex, Color(0xFF8AB4F8))
    }

    var selectedScreenIdx by remember(spec.id) { mutableIntStateOf(0) }
    val checklistStates = remember(spec.id) { mutableStateMapOf<String, Boolean>() }
    val toggleStates = remember(spec.id) { mutableStateMapOf<String, Boolean>() }
    val inputStates = remember(spec.id) { mutableStateMapOf<String, String>() }
    var actionFeedback by remember(spec.id) { mutableStateOf<String?>(null) }

    val safeScreenIdx = selectedScreenIdx.coerceIn(0, (spec.screens.size - 1).coerceAtLeast(0))
    val activeScreen = spec.screens.getOrNull(safeScreenIdx)

    val appSurface = if (isDarkTheme) Color(0xFF0E131D) else Color(0xFFF6F9FD)
    val appCardBg = if (isDarkTheme) Color(0xFF171E2C) else Color(0xFFFFFFFF)
    val appHeaderBg = if (isDarkTheme) Color(0xFF141B29) else Color(0xFFFFFFFF)
    val appTextPrimary = if (isDarkTheme) Color.White else Color(0xFF0F172A)
    val appTextSecondary = if (isDarkTheme) Color(0xFF9AA0A6) else Color(0xFF475569)
    val appCardBorder = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color(0xFFD5E0EE)

    Card(
        colors = CardDefaults.cardColors(containerColor = appSurface),
        border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // App Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appHeaderBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Brush.linearGradient(listOf(primaryColor, secondaryColor))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Column {
                        Text(spec.appName, style = MaterialTheme.typography.titleMedium, color = appTextPrimary, maxLines = 1)
                        Text(spec.tagline, style = MaterialTheme.typography.bodySmall, color = appTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Surface(color = primaryColor.copy(alpha = 0.12f), shape = CircleShape) {
                    Text(
                        "PREVIEW",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Scrollable Interactive Widgets
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                actionFeedback?.let { feedback ->
                    Surface(
                        color = primaryColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(feedback, style = MaterialTheme.typography.bodySmall, color = appTextPrimary, modifier = Modifier.weight(1f))
                            IconButton(onClick = { actionFeedback = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = appTextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                activeScreen?.widgets?.forEach { widget ->
                    when (widget.type) {
                        WorkspaceWidgetType.HERO_CARD, WorkspaceWidgetType.HEADER -> {
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                primaryColor.copy(alpha = if (isDarkTheme) 0.28f else 0.16f),
                                                secondaryColor.copy(alpha = if (isDarkTheme) 0.12f else 0.10f)
                                            )
                                        )
                                    )
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        if (widget.badge.isNotBlank()) {
                                            Surface(color = primaryColor.copy(alpha = 0.16f), shape = CircleShape) {
                                                Text(widget.badge, style = MaterialTheme.typography.labelMedium, color = if (isDarkTheme) Color.White else primaryColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }
                                        if (widget.value.isNotBlank()) {
                                            Text(widget.value, style = MaterialTheme.typography.titleMedium, color = if (isDarkTheme) secondaryColor else primaryColor)
                                        }
                                    }
                                    Text(widget.title, style = MaterialTheme.typography.titleLarge, color = appTextPrimary)
                                    if (widget.subtitle.isNotBlank()) {
                                        Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = appTextSecondary)
                                    }
                                }
                            }
                        }

                        WorkspaceWidgetType.CHART -> {
                            val pts = widget.chartPoints.ifEmpty { listOf(2f, 4f, 3.5f, 5.2f, 6.4f, 7.1f) }
                            Surface(
                                color = appCardBg,
                                border = BorderStroke(1.dp, appCardBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(widget.title, style = MaterialTheme.typography.titleSmall, color = appTextPrimary)
                                            if (widget.subtitle.isNotBlank()) {
                                                Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = appTextSecondary)
                                            }
                                        }
                                        if (widget.value.isNotBlank()) {
                                            Surface(color = primaryColor.copy(alpha = 0.14f), shape = CircleShape) {
                                                Text(widget.value, style = MaterialTheme.typography.labelMedium, color = primaryColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                            }
                                        }
                                    }
                                    SparklineChart(
                                        points = pts,
                                        lineColor = primaryColor,
                                        fillColor = secondaryColor,
                                        modifier = Modifier.fillMaxWidth().height(80.dp)
                                    )
                                    if (widget.chartLabels.isNotEmpty()) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            widget.chartLabels.take(7).forEach { lbl ->
                                                Text(lbl, style = MaterialTheme.typography.labelMedium, color = appTextSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        WorkspaceWidgetType.AI_INSIGHT -> {
                            Surface(
                                color = appCardBg,
                                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = primaryColor, modifier = Modifier.size(18.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(widget.title, style = MaterialTheme.typography.titleSmall, color = primaryColor)
                                        if (widget.subtitle.isNotBlank()) {
                                            Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = appTextPrimary)
                                        }
                                    }
                                }
                            }
                        }

                        WorkspaceWidgetType.METRIC -> {
                            Surface(
                                color = appCardBg,
                                border = BorderStroke(1.dp, appCardBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(widget.title, style = MaterialTheme.typography.titleSmall, color = appTextPrimary)
                                        if (widget.subtitle.isNotBlank()) {
                                            Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = appTextSecondary)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(widget.value.ifBlank { "—" }, style = MaterialTheme.typography.headlineSmall, color = primaryColor)
                                        if (widget.badge.isNotBlank()) {
                                            Text(widget.badge, style = MaterialTheme.typography.labelMedium, color = Color(0xFF059669))
                                        }
                                    }
                                }
                            }
                        }

                        WorkspaceWidgetType.TOGGLE_ROW -> {
                            val defaultChecked = widget.value.equals("true", ignoreCase = true)
                            val checked = toggleStates[widget.id] ?: defaultChecked
                            Surface(
                                color = appCardBg,
                                border = BorderStroke(1.dp, appCardBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(widget.title, style = MaterialTheme.typography.titleSmall, color = appTextPrimary)
                                        if (widget.subtitle.isNotBlank()) {
                                            Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = appTextSecondary)
                                        }
                                    }
                                    Switch(
                                        checked = checked,
                                        onCheckedChange = { toggleStates[widget.id] = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = primaryColor)
                                    )
                                }
                            }
                        }

                        WorkspaceWidgetType.PROGRESS -> {
                            val pct = (widget.value.filter { it.isDigit() }.toFloatOrNull() ?: 50f).coerceIn(0f, 100f) / 100f
                            Surface(
                                color = appCardBg,
                                border = BorderStroke(1.dp, appCardBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(widget.title, style = MaterialTheme.typography.titleSmall, color = appTextPrimary)
                                        Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = primaryColor)
                                    }
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = primaryColor,
                                        trackColor = primaryColor.copy(alpha = 0.14f),
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                                    )
                                }
                            }
                        }

                        WorkspaceWidgetType.CHECKLIST -> {
                            Surface(
                                color = appCardBg,
                                border = BorderStroke(1.dp, appCardBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(widget.title, style = MaterialTheme.typography.titleSmall, color = appTextPrimary)
                                    Spacer(Modifier.height(6.dp))
                                    widget.items.forEachIndexed { idx, item ->
                                        val key = "${widget.id}_$idx"
                                        val checked = checklistStates[key] ?: false
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Checkbox(checked = checked, onCheckedChange = { checklistStates[key] = it })
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                                                ),
                                                color = if (checked) appTextSecondary else appTextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        WorkspaceWidgetType.INPUT -> {
                            val textVal = inputStates[widget.id] ?: ""
                            OutlinedTextField(
                                value = textVal,
                                onValueChange = { inputStates[widget.id] = it },
                                label = { Text(widget.title, color = appTextSecondary) },
                                placeholder = { Text(widget.subtitle, color = appTextSecondary.copy(alpha = 0.7f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = appTextPrimary,
                                    unfocusedTextColor = appTextPrimary,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = appCardBorder
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        WorkspaceWidgetType.BUTTON -> {
                            Button(
                                onClick = { actionFeedback = widget.value.ifBlank { "${widget.title} executed!" } },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(widget.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        WorkspaceWidgetType.BANNER -> {
                            Surface(
                                color = primaryColor.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.30f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = primaryColor)
                                    Column {
                                        Text(widget.title, style = MaterialTheme.typography.titleSmall, color = appTextPrimary)
                                        if (widget.subtitle.isNotBlank()) {
                                            Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = appTextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (spec.screens.size > 1) {
                NavigationBar(containerColor = appHeaderBg, tonalElevation = 0.dp) {
                    spec.screens.take(4).forEachIndexed { idx, screen ->
                        val icon = when (idx) {
                            0 -> Icons.Default.Dashboard
                            1 -> Icons.Default.Insights
                            else -> Icons.Default.Tune
                        }
                        NavigationBarItem(
                            selected = safeScreenIdx == idx,
                            onClick = { selectedScreenIdx = idx },
                            icon = { Icon(icon, contentDescription = screen.name) },
                            label = { Text(screen.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = primaryColor,
                                selectedTextColor = primaryColor,
                                unselectedIconColor = appTextSecondary,
                                unselectedTextColor = appTextSecondary,
                                indicatorColor = primaryColor.copy(alpha = 0.14f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SparklineChart(
    points: List<Float>,
    lineColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0f
        val maxVal = (points.maxOrNull() ?: 1f).let { if (it == minVal) minVal + 1f else it }
        val stepX = size.width / (points.size - 1).coerceAtLeast(1)

        val coords = points.mapIndexed { idx, v ->
            val norm = (v - minVal) / (maxVal - minVal)
            Offset(
                x = idx * stepX,
                y = size.height - (norm * size.height * 0.78f + size.height * 0.11f)
            )
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(fillColor.copy(alpha = 0.35f), Color.Transparent))
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        coords.forEach { pt ->
            drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = pt)
            drawCircle(color = lineColor, radius = 2.dp.toPx(), center = pt)
        }
    }
}

@Composable
private fun StudioCodeInspectorPane(
    spec: WorkspaceAppSpec,
    accent: Color,
    onCopyCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${spec.appName.replace(" ", "")}Screen.kt",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                IconButton(
                    onClick = onCopyCode,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("workspace_copy_code_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.action_copy))
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                val numbered = remember(spec.kotlinComposeCode) {
                    spec.kotlinComposeCode.lines().mapIndexed { idx, line ->
                        "${(idx + 1).toString().padStart(2, ' ')}  $line"
                    }.joinToString("\n")
                }
                Text(
                    text = numbered,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

fun parseHexColorOrDefault(hex: String, fallback: Color): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
