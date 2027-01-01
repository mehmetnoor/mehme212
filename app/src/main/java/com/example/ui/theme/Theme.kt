package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class MeeqatExtendedColors(
    val gold: Color,
    val goldSoft: Color,
    val goldSubtleBorder: Color,
    val teal: Color,
    val cardGlass: Color,
    val cardElevated: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val aligned: Color,
    val sunriseAccent: Color,
    val sunsetAccent: Color,
    val rainAccent: Color,
    val isDark: Boolean
)

private val DarkExtendedColors = MeeqatExtendedColors(
    gold = AntiqueGold,
    goldSoft = BrightGold,
    goldSubtleBorder = SubtleBorderDark,
    teal = LuminousTeal,
    cardGlass = SurfaceGlassDark,
    cardElevated = SurfaceElevatedDark,
    hairline = HairlineDark,
    textPrimary = WarmParchment,
    textSecondary = MistSecondary,
    aligned = AlignedEmerald,
    sunriseAccent = SunriseAmber,
    sunsetAccent = SunsetCoral,
    rainAccent = RainSkyBlue,
    isDark = true
)

private val LightExtendedColors = MeeqatExtendedColors(
    gold = BurnishedGold,
    goldSoft = GoldContainerLight,
    goldSubtleBorder = SubtleBorderLight,
    teal = TealAccentLight,
    cardGlass = Color(0xEBFFFFFF),
    cardElevated = SoftSandCard,
    hairline = Color(0x18162426),
    textPrimary = InkCharcoal,
    textSecondary = SlateMutedLight,
    aligned = Color(0xFF149E5A),
    sunriseAccent = Color(0xFFD67E1E),
    sunsetAccent = Color(0xFFC8523B),
    rainAccent = Color(0xFF2B79BF),
    isDark = false
)

val LocalMeeqatColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = MidnightVoid,
    primaryContainer = Color(0xFF3A2F18),
    onPrimaryContainer = BrightGold,
    secondary = LuminousTeal,
    onSecondary = MidnightVoid,
    secondaryContainer = Color(0xFF153A3C),
    onSecondaryContainer = SoftCyan,
    tertiary = SunriseAmber,
    onTertiary = MidnightVoid,
    background = ObsidianEmerald,
    onBackground = WarmParchment,
    surface = DeepSlateTeal,
    onSurface = WarmParchment,
    surfaceVariant = SurfaceElevatedDark,
    onSurfaceVariant = MistSecondary,
    outline = SubtleBorderDark,
    outlineVariant = HairlineDark,
    error = ErrorCoral,
    onError = MidnightVoid
)

private val LightColorScheme = lightColorScheme(
    primary = AndalusianEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2EBE6),
    onPrimaryContainer = DeepPine,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF4A3106),
    tertiary = TealAccentLight,
    onTertiary = Color.White,
    background = AlabasterCanvas,
    onBackground = InkCharcoal,
    surface = WarmCreamSurface,
    onSurface = InkCharcoal,
    surfaceVariant = SoftSandCard,
    onSurfaceVariant = SlateMutedLight,
    outline = SubtleBorderLight,
    outlineVariant = Color(0x18162426),
    error = Color(0xFFC13B41),
    onError = Color.White
)

private val MeeqatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

object MeeqatTheme {
    val colors: MeeqatExtendedColors
        @Composable get() = LocalMeeqatColors.current
}

@Composable
fun MeeqatAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalMeeqatColors provides extendedColors,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MeeqatTypography,
            shapes = MeeqatShapes,
            content = content
        )
    }
}
