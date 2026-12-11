package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppQuotaPreferences
import com.example.data.DataPlanPreferences
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.DataForecastCalculator
import com.example.model.ForecastStatus
import com.example.model.FormatUtils
import com.example.ui.navigation.NavDestination
import com.example.ui.navigation.getLabel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("HyperNet", appName)
  }

  @Test
  fun `verify byte formatting utility`() {
    assertEquals("0 B", FormatUtils.formatBytes(0L))
    assertEquals("1.0 KB", FormatUtils.formatBytes(1024L))
    assertEquals("1.0 MB", FormatUtils.formatBytes(1024L * 1024L))
    assertEquals("1.00 GB", FormatUtils.formatBytes(1024L * 1024L * 1024L))
  }

  @Test
  fun `verify exhausted forecast deficit and localized daily rate formatting`() {
    val gb = 1024L * 1024L * 1024L
    val forecast = DataForecastCalculator.calculate(
      usedMobileBytes = 15L * gb,
      planLimitGB = 10.0f,
      billingCycleStartDay = 1,
      daysRemainingInCycle = 10,
      mobileTodayBytes = 2L * gb
    )

    assertEquals(ForecastStatus.EXHAUSTED, forecast.status)
    assertTrue(forecast.projectedSurplusDeficitBytes < 0L)
    assertTrue(!forecast.isSurplus)
    assertTrue(forecast.dailyBurnRateFormatted(AppLanguage.ARABIC).endsWith("/ يوم"))
    assertTrue(forecast.dailyBurnRateFormatted(AppLanguage.ENGLISH).endsWith("/ day"))
    assertTrue(forecast.recommendedSafeDailyFormatted(AppLanguage.ARABIC).endsWith("/ يوم"))
    assertTrue(forecast.recommendedSafeDailyFormatted(AppLanguage.ENGLISH).endsWith("/ day"))
  }

  @Test
  fun `verify rank localization and combined data calculation`() {
    // 1. Strings localization
    assertEquals("الرتبة", com.example.model.AppStrings.navRank(com.example.model.AppLanguage.ARABIC))
    assertEquals("Rank", com.example.model.AppStrings.navRank(com.example.model.AppLanguage.ENGLISH))
    assertEquals("الرتبة الأولى", com.example.model.AppStrings.rankFirst(com.example.model.AppLanguage.ARABIC))
    assertEquals("1st Place", com.example.model.AppStrings.rankFirst(com.example.model.AppLanguage.ENGLISH))

    // 2. Combined Wi-Fi and Cellular sorting
    val itemA = com.example.model.AppUsageItem("pkg.a", "App A", mobileBytes = 500L, wifiBytes = 1500L) // 2000 total
    val itemB = com.example.model.AppUsageItem("pkg.b", "App B", mobileBytes = 3000L, wifiBytes = 200L) // 3200 total
    val itemC = com.example.model.AppUsageItem("pkg.c", "App C", mobileBytes = 100L, wifiBytes = 100L) // 200 total

    val list = listOf(itemA, itemB, itemC)
    val sorted = list.sortedByDescending { it.mobileBytes + it.wifiBytes }

    assertEquals("pkg.b", sorted[0].packageName)
    assertEquals(3200L, sorted[0].totalBytes)
    assertEquals("pkg.a", sorted[1].packageName)
    assertEquals(2000L, sorted[1].totalBytes)
    assertEquals("pkg.c", sorted[2].packageName)
    assertEquals(200L, sorted[2].totalBytes)
  }

  @Test
  fun `verify multi theme engine and light mode configuration`() {
    // 1. Verify all 67 theme modes (7 core + 60 curated Developer & Liquid Glass themes)
    val modes = com.example.model.AppThemeMode.values()
    assertEquals(67, modes.size)
    assertEquals(60, modes.count { it.category != com.example.model.ThemeCategory.CORE })
    assertTrue(modes.contains(com.example.model.AppThemeMode.SYSTEM))
    assertTrue(modes.contains(com.example.model.AppThemeMode.LIGHT_MODE))
    assertTrue(modes.contains(com.example.model.AppThemeMode.NEUMORPHISM))
    assertTrue(modes.contains(com.example.model.AppThemeMode.NEUMORPHISM_DARK))
    assertTrue(modes.contains(com.example.model.AppThemeMode.LIQUID_GLASS_DEFAULT))
    assertTrue(modes.contains(com.example.model.AppThemeMode.LIQUID_NEON_CYAN))
    assertTrue(modes.contains(com.example.model.AppThemeMode.AMOLED_PITCH_BLACK))

    // Spot-check curated 60 themes across categories
    assertTrue(modes.contains(com.example.model.AppThemeMode.MONOKAI))
    assertTrue(modes.contains(com.example.model.AppThemeMode.DRACULA))
    assertTrue(modes.contains(com.example.model.AppThemeMode.CATPPUCCIN_MOCHA))
    assertTrue(modes.contains(com.example.model.AppThemeMode.TOKYO_NIGHT))
    assertTrue(modes.contains(com.example.model.AppThemeMode.FROSTED_ARCTIC_GLASS))
    assertTrue(modes.contains(com.example.model.AppThemeMode.BIOLUMINESCENT_GLASS))

    // 2. Verify Pearl Glass Light Mode properties
    val light = com.example.model.AppThemeMode.LIGHT_MODE
    assertEquals(false, light.isDark)
    assertEquals("لؤلؤي بلاتيني", light.getDisplayName(com.example.model.AppLanguage.ARABIC))
    assertEquals("Pearl Glass", light.getDisplayName(com.example.model.AppLanguage.ENGLISH))

    // 3. Verify Light & Dark Neumorphism properties & color tokens
    val neuroLight = com.example.model.AppThemeMode.NEUMORPHISM
    assertEquals(false, neuroLight.isDark)
    assertEquals("نيومورفيزم نهاري", neuroLight.getDisplayName(com.example.model.AppLanguage.ARABIC))
    assertEquals("Neumorphism Light", neuroLight.getDisplayName(com.example.model.AppLanguage.ENGLISH))

    val neuroDark = com.example.model.AppThemeMode.NEUMORPHISM_DARK
    assertEquals(true, neuroDark.isDark)
    assertEquals("نيومورفيزم ليلي", neuroDark.getDisplayName(com.example.model.AppLanguage.ARABIC))
    assertEquals("Neumorphism Dark", neuroDark.getDisplayName(com.example.model.AppLanguage.ENGLISH))

    val neuroStyle = com.example.ui.theme.createLiquidGlassStyle(com.example.model.AppThemeMode.NEUMORPHISM)
    assertEquals(false, neuroStyle.isDark)
    assertEquals(true, neuroStyle.isNeumorphic)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFEEF2F6), neuroStyle.surfaceColor)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFFFFFFF), neuroStyle.neumorphicHighlight)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFD1D9E6), neuroStyle.neumorphicShadow)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF1E293B), neuroStyle.textPrimary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF64748B), neuroStyle.textSecondary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF2563EB), neuroStyle.accentPrimary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF10B981), neuroStyle.accentSecondary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFEF4444), com.example.ui.theme.NeumorphicColors.AccentRed)

    val neuroDarkStyle = com.example.ui.theme.createLiquidGlassStyle(com.example.model.AppThemeMode.NEUMORPHISM_DARK)
    assertEquals(true, neuroDarkStyle.isDark)
    assertEquals(true, neuroDarkStyle.isNeumorphic)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF1E232B), neuroDarkStyle.surfaceColor)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF2D3542), neuroDarkStyle.neumorphicHighlight)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF0E1116), neuroDarkStyle.neumorphicShadow)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFF1F5F9), neuroDarkStyle.textPrimary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF3B82F6), neuroDarkStyle.accentPrimary)

    // 4. Verify all 67 themes build cleanly into ColorScheme & LiquidGlassStyle
    modes.forEach { mode ->
      val scheme = com.example.ui.theme.createAppColorScheme(mode)
      val style = com.example.ui.theme.createLiquidGlassStyle(mode)
      assertEquals(mode.isDark, style.isDark)
      assertTrue(scheme.background.alpha > 0.9f)
    }

    // 5. Verify Light/Dark Mode separation & pairing resolution
    assertEquals(
      com.example.model.AppThemeMode.NEUMORPHISM_DARK,
      com.example.ui.theme.resolveEffectiveThemeMode(com.example.model.AppThemeMode.NEUMORPHISM, com.example.model.ThemeMode.DARK)
    )
    assertEquals(
      com.example.model.AppThemeMode.NEUMORPHISM,
      com.example.ui.theme.resolveEffectiveThemeMode(com.example.model.AppThemeMode.NEUMORPHISM_DARK, com.example.model.ThemeMode.LIGHT)
    )
    assertEquals(
      com.example.model.AppThemeMode.DRACULA,
      com.example.ui.theme.resolveEffectiveThemeMode(com.example.model.AppThemeMode.DRACULA, com.example.model.ThemeMode.DARK)
    )
    assertEquals(
      com.example.model.AppThemeMode.SOLARIZED_LIGHT,
      com.example.ui.theme.resolveEffectiveThemeMode(com.example.model.AppThemeMode.SOLARIZED_DARK, com.example.model.ThemeMode.LIGHT)
    )

    // 6. Verify SYSTEM theme mode dynamic resolution
    val systemLightStyle = com.example.ui.theme.createLiquidGlassStyle(com.example.model.AppThemeMode.SYSTEM, isSystemDark = false)
    assertEquals(false, systemLightStyle.isDark)
    val systemDarkStyle = com.example.ui.theme.createLiquidGlassStyle(com.example.model.AppThemeMode.SYSTEM, isSystemDark = true)
    assertEquals(true, systemDarkStyle.isDark)

    // 7. Verify Localized Strings
    assertEquals("Multi-Theme Engine", com.example.model.AppStrings.multiThemeEngineSection(com.example.model.AppLanguage.ENGLISH))
    assertTrue(com.example.model.AppStrings.multiThemeEngineSection(com.example.model.AppLanguage.ARABIC).contains("Multi-Theme Engine"))
  }

  @Test
  fun `verify monthly data plan limit and edit cap strings`() {
    assertEquals("تعديل الحد", com.example.model.AppStrings.editCap(com.example.model.AppLanguage.ARABIC))
    assertEquals("Edit Cap", com.example.model.AppStrings.editCap(com.example.model.AppLanguage.ENGLISH))
    assertEquals("حد باقة البيانات الشهرية", com.example.model.AppStrings.planLimitSection(com.example.model.AppLanguage.ARABIC))
    assertEquals("MONTHLY DATA PLAN LIMIT", com.example.model.AppStrings.planLimitSection(com.example.model.AppLanguage.ENGLISH))
  }

  @Test
  fun `verify navigation destinations without dns in arabic and english`() {
    val destinations = NavDestination.values()
    assertEquals(6, destinations.size)
    assertTrue(destinations.none { it.name == "DNS" })

    assertEquals("النبض", NavDestination.DASHBOARD.getLabel(AppLanguage.ARABIC))
    assertEquals("Pulse", NavDestination.DASHBOARD.getLabel(AppLanguage.ENGLISH))
    assertEquals("الاستهلاك", NavDestination.USAGE.getLabel(AppLanguage.ARABIC))
    assertEquals("Usage", NavDestination.USAGE.getLabel(AppLanguage.ENGLISH))
    assertEquals("عداد السرعة", NavDestination.SPEED.getLabel(AppLanguage.ARABIC))
    assertEquals("Speed Meter", NavDestination.SPEED.getLabel(AppLanguage.ENGLISH))
    assertEquals("التحليل الذكي", NavDestination.FORECAST.getLabel(AppLanguage.ARABIC))
    assertEquals("Smart Forecast", NavDestination.FORECAST.getLabel(AppLanguage.ENGLISH))
    assertEquals("الإعدادات", NavDestination.SETTINGS.getLabel(AppLanguage.ARABIC))
    assertEquals("Settings", NavDestination.SETTINGS.getLabel(AppLanguage.ENGLISH))
    assertEquals("الرتبة", NavDestination.RANK.getLabel(AppLanguage.ARABIC))
    assertEquals("Rank", NavDestination.RANK.getLabel(AppLanguage.ENGLISH))
  }

  @Test
  fun `verify per sim threshold isolation and sanitized custom app quota lookup`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val planPrefs = DataPlanPreferences(context)
    planPrefs.setLastNotifiedThreshold(0, 80)
    planPrefs.setLastNotifiedThreshold(1, 95)
    assertEquals(80, planPrefs.getLastNotifiedThreshold(0))
    assertEquals(95, planPrefs.getLastNotifiedThreshold(1))

    val appQuotaPrefs = AppQuotaPreferences(context)
    runBlocking {
      appQuotaPrefs.saveAppCustomLimit("com.example.video", 4.5f, alertEnabled = false)
      val limitsMap = appQuotaPrefs.allCustomLimitsFlow.first()
      val config = limitsMap["com.example.video".replace('.', '_')]
      assertTrue(config != null)
      assertEquals(4.5f, config!!.dailyLimitGB, 0.01f)
      assertEquals(false, config.alertEnabled)
    }
  }

  @Test
  fun `verify ios liquid glass toggle and contrast tokens across all 67 themes`() {
    // 1. contrastOnColor produces dark ink on bright accents and white on deep accents
    val onBrightCyan = com.example.ui.theme.contrastOnColor(androidx.compose.ui.graphics.Color(0xFF00E5FF))
    val onDeepBlue = com.example.ui.theme.contrastOnColor(androidx.compose.ui.graphics.Color(0xFF2563EB))
    assertEquals(androidx.compose.ui.graphics.Color(0xFF0A1018), onBrightCyan)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFFFFFFF), onDeepBlue)

    // 2. Verify iosLiquidGlassEnabled propagates cleanly across all 67 themes
    com.example.model.AppThemeMode.values().forEach { mode ->
      val enabledStyle = com.example.ui.theme.createLiquidGlassStyle(mode, iosLiquidGlassEnabled = true)
      val disabledStyle = com.example.ui.theme.createLiquidGlassStyle(mode, iosLiquidGlassEnabled = false)

      assertEquals(true, enabledStyle.iosLiquidGlassEnabled)
      assertEquals(false, disabledStyle.iosLiquidGlassEnabled)
      assertTrue(enabledStyle.statusSafe.alpha > 0.9f)
      assertTrue(enabledStyle.statusWarning.alpha > 0.9f)
      assertTrue(enabledStyle.statusDanger.alpha > 0.9f)
      assertTrue(enabledStyle.progressTrackBg.alpha > 0.05f)
      assertEquals(com.example.ui.theme.contrastOnColor(enabledStyle.accentPrimary), enabledStyle.onAccentPrimary)
      assertEquals(com.example.ui.theme.contrastOnColor(enabledStyle.accentSecondary), enabledStyle.onAccentSecondary)
    }

    // 3. Verify ThemePreferences persists iOS Liquid Glass toggle (default true -> false -> true)
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.ThemePreferences(context)
    runBlocking {
      val initial = prefs.iosLiquidGlassEnabledFlow.first()
      assertEquals(true, initial)
      prefs.setIosLiquidGlassEnabled(false)
      assertEquals(false, prefs.iosLiquidGlassEnabledFlow.first())
      prefs.setIosLiquidGlassEnabled(true)
      assertEquals(true, prefs.iosLiquidGlassEnabledFlow.first())
    }
  }
}
