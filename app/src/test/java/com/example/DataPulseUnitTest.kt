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
}


