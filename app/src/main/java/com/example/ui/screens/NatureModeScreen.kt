package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FlutterDash
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatMessage
import com.example.data.ModeUiState
import com.example.data.NatureSubMode
import com.example.data.NatureTarget
import com.example.ui.theme.NatureAccent
import com.example.ui.theme.NatureAccentLight

@Composable
fun NatureModeScreen(
    subMode: NatureSubMode,
    target: NatureTarget,
    messages: List<ChatMessage>,
    uiState: ModeUiState,
    attachedImage: Bitmap?,
    isDarkTheme: Boolean,
    onSubModeChange: (NatureSubMode) -> Unit,
    onTargetChange: (NatureTarget) -> Unit,
    onAttachPhotoUri: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isDarkTheme) NatureAccent else NatureAccentLight

    val suggestions = if (subMode == NatureSubMode.DIAGNOSE) {
        when (target) {
            NatureTarget.PLANT -> listOf(
                "Yellowing leaves with brown spots on my tomato plant",
                "White powdery coating on rose leaves and stems",
                "Drooping indoor monstera with soft stem base"
            )
            NatureTarget.ANIMAL -> listOf(
                "My dog has red itchy patches and hair loss near ears",
                "Cat sneezing repeatedly with watery eyes",
                "Rabbit eating less and sitting hunched quietly"
            )
            NatureTarget.BIRD -> listOf(
                "My parakeet has fluffed feathers and tail bobbing",
                "Pigeon with scaly crusts around beak and feet",
                "Backyard chicken losing feathers and pale comb"
            )
        }
    } else {
        when (target) {
            NatureTarget.PLANT -> listOf(
                "Fascinating facts about giant sequoia trees",
                "How do Venus flytraps count touches before snapping?",
                "How plants communicate underground via fungi"
            )
            NatureTarget.ANIMAL -> listOf(
                "Amazing survival adaptations of Arctic foxes",
                "Why do octopuses have three hearts and blue blood?",
                "How honeybees navigate using the sun"
            )
            NatureTarget.BIRD -> listOf(
                "How fast does a peregrine falcon dive?",
                "How migratory birds sense Earth's magnetic field",
                "Why owls can fly almost silently"
            )
        }
    }

    val hint = if (subMode == NatureSubMode.DIAGNOSE) {
        stringResource(R.string.nature_hint_diagnose)
    } else {
        stringResource(R.string.nature_hint_facts)
    }

    FalconChatWorkspace(
        modeTag = "nature",
        accentColor = accent,
        emptyIcon = Icons.Default.Eco,
        emptyTitle = stringResource(R.string.nature_empty_title),
        emptyBody = stringResource(R.string.nature_empty_body),
        inputHint = hint,
        suggestions = suggestions,
        messages = messages,
        uiState = uiState,
        allowPhotoUpload = true,
        attachedImage = attachedImage,
        onAttachPhotoUri = onAttachPhotoUri,
        onRemovePhoto = onRemovePhoto,
        onSendPrompt = onSendPrompt,
        onClearChat = onClearChat,
        backgroundDrawableRes = R.drawable.img_bg_nature_1797334905779,
        modifier = modifier,
        topHeaderContent = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = subMode == NatureSubMode.DIAGNOSE,
                            onClick = { onSubModeChange(NatureSubMode.DIAGNOSE) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = accent.copy(alpha = 0.2f),
                                activeContentColor = accent
                            ),
                            modifier = Modifier.testTag("nature_tab_diagnose")
                        ) {
                            Text(stringResource(R.string.nature_tab_diagnose))
                        }
                        SegmentedButton(
                            selected = subMode == NatureSubMode.FACTS,
                            onClick = { onSubModeChange(NatureSubMode.FACTS) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = accent.copy(alpha = 0.2f),
                                activeContentColor = accent
                            ),
                            modifier = Modifier.testTag("nature_tab_facts")
                        ) {
                            Text(stringResource(R.string.nature_tab_facts))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NatureTarget.entries.forEach { item ->
                            val icon = when (item) {
                                NatureTarget.PLANT -> Icons.Default.LocalFlorist
                                NatureTarget.ANIMAL -> Icons.Default.Pets
                                NatureTarget.BIRD -> Icons.Default.FlutterDash
                            }
                            FilterChip(
                                selected = target == item,
                                onClick = { onTargetChange(item) },
                                label = { Text(item.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = item.label,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent,
                                    selectedLeadingIconColor = accent
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("nature_target_${item.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    )
}
