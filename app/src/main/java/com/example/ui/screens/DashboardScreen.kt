package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.model.NetworkType
import com.example.model.NetworkUsageSummary
import com.example.model.QuotaStatus
import com.example.model.SimCardInfo
import com.example.model.SmartDataForecast
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.ElasticFlamePullToRefreshBox
import com.example.ui.components.IosLiquidGlassButton
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalHeaderActionCluster
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.TelecomHairlineDivider
import com.example.ui.components.TelecomSectionTitleRow
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.heroBadgeBorder
import com.example.ui.components.heroBadgeSurface
import com.example.ui.components.heroForegroundPrimary
import com.example.ui.components.heroForegroundSecondary
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.components.telecomCardBackground
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.components.telecomSoftPillBackground
import com.example.ui.components.telecomWellBackground
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.contrastOnColor
import com.example.ui.theme.heroUsesDarkSurface
import com.example.util.CachedAppIcon
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedSample by viewModel.speedSample.collectAsStateWithLifecycle()
    val usageSummary by viewModel.usageSummary.collectAsStateWithLifecycle()
    val quota by viewModel.dataPlanQuota.collectAsStateWithLifecycle()
    val dataForecast by viewModel.dataForecast.collectAsStateWithLifecycle()
    val simCards by viewModel.simCards.collectAsStateWithLifecycle()
    val simQuotas by viewModel.simQuotas.collectAsStateWithLifecycle()
    val selectedSimIndex by viewModel.selectedSimIndex.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isDashboardRefreshing.collectAsStateWithLifecycle()
    val topApps by viewModel.topConsumingApps.collectAsStateWithLifecycle()
    val customAppLimits by viewModel.customAppLimits.collectAsStateWithLifecycle()
    val dailyAppQuotaGB by viewModel.dailyAppQuotaGB.collectAsStateWithLifecycle()

    var showEditCapDialog by remember { mutableStateOf(false) }
    var inspectedApp by remember { mutableStateOf<AppUsageItem?>(null) }

    val dimensions = LocalAppDimensions.current
    val glassStyle = LocalLiquidGlass.current
    val chromePadding = LocalFloatingChromePadding.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val darkHero = heroUsesDarkSurface(glassStyle)
    val heroPrimary = heroForegroundPrimary(glassStyle)
    val heroSecondary = heroForegroundSecondary(glassStyle)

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
    val isInternetConnected = (speedSample.connectionType != NetworkType.OFFLINE)

    ElasticFlamePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshAll() },
        useScreenTopOverlay = true,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = chromePadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Adaptive Atmospheric Hero Band + Unified Spatial Plan Hero Card
            item(key = "royal_hero_header") {
                val statusLabel = when (speedSample.connectionType) {
                    NetworkType.WIFI -> AppStrings.wifiActive(appLanguage)
                    NetworkType.CELLULAR_5G -> "5G"
                    NetworkType.CELLULAR_4G -> "4G LTE"
                    NetworkType.CELLULAR_3G -> "3G"
                    NetworkType.CELLULAR_GENERIC -> AppStrings.cellularGeneric(appLanguage)
                    NetworkType.ETHERNET -> AppStrings.ethernet(appLanguage)
                    NetworkType.OFFLINE -> AppStrings.disconnected(appLanguage)
                }

                RoyalBlueHeroHeader(
                    overlapDp = 52.dp,
                    bottomPaddingAfterHero = 4.dp,
                    headerContent = {
                        // Top Row: Mascot Logo + Title + Connection Status Pill + Action Cluster
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (darkHero) {
                                                Brush.radialGradient(
                                                    listOf(Color(0xFFE7EFFC).copy(alpha = 0.92f), Color(0xFFDCE7FF).copy(alpha = 0.72f))
                                                )
                                            } else {
                                                Brush.radialGradient(
                                                    listOf(Color.Transparent, Color.Transparent)
                                                )
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_brand_logo),
                                        contentDescription = "HyperNet",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(if (darkHero) 26.dp else 32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "HyperNet",
                                    color = heroPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.2).sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                val pulseTransition = rememberInfiniteTransition(label = "conn_pill_pulse")
                                val dotAlpha by pulseTransition.animateFloat(
                                    initialValue = 0.45f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(950, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "conn_dot_alpha"
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(heroBadgeSurface(glassStyle))
                                        .border(1.dp, heroBadgeBorder(glassStyle), CircleShape)
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                (if (isInternetConnected) glassStyle.statusSafe else glassStyle.statusDanger)
                                                    .copy(alpha = if (isInternetConnected) dotAlpha else 1f)
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = statusLabel,
                                        color = heroPrimary,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            RoyalHeaderActionCluster(appLanguage = appLanguage)
                        }

                        // Compact SIM Pill or Dual-SIM Switcher (single clean source of SIM info)
                        if (simCards.size >= 2) {
                            Spacer(modifier = Modifier.height(10.dp))
                            DualSimSelector(
                                simCards = simCards,
                                selectedIndex = selectedSimIndex,
                                onSelect = { viewModel.setSimIndex(it) },
                                simQuotas = simQuotas,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else if (simCards.size == 1) {
                            val singleSim = simCards.first()
                            val singleQuota = simQuotas[0]
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(CircleShape)
                                    .background(heroBadgeSurface(glassStyle))
                                    .border(1.dp, heroBadgeBorder(glassStyle), CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SimCard,
                                        contentDescription = singleSim.displayName,
                                        tint = heroPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${singleSim.displayName} • ${singleSim.carrierName}",
                                        color = heroPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (singleQuota != null) {
                                    Text(
                                        text = "${singleQuota.usagePercent.roundToInt()}%",
                                        fontFamily = HyperMonoFontFamily,
                                        color = heroPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Live Glance Metrics (Remaining Quota vs Today Traffic + Live Rate)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = FormatUtils.formatBytes(remainingBytes),
                                    fontFamily = HyperMonoFontFamily,
                                    color = heroPrimary,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isArabic) "المتبقي من الباقة" else "REMAINING DATA",
                                    color = heroSecondary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    text = if (isArabic) "الدورة: ${quota.daysRemaining} يوم" else "${quota.daysRemaining}d left in cycle",
                                    color = heroSecondary.copy(alpha = 0.85f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(46.dp)
                                    .background(heroBadgeBorder(glassStyle))
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = FormatUtils.formatBytes(usageSummary.totalTodayBytes),
                                    fontFamily = HyperMonoFontFamily,
                                    color = heroPrimary,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isArabic) "استهلاك اليوم" else "TODAY'S TRAFFIC",
                                    color = heroSecondary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    text = if (isInternetConnected) {
                                        "↓ ${speedSample.downloadFormatted}"
                                    } else {
                                        AppStrings.disconnected(appLanguage)
                                    },
                                    fontFamily = HyperMonoFontFamily,
                                    color = heroSecondary.copy(alpha = 0.9f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    },
                    heroCardContent = {
                        SpatialPlanHeroCard(
                            quota = quota,
                            limitBytes = limitBytes,
                            remainingBytes = remainingBytes,
                            forecast = dataForecast,
                            appLanguage = appLanguage,
                            onEditCapClick = { showEditCapDialog = true }
                        )
                    }
                )
            }

            if (!hasUsagePerm) {
                item(key = "perm_card") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        UsagePermissionCard(
                            onRequestPermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo,
                            appLanguage = appLanguage
                        )
                    }
                }
            }

            if (dimensions.isTablet) {
                item(key = "tablet_body") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(dimensions.gridSpacing)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TelecomSectionTitleRow(
                                title = AppStrings.dataBreakdownTitle(appLanguage),
                                actionLabel = if (isArabic) "إدارة ←" else "Manage →",
                                onActionClick = onNavigateToAnalytics
                            )
                            DataBreakdownGrid(
                                usageSummary = usageSummary,
                                limitBytes = limitBytes,
                                appLanguage = appLanguage
                            )
                            QuickDashboardActionsRow(
                                appLanguage = appLanguage,
                                onNavigateToAnalytics = onNavigateToAnalytics,
                                onNavigateToSettings = onNavigateToSettings
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (topApps.isNotEmpty()) {
                                TopAppsFintechCarousel(
                                    apps = topApps,
                                    appLanguage = appLanguage,
                                    onAppClick = { inspectedApp = it },
                                    onViewAllClick = onNavigateToAnalytics
                                )
                            }
                        }
                    }
                }
            } else {
                // 2. 2x2 Bento Telemetry Grid
                item(key = "data_breakdown") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal)
                    ) {
                        TelecomSectionTitleRow(
                            title = AppStrings.dataBreakdownTitle(appLanguage),
                            actionLabel = if (isArabic) "التفاصيل" else "Manage",
                            onActionClick = onNavigateToAnalytics
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        DataBreakdownGrid(
                            usageSummary = usageSummary,
                            limitBytes = limitBytes,
                            appLanguage = appLanguage
                        )
                    }
                }

                // 3. Top 5 Apps Carousel with slim share bars
                if (topApps.isNotEmpty()) {
                    item(key = "top_apps_carousel") {
                        TopAppsFintechCarousel(
                            apps = topApps,
                            appLanguage = appLanguage,
                            onAppClick = { inspectedApp = it },
                            onViewAllClick = onNavigateToAnalytics,
                            modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)
                        )
                    }
                }

                // 4. Quick Actions Bento Row
                item(key = "quick_actions") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        QuickDashboardActionsRow(
                            appLanguage = appLanguage,
                            onNavigateToAnalytics = onNavigateToAnalytics,
                            onNavigateToSettings = onNavigateToSettings
                        )
                    }
                }
            }
        }
    }
}

