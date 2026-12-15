package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FalconDarkColorScheme = darkColorScheme(
    primary = FalconCyan,
    onPrimary = FalconMidnight,
    primaryContainer = Color(0xFF0E3A4C),
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = FalconGold,
    onSecondary = FalconMidnight,
    secondaryContainer = FalconGoldContainerDark,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = WorkspaceAccent,
    onTertiary = Color.White,
    background = FalconMidnight,
    onBackground = Color(0xFFF1F5F9),
    surface = FalconDeepSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = FalconElevatedSurface,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = FalconMidnight,
    surfaceContainerLow = FalconDeepSurface,
    surfaceContainer = FalconElevatedSurface,
    surfaceContainerHigh = FalconHighSurface,
    outline = FalconOutlineDark,
    error = Color(0xFFFB7185),
    onError = Color(0xFF3F0714)
)

private val FalconLightColorScheme = lightColorScheme(
    primary = GeneralAccentLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = AnimateAccentLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = WorkspaceAccentLight,
    onTertiary = Color.White,
    background = FalconSnow,
    onBackground = FalconInk,
    surface = FalconLightSurface,
    onSurface = FalconInk,
    surfaceVariant = FalconLightSurfaceVariant,
    onSurfaceVariant = FalconSlateMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = FalconSnow,
    surfaceContainer = FalconLightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFD9E5F4),
    outline = FalconOutlineLight,
    error = DoctorAccentLight,
    onError = Color.White
)

val FalconShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FalconAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FalconDarkColorScheme else FalconLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FalconTypography,
        shapes = FalconShapes,
        content = content
    )
}
