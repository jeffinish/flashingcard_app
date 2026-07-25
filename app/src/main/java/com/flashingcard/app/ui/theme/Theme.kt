package com.flashingcard.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PrimaryPink,
    onPrimary = OnPrimary,
    primaryContainer = SecondaryContainer,
    onPrimaryContainer = OnSecondaryContainer,
    secondary = PrimaryPinkDark,
    onSecondary = OnPrimary,
    background = BackgroundLight,
    onBackground = OnBackground,
    surface = SurfaceLight,
    onSurface = OnBackground,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = OutlineSoft,
    outline = OutlineSoft,
    outlineVariant = Color(0xFFE8D4DA)
)

@Composable
fun FlashingCardTheme(
    content: @Composable () -> Unit
) {
    // ponytail: light-only MVP; dark theme is a v2 item
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
