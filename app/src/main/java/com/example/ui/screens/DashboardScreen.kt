package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.model.NetworkType
import com.example.model.QuotaStatus
import com.example.ui.MainViewModel
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.BentoProgressTrack
import com.example.ui.components.ConcentricDottedRadialGauge
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LivePulseDot
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryDashboardHeader
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxuryObsidianHeroCard
import com.example.ui.components.LuxuryPillCtaButton
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.util.CachedAppIcon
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
    onNavigateToSpeed: () -> Unit = {},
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

    val dateSubtitle = remember(appLanguage) {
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
                    subtitle = "${speedSample.connectionName} · $dateSubtitle",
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(theme.cardBackground)
                                .border(1.dp, theme.borderColor, CircleShape)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            simCards.take(2).forEachIndexed { index, sim ->
                                val selected = (selectedSimIndex == index)
                                Row(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) theme.accentPrimary else Color.Transparent)
                                        .tactileSpringPress {
                                            haptics.performSegmentSwitch()
                                            viewModel.setSimIndex(index)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SimCard,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else theme.textSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = sim.carrierName.ifBlank { "SIM ${index + 1}" },
                                        color = if (selected) Color.White else theme.textSecondary,
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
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

            // 2. Live Speed Telemetry Pill + Hero Concentric Dotted Radial Ring Gauge + Electric Blue Pill CTA
            item(key = "hero_radial_gauge") {
                val isOnline = speedSample.connectionType != NetworkType.OFFLINE
                val pingLabel = if (isOnline && speedSample.pingMs >= 0L) {
                    " · ${speedSample.pingMs} ${AppStrings.ms(appLanguage)}"
                } else {
                    ""
                }

                StaggeredLuxuryEntrance(index = 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(theme.cardBackground)
                                .border(
                                    width = 1.dp,
                                    color = if (isOnline) theme.statusSafe.copy(alpha = 0.30f) else theme.borderColor,
                                    shape = CircleShape
                                )
                                .tactileSpringPress(pressedScale = 0.96f) {
                                    haptics.performSegmentSwitch()
                                    onNavigateToSpeed()
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("dashboard_live_speed_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LivePulseDot(
                            color = if (isOnline) theme.statusSafe else theme.statusDanger,
                            isActive = isOnline,
                            size = 7.dp
                        )
                        AnimatedMetricValue(
                            text = if (isOnline) speedSample.downloadFormatted else AppStrings.disconnected(appLanguage),
                            color = theme.textPrimary,
                            fontSize = 13.sp,
                            fontFamily = if (isOnline) HyperMonoFontFamily else HyperDisplayFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        if (pingLabel.isNotEmpty()) {
                            Text(
                                text = pingLabel,
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = AppStrings.navSpeed(appLanguage),
                            tint = theme.textTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                val totalTodayBytes = (usageSummary.mobileTodayBytes + usageSummary.wifiTodayBytes).coerceAtLeast(1L)
                val mobileShare = (usageSummary.mobileTodayBytes.toFloat() / totalTodayBytes.toFloat()).coerceIn(0f, 1f)
                val wifiShare = (1f - mobileShare).coerceIn(0f, 1f)

                StaggeredLuxuryEntrance(index = 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LuxuryObsidianHeroCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            accentGlow = statusColor,
                            contentPadding = PaddingValues(18.dp),
                            onClick = {
                                haptics.performSegmentSwitch()
                                showEditCapDialog = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LuxuryIconBadge(
                                        icon = Icons.Default.Insights,
                                        contentDescription = null,
                                        size = 30.dp,
                                        iconSize = 16.dp,
                                        tintColor = statusColor,
                                        backgroundColor = statusColor.copy(alpha = 0.18f),
                                        shape = CircleShape
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = AppStrings.remaining(appLanguage),
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                LuxuryBadgePill(
                                    text = AppStrings.daysRemaining(quota.daysRemaining, appLanguage),
                                    containerColor = Color.White.copy(alpha = 0.12f),
                                    contentColor = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                AnimatedMetricValue(
                                    text = FormatUtils.formatBytes(remainingBytes),
                                    color = Color.White,
                                    fontFamily = HyperMonoFontFamily,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${FormatUtils.formatBytes(quota.usedBytes)} / ${FormatUtils.formatGb(quota.planLimitGB)}",
                                    color = Color.White.copy(alpha = 0.68f),
                                    fontFamily = HyperMonoFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            BentoProgressTrack(
                                fraction = healthFraction,
                                fillColor = statusColor,
                                height = 4.5.dp,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Primary Bento Tile (1.15f): Today Mobile
                            LuxuryCard(
                                modifier = Modifier.weight(1.15f),
                                cornerRadius = 22.dp,
                                contentPadding = PaddingValues(16.dp),
                                accentGlow = theme.accentPrimary,
                                onClick = {
                                    haptics.performSegmentSwitch()
                                    onNavigateToAnalytics()
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LuxuryIconBadge(
                                        icon = Icons.Default.SignalCellularAlt,
                                        contentDescription = null,
                                        size = 28.dp,
                                        iconSize = 15.dp,
                                        shape = CircleShape
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "الجوال اليوم" else "Today Mobile",
                                        color = theme.textSecondary,
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                AnimatedMetricValue(
                                    text = FormatUtils.formatBytes(usageSummary.mobileTodayBytes),
                                    color = theme.textPrimary,
                                    fontFamily = HyperMonoFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${FormatUtils.formatPercent(mobileShare * 100f, 0)} " +
                                        (if (isArabic) "من اليوم" else "of today"),
                                    color = theme.accentPrimary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                DualSplitProgressTrack(
                                    totalFraction = 1f,
                                    primaryShareOfTotal = mobileShare,
                                    primaryColor = theme.accentPrimary,
                                    secondaryColor = theme.chartSecondary,
                                    height = 4.dp
                                )
                            }

                            // Secondary Bento Tile (0.85f): Today Wi-Fi
                            LuxuryCard(
                                modifier = Modifier.weight(0.85f),
                                cornerRadius = 22.dp,
                                contentPadding = PaddingValues(16.dp),
                                accentGlow = theme.chartSecondary,
                                onClick = {
                                    haptics.performSegmentSwitch()
                                    onNavigateToAnalytics()
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LuxuryIconBadge(
                                        icon = Icons.Default.Wifi,
                                        contentDescription = null,
                                        size = 28.dp,
                                        iconSize = 15.dp,
                                        tintColor = theme.chartSecondary,
                                        shape = CircleShape
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "واي فاي" else "Wi-Fi",
                                        color = theme.textSecondary,
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                AnimatedMetricValue(
                                    text = FormatUtils.formatBytes(usageSummary.wifiTodayBytes),
                                    color = theme.textPrimary,
                                    fontFamily = HyperMonoFontFamily,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isArabic) "اليوم" else "Today",
                                    color = theme.chartSecondary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                BentoProgressTrack(
                                    fraction = wifiShare,
                                    fillColor = theme.chartSecondary,
                                    height = 4.dp
                                )
                            }
                        }
                    }
                }
            }

            // 4. Minimalist Bottom Card: Top Apps Today with #1 Spotlight & Dual-Tone Split Ratio Bars
            item(key = "top_apps_card") {
                StaggeredLuxuryEntrance(index = 2) {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        LuxuryCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isArabic) "أكثر التطبيقات استهلاكاً" else "Top Apps",
                                        color = theme.textPrimary,
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(theme.accentPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(theme.chartSecondary)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(CircleShape)
                                        .tactileSpringPress {
                                            haptics.performSegmentSwitch()
                                            onNavigateToAnalytics()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("dashboard_view_all_apps"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = AppStrings.viewAll(appLanguage),
                                        color = theme.accentPrimary,
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            val previewApps = remember(topApps) { topApps.take(4) }
                            if (previewApps.isEmpty()) {
                                Text(
                                    text = AppStrings.noAppTraffic(appLanguage),
                                    color = theme.textSecondary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                val topMaxBytes = previewApps.first().totalBytes.coerceAtLeast(1L)
                                previewApps.forEachIndexed { index, app ->
                                    val shareFraction = (app.totalBytes.toFloat() / topMaxBytes.toFloat()).coerceIn(0.05f, 1f)
                                    val mobileRatio = (app.mobileBytes.toFloat() / app.totalBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                                    val isLeader = (index == 0)

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .then(
                                                if (isLeader) {
                                                    Modifier
                                                        .background(theme.wellBackground.copy(alpha = 0.72f))
                                                        .border(
                                                            width = 0.75.dp,
                                                            color = theme.accentPrimary.copy(alpha = 0.18f),
                                                            shape = RoundedCornerShape(16.dp)
                                                        )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .tactileSpringPress {
                                                haptics.performSegmentSwitch()
                                                inspectedApp = app
                                            }
                                            .padding(horizontal = if (isLeader) 10.dp else 4.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isLeader) theme.cardBackground else theme.wellBackground),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CachedAppIcon(
                                                packageName = app.packageName,
                                                appName = app.appName,
                                                drawable = app.icon,
                                                fallbackAccent = theme.accentPrimary,
                                                size = 28.dp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = app.appName,
                                                    color = theme.textPrimary,
                                                    fontFamily = HyperDisplayFontFamily,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isLeader) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .background(theme.accentSoftPill)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "#1",
                                                            color = theme.accentPrimary,
                                                            fontFamily = HyperMonoFontFamily,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "${FormatUtils.formatBytes(app.mobileBytes)} · ${FormatUtils.formatBytes(app.wifiBytes)}",
                                                color = theme.textSecondary,
                                                fontFamily = HyperMonoFontFamily,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            DualSplitProgressTrack(
                                                totalFraction = shareFraction,
                                                primaryShareOfTotal = mobileRatio,
                                                primaryColor = theme.accentPrimary,
                                                secondaryColor = theme.chartSecondary,
                                                height = 3.5.dp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = FormatUtils.formatBytes(app.totalBytes),
                                            color = theme.textPrimary,
                                            fontFamily = HyperMonoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = app.appName,
                                            tint = theme.textTertiary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    if (index < previewApps.lastIndex) {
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
