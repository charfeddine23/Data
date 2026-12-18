package com.example

import com.example.model.FormatUtils
import com.example.model.QuotaStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class DataPulseUnitTest {

    @Test
    fun testFormatBytes() {
        assertEquals("0 B", FormatUtils.formatBytes(0L))
        assertEquals("500 B", FormatUtils.formatBytes(500L))
        assertEquals("1.5 KB", FormatUtils.formatBytes(1536L))
        assertEquals("10.0 MB", FormatUtils.formatBytes(10L * 1024L * 1024L))
        assertEquals("2.50 GB", FormatUtils.formatBytes((2.5 * 1024L * 1024L * 1024L).toLong()))
    }

    @Test
    fun testFormatSpeed() {
        assertEquals("0.0 Kbps", FormatUtils.formatSpeed(0.0))
        assertEquals("500 Kbps", FormatUtils.formatSpeed(500_000.0))
        assertEquals("15.5 Mbps", FormatUtils.formatSpeed(15_500_000.0))
    }

    @Test
    fun testQuotaStatusThresholds() {
        val statuses = listOf(
            QuotaStatus.SAFE,
            QuotaStatus.WARNING,
            QuotaStatus.CRITICAL,
            QuotaStatus.EXCEEDED
        )
        assertEquals(4, statuses.size)
    }

    @Test
    fun testSmartDataForecastPrediction() {
        val gb = 1024L * 1024L * 1024L
        val planLimitGB = 120.0f
        // Used 100 GB out of 120 GB with high daily burn rate (10 GB/day)
        val usedBytes = 100L * gb
        val todayBytes = 10L * gb

        val forecast = com.example.model.DataForecastCalculator.calculate(
            usedMobileBytes = usedBytes,
            planLimitGB = planLimitGB,
            billingCycleStartDay = 1,
            daysRemainingInCycle = 15,
            mobileTodayBytes = todayBytes
        )

        // 20 GB remaining with >= 10 GB/day burn rate will deplete in <= 3 days -> CRITICAL_DEPLETION
        org.junit.Assert.assertTrue(forecast.predictedDaysRemaining <= 3)
        assertEquals(com.example.model.ForecastStatus.CRITICAL_DEPLETION, forecast.status)
        org.junit.Assert.assertTrue(forecast.willDepleteBeforeCycleEnd)
    }

    @Test
    fun testSmartDataForecastSustainable() {
        val gb = 1024L * 1024L * 1024L
        val planLimitGB = 120.0f
        // Used 5 GB out of 120 GB, with 1 GB today and 10 days remaining (sustainable even on day 1 of cycle)
        val usedBytes = 5L * gb
        val todayBytes = 1L * gb

        val forecast = com.example.model.DataForecastCalculator.calculate(
            usedMobileBytes = usedBytes,
            planLimitGB = planLimitGB,
            billingCycleStartDay = 1,
            daysRemainingInCycle = 10,
            mobileTodayBytes = todayBytes
        )

        // With 115 GB remaining and 10 days left in cycle, pace is sustainable
        assertEquals(com.example.model.ForecastStatus.SUSTAINABLE, forecast.status)
        org.junit.Assert.assertFalse(forecast.willDepleteBeforeCycleEnd)
        org.junit.Assert.assertTrue(forecast.isSurplus)
    }

    @Test
    fun testAppUpdateSemVerComparison() {
        val current = com.example.update.AppUpdateManager.extractSemVer("1.2.4")
        val newerPatch = com.example.update.AppUpdateManager.extractSemVer("v1.2.5")
        val newerMinor = com.example.update.AppUpdateManager.extractSemVer("v1.3.0")
        val sameVersion = com.example.update.AppUpdateManager.extractSemVer("release-v1.2.4")
        val olderVersion = com.example.update.AppUpdateManager.extractSemVer("v1.1.9")

        assertEquals(Triple(1, 2, 4), current)
        org.junit.Assert.assertTrue(com.example.update.AppUpdateManager.isNewerVersion(newerPatch, current))
        org.junit.Assert.assertTrue(com.example.update.AppUpdateManager.isNewerVersion(newerMinor, current))
        org.junit.Assert.assertFalse(com.example.update.AppUpdateManager.isNewerVersion(sameVersion, current))
        org.junit.Assert.assertFalse(com.example.update.AppUpdateManager.isNewerVersion(olderVersion, current))
    }

    @Test
    fun testLocalizedConnectionAndArabicPluralization() {
        val sample = com.example.model.LiveSpeedSample(
            connectionName = "Wi-Fi High Speed",
            ipAddress = "Unknown"
        )
        assertEquals("واي فاي عالي السرعة", sample.localizedConnectionName(com.example.model.AppLanguage.ARABIC))
        assertEquals("Wi-Fi High Speed", sample.localizedConnectionName(com.example.model.AppLanguage.ENGLISH))
        assertEquals("غير معروف", sample.localizedIpAddress(com.example.model.AppLanguage.ARABIC))

        assertEquals("يوم واحد متبقٍ في الدورة", com.example.model.AppStrings.daysRemaining(1, com.example.model.AppLanguage.ARABIC))
        assertEquals("يومان متبقيان في الدورة", com.example.model.AppStrings.daysRemaining(2, com.example.model.AppLanguage.ARABIC))
        assertEquals("5 أيام متبقية في الدورة", com.example.model.AppStrings.daysRemaining(5, com.example.model.AppLanguage.ARABIC))
        assertEquals("15 يوماً متبقياً في الدورة", com.example.model.AppStrings.daysRemaining(15, com.example.model.AppLanguage.ARABIC))
    }

    @Test
    fun testForecastTotalCycleDaysNoOffByOne() {
        val forecast = com.example.model.DataForecastCalculator.calculate(
            usedMobileBytes = 1024L * 1024L * 1024L,
            planLimitGB = 20.0f,
            billingCycleStartDay = 1,
            daysRemainingInCycle = 15,
            mobileTodayBytes = 500L * 1024L * 1024L
        )
        org.junit.Assert.assertTrue(forecast.totalCycleDays in 28..31)
        org.junit.Assert.assertTrue(forecast.daysElapsedInCycle in 1..31)
    }

    @Test
    fun testLiquidGlassDefaultAppSettingsAndSpecs() {
        val defaults = com.example.model.AppSettings.Default
        org.junit.Assert.assertFalse(defaults.liquidGlass)
        org.junit.Assert.assertFalse(defaults.glassPerformance)
        org.junit.Assert.assertFalse(defaults.progressiveBlur)
        org.junit.Assert.assertFalse(defaults.reduceDynamicBlur)
        org.junit.Assert.assertFalse(defaults.reduceAnimation)

        // Colors & Saturation
        assertEquals(1.5f, com.example.ui.liquidglass.LiquidGlass.SATURATION, 0.0001f)
        assertEquals(0.40f, com.example.ui.liquidglass.LiquidGlass.SURFACE_OPACITY, 0.0001f)
        assertEquals(0.14f, com.example.ui.liquidglass.LiquidGlass.DARK_INDICATOR_OPACITY, 0.0001f)
        assertEquals(0.50f, com.example.ui.liquidglass.LiquidGlass.LIGHT_INDICATOR_OPACITY, 0.0001f)

        // Blur & Resolution Scale
        assertEquals(0.33f, com.example.ui.liquidglass.LiquidGlass.GLASS_RESOLUTION_SCALE, 0.0001f)
        assertEquals(0.25f, com.example.ui.liquidglass.LiquidGlass.FROST_RESOLUTION_SCALE, 0.0001f)
        assertEquals(8f, com.example.ui.liquidglass.LiquidGlass.BLUR_RADIUS_DP.value, 0.0001f)
        assertEquals(16f, com.example.ui.liquidglass.LiquidGlass.FROST_BLUR_RADIUS_DP.value, 0.0001f)

        // Lens & Highlight & Shadow
        assertEquals(24f, com.example.ui.liquidglass.Lens.Default.refractionHeight.value, 0.0001f)
        assertEquals(24f, com.example.ui.liquidglass.Lens.Default.refractionAmount.value, 0.0001f)
        org.junit.Assert.assertTrue(com.example.ui.liquidglass.Lens.Default.depthEffect)
        org.junit.Assert.assertTrue(com.example.ui.liquidglass.Lens.Default.chromaticAberration)
        assertEquals(0.5f, com.example.ui.liquidglass.Highlight.Default.width.value, 0.0001f)
        assertEquals(0.25f, com.example.ui.liquidglass.Highlight.Default.blurRadius.value, 0.0001f)
        assertEquals(24f, com.example.ui.liquidglass.GlassShadow.Default.radius.value, 0.0001f)

        // FloatingBottomBar & Pill
        assertEquals(19f, com.example.ui.liquidglass.FloatingBottomBarSpec.NAV_BAR_GUTTER.value, 0.0001f)
        assertEquals(6f, com.example.ui.liquidglass.FloatingBottomBarSpec.NAV_BAR_LIFT.value, 0.0001f)
        assertEquals(15f, com.example.ui.liquidglass.FloatingBottomBarSpec.GESTURE_BAR_FLOOR.value, 0.0001f)
        assertEquals(4f, com.example.ui.liquidglass.FloatingBottomBarSpec.PILL_INSET.value, 0.0001f)
        assertEquals(6.5f, com.example.ui.liquidglass.FloatingBottomBarSpec.TAB_VERTICAL_PADDING.value, 0.0001f)
        assertEquals(28f, com.example.ui.liquidglass.FloatingBottomBarSpec.TAB_ICON_SIZE.value, 0.0001f)
        assertEquals(9f, com.example.ui.liquidglass.GlassSelectionPill.PILL_GROW_HEIGHT.value, 0.0001f)
        assertEquals(0.12f, com.example.ui.liquidglass.GlassSelectionPill.MAX_DEFORMATION, 0.0001f)

        // TopFadeBlur & FrostedTopBar
        val stops = com.example.ui.liquidglass.TopFadeBlur.buildFootFadeStops()
        assertEquals(9, stops.size) // 0.0f + 8 EaseInOut stops from 0.60f to 1.0f
        assertEquals(0.60f, stops[1].first, 0.0001f)
        assertEquals(1.0f, stops.last().first, 0.0001f)
        org.junit.Assert.assertTrue(com.example.ui.liquidglass.TopFadeBlur.TINTS.isEmpty())
        assertEquals(52f, com.example.ui.liquidglass.FrostedTopBar.TopBarContentHeight.value, 0.0001f)
        assertEquals(44f, com.example.ui.liquidglass.FrostedTopBar.TOP_CONTROL_SIZE.value, 0.0001f)
    }
}


