package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KingColorScheme = darkColorScheme(
    primary = SovereignGold,
    onPrimary = RoyalObsidian,
    primaryContainer = AntiqueBronze,
    onPrimaryContainer = ChampagneGold,
    secondary = ImperialGold,
    onSecondary = RoyalObsidian,
    secondaryContainer = RoyalSurfaceElevated,
    onSecondaryContainer = ChampagneGold,
    tertiary = EmeraldRoyal,
    onTertiary = RoyalObsidian,
    background = RoyalObsidian,
    onBackground = IvoryText,
    surface = RoyalSurface,
    onSurface = IvoryText,
    surfaceVariant = RoyalSurfaceElevated,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = RoyalObsidian,
    surfaceContainerLow = RoyalNight,
    surfaceContainer = RoyalSurface,
    surfaceContainerHigh = RoyalSurfaceElevated,
    surfaceContainerHighest = RoyalSurfaceHighest,
    outline = GoldBorderSubtle,
    outlineVariant = SubtleSlate,
    error = CrimsonRoyal,
    onError = IvoryText,
)

private val KingShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SyedVeoKingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KingColorScheme,
        typography = KingTypography,
        shapes = KingShapes,
        content = content,
    )
}
