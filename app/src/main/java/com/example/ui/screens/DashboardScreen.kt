package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.model.NetworkType
import com.example.model.QuotaStatus
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.ConcentricDottedRadialGauge
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryDashboardHeader
import com.example.ui.components.LuxuryPillCtaButton
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNavigateToForecast: () -> Unit,
    onNavigateToRank: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedSample by viewModel.speedSample.collectAsStateWithLifecycle()
    val usageSummary by viewModel.usageSummary.collectAsStateWithLifecycle()
    val quota by viewModel.dataPlanQuota.collectAsStateWithLifecycle()
    val simCards by viewModel.simCards.collectAsStateWithLifecycle()
    val selectedSimIndex by viewModel.selectedSimIndex.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isDashboardRefreshing.collectAsStateWithLifecycle()
    val topApps by viewModel.topConsumingApps.collectAsStateWithLifecycle()
    val customAppLimits by viewModel.customAppLimits.collectAsStateWithLifecycle()
    val dailyAppQuotaGB by viewModel.dailyAppQuotaGB.collectAsStateWithLifecycle()

    var showEditCapDialog by remember { mutableStateOf(false) }
    var inspectedApp by remember { mutableStateOf<AppUsageItem?>(null) }

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    if (showEditCapDialog) {
        UnifiedPlanConfigSheet(
            quota = quota,
            mobileTodayBytes = usageSummary.mobileTodayBytes,
            appLanguage = appLanguage,
            onDismiss = { showEditCapDialog = false },
            onSave = { limitGB, cycleDay, alert80, alert95 ->
                viewModel.saveUnifiedPlanConfig(
                    limitGB = limitGB,
                    billingCycleDay = cycleDay,
                    alert80 = alert80,
                    alert95 = alert95
                )
                showEditCapDialog = false
            }
        )
    }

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

    val limitBytes = (quota.planLimitGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val remainingBytes = (limitBytes - quota.usedBytes).coerceAtLeast(0L)
    val healthFraction = (remainingBytes.toDouble() / limitBytes.toDouble()).toFloat().coerceIn(0f, 1f)
    val healthPercent = healthFraction * 100f

    val currentDayKey = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
    val dateSubtitle = remember(appLanguage, currentDayKey) {
        val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.ENGLISH
        SimpleDateFormat("EEEE, d MMM yyyy", locale).format(Date())
    }

    val statusColor = when (quota.status) {
        QuotaStatus.SAFE -> theme.statusSafe
        QuotaStatus.WARNING -> theme.statusWarning
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> theme.statusDanger
    }
    val statusBadgeText = when (quota.status) {
        QuotaStatus.SAFE -> if (isArabic) "ممتاز" else "VERY GOOD"
        QuotaStatus.WARNING -> if (isArabic) "تنبيه" else "MONITOR"
        QuotaStatus.CRITICAL -> if (isArabic) "حرج" else "CRITICAL"
        QuotaStatus.EXCEEDED -> if (isArabic) "تجاوز الحد" else "EXCEEDED"
    }

    val centerIcon = when (speedSample.connectionType) {
        NetworkType.WIFI -> Icons.Default.Wifi
        NetworkType.OFFLINE -> Icons.Default.DataUsage
        else -> Icons.Default.CellTower
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshAll() },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = chromePadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Airy Top Bar matching Screen 1
            item(key = "dashboard_header") {
                LuxuryDashboardHeader(
                    title = "HyperNet",
                    subtitle = "${speedSample.localizedConnectionName(appLanguage)} · $dateSubtitle",
                    isLive = speedSample.connectionType != NetworkType.OFFLINE,
                    trailingActions = {
                        LuxuryCircleButton(
                            icon = Icons.Default.AutoAwesome,
                            contentDescription = AppStrings.navForecast(appLanguage),
                            onClick = {
                                haptics.performSegmentSwitch()
                                onNavigateToForecast()
                            },
                            tint = theme.accentPrimary,
                            testTagName = "dashboard_forecast_btn"
                        )
                        LuxuryCircleButton(
                            icon = Icons.Default.EmojiEvents,
                            contentDescription = AppStrings.navRank(appLanguage),
                            onClick = {
                                haptics.performSegmentSwitch()
                                onNavigateToRank()
                            },
                            tint = theme.textPrimary,
                            testTagName = "dashboard_rank_btn"
                        )
                    }
                )
            }

            // Optional Dual SIM selector pill (shown only when 2+ SIMs exist)
            if (simCards.size >= 2) {
                item(key = "sim_switcher") {
                    DualSimSelectorPill(
                        simCards = simCards,
                        selectedSimIndex = selectedSimIndex,
                        onSelectSim = { viewModel.setSimIndex(it) }
                    )
                }
            }

            // Permission Banner (only when missing)
            if (!hasUsagePerm) {
                item(key = "usage_permission_banner") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        UsagePermissionCard(
                            appLanguage = appLanguage,
                            onRequestPermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo
                        )
                    }
                }
            }

            // 2. Hero Concentric Dotted Radial Ring Gauge + Electric Blue Pill CTA
            item(key = "hero_radial_gauge") {
                StaggeredLuxuryEntrance(index = 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ConcentricDottedRadialGauge(
                        progressFraction = healthFraction,
                        centerIcon = centerIcon,
                        heroValue = FormatUtils.formatPercent(healthPercent, 1),
                        subtitle = if (isArabic) "رصيد الباقة المتاح" else "Plan Allowance",
                        statusLabel = statusBadgeText,
                        statusColor = statusColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    LuxuryPillCtaButton(
                        text = if (isArabic) "فحص وضبط الباقة" else "Inspect Plan & Cap",
                        leadingIcon = Icons.Default.Tune,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = {
                            haptics.performConfirm()
                            showEditCapDialog = true
                        },
                            testTagName = "edit_plan_cap_button"
                        )
                    }
                }
            }

            // 3. Asymmetric Bento Hero Layout: Featured Obsidian Plan Card + Asymmetric Today Mobile/Wi-Fi Tiles
            item(key = "summary_two_cards") {
                StaggeredLuxuryEntrance(index = 1) {
                    DashboardBentoSummarySection(
                        quota = quota,
                        usageSummary = usageSummary,
                        remainingBytes = remainingBytes,
                        healthFraction = healthFraction,
                        statusColor = statusColor,
                        appLanguage = appLanguage,
                        onEditPlanClick = { showEditCapDialog = true },
                        onAnalyticsClick = onNavigateToAnalytics
                    )
                }
            }

            // 4. Minimalist Bottom Card: Top Apps Today with #1 Spotlight & Dual-Tone Split Ratio Bars
            item(key = "top_apps_card") {
                StaggeredLuxuryEntrance(index = 2) {
                    DashboardTopAppsCard(
                        topApps = topApps,
                        isRefreshing = isRefreshing,
                        appLanguage = appLanguage,
                        onViewAllClick = onNavigateToAnalytics,
                        onInspectApp = { inspectedApp = it }
                    )
                }
            }
        }
    }
}
