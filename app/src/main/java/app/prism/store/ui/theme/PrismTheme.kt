package app.prism.store.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

enum class AppThemeMode { LIGHT, DARK, OLED, SYSTEM }
enum class GlassStyle { LIQUID_GLASS, FROSTED_GLASS }

data class PrismExtendedColors(
    val canvasBackground: Color,
    val secondaryGroupedBg: Color,
    val glassSurface: Color,
    val glassLensTint: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val appleBlue: Color,
    val getButtonLightPill: Color,
    val hairlineDivider: Color
)

val LightPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFFFFFFFF),
    secondaryGroupedBg = Color(0xFFF2F2F7),
    glassSurface = Color(0xFFFFFFFF).copy(alpha = 0.75f),
    glassLensTint = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    glassBorderTop = Color(0xFFFFFFFF),
    glassBorderBottom = Color(0xFF000000).copy(alpha = 0.12f),
    primaryText = Color(0xFF000000),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF007AFF),
    getButtonLightPill = Color(0xFFEEEEF0),
    hairlineDivider = Color(0xFFC6C6C8).copy(alpha = 0.55f)
)

val DarkPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF1C1C1E),
    secondaryGroupedBg = Color(0xFF2C2C2E),
    glassSurface = Color(0xFF2C2C2E).copy(alpha = 0.75f),
    glassLensTint = Color(0xFF3A3A3C).copy(alpha = 0.88f),
    glassBorderTop = Color(0xFFFFFFFF).copy(alpha = 0.32f),
    glassBorderBottom = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF0A84FF),
    getButtonLightPill = Color(0xFF2C2C2E),
    hairlineDivider = Color(0xFF38383A)
)

val OledPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF000000),
    secondaryGroupedBg = Color(0xFF141416),
    glassSurface = Color(0xFF18181B).copy(alpha = 0.78f),
    glassLensTint = Color(0xFF27272A).copy(alpha = 0.90f),
    glassBorderTop = Color(0xFFFFFFFF).copy(alpha = 0.38f),
    glassBorderBottom = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF0A84FF),
    getButtonLightPill = Color(0xFF1C1C1E),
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
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
