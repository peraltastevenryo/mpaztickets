package com.example.mpaztickets.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    onPrimary = Color(0xFF3F2D14),
    background = Color(0xFF17130E),
    surface = Color(0xFF17130E),
    onBackground = Color(0xFFEBE1D6),
    onSurface = Color(0xFFEBE1D6)
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    onPrimary = Color(0xFF2B1D0A),
    background = Color(0xFFFFF8F0),
    surface = Color(0xFFFFF8F0),
    onBackground = Color(0xFF1F1B16),
    onSurface = Color(0xFF1F1B16)
)

@Composable
fun MpazticketsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}