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
data class KlipKitaExtraColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassBorder: Color,
    val auroraTopLeft: Color,
    val auroraTopRight: Color,
    val auroraBottom: Color,
    val brandPink: Color,
    val brandCyan: Color,
    val brandBlue: Color,
    val brandViolet: Color,
    val brandEmerald: Color,
    val brandAmber: Color,
    val liveRed: Color,
    val verifiedBlue: Color,
    val mutedText: Color,
    val cardElevated: Color,
)

private val DarkExtraColors = KlipKitaExtraColors(
    isDark = true,
    glassSurface = DarkGlass,
    glassBorder = DarkGlassBorder,
    auroraTopLeft = Color(0x380077FF),
    auroraTopRight = Color(0x337C3AED),
    auroraBottom = Color(0x2400D2FF),
    brandPink = BrandPink,
    brandCyan = BrandCyan,
    brandBlue = BrandBlue,
    brandViolet = BrandViolet,
    brandEmerald = BrandEmerald,
    brandAmber = BrandAmber,
    liveRed = BrandLiveRed,
    verifiedBlue = BrandVerifiedBlue,
    mutedText = DarkOnSurfaceMuted,
    cardElevated = DarkSurfaceVariant,
)

private val LightExtraColors = KlipKitaExtraColors(
    isDark = false,
    glassSurface = LightGlass,
    glassBorder = LightGlassBorder,
    auroraTopLeft = Color(0x240077FF),
    auroraTopRight = Color(0x247C3AED),
    auroraBottom = Color(0x2000D2FF),
    brandPink = BrandPink,
    brandCyan = Color(0xFF0284C7),
    brandBlue = BrandBlue,
    brandViolet = BrandViolet,
    brandEmerald = Color(0xFF059669),
    brandAmber = Color(0xFFD97706),
    liveRed = BrandLiveRed,
    verifiedBlue = BrandVerifiedBlue,
    mutedText = LightOnSurfaceMuted,
    cardElevated = LightSurfaceVariant,
)

val LocalKlipKitaColors = staticCompositionLocalOf { DarkExtraColors }

private val KlipKitaDarkColorScheme = darkColorScheme(
    primary = BrandCyan,
    onPrimary = DarkBg,
    primaryContainer = PhoenixDeepBlue,
    onPrimaryContainer = PhoenixIce,
    secondary = BrandPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4C0519),
    onSecondaryContainer = Color(0xFFFFE4E6),
    tertiary = BrandViolet,
    onTertiary = Color.White,
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = Color(0xFF334155),
)

private val KlipKitaLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = BrandPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E6),
    onSecondaryContainer = Color(0xFF881337),
    tertiary = BrandViolet,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = Color(0xFFCBD5E1),
)

private val KlipKitaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KlipKitaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) KlipKitaDarkColorScheme else KlipKitaLightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalKlipKitaColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KlipKitaTypography,
            shapes = KlipKitaShapes,
            content = content,
        )
    }
}

object KlipKitaThemeTokens {
    val extra: KlipKitaExtraColors
        @Composable get() = LocalKlipKitaColors.current
}
