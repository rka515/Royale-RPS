package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class RoyalePalette(
    val bgPrimary: Color,
    val bgSecondary: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val glassBorder: Color,
    val electricLime: Color,
    val neonGreen: Color,
    val softMint: Color,
    val goldAccent: Color,
    val lossCoral: Color,
    val drawAqua: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean
)

val DarkRoyalePalette = RoyalePalette(
    bgPrimary = DeepEmerald,
    bgSecondary = SecondaryEmerald,
    cardSurface = CardEmerald,
    cardElevated = ElevatedEmerald,
    glassBorder = SoftMint.copy(alpha = 0.22f),
    electricLime = ElectricLime,
    neonGreen = NeonGreen,
    softMint = SoftMint,
    goldAccent = RoyaleGold,
    lossCoral = CoralLoss,
    drawAqua = AquaDraw,
    textPrimary = PureWhite,
    textSecondary = SoftGrayText,
    isDark = true
)

val LightRoyalePalette = RoyalePalette(
    bgPrimary = LightMintBg,
    bgSecondary = LightMintCard,
    cardSurface = LightMintSurface,
    cardElevated = LightMintCard,
    glassBorder = ForestPrimary.copy(alpha = 0.22f),
    electricLime = ForestPrimary,
    neonGreen = ForestSecondary,
    softMint = DeepForestText,
    goldAccent = Color(0xFFD98200),
    lossCoral = Color(0xFFD63838),
    drawAqua = Color(0xFF00796B),
    textPrimary = DeepForestText,
    textSecondary = MutedForestText,
    isDark = false
)

val LocalRoyalePalette = staticCompositionLocalOf { DarkRoyalePalette }

private val RoyaleDarkScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = DeepEmerald,
    primaryContainer = CardEmerald,
    onPrimaryContainer = SoftMint,
    secondary = NeonGreen,
    onSecondary = DeepEmerald,
    secondaryContainer = SecondaryEmerald,
    onSecondaryContainer = SoftMint,
    tertiary = RoyaleGold,
    onTertiary = DeepEmerald,
    background = DeepEmerald,
    onBackground = PureWhite,
    surface = SecondaryEmerald,
    onSurface = PureWhite,
    surfaceVariant = CardEmerald,
    onSurfaceVariant = SoftGrayText,
    error = CoralLoss,
    onError = DeepEmerald,
    outline = SoftMint.copy(alpha = 0.28f)
)

private val RoyaleLightScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = PureWhite,
    primaryContainer = LightMintCard,
    onPrimaryContainer = DeepForestText,
    secondary = ForestSecondary,
    onSecondary = PureWhite,
    secondaryContainer = LightMintCard,
    onSecondaryContainer = DeepForestText,
    tertiary = Color(0xFFD98200),
    onTertiary = PureWhite,
    background = LightMintBg,
    onBackground = DeepForestText,
    surface = LightMintSurface,
    onSurface = DeepForestText,
    surfaceVariant = LightMintCard,
    onSurfaceVariant = MutedForestText,
    error = Color(0xFFD63838),
    onError = PureWhite,
    outline = ForestPrimary.copy(alpha = 0.28f)
)

private val RoyaleShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun RoyaleTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkRoyalePalette else LightRoyalePalette
    val colorScheme = if (darkTheme) RoyaleDarkScheme else RoyaleLightScheme

    CompositionLocalProvider(LocalRoyalePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RoyaleTypography,
            shapes = RoyaleShapes,
            content = content
        )
    }
}

object RoyaleThemeTokens {
    val palette: RoyalePalette
        @Composable get() = LocalRoyalePalette.current
}
