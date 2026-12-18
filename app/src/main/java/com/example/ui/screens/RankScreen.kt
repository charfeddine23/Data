package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.ui.MainViewModel
import com.example.ui.components.AppInspectorBottomSheet
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UsagePermissionCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme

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
                    StaggeredLuxuryEntrance(index = 0) {
                        AllTimeUsageHeroCard(
                            rankedApps = rankedApps,
                            appLanguage = appLanguage
                        )
                    }
                }

                item(key = "podium_card") {
                    StaggeredLuxuryEntrance(index = 1) {
                        ChampionsPodiumCard(
                            top3 = rankedApps.take(3),
                            appLanguage = appLanguage,
                            onInspectApp = { inspectedApp = it }
                        )
                    }
                }
            }

            // Remaining Leaderboard Table Card (only needed when empty/loading or more than 3 apps)
            if (rankedApps.isEmpty() || rankedApps.size > 3) {
                item(key = "leaderboard_table") {
                    StaggeredLuxuryEntrance(index = 2) {
                        RankLeaderboardCard(
                            rankedApps = rankedApps,
                            isRefreshing = isRefreshing,
                            appLanguage = appLanguage,
                            onInspectApp = { inspectedApp = it }
                        )
                    }
                }
            }
        }
    }
}
