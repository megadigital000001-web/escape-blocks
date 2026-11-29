package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ArcadeColorScheme = darkColorScheme(
    primary = SkyRoyalTop,
    onPrimary = Color.White,
    primaryContainer = SkyRoyalDeep,
    onPrimaryContainer = Color.White,
    secondary = ArcadeGold,
    onSecondary = MeadowWoodDark,
    secondaryContainer = MeadowCreamTop,
    onSecondaryContainer = MeadowWoodBrown,
    tertiary = MeadowGrassGreen,
    onTertiary = Color.White,
    background = VoidDark,
    onBackground = TextBright,
    surface = SkyRoyalDeep,
    onSurface = TextBright,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextMuted,
    error = NeonRed,
    onError = Color.White
)

@Composable
fun EscapeBlockTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArcadeColorScheme,
        typography = Typography,
        content = content
    )
}
