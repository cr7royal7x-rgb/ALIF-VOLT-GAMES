package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = GoldInk,
    primaryContainer = ColorTokens.GoldContainer,
    onPrimaryContainer = RoyalGoldBright,
    secondary = RoyalEmerald,
    onSecondary = IvoryText,
    secondaryContainer = RoyalEmeraldContainer,
    onSecondaryContainer = RoyalEmeraldBright,
    tertiary = RoyalBlue,
    onTertiary = IvoryText,
    tertiaryContainer = RoyalBlueContainer,
    onTertiaryContainer = IvoryText,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianDeep,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianBorder,
    outlineVariant = ColorTokens.HairlineGold,
    error = CrimsonRuby,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

private object ColorTokens {
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF33260C)
    val HairlineGold = androidx.compose.ui.graphics.Color(0x40D9AE57)
}

val RoyalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoyalChessTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoyalDarkColorScheme,
        typography = RoyalTypography,
        shapes = RoyalShapes,
        content = content
    )
}
