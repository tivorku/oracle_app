package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorShiftHighest = androidx.compose.ui.graphics.Color(0xFF352C52)

private val OracleColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = VelvetDarkInk,
    primaryContainer = DeepBronze,
    onPrimaryContainer = ChampagneGlow,
    secondary = AmethystMist,
    onSecondary = VelvetDarkInk,
    secondaryContainer = AmethystContainer,
    onSecondaryContainer = LunarSilver,
    tertiary = CelestialTeal,
    onTertiary = VelvetDarkInk,
    background = MidnightVelvet,
    onBackground = IvoryText,
    surface = ObsidianPlum,
    onSurface = IvoryText,
    surfaceVariant = TwilightSurface,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLowest = MidnightVelvet,
    surfaceContainerLow = ObsidianPlum,
    surfaceContainer = TwilightSurface,
    surfaceContainerHigh = TwilightSurfaceHigh,
    surfaceContainerHighest = ColorShiftHighest,
    outline = TwilightOutline,
    outlineVariant = TwilightOutlineSubtle,
    error = ErrorCrimson,
    onError = VelvetDarkInk,
    errorContainer = ErrorContainer,
    onErrorContainer = IvoryText
)

val OracleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OracleTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OracleColorScheme,
        typography = OracleTypography,
        shapes = OracleShapes,
        content = content
    )
}
