package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppQuotaPreferences
import com.example.data.DataPlanPreferences
import com.example.data.ThemePreferences
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppThemeMode
import com.example.model.DataForecastCalculator
import com.example.model.ForecastStatus
import com.example.model.FormatUtils
import com.example.model.ThemeMode
import com.example.ui.navigation.NavDestination
import com.example.ui.navigation.getDockLabel
import com.example.ui.navigation.getLabel
import com.example.ui.theme.contrastOnColor
import com.example.ui.theme.createAppColorScheme
import com.example.ui.theme.createLuxuryThemeStyle
import com.example.ui.theme.resolveEffectiveThemeMode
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
    assertEquals("الرتبة", AppStrings.navRank(AppLanguage.ARABIC))
    assertEquals("Rank", AppStrings.navRank(AppLanguage.ENGLISH))
    assertEquals("الرتبة الأولى", AppStrings.rankFirst(AppLanguage.ARABIC))
    assertEquals("1st Place", AppStrings.rankFirst(AppLanguage.ENGLISH))

    val itemA = com.example.model.AppUsageItem("pkg.a", "App A", mobileBytes = 500L, wifiBytes = 1500L)
    val itemB = com.example.model.AppUsageItem("pkg.b", "App B", mobileBytes = 3000L, wifiBytes = 200L)
    val itemC = com.example.model.AppUsageItem("pkg.c", "App C", mobileBytes = 100L, wifiBytes = 100L)

    val sorted = listOf(itemA, itemB, itemC).sortedByDescending { it.mobileBytes + it.wifiBytes }
    assertEquals("pkg.b", sorted[0].packageName)
    assertEquals(3200L, sorted[0].totalBytes)
    assertEquals("pkg.a", sorted[1].packageName)
    assertEquals(2000L, sorted[1].totalBytes)
    assertEquals("pkg.c", sorted[2].packageName)
    assertEquals(200L, sorted[2].totalBytes)
  }

  @Test
  fun `verify luxury theme engine and appearance modes`() {
    val modes = AppThemeMode.values()
    assertEquals(3, modes.size)
    assertTrue(modes.contains(AppThemeMode.SYSTEM))
    assertTrue(modes.contains(AppThemeMode.LIGHT_MODE))
    assertTrue(modes.contains(AppThemeMode.DARK_MODE))

    val light = AppThemeMode.LIGHT_MODE
    assertEquals(false, light.isDark)
    assertEquals("سحابي فاخر", light.getDisplayName(AppLanguage.ARABIC))
    assertEquals("Cloud Luxury", light.getDisplayName(AppLanguage.ENGLISH))

    val dark = AppThemeMode.DARK_MODE
    assertEquals(true, dark.isDark)
    assertEquals("أوبسيديان ليلي", dark.getDisplayName(AppLanguage.ARABIC))
    assertEquals("Obsidian Night", dark.getDisplayName(AppLanguage.ENGLISH))

    modes.forEach { mode ->
      val scheme = createAppColorScheme(mode)
      val style = createLuxuryThemeStyle(mode)
      assertEquals(mode.isDark, style.isDark)
      assertTrue(scheme.background.alpha > 0.9f)
      assertTrue(style.statusSafe.alpha > 0.9f)
      assertTrue(style.statusWarning.alpha > 0.9f)
      assertTrue(style.statusDanger.alpha > 0.9f)
    }

    assertEquals(
      AppThemeMode.DARK_MODE,
      resolveEffectiveThemeMode(AppThemeMode.LIGHT_MODE, ThemeMode.DARK)
    )
    assertEquals(
      AppThemeMode.LIGHT_MODE,
      resolveEffectiveThemeMode(AppThemeMode.DARK_MODE, ThemeMode.LIGHT)
    )

    val systemLightStyle = createLuxuryThemeStyle(AppThemeMode.SYSTEM, isSystemDark = false)
    assertEquals(false, systemLightStyle.isDark)
    val systemDarkStyle = createLuxuryThemeStyle(AppThemeMode.SYSTEM, isSystemDark = true)
    assertEquals(true, systemDarkStyle.isDark)

    // Contrast helper check
    val onBright = contrastOnColor(androidx.compose.ui.graphics.Color(0xFFEAEEFC))
    val onDark = contrastOnColor(androidx.compose.ui.graphics.Color(0xFF13161F))
    assertEquals(androidx.compose.ui.graphics.Color(0xFF141824), onBright)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFFFFFFF), onDark)

    // ThemePreferences persistence check
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = ThemePreferences(context)
    runBlocking {
      prefs.setThemeMode(AppThemeMode.DARK_MODE)
      assertEquals(AppThemeMode.DARK_MODE, prefs.themeModeFlow.first())
      prefs.setThemeMode(AppThemeMode.LIGHT_MODE)
      assertEquals(AppThemeMode.LIGHT_MODE, prefs.themeModeFlow.first())
    }
  }

  @Test
  fun `verify monthly data plan limit and edit cap strings`() {
    assertEquals("تعديل الحد", AppStrings.editCap(AppLanguage.ARABIC))
    assertEquals("Edit Cap", AppStrings.editCap(AppLanguage.ENGLISH))
    assertEquals("حد باقة البيانات الشهرية", AppStrings.planLimitSection(AppLanguage.ARABIC))
    assertEquals("MONTHLY DATA PLAN LIMIT", AppStrings.planLimitSection(AppLanguage.ENGLISH))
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

    assertEquals("Home", NavDestination.DASHBOARD.getDockLabel(AppLanguage.ENGLISH))
    assertEquals("Speed", NavDestination.SPEED.getDockLabel(AppLanguage.ENGLISH))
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
  fun `verify billing cycle days remaining clamps properly on days 29 to 31`() {
    val repoClass = com.example.data.NetworkStatsRepository

    // Feb 20 (non-leap 2025, 28 days), cycleStartDay = 31 -> reset Feb 28 -> 8 days remaining
    val feb20 = java.util.Calendar.getInstance().apply {
      set(2025, java.util.Calendar.FEBRUARY, 20, 12, 0, 0)
    }
    assertEquals(8, repoClass.calculateDaysRemainingInCycle(31, feb20))

    // Feb 28 (non-leap 2025, 28 days), cycleStartDay = 31 -> next reset Mar 31 -> 31 days remaining
    val feb28 = java.util.Calendar.getInstance().apply {
      set(2025, java.util.Calendar.FEBRUARY, 28, 12, 0, 0)
    }
    assertEquals(31, repoClass.calculateDaysRemainingInCycle(31, feb28))

    // Jan 31 (31 days), cycleStartDay = 31 -> next reset Feb 28 (2025) -> 28 days remaining
    val jan31 = java.util.Calendar.getInstance().apply {
      set(2025, java.util.Calendar.JANUARY, 31, 12, 0, 0)
    }
    assertEquals(28, repoClass.calculateDaysRemainingInCycle(31, jan31))

    // Apr 29 (30 days), cycleStartDay = 31 -> reset Apr 30 -> 1 day remaining
    val apr29 = java.util.Calendar.getInstance().apply {
      set(2025, java.util.Calendar.APRIL, 29, 12, 0, 0)
    }
    assertEquals(1, repoClass.calculateDaysRemainingInCycle(31, apr29))
  }
}
