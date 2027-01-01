package app.prism.store.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppThemeMode { LIGHT, DARK, OLED, SYSTEM }
enum class GlassStyle { LIQUID_GLASS, FROSTED_GLASS }

val AppleStoreBlue = Color(0xFF007AFF)

data class PrismExtendedColors(
    val canvasBackground: Color,
    val secondaryGroupedBg: Color,
    val glassSurface: Color,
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
    glassSurface = Color(0xFFF8F8FA).copy(alpha = 0.82f),
    glassBorderTop = Color(0xFFFFFFFF),
    glassBorderBottom = Color(0xFFD1D1D6).copy(alpha = 0.7f),
    primaryText = Color(0xFF000000),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF007AFF),
    getButtonLightPill = Color(0xFFF2F2F7),
    hairlineDivider = Color(0xFFE5E5EA)
)

val DarkPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF1C1C1E),
    secondaryGroupedBg = Color(0xFF2C2C2E),
    glassSurface = Color(0xFF252528).copy(alpha = 0.82f),
    glassBorderTop = Color(0xFFFFFFFF).copy(alpha = 0.28f),
    glassBorderBottom = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF0A84FF),
    getButtonLightPill = Color(0xFF2C2C2E),
    hairlineDivider = Color(0xFF38383A)
)

val OledPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF000000),
    secondaryGroupedBg = Color(0xFF121214),
    glassSurface = Color(0xFF141416).copy(alpha = 0.85f),
    glassBorderTop = Color(0xFFFFFFFF).copy(alpha = 0.35f),
    glassBorderBottom = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    appleBlue = Color(0xFF0A84FF),
    getButtonLightPill = Color(0xFF1C1C1E),
    hairlineDivider = Color(0xFF242426)
)

val LocalPrismColors = staticCompositionLocalOf { LightPrismColors }

@Composable
fun PrismStoreTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isSysDark = isSystemInDarkTheme()
    val resolved = when (themeMode) {
        AppThemeMode.SYSTEM -> if (isSysDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        else -> themeMode
    }
    val ext = when (resolved) {
        AppThemeMode.LIGHT -> LightPrismColors
        AppThemeMode.DARK -> DarkPrismColors
        AppThemeMode.OLED -> OledPrismColors
        AppThemeMode.SYSTEM -> LightPrismColors
    }
    val scheme = if (resolved == AppThemeMode.LIGHT) {
        lightColorScheme(primary = ext.appleBlue, background = ext.canvasBackground, surface = ext.canvasBackground, onBackground = ext.primaryText, onSurface = ext.primaryText)
    } else {
        darkColorScheme(primary = ext.appleBlue, background = ext.canvasBackground, surface = ext.canvasBackground, onBackground = ext.primaryText, onSurface = ext.primaryText)
    }
    CompositionLocalProvider(LocalPrismColors provides ext) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
