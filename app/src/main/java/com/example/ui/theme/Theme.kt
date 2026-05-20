package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AthleticNeon,
    onPrimary = CarbonBackground,
    secondary = RadiantYellow,
    onSecondary = CarbonBackground,
    tertiary = RadiantBlue,
    background = CarbonBackground,
    onBackground = TextWhite,
    surface = CarbonSurface,
    onSurface = TextWhite,
    surfaceVariant = CarbonSurfaceVariant,
    onSurfaceVariant = TextGray,
    outline = CarbonBorder,
    error = NeonCoral
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
