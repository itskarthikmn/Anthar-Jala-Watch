package com.antharjala.watch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CyanGlitch,
    secondary = MagentaGlitch,
    tertiary = MatrixGreen,
    background = BlackBg,
    surface = DarkGrey,
    onPrimary = BlackBg,
    onSecondary = BlackBg,
    onTertiary = BlackBg,
    onBackground = CyanGlitch,
    onSurface = CyanGlitch,
)

@Composable
fun AntharJalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Force Dark Mode for Glitch Esthetic
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
