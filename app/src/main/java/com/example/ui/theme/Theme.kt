package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.ThemeMode

fun contrastOnColor(background: Color): Color {
    return if (background.luminance() > 0.45f) InkPrimary else Color.White
}

@Immutable
data class LuxuryThemeStyle(
    val isDark: Boolean,
    val backdropBrush: Brush,
    val canvasBackground: Color,
    val cardBackground: Color,
    val cardSheenTop: Color,
    val cardSheenBottom: Color,
    val wellBackground: Color,
    val borderColor: Color,
    val dividerColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentPrimary: Color,
    val accentBright: Color,
    val accentSoftPill: Color,
    val auroraPrimary: Color,
    val auroraSecondary: Color,
    val auroraWarm: Color,
    val chartSecondary: Color,
    val chartSparkline: Color,
    val ringTrack: Color,
    val ringDotLit: Color,
    val statusSafe: Color,
    val statusWarning: Color,
    val statusDanger: Color,
    val dockBackground: Color,
    val dockTopHighlight: Color,
    val dockBorder: Color,
    val dockActiveTint: Color,
    val dockInactiveTint: Color,
    val cardShadowColor: Color
)

val LocalLuxuryTheme = staticCompositionLocalOf {
    createLuxuryThemeStyle(AppThemeMode.LIGHT_MODE)
}

fun resolveEffectiveThemeMode(
    appThemeMode: AppThemeMode,
    themeMode: ThemeMode? = null,
    isSystemDark: Boolean = false
): AppThemeMode = when (themeMode) {
    ThemeMode.SYSTEM -> if (isSystemDark) AppThemeMode.DARK_MODE else AppThemeMode.LIGHT_MODE
    ThemeMode.LIGHT -> AppThemeMode.LIGHT_MODE
    ThemeMode.DARK -> AppThemeMode.DARK_MODE
    null -> when (appThemeMode) {
        AppThemeMode.SYSTEM -> if (isSystemDark) AppThemeMode.DARK_MODE else AppThemeMode.LIGHT_MODE
        else -> appThemeMode
    }
}

fun createLuxuryThemeStyle(
    mode: AppThemeMode,
    isSystemDark: Boolean = false
): LuxuryThemeStyle {
    val useDark = when (mode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.DARK_MODE -> true
        AppThemeMode.LIGHT_MODE -> false
    }

    return if (!useDark) {
        LuxuryThemeStyle(
            isDark = false,
            backdropBrush = CloudBackdropBrush,
            canvasBackground = CloudCanvasTop,
            cardBackground = CloudCardWhite,
            cardSheenTop = CloudCardSheenTop,
            cardSheenBottom = CloudCardSheenBottom,
            wellBackground = CloudWellBg,
            borderColor = CloudBorder,
            dividerColor = CloudDivider,
            textPrimary = InkPrimary,
            textSecondary = InkSecondary,
            textTertiary = InkTertiary,
            accentPrimary = PeriwinkleBlue,
            accentBright = PeriwinkleBlueBright,
            accentSoftPill = PeriwinkleSoftPill,
            auroraPrimary = CloudAuroraPrimary,
            auroraSecondary = CloudAuroraSecondary,
            auroraWarm = CloudAuroraWarm,
            chartSecondary = AmberChartLine,
            chartSparkline = VioletSparkline,
            ringTrack = PeriwinkleRingTrack,
            ringDotLit = PeriwinkleRingDot,
            statusSafe = EmeraldHealthy,
            statusWarning = AmberWarning,
            statusDanger = CoralCritical,
            dockBackground = ObsidianDockLightBg,
            dockTopHighlight = ObsidianDockLightTop,
            dockBorder = ObsidianDockBorder,
            dockActiveTint = PeriwinkleBlueBright,
            dockInactiveTint = ObsidianDockInactive,
            cardShadowColor = Color(0x1C34498F)
        )
    } else {
        LuxuryThemeStyle(
            isDark = true,
            backdropBrush = NightBackdropBrush,
            canvasBackground = NightCanvasTop,
            cardBackground = NightCardSurface,
            cardSheenTop = NightCardSheenTop,
            cardSheenBottom = NightCardSheenBottom,
            wellBackground = NightWellBg,
            borderColor = NightBorder,
            dividerColor = NightDivider,
            textPrimary = NightTextPrimary,
            textSecondary = NightTextSecondary,
            textTertiary = NightTextTertiary,
            accentPrimary = NightPeriwinkle,
            accentBright = PeriwinkleBlueBright,
            accentSoftPill = NightPeriwinkleSoftPill,
            auroraPrimary = NightAuroraPrimary,
            auroraSecondary = NightAuroraSecondary,
            auroraWarm = NightAuroraWarm,
            chartSecondary = AmberChartLine,
            chartSparkline = Color(0xFF818CF8),
            ringTrack = NightRingTrack,
            ringDotLit = NightPeriwinkle,
            statusSafe = Color(0xFF34D399),
            statusWarning = Color(0xFFFBBF24),
            statusDanger = Color(0xFFF87171),
            dockBackground = ObsidianDockDarkBg,
            dockTopHighlight = ObsidianDockDarkTop,
            dockBorder = Color(0x36FFFFFF),
            dockActiveTint = NightPeriwinkle,
            dockInactiveTint = NightTextSecondary,
            cardShadowColor = Color(0x55000000)
        )
    }
}

