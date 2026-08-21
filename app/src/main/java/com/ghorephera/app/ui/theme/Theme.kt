package com.ghorephera.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Scheme = darkColorScheme(
    primary = GpGold,
    onPrimary = GpBackground,
    secondary = GpTeal,
    onSecondary = GpBackground,
    background = GpBackground,
    onBackground = GpTextPrimary,
    surface = GpSurface,
    onSurface = GpTextPrimary,
    surfaceVariant = GpSurface,
    onSurfaceVariant = GpTextSecondary,
    outline = GpBorder,
    error = GpOverweight,
    onError = GpTextPrimary,
    scrim = Color.Black.copy(alpha = 0.55f)
)

@Composable
fun GhorePheraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Scheme,
        typography = GhorePheraTypography,
        shapes = GhorePheraShapes,
        content = content
    )
}
