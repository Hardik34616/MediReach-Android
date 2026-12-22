package com.example.medireach.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val palette = lightColorScheme(
    primary = DeepTeal, onPrimary = Paper, primaryContainer = Mint,
    secondary = Teal, background = Mint, onBackground = Ink,
    surface = Paper, onSurface = Ink, onSurfaceVariant = Slate
)

@Composable
fun MediReachTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = palette, typography = Typography, content = content)
}
