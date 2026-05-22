package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MarinePrimary,
    onPrimary = Color.White,
    primaryContainer = AccentBlueLight,
    onPrimaryContainer = MarinePrimary,
    secondary = SwellSecondary,
    onSecondary = Color.White,
    secondaryContainer = WarmSandLow,
    onSecondaryContainer = OnSandText,
    background = CoastalBackground,
    onBackground = CoastalOnSurface,
    surface = CoastalSurface,
    onSurface = CoastalOnSurface,
    onSurfaceVariant = CoastalOnSurfaceVariant,
    outline = OutlinedGrey
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentBlueTonal,
    onPrimary = CoastalOnSurface,
    primaryContainer = MarinePrimary,
    onPrimaryContainer = Color.White,
    secondary = SwellSecondary,
    onSecondary = Color.White,
    background = CoastalOnSurface,
    onBackground = CoastalBackground,
    surface = Color(0xFF111E2F),
    onSurface = Color.White,
    onSurfaceVariant = AccentBlueLight,
    outline = OutlinedGrey
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
