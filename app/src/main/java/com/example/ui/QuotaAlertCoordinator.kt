package com.example.ui

import com.example.data.AppCustomLimitConfig
import com.example.data.DataPlanPreferences
import com.example.data.NetworkStatsRepository
import com.example.model.AppLanguage
import com.example.model.AppUsageItem
import com.example.model.DataPlanQuota
import com.example.model.QuotaStatus
import com.example.model.SmartDataForecast
import com.example.model.TimeRange
import com.example.util.SmartAlertNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

internal class QuotaAlertCoordinator(
    private val repository: NetworkStatsRepository,
    private val preferences: DataPlanPreferences,
    private val alertNotifier: SmartAlertNotifier,
    private val scope: CoroutineScope
) {
    private val notifiedAppsToday = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var notifiedDateKey: Int = currentDayKey()

    @Volatile
    private var lastDailyQuotaCheckMs: Long = 0L

    private var lastForecastNotifiedTimeMs: Long = 0L

    fun computeQuotaForSim(
        slotIndex: Int,
        activeSlotIndex: Int,
        usedMobileBytes: Long,
        appLanguage: AppLanguage
    ): DataPlanQuota {
        val limitGB = preferences.getPlanLimitGB(slotIndex)
        val cycleDay = preferences.getBillingCycleStartDay(slotIndex)
        val limitBytes = (limitGB * 1024L * 1024L * 1024L).toLong()
        val remainingBytes = (limitBytes - usedMobileBytes).coerceAtLeast(0L)
        val percent = if (limitBytes > 0) ((usedMobileBytes.toDouble() / limitBytes.toDouble()) * 100.0).toFloat() else 0f
        val daysRemaining = repository.getDaysRemainingInCycle(cycleDay)

        val status = when {
            percent >= 100f -> QuotaStatus.EXCEEDED
            percent >= 95f -> QuotaStatus.CRITICAL
            percent >= 80f -> QuotaStatus.WARNING
            else -> QuotaStatus.SAFE
        }

        if (slotIndex == activeSlotIndex) {
            triggerQuotaAlertIfNeeded(slotIndex, status, usedMobileBytes, limitBytes, percent, appLanguage)
        }

        return DataPlanQuota(
            planLimitGB = limitGB,
            billingCycleStartDay = cycleDay,
            alertThreshold80 = preferences.alert80Enabled,
            alertThreshold95 = preferences.alert95Enabled,
            usedBytes = usedMobileBytes,
            remainingBytes = remainingBytes,
            usagePercent = percent,
            daysRemaining = daysRemaining,
            status = status
        )
    }

    private fun triggerQuotaAlertIfNeeded(
        slotIndex: Int,
        status: QuotaStatus,
        used: Long,
        limit: Long,
        percent: Float,
        appLanguage: AppLanguage
    ) {
        val lastNotified = preferences.getLastNotifiedThreshold(slotIndex)
        val isArabic = (appLanguage == AppLanguage.ARABIC)
        when {
            status == QuotaStatus.EXCEEDED && lastNotified < 100 -> {
                preferences.setLastNotifiedThreshold(slotIndex, 100)
                alertNotifier.notifyQuotaThreshold(status, used, limit, percent, isArabic = isArabic)
            }
            status == QuotaStatus.CRITICAL && preferences.alert95Enabled && lastNotified < 95 -> {
                preferences.setLastNotifiedThreshold(slotIndex, 95)
                alertNotifier.notifyQuotaThreshold(status, used, limit, percent, isArabic = isArabic)
            }
            status == QuotaStatus.WARNING && preferences.alert80Enabled && lastNotified < 80 -> {
                preferences.setLastNotifiedThreshold(slotIndex, 80)
                alertNotifier.notifyQuotaThreshold(status, used, limit, percent, isArabic = isArabic)
            }
            status == QuotaStatus.SAFE && lastNotified != 0 -> {
                preferences.setLastNotifiedThreshold(slotIndex, 0)
            }
        }
    }

    fun checkForecastAlert(forecast: SmartDataForecast, lang: AppLanguage) {
        val now = System.currentTimeMillis()
        if (now - lastForecastNotifiedTimeMs < 6 * 60 * 60 * 1000L) return

        if (forecast.willDepleteBeforeCycleEnd && forecast.predictedDaysRemaining in 1..3) {
            lastForecastNotifiedTimeMs = now
            val isArabic = (lang == AppLanguage.ARABIC)
            alertNotifier.notifySmartDepletionWarning(
                daysRemaining = forecast.predictedDaysRemaining,
                planLimitGB = forecast.planLimitGB,
                burnRateFormatted = forecast.dailyBurnRateFormatted(lang),
                isArabic = isArabic
            )
        }
    }

    fun checkAndAlertDailyAppQuota(
        apps: List<AppUsageItem>,
        selectedTimeRange: TimeRange,
        selectedSimIndex: Int,
        globalDefaultGB: Float,
        isGlobalEnabled: Boolean,
        appLanguage: AppLanguage,
        perAppConfigs: Map<String, AppCustomLimitConfig>
    ) {
        val todayKey = currentDayKey()
        if (notifiedDateKey != todayKey) {
            notifiedAppsToday.clear()
            notifiedDateKey = todayKey
            lastDailyQuotaCheckMs = 0L
        }

        val isTodayRange = (selectedTimeRange == TimeRange.TODAY)
        val now = System.currentTimeMillis()
        if (!isTodayRange && (now - lastDailyQuotaCheckMs) < 30_000L) {
            return
        }

        val isArabic = (appLanguage == AppLanguage.ARABIC)
        val cycleDay = preferences.getBillingCycleStartDay(selectedSimIndex)

        scope.launch(Dispatchers.IO) {
            val todayApps = if (isTodayRange) {
                apps
            } else {
                lastDailyQuotaCheckMs = System.currentTimeMillis()
                repository.fetchAppUsage(TimeRange.TODAY, cycleDay)
            }

            for (app in todayApps) {
                val sanitizedPkg = app.packageName.replace('.', '_')
                val customConfig = perAppConfigs[sanitizedPkg]

                val isAlertEnabled = customConfig?.alertEnabled ?: isGlobalEnabled
                if (!isAlertEnabled) continue

                val appThresholdGB = customConfig?.dailyLimitGB ?: globalDefaultGB
                val thresholdBytes = (appThresholdGB * 1024L * 1024L * 1024L).toLong()

                if (app.totalBytes >= thresholdBytes) {
                    val alertKey = "${app.packageName}_$appThresholdGB"
                    if (notifiedAppsToday.add(alertKey)) {
                        alertNotifier.notifyAppDailyQuotaExceeded(
                            appName = app.appName,
                            usedBytes = app.totalBytes,
                            thresholdBytes = thresholdBytes,
                            isArabic = isArabic
                        )
                    }
                }
            }
        }
    }

    fun clearAppNotificationCache(packageName: String? = null) {
        if (packageName == null) {
            notifiedAppsToday.clear()
        } else {
            notifiedAppsToday.removeIf { it.startsWith("${packageName}_") }
        }
        lastDailyQuotaCheckMs = 0L
    }

    fun sendTestNotification(appLanguage: AppLanguage) {
        alertNotifier.sendTestHeadsUpNotification(appLanguage == AppLanguage.ARABIC)
    }

    private fun currentDayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }
}
