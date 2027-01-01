package app.prism.store.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppThemeMode {
    LIGHT,   // Default: Crisp Alabaster & Obsidian
    DARK,    // Matte Charcoal & Platinum
    OLED,    // Pitch Black #000000 & Pure White
    SYSTEM
}

enum class GlassStyle {
    LIQUID_GLASS,
    FROSTED_GLASS
}

data class PrismExtendedColors(
    val canvasBackground: Color,
    val glassTint: Color,
    val glassBlurContainer: Color,
    val specularRimStart: Color,
    val specularRimEnd: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val pillButtonBg: Color,
    val pillButtonText: Color,
    val subtleDivider: Color
)

val LightPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFFF6F7F9),
    glassTint = Color(0xFFFFFFFF).copy(alpha = 0.65f),
    glassBlurContainer = Color(0xFFFFFFFF),
    specularRimStart = Color(0xFFFFFFFF),
    specularRimEnd = Color(0xFFD1D5DB).copy(alpha = 0.6f),
    primaryText = Color(0xFF0F1115),
    secondaryText = Color(0xFF5A606E),
    pillButtonBg = Color(0xFF111318),
    pillButtonText = Color(0xFFFFFFFF),
    subtleDivider = Color(0xFFE5E7EB)
)

val DarkPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF121316),
    glassTint = Color(0xFF1E2026).copy(alpha = 0.60f),
    glassBlurContainer = Color(0xFF181A20),
    specularRimStart = Color(0xFFFFFFFF).copy(alpha = 0.35f),
    specularRimEnd = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    primaryText = Color(0xFFF4F4F5),
    secondaryText = Color(0xFFA1A1AA),
    pillButtonBg = Color(0xFFF4F4F5),
    pillButtonText = Color(0xFF121316),
    subtleDivider = Color(0xFF27272A)
)

val OledPrismColors = PrismExtendedColors(
    canvasBackground = Color(0xFF000000),
    glassTint = Color(0xFF0D0D0F).copy(alpha = 0.65f),
    glassBlurContainer = Color(0xFF050505),
    specularRimStart = Color(0xFFFFFFFF).copy(alpha = 0.45f),
    specularRimEnd = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF9CA3AF),
    pillButtonBg = Color(0xFFFFFFFF),
    pillButtonText = Color(0xFF000000),
    subtleDivider = Color(0xFF1F1F23)
)

val LocalPrismColors = staticCompositionLocalOf { LightPrismColors }

@Composable
fun PrismStoreTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val resolvedMode = when (themeMode) {
        AppThemeMode.SYSTEM -> if (isSystemDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        else -> themeMode
    }

    val extendedColors = when (resolvedMode) {
        AppThemeMode.LIGHT -> LightPrismColors
        AppThemeMode.DARK -> DarkPrismColors
        AppThemeMode.OLED -> OledPrismColors
        AppThemeMode.SYSTEM -> LightPrismColors
    }

    val materialScheme = if (resolvedMode == AppThemeMode.LIGHT) {
        lightColorScheme(
            primary = extendedColors.pillButtonBg,
            onPrimary = extendedColors.pillButtonText,
            background = extendedColors.canvasBackground,
            surface = extendedColors.canvasBackground,
            onBackground = extendedColors.primaryText,
            onSurface = extendedColors.primaryText
        )
    } else {
        darkColorScheme(
            primary = extendedColors.pillButtonBg,
            onPrimary = extendedColors.pillButtonText,
            background = extendedColors.canvasBackground,
            surface = extendedColors.canvasBackground,
            onBackground = extendedColors.primaryText,
            onSurface = extendedColors.primaryText
        )
    }

    CompositionLocalProvider(LocalPrismColors provides extendedColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
