package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.model.InterfaceFilter
import com.example.model.TimeRange
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.DualSeriesGridChartCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.SegmentedArchGauge
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNavigateBack: () -> Unit,
    onShowUsageTip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val apps by viewModel.filteredAppUsage.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshingApps.collectAsStateWithLifecycle()
    val timeRange by viewModel.selectedTimeRange.collectAsStateWithLifecycle()
    val interfaceFilter by viewModel.selectedInterface.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val customAppLimits by viewModel.customAppLimits.collectAsStateWithLifecycle()
    val dailyAppQuotaGB by viewModel.dailyAppQuotaGB.collectAsStateWithLifecycle()
    val quota by viewModel.dataPlanQuota.collectAsStateWithLifecycle()

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var showSearchBar by remember { mutableStateOf(false) }
    var inspectedApp by remember { mutableStateOf<AppUsageItem?>(null) }

    inspectedApp?.let { targetApp ->
        val sanitizedPkg = targetApp.packageName.replace('.', '_')
        val existingConfig = customAppLimits[sanitizedPkg]
        AppInspectorBottomSheet(
            appItem = targetApp,
            initialDailyLimitGB = existingConfig?.dailyLimitGB ?: dailyAppQuotaGB,
            initialAlertEnabled = existingConfig?.alertEnabled ?: true,
            hasCustomLimit = (existingConfig != null),
            appLanguage = appLanguage,
            onDismiss = { inspectedApp = null },
            onSave = { limit, alertEnabled ->
                viewModel.saveAppCustomLimit(targetApp.packageName, limit, alertEnabled)
            },
            onRemoveCustomLimit = {
                viewModel.removeAppCustomLimit(targetApp.packageName)
            }
        )
    }

    val totalFilteredBytes = remember(apps, interfaceFilter) {
        apps.sumOf { item ->
            when (interfaceFilter) {
                InterfaceFilter.ALL -> item.totalBytes
                InterfaceFilter.MOBILE -> item.mobileBytes
                InterfaceFilter.WIFI -> item.wifiBytes
            }
        }
    }
    val planLimitBytes = (quota.planLimitGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val archFraction = (totalFilteredBytes.toDouble() / planLimitBytes.toDouble()).toFloat().coerceIn(0f, 1f)
    val archPercent = ((totalFilteredBytes.toDouble() / planLimitBytes.toDouble()) * 100.0).toFloat().coerceAtMost(999f)

    val mobileSeries = remember(apps) {
        val top = apps.take(8)
        when {
            top.isEmpty() -> emptyList()
            top.size == 1 -> {
                val mb = (top[0].mobileBytes / (1024f * 1024f)).coerceAtLeast(0f)
                listOf(mb, mb)
            }
            else -> top.reversed().map { (it.mobileBytes / (1024f * 1024f)).coerceAtLeast(0f) }
        }
    }
    val wifiSeries = remember(apps) {
        val top = apps.take(8)
        when {
            top.isEmpty() -> emptyList()
            top.size == 1 -> {
                val mb = (top[0].wifiBytes / (1024f * 1024f)).coerceAtLeast(0f)
                listOf(mb, mb)
            }
            else -> top.reversed().map { (it.wifiBytes / (1024f * 1024f)).coerceAtLeast(0f) }
        }
    }

    val rangeLabel = when (timeRange) {
        TimeRange.TODAY -> AppStrings.timeToday(appLanguage)
        TimeRange.WEEK -> AppStrings.timeWeek(appLanguage)
        TimeRange.MONTH -> AppStrings.timeMonth(appLanguage)
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshAppUsage() },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = chromePadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Centered Subscreen Header matching Screen 2
            item(key = "usage_header") {
                LuxurySubscreenHeader(
                    title = if (isArabic) "استهلاك التطبيقات" else "Resource Usage",
                    onLeftClick = {
                        haptics.performSegmentSwitch()
                        onNavigateBack()
                    },
                    leftContentDescription = AppStrings.backToPrevious(appLanguage),
                    rightAction = {
                        LuxuryCircleButton(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Tips",
                            onClick = {
                                haptics.performSegmentSwitch()
                                onShowUsageTip()
                            },
                            tint = theme.textPrimary
                        )
                    }
                )
            }

            if (!hasUsagePerm) {
                item(key = "usage_permission") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        UsagePermissionCard(
                            appLanguage = appLanguage,
                            onRequestPermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo
                        )
                    }
                }
            }

            // 2. Ultra-Luxury 270° Chronograph Usage Dial
            item(key = "segmented_arch_gauge") {
                val usageCaption = (if (isArabic) "الاستهلاك: " else "Usage: ") +
                    FormatUtils.formatPercent(archPercent, 1)
                val allocatedCaption = (if (isArabic) "من باقة " else "of ") +
                    FormatUtils.formatGb(quota.planLimitGB) +
                    (if (isArabic) " المخصصة" else " allocated")
                val totalMobileBytes = remember(apps) { apps.sumOf { it.mobileBytes } }
                val totalWifiBytes = remember(apps) { apps.sumOf { it.wifiBytes } }
                val mobileShareFrac = remember(totalMobileBytes, totalWifiBytes) {
                    val sum = (totalMobileBytes + totalWifiBytes).coerceAtLeast(1L)
                    (totalMobileBytes.toFloat() / sum.toFloat()).coerceIn(0f, 1f)
                }

                StaggeredLuxuryEntrance(index = 0) {
                    SegmentedArchGauge(
                        usageFraction = archFraction,
                        topCaption = usageCaption,
                        centerValue = FormatUtils.formatBytes(totalFilteredBytes),
                        bottomCaption = allocatedCaption,
                        mobileSummary = FormatUtils.formatBytes(totalMobileBytes),
                        wifiSummary = FormatUtils.formatBytes(totalWifiBytes),
                        mobileShareFraction = mobileShareFrac,
                        modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)
                    )
                }
            }

            // 3. Slim Filter Pills Row + Collapsible Search
            item(key = "slim_filter_pills") {
                AnalyticsFilterControls(
                    rangeLabel = rangeLabel,
                    timeRange = timeRange,
                    interfaceFilter = interfaceFilter,
                    searchQuery = searchQuery,
                    showSearchBar = showSearchBar,
                    appLanguage = appLanguage,
                    onCycleTimeRange = {
                        val next = when (timeRange) {
                            TimeRange.TODAY -> TimeRange.WEEK
                            TimeRange.WEEK -> TimeRange.MONTH
                            TimeRange.MONTH -> TimeRange.TODAY
                        }
                        viewModel.setTimeRange(next)
                    },
                    onCycleInterface = {
                        val next = when (interfaceFilter) {
                            InterfaceFilter.ALL -> InterfaceFilter.MOBILE
                            InterfaceFilter.MOBILE -> InterfaceFilter.WIFI
                            InterfaceFilter.WIFI -> InterfaceFilter.ALL
                        }
                        viewModel.setInterfaceFilter(next)
                    },
                    onToggleSearchBar = { showSearchBar = !showSearchBar },
                    onSearchQueryChange = { viewModel.setSearchQuery(it) }
                )
            }

            // 4. Dual-Series Grid Chart Card (Mobile vs Wi-Fi) matching Screen 2
            item(key = "dual_series_chart") {
                val formatted = FormatUtils.formatBytes(totalFilteredBytes)
                val parts = formatted.split(" ")
                val valuePart = parts.getOrElse(0) { formatted }
                val unitPart = parts.getOrElse(1) { "" }

                StaggeredLuxuryEntrance(index = 1) {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    DualSeriesGridChartCard(
                        title = if (isArabic) "توزيع الاستهلاك" else "Traffic Performance",
                        headlineValue = valuePart,
                        headlineUnit = unitPart,
                        primarySeries = mobileSeries,
                        secondarySeries = wifiSeries,
                        primaryLabel = if (isArabic) "بيانات الجوال" else "Mobile Data",
                        secondaryLabel = if (isArabic) "واي فاي" else "Wi-Fi",
                        periodLabel = rangeLabel
                    )
                }
                }
            }

            // 5. Crisp Tabular App List Card matching Screen 2 bottom table
            item(key = "apps_table_card") {
                StaggeredLuxuryEntrance(index = 2) {
                    AnalyticsAppsTableCard(
                        apps = apps,
                        isRefreshing = isRefreshing,
                        timeRange = timeRange,
                        interfaceFilter = interfaceFilter,
                        searchQuery = searchQuery,
                        billingCycleStartDay = quota.billingCycleStartDay,
                        customAppLimits = customAppLimits,
                        dailyAppQuotaGB = dailyAppQuotaGB,
                        appLanguage = appLanguage,
                        onInspectApp = { inspectedApp = it }
                    )
                }
            }
        }
    }
}
