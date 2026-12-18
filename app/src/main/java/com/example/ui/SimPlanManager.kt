package com.example.ui

import com.example.data.DataPlanPreferences
import com.example.data.NetworkStatsRepository
import com.example.model.AppLanguage
import com.example.model.DataForecastCalculator
import com.example.model.DataPlanQuota
import com.example.model.NetworkUsageSummary
import com.example.model.SimCardInfo
import com.example.model.SmartDataForecast

internal data class SimSnapshot(
    val summary: NetworkUsageSummary = NetworkUsageSummary(),
    val quota: DataPlanQuota = DataPlanQuota(),
    val forecast: SmartDataForecast = SmartDataForecast()
)

internal class SimPlanManager(
    private val repository: NetworkStatsRepository,
    private val preferences: DataPlanPreferences,
    private val quotaAlertCoordinator: QuotaAlertCoordinator
) {
    private var sim1 = SimSnapshot()
    private var sim2 = SimSnapshot()

    suspend fun refreshAllSims(
        simList: List<SimCardInfo>,
        activeSlotIndex: Int,
        appLanguage: AppLanguage
    ): Map<Int, DataPlanQuota> {
        sim1 = loadSnapshotForSlot(0, activeSlotIndex, simList.getOrNull(0), true, appLanguage)
        return if (simList.size >= 2) {
            val secondSim = simList[1]
            sim2 = loadSnapshotForSlot(1, activeSlotIndex, secondSim, secondSim.isDefaultData, appLanguage)
            mapOf(0 to sim1.quota, 1 to sim2.quota)
        } else {
            mapOf(0 to sim1.quota)
        }
    }

    private suspend fun loadSnapshotForSlot(
        slotIndex: Int,
        activeSlotIndex: Int,
        sim: SimCardInfo?,
        defaultData: Boolean,
        appLanguage: AppLanguage
    ): SimSnapshot {
        val cycleDay = preferences.getBillingCycleStartDay(slotIndex)
        val summary = repository.fetchUsageSummary(
            billingStartDay = cycleDay,
            slotIndex = slotIndex,
            subId = sim?.subId,
            isDefaultDataSim = sim?.isDefaultData ?: defaultData
        )
        val quota = quotaAlertCoordinator.computeQuotaForSim(
            slotIndex = slotIndex,
            activeSlotIndex = activeSlotIndex,
            usedMobileBytes = summary.mobileMonthBytes,
            appLanguage = appLanguage
        )
        val forecast = DataForecastCalculator.calculate(
            usedMobileBytes = summary.mobileMonthBytes,
            planLimitGB = preferences.getPlanLimitGB(slotIndex),
            billingCycleStartDay = cycleDay,
            daysRemainingInCycle = repository.getDaysRemainingInCycle(cycleDay),
            mobileTodayBytes = summary.mobileTodayBytes
        )
        return SimSnapshot(summary, quota, forecast)
    }

    fun getSnapshot(slotIndex: Int, simCount: Int): SimSnapshot {
        return if (slotIndex == 1 && simCount >= 2) sim2 else sim1
    }

    fun updatePlanLimit(
        activeSlot: Int,
        simCount: Int,
        limitGB: Float,
        appLanguage: AppLanguage
    ): Pair<SimSnapshot, Map<Int, DataPlanQuota>> {
        val clamped = limitGB.coerceIn(0.1f, 10000f)
        val cycleDay = preferences.getBillingCycleStartDay(activeSlot)
        preferences.setPlanLimitGB(activeSlot, clamped)

        val currentSummary = (if (activeSlot == 1) sim2 else sim1).summary
        val updatedQuota = quotaAlertCoordinator.computeQuotaForSim(
            slotIndex = activeSlot,
            activeSlotIndex = activeSlot,
            usedMobileBytes = currentSummary.mobileMonthBytes,
            appLanguage = appLanguage
        )
        val updatedForecast = DataForecastCalculator.calculate(
            usedMobileBytes = currentSummary.mobileMonthBytes,
            planLimitGB = clamped,
            billingCycleStartDay = cycleDay,
            daysRemainingInCycle = repository.getDaysRemainingInCycle(cycleDay),
            mobileTodayBytes = currentSummary.mobileTodayBytes
        )
        val updated = SimSnapshot(currentSummary, updatedQuota, updatedForecast)
        if (activeSlot == 1) sim2 = updated else sim1 = updated

        val quotaMap = if (simCount >= 2) {
            mapOf(0 to sim1.quota, 1 to sim2.quota)
        } else {
            mapOf(0 to sim1.quota)
        }
        return updated to quotaMap
    }

    fun updateAlert80(enabled: Boolean, simCount: Int): Map<Int, DataPlanQuota> {
        preferences.alert80Enabled = enabled
        sim1 = sim1.copy(quota = sim1.quota.copy(alertThreshold80 = enabled))
        sim2 = sim2.copy(quota = sim2.quota.copy(alertThreshold80 = enabled))
        return if (simCount >= 2) mapOf(0 to sim1.quota, 1 to sim2.quota) else mapOf(0 to sim1.quota)
    }

    fun updateAlert95(enabled: Boolean, simCount: Int): Map<Int, DataPlanQuota> {
        preferences.alert95Enabled = enabled
        sim1 = sim1.copy(quota = sim1.quota.copy(alertThreshold95 = enabled))
        sim2 = sim2.copy(quota = sim2.quota.copy(alertThreshold95 = enabled))
        return if (simCount >= 2) mapOf(0 to sim1.quota, 1 to sim2.quota) else mapOf(0 to sim1.quota)
    }
}
