package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppCustomLimitConfig
import com.example.model.AppLanguage
import com.example.model.AppQuickFilter
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.model.InterfaceFilter
import com.example.model.TimeRange
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.ElasticFlamePullToRefreshBox
import com.example.ui.components.GlassContainer
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.IosLiquidGlassSearchBar
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalTopBarRow
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.components.telecomSoftPillBackground
import com.example.ui.components.telecomWellBackground
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.util.CachedAppIcon
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnalyticsScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val apps by viewModel.filteredAppUsage.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshingApps.collectAsStateWithLifecycle()
    val timeRange by viewModel.selectedTimeRange.collectAsStateWithLifecycle()
    val interfaceFilter by viewModel.selectedInterface.collectAsStateWithLifecycle()
    val quickFilter by viewModel.appQuickFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val customAppLimits by viewModel.customAppLimits.collectAsStateWithLifecycle()
    val dailyAppQuotaGB by viewModel.dailyAppQuotaGB.collectAsStateWithLifecycle()

    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()

    var selectedAppForCustomization by remember { mutableStateOf<AppUsageItem?>(null) }

    val totalFilteredBytes = remember(apps, interfaceFilter) {
        apps.sumOf { item ->
            when (interfaceFilter) {
                InterfaceFilter.ALL -> item.totalBytes
                InterfaceFilter.MOBILE -> item.mobileBytes
                InterfaceFilter.WIFI -> item.wifiBytes
            }
        }
    }
    val totalMobileBytes = remember(apps) { apps.sumOf { it.mobileBytes } }
    val totalWifiBytes = remember(apps) { apps.sumOf { it.wifiBytes } }

    ElasticFlamePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshAppUsage() },
        useScreenTopOverlay = true,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = chromePadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        // 1. Royal Cobalt Blue Hero Header + Overlapping White Filter & Search Card
        item(key = "analytics_royal_hero") {
            RoyalBlueHeroHeader(
                overlapDp = 42.dp,
                bottomPaddingAfterHero = 4.dp,
                headerContent = {
                    RoyalTopBarRow(
                        title = AppStrings.analyticsTitle(appLanguage),
                        subtitle = FormatUtils.formatBytes(totalFilteredBytes),
                        appLanguage = appLanguage,
                        showUsageTip = true
                    )
                },
                heroCardContent = {
                    TelecomCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        elevation = 5.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CyclingTimeRangeButton(
                                    currentRange = timeRange,
                                    appLanguage = appLanguage,
                                    onCycle = {
                                        haptics.performSegmentSwitch()
                                        val nextRange = when (timeRange) {
                                            TimeRange.TODAY -> TimeRange.WEEK
                                            TimeRange.WEEK -> TimeRange.MONTH
                                            TimeRange.MONTH -> TimeRange.TODAY
                                        }
                                        viewModel.setTimeRange(nextRange)
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                CyclingInterfaceFilterButton(
                                    currentFilter = interfaceFilter,
                                    appLanguage = appLanguage,
                                    onCycle = {
                                        haptics.performSegmentSwitch()
                                        val nextFilter = when (interfaceFilter) {
                                            InterfaceFilter.ALL -> InterfaceFilter.MOBILE
                                            InterfaceFilter.MOBILE -> InterfaceFilter.WIFI
                                            InterfaceFilter.WIFI -> InterfaceFilter.ALL
                                        }
                                        viewModel.setInterfaceFilter(nextFilter)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            IosLiquidGlassSearchBar(
                                query = searchQuery,
                                onQueryChange = { viewModel.setSearchQuery(it) },
                                placeholder = AppStrings.searchApps(appLanguage),
                                textFieldModifier = Modifier.testTag("app_search_field")
                            )

                            // Crisp Quick Filter Pills (Soft Ice Blue capsule when selected)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    AppQuickFilter.ALL to AppStrings.quickFilterAll(appLanguage),
                                    AppQuickFilter.MOBILE_HEAVY to AppStrings.quickFilterMobileHeavy(appLanguage),
                                    AppQuickFilter.CUSTOM_LIMITED to AppStrings.quickFilterLimited(appLanguage)
                                ).forEach { (filterOption, label) ->
                                    val isSelected = (quickFilter == filterOption)
                                    val pillBg = if (isSelected) {
                                        telecomSoftPillBackground(glassStyle, glassStyle.accentPrimary)
                                    } else {
                                        telecomWellBackground(glassStyle)
                                    }
                                    val pillBorder = if (isSelected) {
                                        glassStyle.accentPrimary.copy(alpha = 0.45f)
                                    } else {
                                        telecomHairlineBorder(glassStyle)
                                    }
                                    val pillText = if (isSelected) {
                                        glassStyle.accentPrimary
                                    } else {
                                        glassStyle.textSecondary
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .tactileSpringPress(
                                                pressedScale = 0.95f,
                                                onClick = {
                                                    haptics.performSegmentSwitch()
                                                    viewModel.setAppQuickFilter(filterOption)
                                                }
                                            )
                                            .clip(CircleShape)
                                            .background(pillBg)
                                            .border(1.dp, pillBorder, CircleShape)
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = pillText,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }

        if (!hasUsagePerm) {
            item(key = "analytics_perm") {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    UsagePermissionCard(
                        onRequestPermission = onRequestUsagePermission,
                        onOpenAppInfo = onOpenAppInfo,
                        appLanguage = appLanguage
                    )
                }
            }
        }

        if (isRefreshing) {
            item(key = "analytics_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = glassStyle.accentPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = AppStrings.analyzingNetwork(appLanguage),
                            color = glassStyle.textSecondary,
                            fontSize = dimensions.textBodyLarge
                        )
                    }
                }
            }
        } else if (apps.isEmpty()) {
            item(key = "analytics_empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.screenPaddingHorizontal, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IosLiquidGlassIconBadge(
                            icon = Icons.Default.Apps,
                            contentDescription = "No apps",
                            size = 56.dp,
                            iconSize = 28.dp,
                            tintColor = glassStyle.textTertiary,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || quickFilter != AppQuickFilter.ALL) {
                                AppStrings.noMatchingApps(appLanguage)
                            } else {
                                AppStrings.noAppTraffic(appLanguage)
                            },
                            color = glassStyle.textSecondary,
                            fontSize = dimensions.textBodyLarge
                        )
                    }
                }
            }
        } else {
            // Live Summary Strip
            item(key = "analytics_summary_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.screenPaddingHorizontal + 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.ARABIC) {
                            "${apps.size} تطبيق • اضغط للتفاصيل وتخصيص الحد"
                        } else {
                            "${apps.size} apps • Tap for details & limit"
                        },
                        color = glassStyle.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TelecomBadgePill(
                        text = FormatUtils.formatBytes(totalFilteredBytes),
                        containerColor = telecomSoftPillBackground(glassStyle, glassStyle.accentPrimary),
                        contentColor = glassStyle.accentPrimary
                    )
                }
            }

            if ((totalMobileBytes + totalWifiBytes) > 0L) {
                item(key = "analytics_network_split") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        NetworkSplitSummaryCard(
                            mobileBytes = totalMobileBytes,
                            wifiBytes = totalWifiBytes,
                            appLanguage = appLanguage
                        )
                    }
                }
            }

            if (apps.size >= 2 && totalFilteredBytes > 0L) {
                item(key = "stacked_share_distribution") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        TopUsageStackedDistributionCard(
                            apps = apps,
                            filter = interfaceFilter,
                            totalFilteredBytes = totalFilteredBytes,
                            appLanguage = appLanguage
                        )
                    }
                }
            }

            if (dimensions.isTablet) {
                items(apps.chunked(2), key = { chunk -> chunk.first().packageName }) { rowApps ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(dimensions.gridSpacing)
                    ) {
                        for (appItem in rowApps) {
                            val sanitizedPkg = appItem.packageName.replace('.', '_')
                            val config = customAppLimits[sanitizedPkg]
                            AppUsageCard(
                                item = appItem,
                                filter = interfaceFilter,
                                appLanguage = appLanguage,
                                customConfig = config,
                                onLongClick = { selectedAppForCustomization = appItem },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowApps.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(apps, key = { it.packageName }) { appItem ->
                    val sanitizedPkg = appItem.packageName.replace('.', '_')
                    val config = customAppLimits[sanitizedPkg]
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        AppUsageCard(
                            item = appItem,
                            filter = interfaceFilter,
                            appLanguage = appLanguage,
                            customConfig = config,
                            onLongClick = { selectedAppForCustomization = appItem }
                        )
                    }
                }
            }
        }
        }
    }

    if (selectedAppForCustomization != null) {
        val targetApp = selectedAppForCustomization!!
        val sanitizedPkg = targetApp.packageName.replace('.', '_')
        val existingConfig = customAppLimits[sanitizedPkg]
        val initialLimit = existingConfig?.dailyLimitGB ?: dailyAppQuotaGB
        val initialAlert = existingConfig?.alertEnabled ?: true

        AppInspectorBottomSheet(
            appItem = targetApp,
            initialDailyLimitGB = initialLimit,
            initialAlertEnabled = initialAlert,
            hasCustomLimit = (existingConfig != null),
            appLanguage = appLanguage,
            onDismiss = { selectedAppForCustomization = null },
            onSave = { limit, alertEnabled ->
                viewModel.saveAppCustomLimit(targetApp.packageName, limit, alertEnabled)
            },
            onRemoveCustomLimit = {
                viewModel.removeAppCustomLimit(targetApp.packageName)
            }
        )
    }
}

