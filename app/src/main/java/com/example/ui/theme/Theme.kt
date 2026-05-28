package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

import androidx.compose.material3.lightColorScheme

private val ArtisticIslamicColorScheme = lightColorScheme(
    primary = NeonMint,
    secondary = HighEnergyTeal,
    tertiary = SolarGold,
    background = DarkBgStart,
    surface = TechCardBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextWhite,
    onSurface = TextWhite,
    error = TextError
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Pure cohesive light theme by default for Artistic Flair
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArtisticIslamicColorScheme,
        typography = Typography,
        content = content
    )
}
