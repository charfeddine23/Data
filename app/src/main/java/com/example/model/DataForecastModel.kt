package com.example.model

import java.util.Calendar

enum class ForecastStatus {
    CRITICAL_DEPLETION,  // Depletes in <= 3 days or already exhausted
    EARLY_DEPLETION,     // Depletes before the billing cycle ends (> 3 days)
    SUSTAINABLE,         // Data will comfortably last through the billing cycle
    EXHAUSTED            // Quota already at or above 100%
}

data class SmartDataForecast(
    val dailyBurnRateBytes: Long = 0L,
    val predictedDaysRemaining: Int = 0,
    val daysRemainingInCycle: Int = 30,
    val daysElapsedInCycle: Int = 1,
    val totalCycleDays: Int = 30,
    val recommendedSafeDailyBytes: Long = 0L,
    val burnRateVelocityRatio: Float = 1.0f,
    val willDepleteBeforeCycleEnd: Boolean = false,
    val projectedEndOfCycleUsageBytes: Long = 0L,
    val projectedSurplusDeficitBytes: Long = 0L,
    val status: ForecastStatus = ForecastStatus.SUSTAINABLE,
    val planLimitBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val planLimitGB: Float = 10.0f
) {
    val dailyBurnRateFormatted: String
        get() = "${FormatUtils.formatBytes(dailyBurnRateBytes)} / day"

    fun dailyBurnRateFormatted(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) "${FormatUtils.formatBytes(dailyBurnRateBytes)} / يوم"
        else "${FormatUtils.formatBytes(dailyBurnRateBytes)} / day"

    val recommendedSafeDailyFormatted: String
        get() = "${FormatUtils.formatBytes(recommendedSafeDailyBytes)} / day"

    fun recommendedSafeDailyFormatted(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) "${FormatUtils.formatBytes(recommendedSafeDailyBytes)} / يوم"
        else "${FormatUtils.formatBytes(recommendedSafeDailyBytes)} / day"

    val isSurplus: Boolean
        get() = projectedSurplusDeficitBytes >= 0L

    val cycleProgressPercent: Float
        get() = (daysElapsedInCycle.toFloat() / totalCycleDays.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
}

object DataForecastCalculator {

    /**
     * Calculates the smart forecasting metrics based on historical consumption,
     * days elapsed in billing cycle, remaining data cap, and current burn rate.
     */
    fun calculate(
        usedMobileBytes: Long,
        planLimitGB: Float,
        billingCycleStartDay: Int,
        daysRemainingInCycle: Int,
        mobileTodayBytes: Long
    ): SmartDataForecast {
        val planLimitBytes = (planLimitGB * 1024L * 1024L * 1024L).toLong()
        val remainingBytes = (planLimitBytes - usedMobileBytes).coerceAtLeast(0L)

        // Calculate days elapsed in current cycle (1-indexed inclusive of today)
        val now = System.currentTimeMillis()
        val cycleStartMs = getStartOfBillingCycle(billingCycleStartDay)
        val elapsedMillis = (now - cycleStartMs).coerceAtLeast(0L)
        val completedDaysBeforeToday = (elapsedMillis / (1000L * 60 * 60 * 24)).toInt().coerceIn(0, 30)
        val daysElapsed = (completedDaysBeforeToday + 1).coerceIn(1, 31)
        val totalCycleDays = (completedDaysBeforeToday + daysRemainingInCycle).coerceIn(daysElapsed, 31)

        // Calculate cycle daily average and blend today's spike without allowing 1 spike to skew the whole month
        val cycleDailyAverage = if (usedMobileBytes > 0L) usedMobileBytes / daysElapsed else 0L
        val burnRate = when {
            daysElapsed <= 1 -> maxOf(cycleDailyAverage, mobileTodayBytes)
            mobileTodayBytes > cycleDailyAverage -> ((cycleDailyAverage * 0.65) + (mobileTodayBytes * 0.35)).toLong()
            else -> cycleDailyAverage
        }.coerceAtLeast(0L)

        // Safe daily runway calculation
        val safeDailyBytes = if (daysRemainingInCycle > 0) {
            remainingBytes / daysRemainingInCycle
        } else {
            0L
        }

        val velocityRatio = if (safeDailyBytes > 0L && burnRate > 0L) {
            (burnRate.toFloat() / safeDailyBytes.toFloat()).coerceIn(0.1f, 10f)
        } else {
            1.0f
        }

        // Check if already exhausted
        if (planLimitBytes > 0L && usedMobileBytes >= planLimitBytes) {
            val projectedTotal = usedMobileBytes + (burnRate * daysRemainingInCycle.coerceAtLeast(0))
            return SmartDataForecast(
                dailyBurnRateBytes = burnRate,
                predictedDaysRemaining = 0,
                daysRemainingInCycle = daysRemainingInCycle,
                daysElapsedInCycle = daysElapsed,
                totalCycleDays = totalCycleDays,
                recommendedSafeDailyBytes = 0L,
                burnRateVelocityRatio = 9.9f,
                willDepleteBeforeCycleEnd = true,
                projectedEndOfCycleUsageBytes = projectedTotal,
                projectedSurplusDeficitBytes = planLimitBytes - projectedTotal,
                status = ForecastStatus.EXHAUSTED,
                planLimitBytes = planLimitBytes,
                usedBytes = usedMobileBytes,
                planLimitGB = planLimitGB
            )
        }

        // Predict days remaining until exhaustion
        val predictedDays = if (burnRate > 0L) {
            (remainingBytes.toDouble() / burnRate.toDouble()).toInt().coerceAtLeast(0)
        } else {
            daysRemainingInCycle.coerceAtLeast(1)
        }

        val willDepleteEarly = (burnRate > 0L) && (predictedDays < daysRemainingInCycle)

        val status = when {
            burnRate <= 0L -> ForecastStatus.SUSTAINABLE
            predictedDays <= 3 -> ForecastStatus.CRITICAL_DEPLETION
            willDepleteEarly -> ForecastStatus.EARLY_DEPLETION
            else -> ForecastStatus.SUSTAINABLE
        }

        val projectedTotal = usedMobileBytes + (burnRate * daysRemainingInCycle.coerceAtLeast(0))
        val surplusDeficit = planLimitBytes - projectedTotal

        return SmartDataForecast(
            dailyBurnRateBytes = burnRate,
            predictedDaysRemaining = predictedDays,
            daysRemainingInCycle = daysRemainingInCycle,
            daysElapsedInCycle = daysElapsed,
            totalCycleDays = totalCycleDays,
            recommendedSafeDailyBytes = safeDailyBytes,
            burnRateVelocityRatio = velocityRatio,
            willDepleteBeforeCycleEnd = willDepleteEarly,
            projectedEndOfCycleUsageBytes = projectedTotal,
            projectedSurplusDeficitBytes = surplusDeficit,
            status = status,
            planLimitBytes = planLimitBytes,
            usedBytes = usedMobileBytes,
            planLimitGB = planLimitGB
        )
    }

    private fun getStartOfBillingCycle(cycleStartDay: Int): Long {
        val cal = Calendar.getInstance()
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        val maxDaysThisMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val resetDayThisMonth = cycleStartDay.coerceIn(1, maxDaysThisMonth)
        if (currentDay < resetDayThisMonth) {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, -1)
        }
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val validDay = cycleStartDay.coerceIn(1, maxDays)
        cal.set(Calendar.DAY_OF_MONTH, validDay)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