fun createAppColorScheme(mode: AppThemeMode, isSystemDark: Boolean = false): ColorScheme {
    val style = createLuxuryThemeStyle(mode, isSystemDark)
    return if (!style.isDark) {
        lightColorScheme(
            primary = style.accentPrimary,
            onPrimary = Color.White,
            primaryContainer = style.accentSoftPill,
            onPrimaryContainer = style.accentPrimary,
            secondary = style.chartSecondary,
            onSecondary = InkPrimary,
            background = style.canvasBackground,
            onBackground = style.textPrimary,
            surface = style.cardBackground,
            onSurface = style.textPrimary,
            surfaceVariant = style.wellBackground,
            onSurfaceVariant = style.textSecondary,
            outline = style.borderColor,
            error = style.statusDanger,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = style.accentPrimary,
            onPrimary = Color.White,
            primaryContainer = style.accentSoftPill,
            onPrimaryContainer = Color.White,
            secondary = style.chartSecondary,
            onSecondary = InkPrimary,
            background = style.canvasBackground,
            onBackground = style.textPrimary,
            surface = style.cardBackground,
            onSurface = style.textPrimary,
            surfaceVariant = style.wellBackground,
            onSurfaceVariant = style.textSecondary,
            outline = style.borderColor,
            error = style.statusDanger,
            onError = Color.White
        )
    }
}

@Composable
fun DataPulseTheme(
    appThemeMode: AppThemeMode = AppThemeMode.LIGHT_MODE,
    themeMode: ThemeMode? = null,
    appLanguage: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val effectiveMode = resolveEffectiveThemeMode(appThemeMode, themeMode, isSystemDark)
    val colorScheme = createAppColorScheme(effectiveMode, isSystemDark)
    val luxuryStyle = createLuxuryThemeStyle(effectiveMode, isSystemDark)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                if (android.os.Build.VERSION.SDK_INT < 35) {
                    @Suppress("DEPRECATION")
                    window.statusBarColor = Color.Transparent.toArgb()
                    @Suppress("DEPRECATION")
                    window.navigationBarColor = Color.Transparent.toArgb()
                }
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !luxuryStyle.isDark
                insetsController.isAppearanceLightNavigationBars = !luxuryStyle.isDark
            }
        }
    }

    val dimensions = rememberAppDimensions()
    val layoutDirection = if (appLanguage == AppLanguage.ARABIC) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalLuxuryTheme provides luxuryStyle,
        LocalAppDimensions provides dimensions,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
