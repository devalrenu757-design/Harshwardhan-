package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatMessage
import com.example.data.ModeUiState
import com.example.ui.theme.DoctorAccent
import com.example.ui.theme.DoctorAccentLight

@Composable
fun DoctorModeScreen(
    messages: List<ChatMessage>,
    uiState: ModeUiState,
    attachedImage: Bitmap?,
    isDarkTheme: Boolean,
    onAttachPhotoUri: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isDarkTheme) DoctorAccent else DoctorAccentLight
    val suggestions = listOf(
        "Sore throat, mild fever, and body ache — care & OTC medicines",
        "Seasonal allergy sneezing and itchy eyes — what helps?",
        "Frequent acid reflux after meals — steps & medicine options",
        "Sprained ankle swelling — first aid and pain relief options"
    )

    FalconChatWorkspace(
        modeTag = "doctor",
        accentColor = accent,
        emptyIcon = Icons.Default.MedicalServices,
        emptyTitle = stringResource(R.string.doctor_empty_title),
        emptyBody = stringResource(R.string.doctor_empty_body),
        inputHint = stringResource(R.string.doctor_hint),
        suggestions = suggestions,
        messages = messages,
        uiState = uiState,
        allowPhotoUpload = true,
        attachedImage = attachedImage,
        onAttachPhotoUri = onAttachPhotoUri,
        onRemovePhoto = onRemovePhoto,
        onSendPrompt = onSendPrompt,
        onClearChat = onClearChat,
        backgroundDrawableRes = R.drawable.img_bg_doctor_1797335885226,
        modifier = modifier,
        topHeaderContent = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = "Medical disclaimer",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.doctor_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    )
}
