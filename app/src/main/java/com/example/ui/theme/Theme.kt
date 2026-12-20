package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RaphaelDarkColorScheme = darkColorScheme(
    primary = SovereignGold,
    onPrimary = ObsidianVoid,
    primaryContainer = CosmicGreenElevated,
    onPrimaryContainer = RadiantGold,
    secondary = BurnishedGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = CosmicGreenSurface,
    onSecondaryContainer = TextIvory,
    tertiary = ArcaneEmerald,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextIvory,
    surface = AbyssalNight,
    onSurface = TextIvory,
    surfaceVariant = CosmicGreenSurface,
    onSurfaceVariant = TextWarmSilver,
    outline = HairlineGold,
    outlineVariant = SubtleGoldBorder,
    error = CrimsonWard,
    onError = ObsidianVoid,
    errorContainer = CrimsonWardDim,
    onErrorContainer = TextIvory,
)

// Crisp, sacred architectural tablet corners — zero excessive rounding
val RaphaelShapes = Shapes(
    extraSmall = RoundedCornerShape(1.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(3.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(6.dp),
)

@Composable
fun RaphaelTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RaphaelDarkColorScheme,
        typography = RaphaelTypography,
        shapes = RaphaelShapes,
        content = content,
    )
}