/**
 * Unified Spatial Hero Plan Card merging the monthly plan summary,
 * animated segmented ring gauge, burn pace/runway pill, and Edit Cap action — zero duplication.
 */
@Composable
private fun SpatialPlanHeroCard(
    quota: DataPlanQuota,
    limitBytes: Long,
    remainingBytes: Long,
    forecast: SmartDataForecast,
    appLanguage: AppLanguage,
    onEditCapClick: () -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val haptics = rememberAppHaptics()

    val statusColor = when (quota.status) {
        QuotaStatus.SAFE -> glassStyle.accentPrimary
        QuotaStatus.WARNING -> glassStyle.statusWarning
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> glassStyle.statusDanger
    }
    val secondarySegmentColor = when (quota.status) {
        QuotaStatus.SAFE -> glassStyle.accentSecondary
        QuotaStatus.WARNING -> lerp(glassStyle.statusWarning, Color.White, 0.35f)
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> lerp(glassStyle.statusDanger, Color.White, 0.35f)
    }

    val animatedSweep by animateFloatAsState(
        targetValue = (quota.usagePercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "spatial_plan_ring_sweep"
    )

    val capLabel = if (quota.planLimitGB % 1f == 0f) {
        "${quota.planLimitGB.toInt()} GB"
    } else {
        FormatUtils.formatGb(quota.planLimitGB)
    }

    val statusBadgeText = when (quota.status) {
        QuotaStatus.SAFE -> AppStrings.statusSustainable(appLanguage)
        QuotaStatus.WARNING -> "80%+"
        QuotaStatus.CRITICAL -> "95%+"
        QuotaStatus.EXCEEDED -> AppStrings.statusExhausted(appLanguage)
    }

    TelecomCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        elevation = 6.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header: Title + Health Pill + Edit Cap Trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AppStrings.monthlyPlanTitle(appLanguage),
                        color = glassStyle.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TelecomBadgePill(
                        text = statusBadgeText,
                        containerColor = statusColor.copy(alpha = if (glassStyle.isDark) 0.18f else 0.12f),
                        contentColor = statusColor
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .tactileSpringPress(pressedScale = 0.94f) {
                            haptics.performConfirm()
                            onEditCapClick()
                        }
                        .clip(CircleShape)
                        .background(glassStyle.accentSecondary)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("hero_edit_cap_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val btnFg = contrastOnColor(glassStyle.accentSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = AppStrings.editCap(appLanguage),
                            tint = btnFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.editCap(appLanguage),
                            color = btnFg,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Side-by-side Segmented Ring + Spatial Plan Specs
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        val inset = strokeWidth * 0.85f
                        val arcSize = size.width - inset * 2f
                        val topLeft = Offset(inset, inset)
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val arcR = arcSize / 2f

                        drawArc(
                            color = glassStyle.progressTrackBg,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcSize, arcSize),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )

                        if (animatedSweep > 0.004f) {
                            val totalSweep = (360f * animatedSweep).coerceIn(4f, 360f)
                            val primarySweep = (totalSweep * 0.78f).coerceAtLeast(2f)
                            val highlightSweep = (totalSweep - primarySweep).coerceAtLeast(0f)

                            if (highlightSweep > 0.5f) {
                                drawArc(
                                    color = secondarySegmentColor,
                                    startAngle = -90f + primarySweep,
                                    sweepAngle = highlightSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = Size(arcSize, arcSize),
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }

                            drawArc(
                                color = statusColor,
                                startAngle = -90f,
                                sweepAngle = primarySweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(arcSize, arcSize),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )

                            val pointerAngleRad = (-90.0 + totalSweep) * PI / 180.0
                            val tipCenter = Offset(
                                cx + cos(pointerAngleRad).toFloat() * arcR,
                                cy + sin(pointerAngleRad).toFloat() * arcR
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(statusColor.copy(alpha = 0.28f), Color.Transparent),
                                    center = tipCenter,
                                    radius = strokeWidth * 0.95f
                                ),
                                center = tipCenter,
                                radius = strokeWidth * 0.95f
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = FormatUtils.formatPercent(quota.usagePercent, 1),
                            fontFamily = HyperMonoFontFamily,
                            color = statusColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = AppStrings.used(appLanguage),
                            color = glassStyle.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpatialMetricWell(
                        label = AppStrings.used(appLanguage),
                        value = "${FormatUtils.formatBytes(quota.usedBytes)} / $capLabel",
                        accentColor = statusColor
                    )
                    SpatialMetricWell(
                        label = if (isArabic) "معدل الاستهلاك" else "Burn Rate",
                        value = "${FormatUtils.formatBytes(forecast.dailyBurnRateBytes)} / ${if (isArabic) "يوم" else "d"}",
                        accentColor = glassStyle.accentSecondary
                    )
                    SpatialMetricWell(
                        label = if (isArabic) "يكفي لمدة" else "Runway",
                        value = if (quota.status == QuotaStatus.EXCEEDED || remainingBytes <= 0L) {
                            if (isArabic) "منفدة" else "0d"
                        } else {
                            AppStrings.forecastDays(forecast.predictedDaysRemaining, appLanguage)
                        },
                        accentColor = if (forecast.willDepleteBeforeCycleEnd) glassStyle.statusWarning else glassStyle.statusSafe
                    )
                }
            }

            if (quota.status != QuotaStatus.SAFE) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.10f))
                        .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val alertText = when (quota.status) {
                        QuotaStatus.WARNING -> AppStrings.alert80Warning(appLanguage)
                        QuotaStatus.CRITICAL -> AppStrings.alert95Critical(appLanguage)
                        QuotaStatus.EXCEEDED -> AppStrings.quotaExceeded(appLanguage)
                        else -> ""
                    }
                    Text(
                        text = alertText,
                        color = statusColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SpatialMetricWell(
    label: String,
    value: String,
    accentColor: Color
) {
    val glassStyle = LocalLiquidGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = glassStyle.textSecondary,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            fontFamily = HyperMonoFontFamily,
            color = glassStyle.textPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TopAppsFintechCarousel(
    apps: List<AppUsageItem>,
    appLanguage: AppLanguage,
    onAppClick: (AppUsageItem) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val haptics = rememberAppHaptics()
    val topFive = remember(apps) { apps.take(5) }
    val leaderBytes = (topFive.firstOrNull()?.totalBytes ?: 1L).coerceAtLeast(1L)

    Column(modifier = modifier.fillMaxWidth()) {
        TelecomSectionTitleRow(
            title = AppStrings.topAppsTodayTitle(appLanguage),
            actionLabel = if (appLanguage == AppLanguage.ARABIC) "عرض الكل" else "See more",
            onActionClick = {
                haptics.performSegmentSwitch()
                onViewAllClick()
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(topFive, key = { _, app -> app.packageName }) { index, app ->
                val isFeatured = (index == 0)
                val shape = RoundedCornerShape(18.dp)
                val cardBg = telecomCardBackground(glassStyle)
                val borderCol = if (isFeatured) {
                    glassStyle.accentPrimary.copy(alpha = 0.70f)
                } else {
                    telecomHairlineBorder(glassStyle)
                }
                val featuredTextColor = if (isFeatured) contrastOnColor(glassStyle.accentPrimary) else glassStyle.textPrimary
                val relativeShare = (app.totalBytes.toFloat() / leaderBytes.toFloat()).coerceIn(0.05f, 1f)

                Column(
                    modifier = Modifier
                        .width(188.dp)
                        .tactileSpringPress(
                            pressedScale = 0.96f,
                            onClick = {
                                haptics.performConfirm()
                                onAppClick(app)
                            }
                        )
                        .shadow(elevation = 3.dp, shape = shape, spotColor = Color(0x140F172A))
                        .clip(shape)
                        .background(cardBg)
                        .border(1.dp, borderCol, shape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isFeatured) glassStyle.accentPrimary
                                else telecomWellBackground(glassStyle)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = if (isFeatured) 0.22f else 0.90f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CachedAppIcon(
                                    packageName = app.packageName,
                                    appName = app.appName,
                                    drawable = app.icon,
                                    fallbackAccent = glassStyle.accentPrimary,
                                    size = 24.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = app.appName,
                                color = featuredTextColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = FormatUtils.formatBytes(app.totalBytes),
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = glassStyle.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${AppStrings.filterCellular(appLanguage)}: ${FormatUtils.formatBytes(app.mobileBytes)}",
                            color = glassStyle.textSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(glassStyle.progressTrackBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(relativeShare)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isFeatured) glassStyle.accentPrimary else glassStyle.accentSecondary
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDashboardActionsRow(
    appLanguage: AppLanguage,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val haptics = rememberAppHaptics()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IosLiquidGlassButton(
            onClick = {
                haptics.performSegmentSwitch()
                onNavigateToAnalytics()
            },
            containerColor = glassStyle.accentPrimary,
            contentColor = glassStyle.textPrimary,
            isFilledAccent = false,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            IosLiquidGlassIconBadge(
                icon = Icons.Default.Apps,
                contentDescription = null,
                size = 28.dp,
                iconSize = 15.dp,
                tintColor = glassStyle.accentPrimary,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = AppStrings.navUsage(appLanguage),
                color = glassStyle.textPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = glassStyle.accentPrimary,
                modifier = Modifier.size(14.dp)
            )
        }

        IosLiquidGlassButton(
            onClick = {
                haptics.performSegmentSwitch()
                onNavigateToSettings()
            },
            containerColor = glassStyle.accentSecondary,
            contentColor = glassStyle.textPrimary,
            isFilledAccent = false,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            IosLiquidGlassIconBadge(
                icon = Icons.Default.Tune,
                contentDescription = null,
                size = 28.dp,
                iconSize = 15.dp,
                tintColor = glassStyle.accentSecondary,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = AppStrings.navSettings(appLanguage),
                color = glassStyle.textPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = glassStyle.accentSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun DataBreakdownGrid(
    usageSummary: NetworkUsageSummary,
    limitBytes: Long,
    appLanguage: AppLanguage
) {
    val glassStyle = LocalLiquidGlass.current
    val cellularColor = glassStyle.accentPrimary
    val wifiColor = glassStyle.accentSecondary
    val todayTotal = (usageSummary.mobileTodayBytes + usageSummary.wifiTodayBytes).coerceAtLeast(1L)
    val monthTotal = (usageSummary.mobileMonthBytes + usageSummary.wifiMonthBytes).coerceAtLeast(1L)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BreakdownMetricCard(
                icon = Icons.Default.SignalCellularAlt,
                title = AppStrings.todayCellular(appLanguage),
                value = FormatUtils.formatBytes(usageSummary.mobileTodayBytes),
                barFraction = (usageSummary.mobileTodayBytes.toFloat() / todayTotal.toFloat()).coerceIn(0f, 1f),
                accentColor = cellularColor,
                modifier = Modifier.weight(1f)
            )
            BreakdownMetricCard(
                icon = Icons.Default.Wifi,
                title = AppStrings.todayWifi(appLanguage),
                value = FormatUtils.formatBytes(usageSummary.wifiTodayBytes),
                barFraction = (usageSummary.wifiTodayBytes.toFloat() / todayTotal.toFloat()).coerceIn(0f, 1f),
                accentColor = wifiColor,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BreakdownMetricCard(
                icon = Icons.Default.CellTower,
                title = AppStrings.monthlyCellular(appLanguage),
                value = FormatUtils.formatBytes(usageSummary.mobileMonthBytes),
                barFraction = (usageSummary.mobileMonthBytes.toFloat() / limitBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f),
                accentColor = cellularColor,
                modifier = Modifier.weight(1f)
            )
            BreakdownMetricCard(
                icon = Icons.Default.Public,
                title = AppStrings.monthlyWifi(appLanguage),
                value = FormatUtils.formatBytes(usageSummary.wifiMonthBytes),
                barFraction = (usageSummary.wifiMonthBytes.toFloat() / monthTotal.toFloat()).coerceIn(0f, 1f),
                accentColor = wifiColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BreakdownMetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    barFraction: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val animatedFrac by animateFloatAsState(
        targetValue = barFraction,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "bento_tile_fraction"
    )

    TelecomCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosLiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = title,
                    size = 30.dp,
                    iconSize = 15.dp,
                    tintColor = accentColor,
                    shape = CircleShape
                )
                Text(
                    text = title,
                    color = glassStyle.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontFamily = HyperMonoFontFamily,
                color = glassStyle.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(glassStyle.progressTrackBg)
            ) {
                if (animatedFrac > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFrac)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidGlassDualSimSlider(
    simCards: List<SimCardInfo>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    simQuotas: Map<Int, DataPlanQuota> = emptyMap()
) {
    val density = LocalDensity.current
    val glassStyle = LocalLiquidGlass.current
    val darkHero = heroUsesDarkSurface(glassStyle)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()

    val sim1 = simCards.getOrNull(0) ?: SimCardInfo(
        subId = 1,
        slotIndex = 0,
        carrierName = "SIM 1 (Primary)",
        displayName = "SIM 1",
        isDefaultData = true
    )
    val sim2 = simCards.getOrNull(1) ?: SimCardInfo(
        subId = 2,
        slotIndex = 1,
        carrierName = "SIM 2 (Secondary)",
        displayName = "SIM 2",
        isDefaultData = false
    )

    val progressAnim = remember { Animatable(selectedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    val haptics = rememberAppHaptics()

    LaunchedEffect(selectedIndex) {
        if (!isDragging && abs(progressAnim.value - selectedIndex.toFloat()) > 0.01f) {
            progressAnim.animateTo(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    val railShape = CircleShape
    val thumbShape = CircleShape
    val activeThumbColor = if (darkHero) Color.White else glassStyle.surfaceColor

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(railShape)
            .background(heroBadgeSurface(glassStyle))
            .border(1.dp, heroBadgeBorder(glassStyle), railShape)
            .pointerInput(isRtl) {
                val trackW = size.width.toFloat()
                val pad = with(density) { 4.dp.toPx() }
                val halfW = (trackW - pad * 2f) / 2f
                val dragSign = if (isRtl) -1f else 1f
                var crossedThreshold = selectedIndex > 0
                detectHorizontalDragGestures(
                    onDragStart = {
                        isDragging = true
                        crossedThreshold = progressAnim.value > 0.5f
                    },
                    onDragEnd = {
                        isDragging = false
                        val target = if (progressAnim.value > 0.5f) 1 else 0
                        if (target != selectedIndex) {
                            haptics.performSegmentSwitch()
                        }
                        scope.launch {
                            progressAnim.animateTo(
                                targetValue = target.toFloat(),
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                        onSelect(target)
                    },
                    onDragCancel = {
                        isDragging = false
                        scope.launch {
                            progressAnim.animateTo(
                                targetValue = selectedIndex.toFloat(),
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val deltaProgress = (dragAmount * dragSign) / halfW
                        val nextProgress = (progressAnim.value + deltaProgress).coerceIn(-0.04f, 1.04f)
                        val isAbove = nextProgress > 0.5f
                        if (isAbove != crossedThreshold) {
                            crossedThreshold = isAbove
                            haptics.performSegmentSwitch()
                        }
                        scope.launch {
                            progressAnim.snapTo(nextProgress)
                        }
                    }
                )
            }
            .pointerInput(isRtl) {
                val trackW = size.width.toFloat()
                detectTapGestures { offset ->
                    val tappedRightHalf = offset.x > trackW / 2f
                    val target = if (isRtl) {
                        if (tappedRightHalf) 0 else 1
                    } else {
                        if (tappedRightHalf) 1 else 0
                    }
                    if (target != selectedIndex) {
                        haptics.performSegmentSwitch()
                    }
                    scope.launch {
                        progressAnim.animateTo(
                            targetValue = target.toFloat(),
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    }
                    onSelect(target)
                }
            }
            .padding(4.dp)
            .testTag("dual_sim_slider"),
        contentAlignment = Alignment.CenterStart
    ) {
        val totalWidthPx = constraints.maxWidth.toFloat()
        val totalHeightPx = constraints.maxHeight.toFloat()
        val paddingPx = with(density) { 4.dp.toPx() }
        val thumbWidthPx = (totalWidthPx - paddingPx * 2f) / 2f
        val thumbWidthDp = with(density) { thumbWidthPx.toDp() }
        val thumbHeightDp = with(density) { (totalHeightPx - paddingPx * 2f).toDp() }

        val currentProgress = progressAnim.value
        val thumbOffsetXPx = currentProgress * thumbWidthPx

        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetXPx.roundToInt(), 0) }
                .size(width = thumbWidthDp, height = thumbHeightDp)
                .shadow(elevation = 3.dp, shape = thumbShape)
                .clip(thumbShape)
                .background(activeThumbColor)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SimSlotItem(
                sim = sim1,
                proximity = (1f - currentProgress).coerceIn(0f, 1f),
                simQuota = simQuotas[0],
                modifier = Modifier.weight(1f)
            )
            SimSlotItem(
                sim = sim2,
                proximity = currentProgress.coerceIn(0f, 1f),
                simQuota = simQuotas[1],
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SimSlotItem(
    sim: SimCardInfo,
    proximity: Float,
    simQuota: DataPlanQuota? = null,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val darkHero = heroUsesDarkSurface(glassStyle)
    val isActive = proximity > 0.5f

    val activeTitleColor = if (darkHero) Color(0xFF0F172A) else glassStyle.textPrimary
    val activeSubColor = if (darkHero) Color(0xFF475569) else glassStyle.textSecondary
    val inactivePrimary = heroForegroundPrimary(glassStyle)
    val inactiveSecondary = heroForegroundSecondary(glassStyle)

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SimCard,
            contentDescription = sim.displayName,
            tint = if (isActive) glassStyle.accentPrimary else inactiveSecondary,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = sim.displayName,
                    color = if (isActive) activeTitleColor else inactivePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (simQuota != null) {
                    Text(
                        text = "${simQuota.usagePercent.roundToInt()}%",
                        fontFamily = HyperMonoFontFamily,
                        color = if (isActive) glassStyle.accentPrimary else inactivePrimary.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = sim.carrierName,
                color = if (isActive) activeSubColor else inactiveSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DualSimSelector(
    simCards: List<SimCardInfo>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    simQuotas: Map<Int, DataPlanQuota> = emptyMap()
) {
    LiquidGlassDualSimSlider(
        simCards = simCards,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        simQuotas = simQuotas,
        modifier = modifier
    )
}
