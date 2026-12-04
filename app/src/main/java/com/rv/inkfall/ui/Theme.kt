package com.rv.inkfall.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val InkfallColors = darkColorScheme(
    primary = Color(0xFF38F2D8),
    onPrimary = Color(0xFF00201B),
    primaryContainer = Color(0xFF0B3B35),
    onPrimaryContainer = Color(0xFF8BFFF0),
    secondary = Color(0xFFFF3DCE),
    onSecondary = Color(0xFF3A002C),
    secondaryContainer = Color(0xFF4A0A3C),
    onSecondaryContainer = Color(0xFFFFB8EC),
    tertiary = Color(0xFFB6FF3D),
    onTertiary = Color(0xFF1E2B00),
    background = Color(0xFF05070D),
    onBackground = Color(0xFFE4F7F4),
    surface = Color(0xFF0A0F18),
    onSurface = Color(0xFFE4F7F4),
    surfaceVariant = Color(0xFF152330),
    onSurfaceVariant = Color(0xFFA7C2C8),
    outline = Color(0xFF3E6A72),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2A0000)
)

@Composable
fun InkfallTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // The game is always neon-on-dark, whatever the system setting.
    MaterialTheme(colorScheme = InkfallColors, content = content)
}
