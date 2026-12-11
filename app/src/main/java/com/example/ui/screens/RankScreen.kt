package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppCustomLimitConfig
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.ElasticFlamePullToRefreshBox
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalHeaderCircleButton
import com.example.ui.components.RoyalTopBarRow
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.heroBadgeBorder
import com.example.ui.components.heroBadgeSurface
import com.example.ui.components.heroForegroundPrimary
import com.example.ui.components.heroForegroundSecondary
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

private val GoldDark = Color(0xFFFFD700)
private val GoldLight = Color(0xFFD97706)
private val GoldAccent = Color(0xFFFFA000)
private val SilverDark = Color(0xFFE2E8F0)
private val SilverLight = Color(0xFF475569)
private val SilverAccent = Color(0xFF94A3B8)
private val BronzeDark = Color(0xFFF59E0B)
private val BronzeLight = Color(0xFFB45309)
private val BronzeAccent = Color(0xFF92400E)

@Composable
fun RankScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedApps by viewModel.allTimeRankedApps.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRankRefreshing.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val customAppLimits by viewModel.customAppLimits.collectAsStateWithLifecycle()
    val dailyAppQuotaGB by viewModel.dailyAppQuotaGB.collectAsStateWithLifecycle()

    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()

    var inspectedApp by remember { mutableStateOf<AppUsageItem?>(null) }

    ElasticFlamePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshRankings() },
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
            item {
                RoyalBlueHeroHeader(
                    overlapDp = 50.dp,
                    headerContent = {
                        RoyalTopBarRow(
                            title = AppStrings.rankTitle(appLanguage),
                            subtitle = AppStrings.rankSubtitle(appLanguage),
                            appLanguage = appLanguage,
                            extraAction = {
                                RoyalHeaderCircleButton(
                                    onClick = {
                                        haptics.performSegmentSwitch()
                                        viewModel.refreshRankings()
                                    },
                                    icon = Icons.Default.Refresh,
                                    contentDescription = AppStrings.refresh(appLanguage),
                                    tint = glassStyle.accentPrimary,
                                    testTagName = "refresh_rank_button"
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val heroFg = heroForegroundPrimary(glassStyle)
                        val heroSub = heroForegroundSecondary(glassStyle)
                        // Clean combined Cellular + Wi-Fi indicator strip inside Hero band
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(heroBadgeSurface(glassStyle))
                                    .border(1.dp, heroBadgeBorder(glassStyle), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.SignalCellularAlt, null, tint = heroFg, modifier = Modifier.size(12.dp))
                                Text(" + ", color = heroSub, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.Wifi, null, tint = heroFg, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = AppStrings.rankAllTimeBadge(appLanguage),
                                    color = heroFg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (rankedApps.isNotEmpty()) {
                                Text(
                                    text = "${rankedApps.size} ${if (appLanguage == AppLanguage.ARABIC) "تطبيق" else "Apps"}",
                                    fontFamily = HyperMonoFontFamily,
                                    color = heroSub,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    heroCardContent = {
                        when {
                            !hasUsagePerm -> {
                                UsagePermissionCard(
                                    onRequestPermission = onRequestUsagePermission,
                                    onOpenAppInfo = onOpenAppInfo,
                                    appLanguage = appLanguage
                                )
                            }
                            rankedApps.isEmpty() -> {
                                TelecomCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 22.dp,
                                    elevation = 6.dp,
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        IosLiquidGlassIconBadge(
                                            icon = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            size = 54.dp,
                                            iconSize = 28.dp,
                                            tintColor = if (glassStyle.isDark) GoldDark else GoldLight,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = if (appLanguage == AppLanguage.ARABIC) "جاري احتساب استهلاك التطبيقات على مر التاريخ..." else "Calculating all-time application consumption...",
                                            color = glassStyle.textPrimary,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(
                                            text = if (appLanguage == AppLanguage.ARABIC) "اسحب للأسفل للتحديث واحتساب النتائج فوراً" else "Pull down to refresh and compute rankings",
                                            color = glassStyle.textTertiary,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            else -> {
                                TopChampionsPodium(
                                    apps = rankedApps.take(3),
                                    appLanguage = appLanguage,
                                    onAppClick = { tappedApp ->
                                        haptics.performConfirm()
                                        inspectedApp = tappedApp
                                    }
                                )
                            }
                        }
                    }
                )
            }

            // Remaining Applications Leaderboard (#4+)
            if (hasUsagePerm && rankedApps.size > 3) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensions.screenPaddingHorizontal + 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IosLiquidGlassIconBadge(
                                icon = Icons.Default.MilitaryTech,
                                contentDescription = null,
                                size = 28.dp,
                                iconSize = 15.dp,
                                tintColor = glassStyle.accentPrimary,
                                shape = RoundedCornerShape(9.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.rankRemaining(appLanguage),
                                color = glassStyle.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TelecomBadgePill(
                            text = "${rankedApps.size - 3}",
                            containerColor = telecomSoftPillBackground(glassStyle, glassStyle.accentPrimary),
                            contentColor = glassStyle.accentPrimary
                        )
                    }
                }

                val leaderBytes = rankedApps.first().totalBytes.coerceAtLeast(1L)
                itemsIndexed(rankedApps.drop(3), key = { _, item -> item.packageName }) { index, item ->
                    val rankPosition = index + 4
                    val sanitizedPkg = item.packageName.replace('.', '_')
                    Box(
                        modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)
                    ) {
                        RankedAppRow(
                            rank = rankPosition,
                            item = item,
                            leaderBytes = leaderBytes,
                            appLanguage = appLanguage,
                            customConfig = customAppLimits[sanitizedPkg],
                            onClick = {
                                haptics.performConfirm()
                                inspectedApp = item
                            }
                        )
                    }
                }
            }
        }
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
            onSave = { limitGB, alertEnabled ->
                viewModel.saveAppCustomLimit(targetApp.packageName, limitGB, alertEnabled)
                inspectedApp = null
            },
            onRemoveCustomLimit = if (existingConfig != null) {
                {
                    viewModel.removeAppCustomLimit(targetApp.packageName)
                    inspectedApp = null
                }
            } else null
        )
    }
}

/**
 * Clean Crisp Pure-White 3-Tier Champions Podium Showcase.
 */
@Composable
fun TopChampionsPodium(
    apps: List<AppUsageItem>,
    appLanguage: AppLanguage,
    onAppClick: (AppUsageItem) -> Unit = {}
) {
    if (apps.isEmpty()) return
    val glassStyle = LocalLiquidGlass.current
    val goldColor = if (glassStyle.isDark) GoldDark else GoldLight
    val silverColor = if (glassStyle.isDark) SilverDark else SilverLight
    val bronzeColor = if (glassStyle.isDark) BronzeDark else BronzeLight

    TelecomCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        elevation = 6.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = goldColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppStrings.rankPodiumTitle(appLanguage),
                    color = glassStyle.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                if (apps.size >= 2) {
                    PodiumPillar(
                        rank = 2,
                        app = apps[1],
                        pillarHeight = 128.dp,
                        accentColor = silverColor,
                        gradientColor = SilverAccent,
                        rankLabel = AppStrings.rankSecond(appLanguage),
                        onClick = { onAppClick(apps[1]) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (apps.isNotEmpty()) {
                    PodiumPillar(
                        rank = 1,
                        app = apps[0],
                        pillarHeight = 158.dp,
                        accentColor = if (glassStyle.isDark) GoldDark else glassStyle.accentPrimary,
                        gradientColor = if (glassStyle.isDark) GoldAccent else glassStyle.accentSecondary,
                        rankLabel = AppStrings.rankFirst(appLanguage),
                        onClick = { onAppClick(apps[0]) },
                        modifier = Modifier.weight(1.16f)
                    )
                }

                if (apps.size >= 3) {
                    PodiumPillar(
                        rank = 3,
                        app = apps[2],
                        pillarHeight = 114.dp,
                        accentColor = bronzeColor,
                        gradientColor = BronzeAccent,
                        rankLabel = AppStrings.rankThird(appLanguage),
                        onClick = { onAppClick(apps[2]) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PodiumPillar(
    rank: Int,
    app: AppUsageItem,
    pillarHeight: Dp,
    accentColor: Color,
    gradientColor: Color,
    rankLabel: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    var revealed by remember(app.packageName) { mutableStateOf(false) }
    LaunchedEffect(app.packageName) {
        revealed = true
    }
    val animatedHeight by animateDpAsState(
        targetValue = if (revealed) pillarHeight else 48.dp,
        animationSpec = tween(durationMillis = 520 + rank * 90, easing = FastOutSlowInEasing),
        label = "podium_pillar_height"
    )

    Column(
        modifier = modifier.tactileSpringPress(pressedScale = 0.96f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (rank == 1) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )
                )
            }
            Box(
                modifier = Modifier
                    .size(if (rank == 1) 54.dp else 44.dp)
                    .clip(CircleShape)
                    .background(telecomWellBackground(glassStyle))
                    .border(if (rank == 1) 2.dp else 1.5.dp, accentColor.copy(alpha = if (rank == 1) 0.78f else 0.55f), CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                CachedAppIcon(
                    packageName = app.packageName,
                    appName = app.appName,
                    drawable = app.icon,
                    fallbackAccent = accentColor,
                    size = if (rank == 1) 42.dp else 34.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = app.appName,
            color = glassStyle.textPrimary,
            fontSize = if (rank == 1) 12.5.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Text(
            text = FormatUtils.formatBytes(app.totalBytes),
            fontFamily = HyperMonoFontFamily,
            color = accentColor,
            fontSize = if (rank == 1) 12.sp else 10.5.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(7.dp))

        val pillarShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
        val pillarBg = Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = if (rank == 1) 0.22f else 0.13f),
                gradientColor.copy(alpha = 0.04f)
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(animatedHeight)
                .clip(pillarShape)
                .background(pillarBg)
                .border(
                    1.dp,
                    accentColor.copy(alpha = if (rank == 1) 0.55f else 0.30f),
                    pillarShape
                )
                .padding(vertical = 10.dp, horizontal = 4.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "#$rank",
                    fontFamily = HyperMonoFontFamily,
                    color = accentColor,
                    fontSize = if (rank == 1) 17.sp else 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = rankLabel,
                    color = glassStyle.textSecondary,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = FormatUtils.formatBytes(app.mobileBytes),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.accentPrimary,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = FormatUtils.formatBytes(app.wifiBytes),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textTertiary,
                        fontSize = 8.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun RankedAppRow(
    rank: Int,
    item: AppUsageItem,
    leaderBytes: Long,
    appLanguage: AppLanguage,
    customConfig: AppCustomLimitConfig? = null,
    onClick: () -> Unit = {}
) {
    val glassStyle = LocalLiquidGlass.current
    val activeAccent = glassStyle.accentPrimary
    val secondaryAccent = glassStyle.accentSecondary

    val relativeTarget = (item.totalBytes.toFloat() / leaderBytes.toFloat()).coerceIn(0f, 1f)
    val animatedRelativeFraction by animateFloatAsState(
        targetValue = relativeTarget,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "ranked_app_fraction"
    )

    TelecomCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = if (customConfig != null) activeAccent.copy(alpha = 0.55f) else telecomHairlineBorder(glassStyle),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(telecomSoftPillBackground(glassStyle, activeAccent)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        fontFamily = HyperMonoFontFamily,
                        color = activeAccent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CachedAppIcon(
                        packageName = item.packageName,
                        appName = item.appName,
                        drawable = item.icon,
                        fallbackAccent = activeAccent,
                        size = 38.dp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.appName,
                        color = glassStyle.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.packageName,
                        color = glassStyle.textTertiary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (customConfig != null) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(activeAccent.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                        ) {
                            Icon(
                                imageVector = if (customConfig.alertEnabled) Icons.Default.NotificationsActive else Icons.Default.Speed,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            val limitStr = if (customConfig.dailyLimitGB < 1f) {
                                "${(customConfig.dailyLimitGB * 1024f).roundToInt()} MB"
                            } else {
                                FormatUtils.formatGb(customConfig.dailyLimitGB)
                            }
                            Text(
                                text = limitStr,
                                fontFamily = HyperMonoFontFamily,
                                color = activeAccent,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = FormatUtils.formatBytes(item.totalBytes),
                            fontFamily = HyperMonoFontFamily,
                            color = activeAccent,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = glassStyle.textTertiary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = FormatUtils.formatPercent(item.percentageOfTotal * 100f, 1),
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textTertiary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CellTower,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${AppStrings.filterCellular(appLanguage)}: ${FormatUtils.formatBytes(item.mobileBytes)}",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 10.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = secondaryAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${AppStrings.filterWifi(appLanguage)}: ${FormatUtils.formatBytes(item.wifiBytes)}",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(glassStyle.progressTrackBg)
            ) {
                if (animatedRelativeFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedRelativeFraction)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(secondaryAccent, activeAccent)
                                )
                            )
                    )
                }
            }
        }
    }
}
