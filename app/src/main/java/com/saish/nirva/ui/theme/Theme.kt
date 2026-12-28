package com.saish.nirva.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val forestColors = darkColorScheme(
    primary = Accent, onPrimary = Background,
    background = Background, onBackground = PrimaryText,
    surface = CardSurface, onSurface = PrimaryText,
    surfaceVariant = SecondarySurface, onSurfaceVariant = SecondaryText,
    outline = Border
)

@Composable
fun NirvaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = forestColors, typography = Typography, content = content)
}
