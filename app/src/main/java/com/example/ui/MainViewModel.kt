package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataPlanPreferences
import com.example.data.NetworkStatsRepository
import com.example.model.AppQuickFilter
import com.example.model.AppUsageItem
import com.example.model.DataPlanQuota
import com.example.model.InterfaceFilter
import com.example.model.LiveSpeedSample
import com.example.model.NetworkUsageSummary
import com.example.model.QuotaStatus
import com.example.model.SimCardInfo
import com.example.model.TimeRange
import com.example.util.LiveSpeedMonitor
import com.example.util.SmartAlertNotifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NetworkStatsRepository(application)
    private val preferences = DataPlanPreferences(application)
    private val themePreferences = com.example.data.ThemePreferences(application)
    private val appQuotaPreferences = com.example.data.AppQuotaPreferences(application)
    private val speedMonitor = LiveSpeedMonitor(application, viewModelScope)
    private val alertNotifier = SmartAlertNotifier(application)

    val speedSample: StateFlow<LiveSpeedSample> = speedMonitor.speedSample
    val speedHistory: StateFlow<List<Float>> = speedMonitor.speedHistory
    val uploadSpeedHistory: StateFlow<List<Float>> = speedMonitor.uploadSpeedHistory

    // Observable map of per-app custom limits backed by DataStore
    val customAppLimits: StateFlow<Map<String, com.example.data.AppCustomLimitConfig>> =
        appQuotaPreferences.allCustomLimitsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val _usageSummary = MutableStateFlow(NetworkUsageSummary())
    val usageSummary: StateFlow<NetworkUsageSummary> = _usageSummary.asStateFlow()

    private val _isDashboardRefreshing = MutableStateFlow(false)
    val isDashboardRefreshing: StateFlow<Boolean> = _isDashboardRefreshing.asStateFlow()

    private val _rawAppUsageList = MutableStateFlow<List<AppUsageItem>>(emptyList())
    private val _isRefreshingApps = MutableStateFlow(false)
    val isRefreshingApps: StateFlow<Boolean> = _isRefreshingApps.asStateFlow()

    private val _selectedTimeRange = MutableStateFlow(preferences.savedTimeRange)
    val selectedTimeRange: StateFlow<TimeRange> = _selectedTimeRange.asStateFlow()

    private val _selectedInterface = MutableStateFlow(InterfaceFilter.ALL)
    val selectedInterface: StateFlow<InterfaceFilter> = _selectedInterface.asStateFlow()

    private val _appQuickFilter = MutableStateFlow(AppQuickFilter.ALL)
    val appQuickFilter: StateFlow<AppQuickFilter> = _appQuickFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _simCards = MutableStateFlow<List<SimCardInfo>>(emptyList())
    val simCards: StateFlow<List<SimCardInfo>> = _simCards.asStateFlow()

    private val _selectedSimIndex = MutableStateFlow(preferences.selectedSimIndex)
    val selectedSimIndex: StateFlow<Int> = _selectedSimIndex.asStateFlow()

    private var cachedSim1Summary = NetworkUsageSummary()
    private var cachedSim2Summary = NetworkUsageSummary()
    private var cachedSim1Quota = DataPlanQuota()
    private var cachedSim2Quota = DataPlanQuota()
    private var cachedSim1Forecast = com.example.model.SmartDataForecast()
    private var cachedSim2Forecast = com.example.model.SmartDataForecast()

    private val _simQuotas = MutableStateFlow<Map<Int, DataPlanQuota>>(emptyMap())
    val simQuotas: StateFlow<Map<Int, DataPlanQuota>> = _simQuotas.asStateFlow()

    private val _dataPlanQuota = MutableStateFlow(DataPlanQuota())
    val dataPlanQuota: StateFlow<DataPlanQuota> = _dataPlanQuota.asStateFlow()

    private val _targetNavDestination = MutableStateFlow<String?>(null)
    val targetNavDestination: StateFlow<String?> = _targetNavDestination.asStateFlow()

    fun setTargetNavDestination(destination: String?) {
        _targetNavDestination.value = destination
    }

    private val _dataForecast = MutableStateFlow(com.example.model.SmartDataForecast())
    val dataForecast: StateFlow<com.example.model.SmartDataForecast> = _dataForecast.asStateFlow()

    private val _allTimeRankedApps = MutableStateFlow<List<AppUsageItem>>(emptyList())
    val allTimeRankedApps: StateFlow<List<AppUsageItem>> = _allTimeRankedApps.asStateFlow()

    private val _isRankRefreshing = MutableStateFlow(false)
    val isRankRefreshing: StateFlow<Boolean> = _isRankRefreshing.asStateFlow()

    private val _hasUsagePermission = MutableStateFlow(repository.hasUsageStatsPermission())
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission.asStateFlow()

    private val _themeMode = MutableStateFlow(
        try {
            com.example.model.ThemeMode.valueOf(preferences.themeMode)
        } catch (_: Exception) {
            com.example.model.ThemeMode.LIGHT
        }
    )
    val themeMode: StateFlow<com.example.model.ThemeMode> = _themeMode.asStateFlow()

    // Observable AppThemeMode backed by Jetpack DataStore, seeded synchronously from SharedPreferences
    val appThemeMode: StateFlow<com.example.model.AppThemeMode> = themePreferences.themeModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = when (_themeMode.value) {
                com.example.model.ThemeMode.DARK -> com.example.model.AppThemeMode.DARK_MODE
                com.example.model.ThemeMode.SYSTEM -> com.example.model.AppThemeMode.SYSTEM
                com.example.model.ThemeMode.LIGHT -> com.example.model.AppThemeMode.LIGHT_MODE
            }
        )

    private val _powerSavingMode = MutableStateFlow(preferences.powerSavingMode)
    val powerSavingMode: StateFlow<Boolean> = _powerSavingMode.asStateFlow()

    private val _dailyAppQuotaGB = MutableStateFlow(preferences.dailyAppQuotaGB)
    val dailyAppQuotaGB: StateFlow<Float> = _dailyAppQuotaGB.asStateFlow()

    private val _dailyAppAlertEnabled = MutableStateFlow(preferences.dailyAppAlertEnabled)
    val dailyAppAlertEnabled: StateFlow<Boolean> = _dailyAppAlertEnabled.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        if (preferences.appLanguage == "EN") com.example.model.AppLanguage.ENGLISH else com.example.model.AppLanguage.ARABIC
    )
    val appLanguage: StateFlow<com.example.model.AppLanguage> = _appLanguage.asStateFlow()

    private val _appSettings = MutableStateFlow(preferences.appSettings)
    val appSettings: StateFlow<com.example.model.AppSettings> = _appSettings.asStateFlow()

    // Top apps list (sorted by total consumption) for quick dashboard preview
    val topConsumingApps: StateFlow<List<AppUsageItem>> = combine(_rawAppUsageList) { arr ->
        arr[0].sortedByDescending { it.totalBytes }.take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered app usage list based on interface, quick filter & search
    val filteredAppUsage: StateFlow<List<AppUsageItem>> = combine(
        _rawAppUsageList,
        _selectedInterface,
        _searchQuery,
        _appQuickFilter,
        customAppLimits
    ) { apps, iface, query, quickFilter, customConfigs ->
        apps.filter { app ->
            val matchesQuery = query.isBlank() ||
                    app.appName.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true)

            val matchesInterface = when (iface) {
                InterfaceFilter.ALL -> app.totalBytes > 0
                InterfaceFilter.MOBILE -> app.mobileBytes > 0
                InterfaceFilter.WIFI -> app.wifiBytes > 0
            }

            val matchesQuick = when (quickFilter) {
                AppQuickFilter.ALL -> true
                AppQuickFilter.MOBILE_HEAVY -> app.mobileBytes > app.wifiBytes && app.mobileBytes > 0L
                AppQuickFilter.CUSTOM_LIMITED -> customConfigs.containsKey(app.packageName.replace('.', '_'))
            }

            matchesQuery && matchesInterface && matchesQuick
        }.sortedByDescending { app ->
            when (iface) {
                InterfaceFilter.ALL -> app.totalBytes
                InterfaceFilter.MOBILE -> app.mobileBytes
                InterfaceFilter.WIFI -> app.wifiBytes
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val appUpdateManager = com.example.update.AppUpdateManager(application)
    private val _appUpdateState = MutableStateFlow<com.example.update.AppUpdateUiState>(
        com.example.update.AppUpdateUiState.Hidden
    )
    val appUpdateState: StateFlow<com.example.update.AppUpdateUiState> = _appUpdateState.asStateFlow()

    private var refreshAllJob: Job? = null
    private var appUsageJob: Job? = null
    private var rankJob: Job? = null

    init {
        speedMonitor.setPowerSaving(preferences.powerSavingMode)
        viewModelScope.launch {
            themePreferences.themeModeFlow.collect { dsMode ->
                val mapped = when (dsMode) {
                    com.example.model.AppThemeMode.SYSTEM -> com.example.model.ThemeMode.SYSTEM
                    com.example.model.AppThemeMode.DARK_MODE -> com.example.model.ThemeMode.DARK
                    com.example.model.AppThemeMode.LIGHT_MODE -> com.example.model.ThemeMode.LIGHT
                }
                if (_themeMode.value != mapped) {
                    preferences.themeMode = mapped.name
                    _themeMode.value = mapped
                }
            }
        }
        refreshAll()
        checkForAppUpdate(manual = false)
    }

    fun loadSimCards() {
        refreshAll()
    }

    fun refreshAll() {
        val perm = repository.hasUsageStatsPermission()
        _hasUsagePermission.value = perm

        refreshAllJob?.cancel()
        refreshAllJob = viewModelScope.launch {
            _isDashboardRefreshing.value = true
            try {
                // Ensure SIM cards are resolved before computing SIM 1 & SIM 2 summaries
                val simList = withContext(Dispatchers.IO) { repository.getSimCards() }
                _simCards.value = simList
                val maxSlot = (simList.size - 1).coerceAtLeast(0)
                if (_selectedSimIndex.value > maxSlot) {
                    preferences.selectedSimIndex = 0
                    _selectedSimIndex.value = 0
                }

                val sim1 = simList.getOrNull(0)
                val sim2 = simList.getOrNull(1)

                val cycleDay1 = preferences.getBillingCycleStartDay(0)
                val summary1 = repository.fetchUsageSummary(
                    billingStartDay = cycleDay1,
                    slotIndex = 0,
                    subId = sim1?.subId,
                    isDefaultDataSim = sim1?.isDefaultData ?: true
                )
                cachedSim1Summary = summary1
                cachedSim1Quota = computeQuotaForSim(slotIndex = 0, usedMobileBytes = summary1.mobileMonthBytes)
                cachedSim1Forecast = com.example.model.DataForecastCalculator.calculate(
                    usedMobileBytes = summary1.mobileMonthBytes,
                    planLimitGB = preferences.getPlanLimitGB(0),
                    billingCycleStartDay = cycleDay1,
                    daysRemainingInCycle = repository.getDaysRemainingInCycle(cycleDay1),
                    mobileTodayBytes = summary1.mobileTodayBytes
                )

                if (simList.size >= 2 && sim2 != null) {
                    val cycleDay2 = preferences.getBillingCycleStartDay(1)
                    val summary2 = repository.fetchUsageSummary(
                        billingStartDay = cycleDay2,
                        slotIndex = 1,
                        subId = sim2.subId,
                        isDefaultDataSim = sim2.isDefaultData
                    )
                    cachedSim2Summary = summary2
                    cachedSim2Quota = computeQuotaForSim(slotIndex = 1, usedMobileBytes = summary2.mobileMonthBytes)
                    cachedSim2Forecast = com.example.model.DataForecastCalculator.calculate(
                        usedMobileBytes = summary2.mobileMonthBytes,
                        planLimitGB = preferences.getPlanLimitGB(1),
                        billingCycleStartDay = cycleDay2,
                        daysRemainingInCycle = repository.getDaysRemainingInCycle(cycleDay2),
                        mobileTodayBytes = summary2.mobileTodayBytes
                    )
                    _simQuotas.value = mapOf(0 to cachedSim1Quota, 1 to cachedSim2Quota)
                } else {
                    _simQuotas.value = mapOf(0 to cachedSim1Quota)
                }

                applyActiveSimStats(_selectedSimIndex.value)

                coroutineScope {
                    val appsDeferred = async { fetchAppUsageInternal() }
                    val rankDeferred = async { fetchRankingsInternal() }
                    appsDeferred.await()
                    rankDeferred.await()
                }
            } catch (_: Exception) {
                // Ensure resilient recovery
            } finally {
                _isDashboardRefreshing.value = false
            }
        }
    }

    fun setTimeRange(range: TimeRange) {
        _selectedTimeRange.value = range
        preferences.savedTimeRange = range
        loadAppUsage()
    }

    fun setInterfaceFilter(filter: InterfaceFilter) {
        _selectedInterface.value = filter
    }

    fun setAppQuickFilter(filter: AppQuickFilter) {
        _appQuickFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSimIndex(index: Int) {
        val validIndex = index.coerceIn(0, 1)
        val prevCycleDay = preferences.getBillingCycleStartDay(_selectedSimIndex.value)
        val nextCycleDay = preferences.getBillingCycleStartDay(validIndex)
        _selectedSimIndex.value = validIndex
        preferences.selectedSimIndex = validIndex
        applyActiveSimStats(validIndex)
        if (prevCycleDay != nextCycleDay) {
            loadAppUsage()
        }
    }

    private var lastForecastNotifiedTimeMs = 0L

    private fun checkForecastAlert(forecast: com.example.model.SmartDataForecast) {
        val now = System.currentTimeMillis()
        // Alert at most once every 6 hours for critical burn rate depletion
        if (now - lastForecastNotifiedTimeMs < 6 * 60 * 60 * 1000L) return

        if (forecast.willDepleteBeforeCycleEnd && forecast.predictedDaysRemaining in 1..3) {
            lastForecastNotifiedTimeMs = now
            val lang = _appLanguage.value
            val isArabic = lang == com.example.model.AppLanguage.ARABIC
            alertNotifier.notifySmartDepletionWarning(
                daysRemaining = forecast.predictedDaysRemaining,
                planLimitGB = forecast.planLimitGB,
                burnRateFormatted = forecast.dailyBurnRateFormatted(lang),
                isArabic = isArabic
            )
        }
    }

    private fun applyActiveSimStats(slotIndex: Int) {
        val (summary, quota, forecast) = if (slotIndex == 1 && _simCards.value.size >= 2) {
            Triple(cachedSim2Summary, cachedSim2Quota, cachedSim2Forecast)
        } else {
            Triple(cachedSim1Summary, cachedSim1Quota, cachedSim1Forecast)
        }
        _usageSummary.value = summary
        _dataPlanQuota.value = quota
        _dataForecast.value = forecast

        checkForecastAlert(forecast)
    }

    fun sendTestNotification() {
        val isArabic = _appLanguage.value == com.example.model.AppLanguage.ARABIC
        alertNotifier.sendTestHeadsUpNotification(isArabic)
    }

    private val notifiedAppsToday = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    private var notifiedDateKey: Int = currentDayKey()
    @Volatile
    private var lastDailyQuotaCheckMs: Long = 0L

    private fun currentDayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun refreshAppUsage() {
        _hasUsagePermission.value = repository.hasUsageStatsPermission()
        loadAppUsage()
    }

    private suspend fun fetchAppUsageInternal() {
        _isRefreshingApps.value = true
        try {
            val cycleDay = preferences.getBillingCycleStartDay(_selectedSimIndex.value)
            val apps = repository.fetchAppUsage(_selectedTimeRange.value, cycleDay)
            _rawAppUsageList.value = apps
            checkAndAlertDailyAppQuota(apps)
        } catch (_: Exception) {
            // Keep resilient
        } finally {
            _isRefreshingApps.value = false
        }
    }

    private fun loadAppUsage() {
        appUsageJob?.cancel()
        appUsageJob = viewModelScope.launch {
            fetchAppUsageInternal()
        }
    }

    private suspend fun fetchRankingsInternal() {
        _isRankRefreshing.value = true
        try {
            val ranked = repository.fetchAllTimeRankedAppUsage()
            _allTimeRankedApps.value = ranked
        } catch (_: Exception) {
        } finally {
            _isRankRefreshing.value = false
        }
    }

    fun refreshRankings() {
        _hasUsagePermission.value = repository.hasUsageStatsPermission()
        rankJob?.cancel()
        rankJob = viewModelScope.launch {
            fetchRankingsInternal()
        }
    }

    private fun checkAndAlertDailyAppQuota(apps: List<AppUsageItem>) {
        val todayKey = currentDayKey()
        if (notifiedDateKey != todayKey) {
            notifiedAppsToday.clear()
            notifiedDateKey = todayKey
            lastDailyQuotaCheckMs = 0L
        }

        val isTodayRange = (_selectedTimeRange.value == TimeRange.TODAY)
        val now = System.currentTimeMillis()
        if (!isTodayRange && (now - lastDailyQuotaCheckMs) < 30_000L) {
            return
        }

        val globalDefaultGB = _dailyAppQuotaGB.value
        val isGlobalEnabled = _dailyAppAlertEnabled.value
        val isArabic = _appLanguage.value == com.example.model.AppLanguage.ARABIC
        val perAppConfigs = customAppLimits.value
        val cycleDay = preferences.getBillingCycleStartDay(_selectedSimIndex.value)

        viewModelScope.launch(Dispatchers.IO) {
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
                    val alertKey = "${app.packageName}_${appThresholdGB}"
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

    fun saveAppCustomLimit(packageName: String, dailyLimitGB: Float, alertEnabled: Boolean) {
        viewModelScope.launch {
            appQuotaPreferences.saveAppCustomLimit(packageName, dailyLimitGB, alertEnabled)
            notifiedAppsToday.removeIf { it.startsWith("${packageName}_") }
            lastDailyQuotaCheckMs = 0L
            loadAppUsage()
        }
    }

    fun removeAppCustomLimit(packageName: String) {
        viewModelScope.launch {
            appQuotaPreferences.removeAppCustomLimit(packageName)
            notifiedAppsToday.removeIf { it.startsWith("${packageName}_") }
            lastDailyQuotaCheckMs = 0L
            loadAppUsage()
        }
    }

    private fun computeQuotaForSim(slotIndex: Int, usedMobileBytes: Long): DataPlanQuota {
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

        if (slotIndex == _selectedSimIndex.value) {
            triggerAlertIfNeeded(slotIndex, status, usedMobileBytes, limitBytes, percent)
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

    private fun triggerAlertIfNeeded(
        slotIndex: Int,
        status: QuotaStatus,
        used: Long,
        limit: Long,
        percent: Float
    ) {
        val lastNotified = preferences.getLastNotifiedThreshold(slotIndex)
        val isArabic = _appLanguage.value == com.example.model.AppLanguage.ARABIC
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

    fun updatePlanLimit(limitGB: Float) {
        val activeSlot = _selectedSimIndex.value
        val clamped = limitGB.coerceIn(0.1f, 10000f)
        val cycleDay = preferences.getBillingCycleStartDay(activeSlot)
        preferences.setPlanLimitGB(activeSlot, clamped)
        val currentSummary = if (activeSlot == 1) cachedSim2Summary else cachedSim1Summary
        val updatedQuota = computeQuotaForSim(activeSlot, currentSummary.mobileMonthBytes)
        val updatedForecast = com.example.model.DataForecastCalculator.calculate(
            usedMobileBytes = currentSummary.mobileMonthBytes,
            planLimitGB = clamped,
            billingCycleStartDay = cycleDay,
            daysRemainingInCycle = repository.getDaysRemainingInCycle(cycleDay),
            mobileTodayBytes = currentSummary.mobileTodayBytes
        )
        if (activeSlot == 1) {
            cachedSim2Quota = updatedQuota
            cachedSim2Forecast = updatedForecast
        } else {
            cachedSim1Quota = updatedQuota
            cachedSim1Forecast = updatedForecast
        }
        _simQuotas.value = if (_simCards.value.size >= 2) {
            mapOf(0 to cachedSim1Quota, 1 to cachedSim2Quota)
        } else {
            mapOf(0 to cachedSim1Quota)
        }
        _dataPlanQuota.value = updatedQuota
        _dataForecast.value = updatedForecast
    }

    fun saveUnifiedPlanConfig(
        limitGB: Float,
        billingCycleDay: Int,
        alert80: Boolean,
        alert95: Boolean
    ) {
        val activeSlot = _selectedSimIndex.value
        val clampedLimit = limitGB.coerceIn(0.1f, 10000f)
        val clampedDay = billingCycleDay.coerceIn(1, 31)
        val dayChanged = (preferences.getBillingCycleStartDay(activeSlot) != clampedDay)

        preferences.setPlanLimitGB(activeSlot, clampedLimit)
        preferences.setBillingCycleStartDay(activeSlot, clampedDay)
        preferences.alert80Enabled = alert80
        preferences.alert95Enabled = alert95

        if (dayChanged) {
            refreshAll()
        } else {
            updatePlanLimit(clampedLimit)
        }
    }

    fun setThemeMode(mode: com.example.model.ThemeMode) {
        preferences.themeMode = mode.name
        _themeMode.value = mode

        val mappedAppTheme = when (mode) {
            com.example.model.ThemeMode.LIGHT -> com.example.model.AppThemeMode.LIGHT_MODE
            com.example.model.ThemeMode.DARK -> com.example.model.AppThemeMode.DARK_MODE
            com.example.model.ThemeMode.SYSTEM -> com.example.model.AppThemeMode.SYSTEM
        }

        if (mappedAppTheme != appThemeMode.value) {
            viewModelScope.launch {
                themePreferences.setThemeMode(mappedAppTheme)
            }
        }
    }

    fun setAppThemeMode(themeMode: com.example.model.AppThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(themeMode)
            val appearance = when (themeMode) {
                com.example.model.AppThemeMode.SYSTEM -> com.example.model.ThemeMode.SYSTEM
                com.example.model.AppThemeMode.DARK_MODE -> com.example.model.ThemeMode.DARK
                com.example.model.AppThemeMode.LIGHT_MODE -> com.example.model.ThemeMode.LIGHT
            }
            preferences.themeMode = appearance.name
            _themeMode.value = appearance
        }
    }

    fun updateBillingCycleDay(day: Int) {
        val activeSlot = _selectedSimIndex.value
        preferences.setBillingCycleStartDay(activeSlot, day.coerceIn(1, 31))
        refreshAll()
    }

    fun toggleAlert80(enabled: Boolean) {
        preferences.alert80Enabled = enabled
        cachedSim1Quota = cachedSim1Quota.copy(alertThreshold80 = enabled)
        cachedSim2Quota = cachedSim2Quota.copy(alertThreshold80 = enabled)
        _simQuotas.value = if (_simCards.value.size >= 2) {
            mapOf(0 to cachedSim1Quota, 1 to cachedSim2Quota)
        } else {
            mapOf(0 to cachedSim1Quota)
        }
        _dataPlanQuota.value = _dataPlanQuota.value.copy(alertThreshold80 = enabled)
    }

    fun toggleAlert95(enabled: Boolean) {
        preferences.alert95Enabled = enabled
        cachedSim1Quota = cachedSim1Quota.copy(alertThreshold95 = enabled)
        cachedSim2Quota = cachedSim2Quota.copy(alertThreshold95 = enabled)
        _simQuotas.value = if (_simCards.value.size >= 2) {
            mapOf(0 to cachedSim1Quota, 1 to cachedSim2Quota)
        } else {
            mapOf(0 to cachedSim1Quota)
        }
        _dataPlanQuota.value = _dataPlanQuota.value.copy(alertThreshold95 = enabled)
    }

    fun updateDailyAppQuotaGB(limitGB: Float) {
        val clamped = limitGB.coerceIn(0.5f, 50.0f)
        preferences.dailyAppQuotaGB = clamped
        _dailyAppQuotaGB.value = clamped
        notifiedAppsToday.clear() // Reset so newly set threshold is evaluated
        loadAppUsage()
    }

    fun toggleDailyAppAlert(enabled: Boolean) {
        preferences.dailyAppAlertEnabled = enabled
        _dailyAppAlertEnabled.value = enabled
        if (enabled) {
            loadAppUsage()
        }
    }

    fun togglePowerSavingMode(enabled: Boolean) {
        preferences.powerSavingMode = enabled
        _powerSavingMode.value = enabled
        speedMonitor.setPowerSaving(enabled)
    }

    fun setAppLanguage(lang: com.example.model.AppLanguage) {
        preferences.appLanguage = lang.code
        _appLanguage.value = lang
    }

    fun updateAppSettings(transform: (com.example.model.AppSettings) -> com.example.model.AppSettings) {
        val next = transform(_appSettings.value)
        preferences.appSettings = next
        _appSettings.value = next
    }

    fun setLiquidGlass(enabled: Boolean) = updateAppSettings { it.copy(liquidGlass = enabled) }
    fun setGlassPerformance(enabled: Boolean) = updateAppSettings { it.copy(glassPerformance = enabled) }
    fun setProgressiveBlur(enabled: Boolean) = updateAppSettings { it.copy(progressiveBlur = enabled) }
    fun setReduceDynamicBlur(enabled: Boolean) = updateAppSettings { it.copy(reduceDynamicBlur = enabled) }
    fun setReduceAnimation(enabled: Boolean) = updateAppSettings { it.copy(reduceAnimation = enabled) }

    fun setForegroundMonitoringActive(active: Boolean) {
        speedMonitor.setForegroundActive(active)
    }

    override fun onCleared() {
        super.onCleared()
        speedMonitor.stopMonitoring()
    }

    fun checkForAppUpdate(manual: Boolean = true) {
        viewModelScope.launch {
            if (manual) {
                _appUpdateState.value = com.example.update.AppUpdateUiState.Checking
            }
            when (val result = appUpdateManager.checkLatestRelease()) {
                is com.example.update.UpdateCheckResult.UpdateAvailable -> {
                    _appUpdateState.value = com.example.update.AppUpdateUiState.Available(result.info)
                }
                is com.example.update.UpdateCheckResult.UpToDate -> {
                    if (manual) {
                        _appUpdateState.value = com.example.update.AppUpdateUiState.UpToDate
                    }
                }
                is com.example.update.UpdateCheckResult.Failed -> {
                    if (manual) {
                        _appUpdateState.value = com.example.update.AppUpdateUiState.Error(
                            messageAr = result.messageAr,
                            messageEn = result.messageEn,
                            info = null
                        )
                    }
                }
            }
        }
    }

    fun startInAppUpdateDownload(
        info: com.example.update.AppUpdateInfo
    ) {
        if (_appUpdateState.value is com.example.update.AppUpdateUiState.Downloading) return
        viewModelScope.launch {
            _appUpdateState.value = com.example.update.AppUpdateUiState.Downloading(
                info = info,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = info.apkSizeBytes
            )
            try {
                val apkFile = appUpdateManager.downloadApk(info) { progress, downloaded, total ->
                    _appUpdateState.value = com.example.update.AppUpdateUiState.Downloading(
                        info = info,
                        progress = progress,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
                if (appUpdateManager.canInstallPackages()) {
                    _appUpdateState.value = com.example.update.AppUpdateUiState.ReadyToInstall(info, apkFile)
                    val launched = appUpdateManager.triggerSystemApkInstaller(getApplication<Application>(), apkFile)
                    if (!launched) {
                        _appUpdateState.value = com.example.update.AppUpdateUiState.Error(
                            messageAr = "تعذر فتح مثبت النظام لتثبيت التحديث.",
                            messageEn = "Could not launch the system installer for this update.",
                            info = info
                        )
                    }
                } else {
                    _appUpdateState.value = com.example.update.AppUpdateUiState.NeedsInstallPermission(info, apkFile)
                }
            } catch (_: Exception) {
                _appUpdateState.value = com.example.update.AppUpdateUiState.Error(
                    messageAr = "تعذر تنزيل التحديث. تحقق من اتصالك بالإنترنت وحاول مرة أخرى.",
                    messageEn = "Unable to download update. Check your connection and retry.",
                    info = info
                )
            }
        }
    }

    fun installDownloadedUpdate(
        readyState: com.example.update.AppUpdateUiState.ReadyToInstall
    ) {
        if (!appUpdateManager.canInstallPackages()) {
            _appUpdateState.value = com.example.update.AppUpdateUiState.NeedsInstallPermission(
                info = readyState.info,
                apkFile = readyState.apkFile
            )
            return
        }
        val launched = appUpdateManager.triggerSystemApkInstaller(getApplication<Application>(), readyState.apkFile)
        if (!launched) {
            _appUpdateState.value = com.example.update.AppUpdateUiState.Error(
                messageAr = "تعذر فتح مثبت النظام لتثبيت التحديث.",
                messageEn = "Could not launch the system installer for this update.",
                info = readyState.info
            )
        }
    }

    fun requestInstallPermission() {
        appUpdateManager.launchInstallPermissionSettings(getApplication<Application>())
    }

    fun resumePendingInstallIfPermitted() {
        val current = _appUpdateState.value
        if (current is com.example.update.AppUpdateUiState.NeedsInstallPermission &&
            appUpdateManager.canInstallPackages()
        ) {
            val ready = com.example.update.AppUpdateUiState.ReadyToInstall(current.info, current.apkFile)
            _appUpdateState.value = ready
            val launched = appUpdateManager.triggerSystemApkInstaller(getApplication<Application>(), current.apkFile)
            if (!launched) {
                _appUpdateState.value = com.example.update.AppUpdateUiState.Error(
                    messageAr = "تعذر فتح مثبت النظام لتثبيت التحديث.",
                    messageEn = "Could not launch the system installer for this update.",
                    info = current.info
                )
            }
        }
    }

    fun dismissUpdateDialog() {
        _appUpdateState.value = com.example.update.AppUpdateUiState.Hidden
    }
}
