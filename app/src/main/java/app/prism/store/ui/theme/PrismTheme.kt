package app.prism.store.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeMode { LIGHT, DARK, OLED, SYSTEM }

val AppleFontFamily = FontFamily.SansSerif

val AppleTypography = Typography(
    displayLarge = TextStyle(fontFamily = AppleFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontFamily = AppleFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontFamily = AppleFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyMedium = TextStyle(fontFamily = AppleFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, letterSpacing = (-0.1).sp),
    labelMedium = TextStyle(fontFamily = AppleFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.sp)
)

data class PrismExtendedColors(
    val canvasBackground: Color,
    val secondaryGroupedBg: Color,
    val frostedSurface: Color,
    val frostedBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val appleBlue: Color,
    val getButtonPill: Color,
    val hairlineDivider: Color
)

val LightPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFFFFFFFF),
    secondaryGroupedBg = Color(0xFFF2F2F7),
    frostedSurface = Color(0xFFF7F7FA).copy(alpha = 0.94f),
    frostedBorder = Color(0xFFD1D1D6).copy(alpha = 0.8f),
    primaryText = Color(0xFF000000),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF007AFF),
    getButtonPill = Color(0xFFEEEEF0),
    hairlineDivider = Color(0xFFC6C6C8).copy(alpha = 0.55f)
)

val DarkPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF1C1C1E),
    secondaryGroupedBg = Color(0xFF2C2C2E),
    frostedSurface = Color(0xFF262629).copy(alpha = 0.94f),
    frostedBorder = Color(0xFFFFFFFF).copy(alpha = 0.14f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF0A84FF),
    getButtonPill = Color(0xFF2C2C2E),
    hairlineDivider = Color(0xFF38383A)
)

val OledPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF000000),
    secondaryGroupedBg = Color(0xFF141416),
    frostedSurface = Color(0xFF161618).copy(alpha = 0.95f),
    frostedBorder = Color(0xFFFFFFFF).copy(alpha = 0.16f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF0A84FF),
    getButtonPill = Color(0xFF1C1C1E),
    hairlineDivider = Color(0xFF272729)
)

val LocalPrismColors = staticCompositionLocalOf { LightPrismColors }

@Composable
fun PrismStoreTheme(themeMode: AppThemeMode = AppThemeMode.LIGHT, content: @Composable () -> Unit) {
    val sysDark = isSystemInDarkTheme()
    val resolved = when (themeMode) {
        AppThemeMode.SYSTEM -> if (sysDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        else -> themeMode
    }
    val ext = when (resolved) {
        AppThemeMode.LIGHT -> LightPrismColors
        AppThemeMode.DARK -> DarkPrismColors
        AppThemeMode.OLED -> OledPrismColors
        AppThemeMode.SYSTEM -> LightPrismColors
    }
    val scheme = if (resolved == AppThemeMode.LIGHT) {
        lightColorScheme(primary = ext.appleBlue, background = ext.canvasBackground, surface = ext.canvasBackground)
    } else {
        darkColorScheme(primary = ext.appleBlue, background = ext.canvasBackground, surface = ext.canvasBackground)
    }
    CompositionLocalProvider(LocalPrismColors provides ext) {
        MaterialTheme(colorScheme = scheme, typography = AppleTypography, content = content)
    }
}
