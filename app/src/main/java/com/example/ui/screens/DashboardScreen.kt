package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.model.NetworkType
import com.example.model.NetworkUsageSummary
import com.example.model.SimCardInfo
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.CircularQuotaProgressGauge
import com.example.ui.components.ElasticFlamePullToRefreshBox
import com.example.ui.components.GlassContainer
import com.example.ui.components.IosLiquidGlassButton
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.IosLiquidGlassIconButton
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalHeaderActionCluster
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.TelecomHairlineDivider
import com.example.ui.components.TelecomSectionTitleRow
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.iosLiquidGlassSurface
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.components.telecomCardBackground
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.CyanTelecom
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RoyalBlueActive
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.RoyalBlueLightPill
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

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
            // 1. Royal Cobalt Blue Hero Band + Overlapping Current Plan White Card
            item(key = "royal_hero_header") {
                val activeSim = simCards.getOrNull(selectedSimIndex)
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
                    overlapDp = 50.dp,
                    bottomPaddingAfterHero = 4.dp,
                    headerContent = {
                        // Top Row: Brand Logo + SIM / Connection Pill + White Circular Action Buttons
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
                                Image(
                                    painter = painterResource(id = R.drawable.ic_brand_logo),
                                    contentDescription = "HyperNet",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "HyperNet",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.2).sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (activeSim != null) {
                                            "${activeSim.displayName} • $statusLabel"
                                        } else {
                                            statusLabel
                                        },
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            RoyalHeaderActionCluster(appLanguage = appLanguage)
                        }

                        // Optional Dual-SIM Pill Selector on Royal Blue band
                        if (simCards.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            DualSimSelector(
                                simCards = simCards,
                                selectedIndex = selectedSimIndex,
                                onSelect = { viewModel.setSimIndex(it) },
                                simQuotas = simQuotas,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Bold 2-Column Hero Telemetry matching Screenshot 2 Left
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
                                    text = FormatUtils.formatBytes(quota.usedBytes),
                                    fontFamily = HyperMonoFontFamily,
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isArabic) "الاستهلاك الشهري" else "CURRENT MONTH",
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    text = "(${quota.usagePercent.roundToInt()}% ${if (isArabic) "مستخدم" else "Used"})",
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(Color.White.copy(alpha = 0.24f))
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${quota.usagePercent.roundToInt()}%",
                                    fontFamily = HyperMonoFontFamily,
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isArabic) "الاستهلاك اليوم" else "USAGE TODAY",
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    text = FormatUtils.formatBytes(usageSummary.totalTodayBytes),
                                    fontFamily = HyperMonoFontFamily,
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Crisp Remaining Banner
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "المتبقي في باقتك ${FormatUtils.formatBytes(remainingBytes)}"
                                } else {
                                    "You Have ${FormatUtils.formatBytes(remainingBytes)} Data Left"
                                },
                                color = Color.White.copy(alpha = 0.94f),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    heroCardContent = {
                        // Overlapping Pure-White Current Plan Card (Screenshot 1 & 2 Center Card)
                        TelecomCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 22.dp,
                            elevation = 6.dp,
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isArabic) "الباقة الحالية" else "CURRENT PLAN",
                                    color = glassStyle.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IosLiquidGlassIconBadge(
                                            icon = Icons.Default.Public,
                                            contentDescription = null,
                                            size = 36.dp,
                                            iconSize = 18.dp,
                                            tintColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                                            shape = CircleShape
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (quota.planLimitGB % 1f == 0f) {
                                                    "${quota.planLimitGB.toInt()} GB"
                                                } else {
                                                    "%.1f GB".format(quota.planLimitGB)
                                                },
                                                fontFamily = HyperMonoFontFamily,
                                                color = glassStyle.textPrimary,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = if (isArabic) "سقف الباقة" else "PLAN CAP",
                                                color = glassStyle.textSecondary,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.3.sp
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(32.dp)
                                            .background(telecomHairlineBorder(glassStyle))
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IosLiquidGlassIconBadge(
                                            icon = Icons.Default.TrendingUp,
                                            contentDescription = null,
                                            size = 36.dp,
                                            iconSize = 18.dp,
                                            tintColor = CyanTelecom,
                                            shape = CircleShape
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (isArabic) "${quota.daysRemaining} يوم" else "${quota.daysRemaining} Days",
                                                fontFamily = HyperMonoFontFamily,
                                                color = glassStyle.textPrimary,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = if (isArabic) "متبقي للدورة" else "CYCLE LEFT",
                                                color = glassStyle.textSecondary,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.3.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Signature Vibrant Cyan Pill CTA matching Screenshot 2 ("Recharge Now")
                                IosLiquidGlassButton(
                                    onClick = { showEditCapDialog = true },
                                    containerColor = CyanTelecom,
                                    contentColor = Color.White,
                                    isFilledAccent = true,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hero_edit_cap_button")
                                ) {
                                    Text(
                                        text = AppStrings.editCap(appLanguage),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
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
                            CircularQuotaProgressGauge(
                                usedBytes = quota.usedBytes,
                                limitBytes = limitBytes,
                                percentage = quota.usagePercent,
                                status = quota.status,
                                daysRemaining = quota.daysRemaining,
                                appLanguage = appLanguage,
                                isInternetConnected = isInternetConnected,
                                dailyBurnRateFormatted = FormatUtils.formatBytes(dataForecast.dailyBurnRateBytes),
                                forecastDaysRemaining = dataForecast.predictedDaysRemaining,
                                onConfigureClick = { showEditCapDialog = true }
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TelecomSectionTitleRow(
                                title = AppStrings.dataBreakdownTitle(appLanguage),
                                actionLabel = if (isArabic) "إدارة ←" else "Manage →",
                                onActionClick = onNavigateToAnalytics
                            )
                            DashboardUsageProgressCard(
                                quota = quota,
                                limitBytes = limitBytes,
                                usageSummary = usageSummary,
                                appLanguage = appLanguage
                            )
                            DataBreakdownGrid(
                                usageSummary = usageSummary,
                                appLanguage = appLanguage
                            )
                            if (topApps.isNotEmpty()) {
                                TopAppsFintechCarousel(
                                    apps = topApps,
                                    appLanguage = appLanguage,
                                    onAppClick = { inspectedApp = it },
                                    onViewAllClick = onNavigateToAnalytics
                                )
                            }
                            QuickDashboardActionsRow(
                                appLanguage = appLanguage,
                                onNavigateToAnalytics = onNavigateToAnalytics,
                                onNavigateToSettings = onNavigateToSettings
                            )
                        }
                    }
                }
            } else {
                // 2. "Usage" Section + Clean Thick Progress Bars Card (Screenshot 1 Center)
                item(key = "usage_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal)
                    ) {
                        TelecomSectionTitleRow(
                            title = if (isArabic) "الاستهلاك" else "Usage",
                            actionLabel = if (isArabic) "إدارة" else "Manage",
                            onActionClick = onNavigateToAnalytics
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        DashboardUsageProgressCard(
                            quota = quota,
                            limitBytes = limitBytes,
                            usageSummary = usageSummary,
                            appLanguage = appLanguage
                        )
                    }
                }

                // 3. Segmented Ring Quota Gauge Card (Screenshot 1 Manage)
                item(key = "segmented_ring_gauge") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        CircularQuotaProgressGauge(
                            usedBytes = quota.usedBytes,
                            limitBytes = limitBytes,
                            percentage = quota.usagePercent,
                            status = quota.status,
                            daysRemaining = quota.daysRemaining,
                            appLanguage = appLanguage,
                            isInternetConnected = isInternetConnected,
                            dailyBurnRateFormatted = FormatUtils.formatBytes(dataForecast.dailyBurnRateBytes),
                            forecastDaysRemaining = dataForecast.predictedDaysRemaining,
                            onConfigureClick = { showEditCapDialog = true }
                        )
                    }
                }

                // 4. Data Breakdown Grid
                item(key = "data_breakdown") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal)
                    ) {
                        TelecomSectionTitleRow(
                            title = AppStrings.dataBreakdownTitle(appLanguage)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        DataBreakdownGrid(
                            usageSummary = usageSummary,
                            appLanguage = appLanguage
                        )
                    }
                }

                // 5. Top Apps Today Carousel (#1 with Royal Blue Banner Header, Screenshot 1 Offers style)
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

                // 6. Quick Actions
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

