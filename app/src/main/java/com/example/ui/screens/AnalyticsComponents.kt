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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCustomLimitConfig
import com.example.data.NetworkStatsRepository
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.model.InterfaceFilter
import com.example.model.TimeRange
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxurySearchBar
import com.example.ui.components.LuxuryShimmerAppListPlaceholder
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.util.CachedAppIcon

@Composable
internal fun AnalyticsFilterControls(
    rangeLabel: String,
    timeRange: TimeRange,
    interfaceFilter: InterfaceFilter,
    searchQuery: String,
    showSearchBar: Boolean,
    appLanguage: AppLanguage,
    onCycleTimeRange: () -> Unit,
    onCycleInterface: () -> Unit,
    onToggleSearchBar: () -> Unit,
    onSearchQueryChange: (String) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()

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
            SlimCyclePill(
                text = rangeLabel,
                leadingIcon = Icons.Default.Schedule,
                isHighlighted = timeRange != TimeRange.TODAY,
                onClick = {
                    haptics.performSegmentSwitch()
                    onCycleTimeRange()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("cycle_time_range_pill")
            )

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
                    onCycleInterface()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("cycle_interface_pill")
            )

            LuxuryCircleButton(
                icon = Icons.Default.Search,
                contentDescription = AppStrings.searchApps(appLanguage),
                onClick = {
                    haptics.performSegmentSwitch()
                    onToggleSearchBar()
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
                onQueryChange = onSearchQueryChange,
                placeholder = AppStrings.searchApps(appLanguage),
                textFieldModifier = Modifier.testTag("app_search_field")
            )
        }
    }
}

@Composable
internal fun AnalyticsAppsTableCard(
    apps: List<AppUsageItem>,
    isRefreshing: Boolean,
    timeRange: TimeRange,
    interfaceFilter: InterfaceFilter,
    searchQuery: String,
    billingCycleStartDay: Int,
    customAppLimits: Map<String, AppCustomLimitConfig>,
    dailyAppQuotaGB: Float,
    appLanguage: AppLanguage,
    onInspectApp: (AppUsageItem) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
        LuxuryCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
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
                    TimeRange.MONTH -> NetworkStatsRepository
                        .calculateDaysElapsedInCycle(billingCycleStartDay)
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
                                onInspectApp(app)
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
