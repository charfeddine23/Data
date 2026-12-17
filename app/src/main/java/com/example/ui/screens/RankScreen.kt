package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.MainViewModel
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxuryObsidianHeroCard
import com.example.ui.components.LuxuryShimmerAppListPlaceholder
import com.example.ui.components.LuxurySubscreenHeader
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
fun RankScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedApps by viewModel.allTimeRankedApps.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRankRefreshing.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val customAppLimits by viewModel.customAppLimits.collectAsStateWithLifecycle()
    val dailyAppQuotaGB by viewModel.dailyAppQuotaGB.collectAsStateWithLifecycle()

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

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

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshRankings() },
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
            item(key = "rank_header") {
                LuxurySubscreenHeader(
                    title = AppStrings.rankTitle(appLanguage),
                    onLeftClick = {
                        haptics.performSegmentSwitch()
                        onNavigateBack()
                    },
                    leftContentDescription = AppStrings.backToPrevious(appLanguage),
                    rightAction = {
                        LuxuryCircleButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = AppStrings.refresh(appLanguage),
                            onClick = {
                                haptics.performSegmentSwitch()
                                viewModel.refreshRankings()
                            },
                            tint = theme.accentPrimary,
                            testTagName = "refresh_rank_button"
                        )
                    }
                )
            }

            if (!hasUsagePerm) {
                item(key = "rank_perm") {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        UsagePermissionCard(
                            appLanguage = appLanguage,
                            onRequestPermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo
                        )
                    }
                }
            }

            // All-Time Record Total Overall Consumption Card
            if (rankedApps.isNotEmpty()) {
                item(key = "all_time_total_card") {
                    val allTimeMobileBytes = remember(rankedApps) { rankedApps.sumOf { it.mobileBytes } }
                    val allTimeWifiBytes = remember(rankedApps) { rankedApps.sumOf { it.wifiBytes } }
                    val allTimeTotalBytes = remember(rankedApps) { rankedApps.sumOf { it.totalBytes } }
                    val mobileShare = if (allTimeTotalBytes > 0L) {
                        (allTimeMobileBytes.toFloat() / allTimeTotalBytes.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0.5f
                    }
                    val recordGold = Color(0xFFF59E0B)

                    StaggeredLuxuryEntrance(index = 0) {
                        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                            LuxuryObsidianHeroCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 24.dp,
                                accentGlow = recordGold,
                                contentPadding = PaddingValues(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LuxuryIconBadge(
                                            icon = Icons.Default.DataUsage,
                                            contentDescription = null,
                                            size = 30.dp,
                                            iconSize = 16.dp,
                                            tintColor = recordGold,
                                            backgroundColor = recordGold.copy(alpha = 0.18f),
                                            shape = CircleShape
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = if (isArabic) "مجموع الاستهلاك الكلي" else "Total All-Time Usage",
                                            color = Color.White.copy(alpha = 0.82f),
                                            fontFamily = HyperDisplayFontFamily,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    LuxuryBadgePill(
                                        text = AppStrings.rankAllTimeBadge(appLanguage),
                                        containerColor = recordGold.copy(alpha = 0.18f),
                                        contentColor = Color(0xFFFBBF24)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    AnimatedMetricValue(
                                        text = FormatUtils.formatBytes(allTimeTotalBytes),
                                        color = Color.White,
                                        fontFamily = HyperMonoFontFamily,
                                        fontSize = 27.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${rankedApps.size} " + (if (isArabic) "تطبيق" else "apps"),
                                        color = Color.White.copy(alpha = 0.68f),
                                        fontFamily = HyperDisplayFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                DualSplitProgressTrack(
                                    totalFraction = 1f,
                                    primaryShareOfTotal = mobileShare,
                                    primaryColor = theme.accentBright,
                                    secondaryColor = theme.chartSecondary,
                                    height = 4.5.dp,
                                    trackColor = Color.White.copy(alpha = 0.14f)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(theme.accentBright)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = (if (isArabic) "جوال: " else "Mobile: ") +
                                                FormatUtils.formatBytes(allTimeMobileBytes),
                                            color = Color.White.copy(alpha = 0.80f),
                                            fontFamily = HyperDisplayFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(theme.chartSecondary)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = (if (isArabic) "واي فاي: " else "Wi-Fi: ") +
                                                FormatUtils.formatBytes(allTimeWifiBytes),
                                            color = Color.White.copy(alpha = 0.80f),
                                            fontFamily = HyperDisplayFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "podium_card") {
                    val top3 = rankedApps.take(3)
                    StaggeredLuxuryEntrance(index = 1) {
                    Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                        LuxuryCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            accentGlow = Color(0xFFF59E0B),
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = AppStrings.rankPodiumTitle(appLanguage),
                                    color = theme.textPrimary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LuxuryBadgePill(text = if (isArabic) "أفضل 3" else "Top 3")
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val second = top3.getOrNull(1)
                                val first = top3.getOrNull(0)
                                val third = top3.getOrNull(2)

                                if (second != null) {
                                    PodiumColumn(
                                        app = second,
                                        rank = 2,
                                        medalColor = Color(0xFF94A3B8),
                                        isCrown = false,
                                        onClick = { inspectedApp = second },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (first != null) {
                                    PodiumColumn(
                                        app = first,
                                        rank = 1,
                                        medalColor = Color(0xFFF59E0B),
                                        isCrown = true,
                                        onClick = { inspectedApp = first },
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                                if (third != null) {
                                    PodiumColumn(
                                        app = third,
                                        rank = 3,
                                        medalColor = Color(0xFFB45309),
                                        isCrown = false,
                                        onClick = { inspectedApp = third },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }

            // Remaining Leaderboard Table Card (only needed when empty/loading or more than 3 apps)
            if (rankedApps.isEmpty() || rankedApps.size > 3) {
                item(key = "leaderboard_table") {
                    StaggeredLuxuryEntrance(index = 2) {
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = AppStrings.rankRemaining(appLanguage),
                                    color = theme.textPrimary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = AppStrings.rankTotalCombined(appLanguage),
                                    color = theme.textSecondary,
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            LuxuryHairlineDivider()

                            if (isRefreshing && rankedApps.isEmpty()) {
                                LuxuryShimmerAppListPlaceholder(
                                    rowCount = 5,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            } else if (rankedApps.isEmpty()) {
                                LuxuryEmptyState(
                                    icon = Icons.Default.EmojiEvents,
                                    title = AppStrings.noAppTraffic(appLanguage),
                                    subtitle = if (isArabic) "اسحب للأسفل لعرض سجل التطبيقات الأكثر استهلاكاً" else "Pull down to load all-time app records"
                                )
                            } else {
                                val listItems = rankedApps.drop(3).take(35)
                                val startRank = 4
                                val leaderMaxBytes = rankedApps.firstOrNull()?.totalBytes?.coerceAtLeast(1L) ?: 1L

                                listItems.forEachIndexed { idx, app ->
                                val rankNumber = startRank + idx
                                val share = (app.totalBytes.toFloat() / leaderMaxBytes.toFloat()).coerceIn(0.04f, 1f)
                                val mobileRatio = (app.mobileBytes.toFloat() / app.totalBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .tactileSpringPress {
                                            haptics.performSegmentSwitch()
                                            inspectedApp = app
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#$rankNumber",
                                        color = theme.accentPrimary,
                                        fontFamily = HyperMonoFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(34.dp)
                                    )
                                    CachedAppIcon(
                                        packageName = app.packageName,
                                        appName = app.appName,
                                        drawable = app.icon,
                                        fallbackAccent = theme.accentPrimary,
                                        size = 30.dp,
                                        cornerRadius = 9.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.appName,
                                            color = theme.textPrimary,
                                            fontFamily = HyperDisplayFontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${FormatUtils.formatBytes(app.mobileBytes)} · ${FormatUtils.formatBytes(app.wifiBytes)}",
                                            color = theme.textSecondary,
                                            fontFamily = HyperMonoFontFamily,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
                                        DualSplitProgressTrack(
                                            totalFraction = share,
                                            primaryShareOfTotal = mobileRatio,
                                            primaryColor = theme.accentPrimary,
                                            secondaryColor = theme.chartSecondary,
                                            height = 3.5.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = FormatUtils.formatBytes(app.totalBytes),
                                        color = theme.textPrimary,
                                        fontFamily = HyperMonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (idx < listItems.lastIndex) {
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
}

@Composable
private fun PodiumColumn(
    app: AppUsageItem,
    rank: Int,
    medalColor: Color,
    isCrown: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val crownTransition = rememberInfiniteTransition(label = "podium_crown_breath")
    val crownGlowAlpha by crownTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crown_border_alpha"
    )
    val bgBrush = if (isCrown) {
        Brush.verticalGradient(
            colors = listOf(medalColor.copy(alpha = if (theme.isDark) 0.16f else 0.12f), theme.wellBackground)
        )
    } else {
        Brush.verticalGradient(listOf(theme.wellBackground, theme.wellBackground))
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(brush = bgBrush)
            .border(
                width = if (isCrown) 1.25.dp else 1.dp,
                color = if (isCrown) medalColor.copy(alpha = crownGlowAlpha) else theme.borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .tactileSpringPress(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (isCrown) 14.dp else 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCrown) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "#1",
                tint = medalColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(contentAlignment = Alignment.BottomEnd) {
            CachedAppIcon(
                packageName = app.packageName,
                appName = app.appName,
                drawable = app.icon,
                fallbackAccent = theme.accentPrimary,
                size = if (isCrown) 44.dp else 36.dp
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(medalColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = app.appName,
            color = theme.textPrimary,
            fontFamily = HyperDisplayFontFamily,
            fontSize = if (isCrown) 13.sp else 12.sp,
            fontWeight = if (isCrown) FontWeight.Bold else FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = FormatUtils.formatBytes(app.totalBytes),
            color = theme.accentPrimary,
            fontFamily = HyperMonoFontFamily,
            fontSize = if (isCrown) 12.5.sp else 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}
