package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DevTiqDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = NavyAbyss,
    primaryContainer = RoyalBlueDark,
    onPrimaryContainer = TextPrimary,
    secondary = RoyalBlue,
    onSecondary = Color.White,
    secondaryContainer = NavyElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonCyan,
    onTertiary = NavyAbyss,
    background = NavyAbyss,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun DevTiqTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DevTiqDarkColorScheme,
        typography = DevTiqTypography,
        content = content
    )
}
