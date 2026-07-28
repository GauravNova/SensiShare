package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BgmiHubDarkColorScheme = darkColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.Black,
    primaryContainer = GreenPrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = SecondaryCyan,
    onSecondary = Color.Black,
    tertiary = AccentOrange,
    background = DarkBg,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DarkBorder,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun BgmiHubTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BgmiHubDarkColorScheme,
        typography = Typography,
        content = content
    )
}

