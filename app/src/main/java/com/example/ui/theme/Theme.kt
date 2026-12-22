package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = GoldInk,
    primaryContainer = ChessGreenContainer,
    onPrimaryContainer = RoyalGoldBright,
    secondary = RoyalEmerald,
    onSecondary = Color.White,
    secondaryContainer = RoyalEmeraldContainer,
    onSecondaryContainer = RoyalEmeraldBright,
    tertiary = RoyalBlue,
    onTertiary = IvoryText,
    tertiaryContainer = RoyalBlueContainer,
    onTertiaryContainer = IvoryText,
    background = ObsidianDeep,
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
    outlineVariant = Color(0xFF232732),
    error = CrimsonRuby,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

val RoyalShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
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