@Composable
private fun DashboardUsageProgressCard(
    quota: DataPlanQuota,
    limitBytes: Long,
    usageSummary: NetworkUsageSummary,
    appLanguage: AppLanguage
) {
    val glassStyle = LocalLiquidGlass.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val trackColor = if (glassStyle.isDark) glassStyle.progressTrackBg else RoyalBlueLightPill
    val activeBlue = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueDeep
    val remainingBytes = (limitBytes - quota.usedBytes).coerceAtLeast(0L)
    val todayTotal = (usageSummary.mobileTodayBytes + usageSummary.wifiTodayBytes).coerceAtLeast(1L)

    TelecomCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Internet Data main thick horizontal bar (matching Screenshot 1 Home)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosLiquidGlassIconBadge(
                        icon = Icons.Default.Public,
                        contentDescription = null,
                        size = 34.dp,
                        iconSize = 18.dp,
                        tintColor = activeBlue,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isArabic) "بيانات الإنترنت" else "Internet Data",
                        color = glassStyle.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${FormatUtils.formatBytes(remainingBytes)} ${if (isArabic) "متبقي" else "Left"}",
                    fontFamily = HyperMonoFontFamily,
                    color = activeBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${FormatUtils.formatBytes(quota.usedBytes)} / ${FormatUtils.formatBytes(limitBytes)}",
                    fontFamily = HyperMonoFontFamily,
                    color = glassStyle.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${quota.usagePercent.roundToInt()}%",
                    fontFamily = HyperMonoFontFamily,
                    color = glassStyle.textPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(trackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((quota.usagePercent / 100f).coerceIn(0.03f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(activeBlue)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            TelecomHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // Side-by-side Today Cellular & Today Wi-Fi progress bars (Screenshot 1 bottom half)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IosLiquidGlassIconBadge(
                            icon = Icons.Default.SignalCellularAlt,
                            contentDescription = null,
                            size = 26.dp,
                            iconSize = 14.dp,
                            tintColor = activeBlue,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "الجوال اليوم" else "Cellular",
                            color = glassStyle.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = FormatUtils.formatBytes(usageSummary.mobileTodayBytes),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(trackColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (usageSummary.mobileTodayBytes.toFloat() / todayTotal.toFloat()).coerceIn(0.05f, 1f)
                                )
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(activeBlue)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IosLiquidGlassIconBadge(
                            icon = Icons.Default.Wifi,
                            contentDescription = null,
                            size = 26.dp,
                            iconSize = 14.dp,
                            tintColor = CyanTelecom,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "واي فاي اليوم" else "Wi-Fi",
                            color = glassStyle.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = FormatUtils.formatBytes(usageSummary.wifiTodayBytes),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(trackColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (usageSummary.wifiTodayBytes.toFloat() / todayTotal.toFloat()).coerceIn(0.05f, 1f)
                                )
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(CyanTelecom)
                        )
                    }
                }
            }
        }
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
            itemsIndexed(apps.take(5), key = { _, app -> app.packageName }) { index, app ->
                val isFeatured = (index == 0)
                val shape = RoundedCornerShape(18.dp)
                val cardBg = telecomCardBackground(glassStyle)
                val borderCol = if (isFeatured) {
                    RoyalBlueActive.copy(alpha = 0.70f)
                } else {
                    telecomHairlineBorder(glassStyle)
                }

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
                    // Featured Royal Blue Top Header Band on #1 App Card (Screenshot 1 Hypernova style)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isFeatured) RoyalBlueActive
                                else if (glassStyle.isDark) glassStyle.cardSubtleBg
                                else Color(0xFFEFF4FF)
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
                                AppIconImage(drawable = app.icon, appName = app.appName)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = app.appName,
                                color = if (isFeatured) Color.White else glassStyle.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
            containerColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
            contentColor = glassStyle.textPrimary,
            isFilledAccent = false,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
            modifier = Modifier.weight(1f)
        ) {
            IosLiquidGlassIconBadge(
                icon = Icons.Default.Apps,
                contentDescription = null,
                size = 28.dp,
                iconSize = 15.dp,
                tintColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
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
                tint = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                modifier = Modifier.size(14.dp)
            )
        }

        IosLiquidGlassButton(
            onClick = {
                haptics.performSegmentSwitch()
                onNavigateToSettings()
            },
            containerColor = CyanTelecom,
            contentColor = glassStyle.textPrimary,
            isFilledAccent = false,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
            modifier = Modifier.weight(1f)
        ) {
            IosLiquidGlassIconBadge(
                icon = Icons.Default.Tune,
                contentDescription = null,
                size = 28.dp,
                iconSize = 15.dp,
                tintColor = CyanTelecom,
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
                tint = CyanTelecom,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun DataBreakdownGrid(
    usageSummary: NetworkUsageSummary,
    appLanguage: AppLanguage
) {
    val glassStyle = LocalLiquidGlass.current
    val cellularColor = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive
    val wifiColor = CyanTelecom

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
                accentColor = cellularColor,
                modifier = Modifier.weight(1f)
            )
            BreakdownMetricCard(
                icon = Icons.Default.Wifi,
                title = AppStrings.todayWifi(appLanguage),
                value = FormatUtils.formatBytes(usageSummary.wifiTodayBytes),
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
                accentColor = cellularColor,
                modifier = Modifier.weight(1f)
            )
            BreakdownMetricCard(
                icon = Icons.Default.Public,
                title = AppStrings.monthlyWifi(appLanguage),
                value = FormatUtils.formatBytes(usageSummary.wifiMonthBytes),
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
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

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

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(railShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.24f), railShape)
                .pointerInput(Unit) {
                    val trackW = size.width.toFloat()
                    val pad = with(density) { 4.dp.toPx() }
                    val halfW = (trackW - pad * 2f) / 2f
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
                            val deltaProgress = dragAmount / halfW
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
                .pointerInput(Unit) {
                    val trackW = size.width.toFloat()
                    detectTapGestures { offset ->
                        val target = if (offset.x > trackW / 2f) 1 else 0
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
            val thumbOffsetXPx = (currentProgress * thumbWidthPx)

            // Crisp Pure-White Active SIM Pill inside the Royal Blue header band
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetXPx.roundToInt(), 0) }
                    .size(width = thumbWidthDp, height = thumbHeightDp)
                    .shadow(elevation = 3.dp, shape = thumbShape)
                    .clip(thumbShape)
                    .background(Color.White)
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
}

@Composable
private fun SimSlotItem(
    sim: SimCardInfo,
    proximity: Float,
    simQuota: DataPlanQuota? = null,
    modifier: Modifier = Modifier
) {
    val isActive = proximity > 0.5f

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
            tint = if (isActive) RoyalBlueActive else Color.White.copy(alpha = 0.78f),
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
                    color = if (isActive) RoyalBlueDeep else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (simQuota != null) {
                    Text(
                        text = "${simQuota.usagePercent.roundToInt()}%",
                        fontFamily = HyperMonoFontFamily,
                        color = if (isActive) RoyalBlueActive else Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = sim.carrierName,
                color = if (isActive) Color(0xFF475569) else Color.White.copy(alpha = 0.75f),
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

@Composable
fun EditDataCapDialog(
    currentLimitGB: Float,
    usedBytes: Long,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSaveLimit: (Float) -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val appHaptics = rememberAppHaptics()
    val focusManager = LocalFocusManager.current

    var limitValue by remember(currentLimitGB) { mutableStateOf(currentLimitGB.coerceIn(1f, 1000f)) }
    var textInput by remember(currentLimitGB) {
        mutableStateOf(if (currentLimitGB % 1f == 0f) currentLimitGB.toInt().toString() else "%.1f".format(currentLimitGB))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassContainer(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IosLiquidGlassIconBadge(
                            icon = Icons.Default.PieChart,
                            contentDescription = "Edit Cap",
                            size = 38.dp,
                            iconSize = 19.dp,
                            tintColor = RoyalBlueActive,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = AppStrings.editCap(appLanguage),
                                color = glassStyle.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppStrings.planLimitSection(appLanguage),
                                color = glassStyle.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IosLiquidGlassIconButton(
                        onClick = onDismiss,
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        visualSize = 36.dp,
                        iconSize = 18.dp,
                        tintColor = glassStyle.textSecondary,
                        shape = CircleShape
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { newVal ->
                        if (newVal.all { it.isDigit() || it == '.' }) {
                            textInput = newVal
                            val parsed = newVal.toFloatOrNull()
                            if (parsed != null && parsed in 0.1f..10000f) {
                                limitValue = parsed.coerceIn(1f, 1000f)
                            }
                        }
                    },
                    label = { Text(AppStrings.customLimitLabel(appLanguage), color = glassStyle.textTertiary, fontSize = 11.sp) },
                    trailingIcon = {
                        Text(
                            text = "GB",
                            fontFamily = HyperMonoFontFamily,
                            color = RoyalBlueActive,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = HyperMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueActive,
                        unfocusedBorderColor = telecomHairlineBorder(glassStyle),
                        focusedContainerColor = glassStyle.cardSubtleBg,
                        unfocusedContainerColor = glassStyle.cardSubtleBg,
                        focusedTextColor = glassStyle.textPrimary,
                        unfocusedTextColor = glassStyle.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_quota_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Slider(
                    value = limitValue.coerceIn(1f, 1000f),
                    onValueChange = {
                        limitValue = it
                        textInput = if (it % 1f == 0f) it.toInt().toString() else "%.1f".format(it)
                    },
                    valueRange = 1f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = RoyalBlueActive,
                        activeTrackColor = RoyalBlueActive,
                        inactiveTrackColor = glassStyle.progressTrackBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quota_slider")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IosLiquidGlassButton(
                        onClick = onDismiss,
                        containerColor = glassStyle.cardSubtleBg,
                        contentColor = glassStyle.textSecondary,
                        isFilledAccent = false,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (appLanguage == AppLanguage.ARABIC) "إلغاء" else "Cancel",
                            color = glassStyle.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IosLiquidGlassButton(
                        onClick = {
                            appHaptics.performConfirm()
                            val parsed = textInput.toFloatOrNull() ?: limitValue
                            onSaveLimit(parsed.coerceIn(0.1f, 10000f))
                        },
                        containerColor = CyanTelecom,
                        contentColor = Color.White,
                        isFilledAccent = true,
                        shape = CircleShape,
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (appLanguage == AppLanguage.ARABIC) "حفظ السقف" else "Save Cap",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