@Composable
private fun NetworkSplitSummaryCard(
    mobileBytes: Long,
    wifiBytes: Long,
    appLanguage: AppLanguage
) {
    val glassStyle = LocalLiquidGlass.current
    val combined = (mobileBytes + wifiBytes).coerceAtLeast(1L)
    val mobileFracTarget = (mobileBytes.toFloat() / combined.toFloat()).coerceIn(0f, 1f)
    val mobileFrac by animateFloatAsState(
        targetValue = mobileFracTarget,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "network_split_mobile"
    )
    val mobilePct = (mobileBytes * 100f / combined.toFloat())
    val wifiPct = 100f - mobilePct

    GlassContainer(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SignalCellularAlt,
                        contentDescription = AppStrings.filterCellular(appLanguage),
                        tint = glassStyle.accentPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${AppStrings.filterCellular(appLanguage)} • ${FormatUtils.formatBytes(mobileBytes)} (${FormatUtils.formatPercent(mobilePct, 0)})",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${FormatUtils.formatBytes(wifiBytes)} (${FormatUtils.formatPercent(wifiPct, 0)}) • ${AppStrings.filterWifi(appLanguage)}",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = AppStrings.filterWifi(appLanguage),
                        tint = glassStyle.accentSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(glassStyle.progressTrackBg),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (mobileFrac > 0.005f) {
                    Box(
                        modifier = Modifier
                            .weight(mobileFrac.coerceAtLeast(0.02f))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(glassStyle.accentPrimary)
                    )
                }
                val wifiFrac = (1f - mobileFrac).coerceAtLeast(0f)
                if (wifiFrac > 0.005f) {
                    Box(
                        modifier = Modifier
                            .weight(wifiFrac.coerceAtLeast(0.02f))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(glassStyle.accentSecondary)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopUsageStackedDistributionCard(
    apps: List<AppUsageItem>,
    filter: InterfaceFilter,
    totalFilteredBytes: Long,
    appLanguage: AppLanguage
) {
    val glassStyle = LocalLiquidGlass.current
    val segmentColors = listOf(
        glassStyle.accentPrimary,
        glassStyle.accentSecondary,
        Color(0xFF60A5FA),
        glassStyle.statusSafe,
        glassStyle.textTertiary.copy(alpha = 0.55f)
    )

    val valueFor: (AppUsageItem) -> Long = { item ->
        when (filter) {
            InterfaceFilter.ALL -> item.totalBytes
            InterfaceFilter.MOBILE -> item.mobileBytes
            InterfaceFilter.WIFI -> item.wifiBytes
        }
    }

    val topFour = apps.take(4)
    val topFourSum = topFour.sumOf(valueFor)
    val othersBytes = (totalFilteredBytes - topFourSum).coerceAtLeast(0L)

    val segments = buildList {
        topFour.forEachIndexed { idx, app ->
            val v = valueFor(app)
            if (v > 0L) {
                add(Triple(app.appName, v.toFloat() / totalFilteredBytes.toFloat(), segmentColors[idx]))
            }
        }
        if (othersBytes > 0L) {
            add(Triple(AppStrings.othersLabel(appLanguage), othersBytes.toFloat() / totalFilteredBytes.toFloat(), segmentColors[4]))
        }
    }

    if (segments.isEmpty()) return

    GlassContainer(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(15.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosLiquidGlassIconBadge(
                        icon = Icons.Default.PieChart,
                        contentDescription = null,
                        size = 28.dp,
                        iconSize = 15.dp,
                        tintColor = glassStyle.accentPrimary,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.stackedDistributionTitle(appLanguage),
                        color = glassStyle.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = FormatUtils.formatBytes(totalFilteredBytes),
                    fontFamily = HyperMonoFontFamily,
                    color = glassStyle.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(glassStyle.progressTrackBg),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                segments.forEach { (_, frac, color) ->
                    Box(
                        modifier = Modifier
                            .weight(frac.coerceAtLeast(0.03f))
                            .height(9.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                segments.take(3).forEach { (name, frac, color) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "$name ${(frac * 100f).roundToInt()}%",
                            color = glassStyle.textSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CyclingTimeRangeButton(
    currentRange: TimeRange,
    appLanguage: AppLanguage,
    onCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val shape = CircleShape

    val label = when (currentRange) {
        TimeRange.TODAY -> AppStrings.timeToday(appLanguage)
        TimeRange.WEEK -> AppStrings.timeWeek(appLanguage)
        TimeRange.MONTH -> AppStrings.timeMonth(appLanguage)
    }

    val icon: ImageVector = when (currentRange) {
        TimeRange.TODAY -> Icons.Default.Today
        TimeRange.WEEK -> Icons.Default.DateRange
        TimeRange.MONTH -> Icons.Default.CalendarMonth
    }

    val activeIndex = when (currentRange) {
        TimeRange.TODAY -> 0
        TimeRange.WEEK -> 1
        TimeRange.MONTH -> 2
    }

    val primaryBlue = glassStyle.accentPrimary

    Box(
        modifier = modifier
            .height(46.dp)
            .tactileSpringPress(pressedScale = 0.96f, onClick = onCycle)
            .clip(shape)
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), shape)
            .padding(horizontal = 10.dp)
            .testTag("cycle_time_range_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IosLiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = label,
                    size = 26.dp,
                    iconSize = 14.dp,
                    tintColor = primaryBlue,
                    shape = CircleShape
                )

                Spacer(modifier = Modifier.width(7.dp))

                AnimatedContent(
                    targetState = label,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(180))) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut(tween(140)))
                    },
                    label = "time_range_cycle_label"
                ) { targetLabel ->
                    Text(
                        text = targetLabel,
                        color = glassStyle.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..2) {
                    val isStepActive = (i == activeIndex)
                    Box(
                        modifier = Modifier
                            .width(if (isStepActive) 9.dp else 4.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isStepActive) primaryBlue else glassStyle.textTertiary.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun CyclingInterfaceFilterButton(
    currentFilter: InterfaceFilter,
    appLanguage: AppLanguage,
    onCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val shape = CircleShape

    val label = when (currentFilter) {
        InterfaceFilter.ALL -> AppStrings.filterAll(appLanguage)
        InterfaceFilter.MOBILE -> AppStrings.filterCellular(appLanguage)
        InterfaceFilter.WIFI -> AppStrings.filterWifi(appLanguage)
    }

    val icon: ImageVector = when (currentFilter) {
        InterfaceFilter.ALL -> Icons.Default.SwapVert
        InterfaceFilter.MOBILE -> Icons.Default.SignalCellularAlt
        InterfaceFilter.WIFI -> Icons.Default.Wifi
    }

    val targetTint = when (currentFilter) {
        InterfaceFilter.ALL -> glassStyle.accentPrimary
        InterfaceFilter.MOBILE -> glassStyle.accentSecondary
        InterfaceFilter.WIFI -> glassStyle.statusSafe
    }

    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = tween(durationMillis = 220),
        label = "interface_tint"
    )

    val activeIndex = when (currentFilter) {
        InterfaceFilter.ALL -> 0
        InterfaceFilter.MOBILE -> 1
        InterfaceFilter.WIFI -> 2
    }

    Box(
        modifier = modifier
            .height(46.dp)
            .tactileSpringPress(pressedScale = 0.96f, onClick = onCycle)
            .clip(shape)
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), shape)
            .padding(horizontal = 10.dp)
            .testTag("cycle_interface_filter_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IosLiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = label,
                    size = 26.dp,
                    iconSize = 14.dp,
                    tintColor = animatedTint,
                    shape = CircleShape
                )

                Spacer(modifier = Modifier.width(7.dp))

                AnimatedContent(
                    targetState = label,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(180))) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut(tween(140)))
                    },
                    label = "interface_filter_cycle_label"
                ) { targetLabel ->
                    Text(
                        text = targetLabel,
                        color = glassStyle.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..2) {
                    val isStepActive = (i == activeIndex)
                    Box(
                        modifier = Modifier
                            .width(if (isStepActive) 9.dp else 4.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isStepActive) animatedTint else glassStyle.textTertiary.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppUsageCard(
    item: AppUsageItem,
    filter: InterfaceFilter,
    appLanguage: AppLanguage,
    customConfig: AppCustomLimitConfig?,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val primaryBlue = glassStyle.accentPrimary

    GlassContainer(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = {
                    haptics.performConfirm()
                    onLongClick()
                },
                onLongClick = {
                    haptics.performConfirm()
                    onLongClick()
                }
            ),
        shape = RoundedCornerShape(20.dp),
        borderColor = if (customConfig != null) primaryBlue.copy(alpha = 0.55f) else null,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensions.appItemIconSize + 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(telecomWellBackground(glassStyle))
                        .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CachedAppIcon(
                        packageName = item.packageName,
                        appName = item.appName,
                        drawable = item.icon,
                        fallbackAccent = primaryBlue,
                        size = dimensions.appItemIconSize
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.appName,
                        color = glassStyle.textPrimary,
                        fontSize = dimensions.textTitleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val primaryBytes = when (filter) {
                        InterfaceFilter.ALL -> item.totalBytes
                        InterfaceFilter.MOBILE -> item.mobileBytes
                        InterfaceFilter.WIFI -> item.wifiBytes
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = FormatUtils.formatBytes(primaryBytes),
                            fontFamily = HyperMonoFontFamily,
                            color = primaryBlue,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (item.percentageOfTotal > 0f) {
                            Text(
                                text = "• ${FormatUtils.formatPercent(item.percentageOfTotal * 100f, 1)}",
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    if (customConfig != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val limitStr = if (customConfig.dailyLimitGB < 1f) {
                            "${(customConfig.dailyLimitGB * 1024f).roundToInt()} MB"
                        } else {
                            FormatUtils.formatGb(customConfig.dailyLimitGB)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(telecomSoftPillBackground(glassStyle, primaryBlue))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = if (customConfig.alertEnabled) Icons.Default.NotificationsActive else Icons.Default.Speed,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (appLanguage == AppLanguage.ARABIC) "$limitStr / يوم" else "$limitStr / day",
                                color = primaryBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Screenshot 1 right-side clean "Details" pill affordance
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(telecomWellBackground(glassStyle))
                        .border(1.dp, telecomHairlineBorder(glassStyle), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.ARABIC) "تفاصيل" else "Details",
                        color = glassStyle.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Clean Cellular vs Wi-Fi stats + crisp blue progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SignalCellularAlt,
                        contentDescription = AppStrings.filterCellular(appLanguage),
                        tint = primaryBlue,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = FormatUtils.formatBytes(item.mobileBytes),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = AppStrings.filterWifi(appLanguage),
                        tint = glassStyle.accentSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = FormatUtils.formatBytes(item.wifiBytes),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val barFraction by animateFloatAsState(
                targetValue = item.percentageOfTotal.coerceIn(0f, 1f),
                animationSpec = tween(550, easing = FastOutSlowInEasing),
                label = "app_usage_bar"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(glassStyle.progressTrackBg)
            ) {
                if (barFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barFraction)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(glassStyle.accentSecondary, primaryBlue)
                                )
                            )
                    )
                }
            }
        }
    }
}


