package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MutedRed,
    onPrimary = MonasticSoot,
    secondary = GoldDim,
    onSecondary = MonasticSoot,
    background = MonasticSoot,
    onBackground = ParchmentTextDim,
    surface = VellumDark,
    onSurface = ParchmentTextDim,
    surfaceVariant = VellumDark,
    onSurfaceVariant = ParchmentTextDim
)

private val LightColorScheme = lightColorScheme(
    primary = GoldVellum, // Beautiful Purple (0xFF6750A4)
    onPrimary = Color.White,
    secondary = Color(0xFFEADDFF), // Soft Lavender
    onSecondary = Color(0xFF21005D),
    background = ParchmentCream, // Warm Eggshell (0xFFFCF8F2)
    onBackground = CarbonInk, // Dark Charcoal (0xFF1C1B1F)
    surface = CardBeige, // Pure White cards (0xFFFFFFFF)
    onSurface = CarbonInk,
    surfaceVariant = Color(0xFFF3EDF7), // Light gray-purple
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFFE6E1D9) // Dynamic delicate boundary border
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We disable dynamic color layout to maintain our intentional medieval theme styling
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
