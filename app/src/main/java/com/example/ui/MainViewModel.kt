package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppCustomLimitConfig
import com.example.data.AppQuotaPreferences
import com.example.data.DataPlanPreferences
import com.example.data.NetworkStatsRepository
import com.example.data.ThemePreferences
import com.example.model.AppLanguage
import com.example.model.AppQuickFilter
import com.example.model.AppSettings
import com.example.model.AppThemeMode
import com.example.model.AppUsageItem
import com.example.model.DataPlanQuota
import com.example.model.InterfaceFilter
import com.example.model.LiveSpeedSample
import com.example.model.NetworkUsageSummary
import com.example.model.SimCardInfo
import com.example.model.SmartDataForecast
import com.example.model.ThemeMode
import com.example.model.TimeRange
import com.example.update.AppUpdateController
import com.example.update.AppUpdateInfo
import com.example.update.AppUpdateUiState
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

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NetworkStatsRepository(application)
    private val preferences = DataPlanPreferences(application)
    private val themePreferences = ThemePreferences(application)
    private val appQuotaPreferences = AppQuotaPreferences(application)
    private val speedMonitor = LiveSpeedMonitor(application, viewModelScope)
    private val quotaAlertCoordinator = QuotaAlertCoordinator(
        repository, preferences, SmartAlertNotifier(application), viewModelScope
    )
    private val updateController = AppUpdateController(application, viewModelScope)
    private val simPlanManager = SimPlanManager(repository, preferences, quotaAlertCoordinator)

    val speedSample: StateFlow<LiveSpeedSample> = speedMonitor.speedSample
    val speedHistory: StateFlow<List<Float>> = speedMonitor.speedHistory
    val uploadSpeedHistory: StateFlow<List<Float>> = speedMonitor.uploadSpeedHistory

    val customAppLimits: StateFlow<Map<String, AppCustomLimitConfig>> =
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

    private val _simQuotas = MutableStateFlow<Map<Int, DataPlanQuota>>(emptyMap())
    val simQuotas: StateFlow<Map<Int, DataPlanQuota>> = _simQuotas.asStateFlow()

    private val _dataPlanQuota = MutableStateFlow(DataPlanQuota())
    val dataPlanQuota: StateFlow<DataPlanQuota> = _dataPlanQuota.asStateFlow()

    private val _targetNavDestination = MutableStateFlow<String?>(null)
    val targetNavDestination: StateFlow<String?> = _targetNavDestination.asStateFlow()

    fun setTargetNavDestination(destination: String?) {
        _targetNavDestination.value = destination
    }

    private val _dataForecast = MutableStateFlow(SmartDataForecast())
    val dataForecast: StateFlow<SmartDataForecast> = _dataForecast.asStateFlow()

    private val _allTimeRankedApps = MutableStateFlow<List<AppUsageItem>>(emptyList())
    val allTimeRankedApps: StateFlow<List<AppUsageItem>> = _allTimeRankedApps.asStateFlow()

    private val _isRankRefreshing = MutableStateFlow(false)
    val isRankRefreshing: StateFlow<Boolean> = _isRankRefreshing.asStateFlow()

    private val _hasUsagePermission = MutableStateFlow(repository.hasUsageStatsPermission())
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission.asStateFlow()

    private val _themeMode = MutableStateFlow(
        try { ThemeMode.valueOf(preferences.themeMode) } catch (_: Exception) { ThemeMode.LIGHT }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    val appThemeMode: StateFlow<AppThemeMode> = themePreferences.themeModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = when (_themeMode.value) {
            ThemeMode.DARK -> AppThemeMode.DARK_MODE
            ThemeMode.SYSTEM -> AppThemeMode.SYSTEM
            ThemeMode.LIGHT -> AppThemeMode.LIGHT_MODE
        }
    )

    private val _powerSavingMode = MutableStateFlow(preferences.powerSavingMode)
    val powerSavingMode: StateFlow<Boolean> = _powerSavingMode.asStateFlow()

    private val _dailyAppQuotaGB = MutableStateFlow(preferences.dailyAppQuotaGB)
    val dailyAppQuotaGB: StateFlow<Float> = _dailyAppQuotaGB.asStateFlow()

    private val _dailyAppAlertEnabled = MutableStateFlow(preferences.dailyAppAlertEnabled)
    val dailyAppAlertEnabled: StateFlow<Boolean> = _dailyAppAlertEnabled.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        if (preferences.appLanguage == "EN") AppLanguage.ENGLISH else AppLanguage.ARABIC
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _appSettings = MutableStateFlow(preferences.appSettings)
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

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

    val appUpdateState: StateFlow<AppUpdateUiState> = updateController.appUpdateState

    private var refreshAllJob: Job? = null
    private var appUsageJob: Job? = null
    private var rankJob: Job? = null

    init {
        speedMonitor.setPowerSaving(preferences.powerSavingMode)
        viewModelScope.launch {
            themePreferences.themeModeFlow.collect { dsMode ->
                val mapped = when (dsMode) {
                    AppThemeMode.SYSTEM -> ThemeMode.SYSTEM
                    AppThemeMode.DARK_MODE -> ThemeMode.DARK
                    AppThemeMode.LIGHT_MODE -> ThemeMode.LIGHT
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

                _simQuotas.value = simPlanManager.refreshAllSims(
                    simList = simList,
                    activeSlotIndex = _selectedSimIndex.value,
                    appLanguage = _appLanguage.value
                )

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

    private fun applyActiveSimStats(slotIndex: Int) {
        val snapshot = simPlanManager.getSnapshot(slotIndex, _simCards.value.size)
        _usageSummary.value = snapshot.summary
        _dataPlanQuota.value = snapshot.quota
        _dataForecast.value = snapshot.forecast

        quotaAlertCoordinator.checkForecastAlert(snapshot.forecast, _appLanguage.value)
    }

    fun sendTestNotification() {
        quotaAlertCoordinator.sendTestNotification(_appLanguage.value)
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
            quotaAlertCoordinator.checkAndAlertDailyAppQuota(
                apps = apps,
                selectedTimeRange = _selectedTimeRange.value,
                selectedSimIndex = _selectedSimIndex.value,
                globalDefaultGB = _dailyAppQuotaGB.value,
                isGlobalEnabled = _dailyAppAlertEnabled.value,
                appLanguage = _appLanguage.value,
                perAppConfigs = customAppLimits.value
            )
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

    fun saveAppCustomLimit(packageName: String, dailyLimitGB: Float, alertEnabled: Boolean) {
        viewModelScope.launch {
            appQuotaPreferences.saveAppCustomLimit(packageName, dailyLimitGB, alertEnabled)
            quotaAlertCoordinator.clearAppNotificationCache(packageName)
            loadAppUsage()
        }
    }

    fun removeAppCustomLimit(packageName: String) {
        viewModelScope.launch {
            appQuotaPreferences.removeAppCustomLimit(packageName)
            quotaAlertCoordinator.clearAppNotificationCache(packageName)
            loadAppUsage()
        }
    }

    fun updatePlanLimit(limitGB: Float) {
        val (updated, quotaMap) = simPlanManager.updatePlanLimit(
            activeSlot = _selectedSimIndex.value,
            simCount = _simCards.value.size,
            limitGB = limitGB,
            appLanguage = _appLanguage.value
        )
        _simQuotas.value = quotaMap
        _dataPlanQuota.value = updated.quota
        _dataForecast.value = updated.forecast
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

    fun setAppThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(themeMode)
            val appearance = when (themeMode) {
                AppThemeMode.SYSTEM -> ThemeMode.SYSTEM
                AppThemeMode.DARK_MODE -> ThemeMode.DARK
                AppThemeMode.LIGHT_MODE -> ThemeMode.LIGHT
            }
            preferences.themeMode = appearance.name
            _themeMode.value = appearance
        }
    }

    fun updateBillingCycleDay(day: Int) {
        preferences.setBillingCycleStartDay(_selectedSimIndex.value, day.coerceIn(1, 31))
        refreshAll()
    }

    fun toggleAlert80(enabled: Boolean) {
        _simQuotas.value = simPlanManager.updateAlert80(enabled, _simCards.value.size)
        _dataPlanQuota.value = _dataPlanQuota.value.copy(alertThreshold80 = enabled)
    }

    fun toggleAlert95(enabled: Boolean) {
        _simQuotas.value = simPlanManager.updateAlert95(enabled, _simCards.value.size)
        _dataPlanQuota.value = _dataPlanQuota.value.copy(alertThreshold95 = enabled)
    }

    fun updateDailyAppQuotaGB(limitGB: Float) {
        val clamped = limitGB.coerceIn(0.5f, 50.0f)
        preferences.dailyAppQuotaGB = clamped
        _dailyAppQuotaGB.value = clamped
        quotaAlertCoordinator.clearAppNotificationCache()
        loadAppUsage()
    }

    fun toggleDailyAppAlert(enabled: Boolean) {
        preferences.dailyAppAlertEnabled = enabled
        _dailyAppAlertEnabled.value = enabled
        if (enabled) loadAppUsage()
    }

    fun togglePowerSavingMode(enabled: Boolean) {
        preferences.powerSavingMode = enabled
        _powerSavingMode.value = enabled
        speedMonitor.setPowerSaving(enabled)
    }

    fun setAppLanguage(lang: AppLanguage) {
        preferences.appLanguage = lang.code
        _appLanguage.value = lang
    }

    private fun updateAppSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_appSettings.value)
        preferences.appSettings = next
        _appSettings.value = next
    }

    fun setLiquidGlass(enabled: Boolean) = updateAppSettings { it.copy(liquidGlass = enabled) }
    fun setGlassPerformance(enabled: Boolean) = updateAppSettings { it.copy(glassPerformance = enabled) }
    fun setProgressiveBlur(enabled: Boolean) = updateAppSettings { it.copy(progressiveBlur = enabled) }
    fun setReduceDynamicBlur(enabled: Boolean) = updateAppSettings { it.copy(reduceDynamicBlur = enabled) }
    fun setReduceAnimation(enabled: Boolean) = updateAppSettings { it.copy(reduceAnimation = enabled) }
    fun setForegroundMonitoringActive(active: Boolean) = speedMonitor.setForegroundActive(active)

    override fun onCleared() {
        super.onCleared()
        speedMonitor.stopMonitoring()
    }

    fun checkForAppUpdate(manual: Boolean = true) = updateController.checkForAppUpdate(manual)
    fun startInAppUpdateDownload(info: AppUpdateInfo) = updateController.startInAppUpdateDownload(info)
    fun installDownloadedUpdate(readyState: AppUpdateUiState.ReadyToInstall) =
        updateController.installDownloadedUpdate(readyState)
    fun requestInstallPermission() = updateController.requestInstallPermission()
    fun resumePendingInstallIfPermitted() = updateController.resumePendingInstallIfPermitted()
    fun dismissUpdateDialog() = updateController.dismissUpdateDialog()
}
