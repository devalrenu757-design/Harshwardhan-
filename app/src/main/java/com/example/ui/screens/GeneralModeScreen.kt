package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.ChatMessage
import com.example.data.ModeUiState
import com.example.ui.theme.GeneralAccent
import com.example.ui.theme.GeneralAccentLight

@Composable
fun GeneralModeScreen(
    messages: List<ChatMessage>,
    uiState: ModeUiState,
    attachedImage: Bitmap?,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onAttachPhotoUri: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isDarkTheme) GeneralAccent else GeneralAccentLight
    val suggestions = listOf(
        "Why is the sky blue during day and red at sunset?",
        "Explain how quantum computers differ from normal PCs",
        "Compare renewable solar vs nuclear energy clearly",
        "What are the 5 biggest ocean trenches on Earth?"
    )

    FalconChatWorkspace(
        modeTag = "general",
        accentColor = accent,
        emptyIcon = Icons.Default.Bolt,
        emptyTitle = stringResource(R.string.general_empty_title),
        emptyBody = stringResource(R.string.general_empty_body),
        inputHint = stringResource(R.string.general_hint),
        suggestions = suggestions,
        messages = messages,
        uiState = uiState,
        allowPhotoUpload = true,
        attachedImage = attachedImage,
        onAttachPhotoUri = onAttachPhotoUri,
        onRemovePhoto = onRemovePhoto,
        onSendPrompt = onSendPrompt,
        onClearChat = onClearChat,
        backgroundDrawableRes = R.drawable.img_bg_general_1797334906569,
        modifier = modifier
    )
}
