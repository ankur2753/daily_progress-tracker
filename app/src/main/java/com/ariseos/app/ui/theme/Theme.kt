package com.ariseos.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AriseDarkColorScheme = darkColorScheme(
    primary = AriseColors.AccentWhite,
    onPrimary = AriseColors.Background,
    secondary = AriseColors.AccentIce,
    onSecondary = AriseColors.Background,
    background = AriseColors.Background,
    onBackground = AriseColors.TextPrimary,
    surface = AriseColors.Surface,
    onSurface = AriseColors.TextPrimary,
    surfaceVariant = AriseColors.SurfaceElevated,
    onSurfaceVariant = AriseColors.TextSecondary,
    outline = AriseColors.Border,
    outlineVariant = AriseColors.Border
)

@Composable
fun AriseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AriseDarkColorScheme,
        typography = AriseTypography,
        content = content
    )
}
