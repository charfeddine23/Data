package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxurySearchBar
import com.example.ui.components.LuxuryShimmerAppListPlaceholder
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.SegmentedArchGauge
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.util.CachedAppIcon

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.screenPaddingHorizontal),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cycle Time Range Pill
                        SlimCyclePill(
                            text = rangeLabel,
                            leadingIcon = Icons.Default.Schedule,
                            isHighlighted = timeRange != TimeRange.TODAY,
                            onClick = {
                                haptics.performSegmentSwitch()
                                val next = when (timeRange) {
                                    TimeRange.TODAY -> TimeRange.WEEK
                                    TimeRange.WEEK -> TimeRange.MONTH
                                    TimeRange.MONTH -> TimeRange.TODAY
                                }
                                viewModel.setTimeRange(next)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cycle_time_range_pill")
                        )

                        // Cycle Interface Filter Pill
                        val ifaceLabel = when (interfaceFilter) {
                            InterfaceFilter.ALL -> AppStrings.filterAll(appLanguage)
                            InterfaceFilter.MOBILE -> AppStrings.filterCellular(appLanguage)
                            InterfaceFilter.WIFI -> AppStrings.filterWifi(appLanguage)
                        }
                        val ifaceIcon = when (interfaceFilter) {
                            InterfaceFilter.ALL -> Icons.Default.Layers
                            InterfaceFilter.MOBILE -> Icons.Default.CellTower
                            InterfaceFilter.WIFI -> Icons.Default.Wifi
                        }
                        SlimCyclePill(
                            text = ifaceLabel,
                            leadingIcon = ifaceIcon,
                            isHighlighted = interfaceFilter != InterfaceFilter.ALL,
                            onClick = {
                                haptics.performSegmentSwitch()
                                val next = when (interfaceFilter) {
                                    InterfaceFilter.ALL -> InterfaceFilter.MOBILE
                                    InterfaceFilter.MOBILE -> InterfaceFilter.WIFI
                                    InterfaceFilter.WIFI -> InterfaceFilter.ALL
                                }
                                viewModel.setInterfaceFilter(next)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cycle_interface_pill")
                        )

                        // Search Toggle Circle
                        LuxuryCircleButton(
                            icon = Icons.Default.Search,
                            contentDescription = AppStrings.searchApps(appLanguage),
                            onClick = {
                                haptics.performSegmentSwitch()
                                showSearchBar = !showSearchBar
                            },
                            tint = if (showSearchBar || searchQuery.isNotEmpty()) theme.accentPrimary else theme.textPrimary,
                            size = 42.dp,
                            iconSize = 18.dp,
                            testTagName = "toggle_app_search_button"
                        )
                    }

                    AnimatedVisibility(visible = showSearchBar || searchQuery.isNotEmpty()) {
                        LuxurySearchBar(
                            query = searchQuery,
                            onQueryChange = { viewModel.setSearchQuery(it) },
                            placeholder = AppStrings.searchApps(appLanguage),
                            textFieldModifier = Modifier.testTag("app_search_field")
                        )
                    }
                }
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
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        // Table Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "التطبيق" else "Application",
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1.5f)
                            )
                            Text(
                                text = if (isArabic) "الاستهلاك" else "Traffic",
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.9f)
                            )
                            Text(
                                text = if (isArabic) "الحالة" else "Status",
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.95f)
                            )
                        }

                        LuxuryHairlineDivider()

                        if (isRefreshing && apps.isEmpty()) {
                            LuxuryShimmerAppListPlaceholder(
                                rowCount = 5,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        } else if (apps.isEmpty()) {
                            LuxuryEmptyState(
                                icon = if (searchQuery.isNotBlank()) Icons.Default.SearchOff else Icons.Default.DataUsage,
                                title = if (searchQuery.isNotBlank()) AppStrings.noMatchingApps(appLanguage)
                                else AppStrings.noAppTraffic(appLanguage),
                                subtitle = if (searchQuery.isNotBlank()) {
                                    if (isArabic) "جرّب البحث باسم تطبيق مختلف أو تغيير الفلتر" else "Try another app name or reset the filter"
                                } else null
                            )
                        } else {
                            val periodMultiplierDays = when (timeRange) {
                                TimeRange.TODAY -> 1L
                                TimeRange.WEEK -> 7L
                                TimeRange.MONTH -> com.example.data.NetworkStatsRepository
                                    .calculateDaysElapsedInCycle(quota.billingCycleStartDay)
                                    .toLong()
                                    .coerceAtLeast(1L)
                            }
                            val displayedApps = apps.take(40)
                            displayedApps.forEachIndexed { idx, app ->
                                val itemBytes = when (interfaceFilter) {
                                    InterfaceFilter.ALL -> app.totalBytes
                                    InterfaceFilter.MOBILE -> app.mobileBytes
                                    InterfaceFilter.WIFI -> app.wifiBytes
                                }
                                val sanitizedPkg = app.packageName.replace('.', '_')
                                val customCfg = customAppLimits[sanitizedPkg]
                                val limitGb = customCfg?.dailyLimitGB ?: dailyAppQuotaGB
                                val limitAppBytes = (limitGb * 1024L * 1024L * 1024L * periodMultiplierDays)
                                    .toLong()
                                    .coerceAtLeast(1L)
                                val ratio = (itemBytes.toFloat() / limitAppBytes.toFloat())

                                val (dotColor, statusText) = when {
                                    ratio >= 1.0f -> theme.statusDanger to (if (isArabic) "تجاوز" else "Critical")
                                    ratio >= 0.70f -> theme.statusWarning to (if (isArabic) "مرتفع" else "High")
                                    else -> theme.statusSafe to (if (isArabic) "طبيعي" else "Normal")
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .tactileSpringPress {
                                            haptics.performSegmentSwitch()
                                            inspectedApp = app
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1.5f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CachedAppIcon(
                                            packageName = app.packageName,
                                            appName = app.appName,
                                            drawable = app.icon,
                                            fallbackAccent = theme.accentPrimary,
                                            size = 26.dp,
                                            cornerRadius = 8.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.appName,
                                                color = theme.textPrimary,
                                                fontFamily = HyperDisplayFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(5.dp))
                                            val appTotalSafe = app.totalBytes.coerceAtLeast(1L)
                                            val mobileShare = (app.mobileBytes.toFloat() / appTotalSafe.toFloat()).coerceIn(0f, 1f)
                                            DualSplitProgressTrack(
                                                totalFraction = ratio.coerceIn(0.04f, 1f),
                                                primaryShareOfTotal = mobileShare,
                                                primaryColor = theme.accentPrimary,
                                                secondaryColor = theme.chartSecondary,
                                                height = 3.dp
                                            )
                                        }
                                    }

                                    Text(
                                        text = FormatUtils.formatBytes(itemBytes),
                                        color = theme.textPrimary,
                                        fontFamily = HyperMonoFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.weight(0.9f)
                                    )

                                    Row(
                                        modifier = Modifier.weight(0.95f),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = statusText,
                                            color = dotColor,
                                            fontFamily = HyperDisplayFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (idx < displayedApps.lastIndex) {
                                    LuxuryHairlineDivider()
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun SlimCyclePill(
    text: String,
    leadingIcon: ImageVector,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val bgColor = if (isHighlighted) {
        theme.accentPrimary.copy(alpha = if (theme.isDark) 0.16f else 0.10f)
    } else {
        theme.cardBackground
    }
    val borderColor = if (isHighlighted) {
        theme.accentPrimary.copy(alpha = 0.45f)
    } else {
        theme.borderColor.copy(alpha = 0.85f)
    }
    val iconColor = if (isHighlighted) theme.accentPrimary else theme.textSecondary
    val textColor = if (isHighlighted) theme.accentPrimary else theme.textPrimary

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(0.75.dp, borderColor, CircleShape)
            .tactileSpringPress(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = textColor,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
