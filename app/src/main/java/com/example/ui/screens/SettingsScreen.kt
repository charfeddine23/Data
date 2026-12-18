package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppThemeMode
import com.example.ui.MainViewModel
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxurySegmentedControl
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.RestrictedSettingsGuideDialog
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.rememberAppHaptics
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val quota by viewModel.dataPlanQuota.collectAsStateWithLifecycle()
    val usageSummary by viewModel.usageSummary.collectAsStateWithLifecycle()
    val hasUsagePerm by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
    val powerSavingMode by viewModel.powerSavingMode.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()
    val scrollState = rememberScrollState()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var showPlanConfigSheet by remember { mutableStateOf(false) }
    var showRestrictedGuide by remember { mutableStateOf(false) }

    if (showPlanConfigSheet) {
        UnifiedPlanConfigSheet(
            quota = quota,
            mobileTodayBytes = usageSummary.mobileTodayBytes,
            appLanguage = appLanguage,
            onDismiss = { showPlanConfigSheet = false },
            onSave = { limitGB, cycleDay, alert80, alert95 ->
                viewModel.saveUnifiedPlanConfig(
                    limitGB = limitGB,
                    billingCycleDay = cycleDay,
                    alert80 = alert80,
                    alert95 = alert95
                )
                showPlanConfigSheet = false
            }
        )
    }

    if (showRestrictedGuide) {
        RestrictedSettingsGuideDialog(
            appLanguage = appLanguage,
            onDismiss = { showRestrictedGuide = false },
            onOpenAppInfo = {
                showRestrictedGuide = false
                onOpenAppInfo()
            },
            onOpenUsageAccess = {
                showRestrictedGuide = false
                onRequestUsagePermission()
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = chromePadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LuxurySubscreenHeader(
            title = AppStrings.navSettings(appLanguage),
            onLeftClick = {
                haptics.performSegmentSwitch()
                onNavigateBack?.invoke()
            },
            leftContentDescription = AppStrings.backToPrevious(appLanguage)
        )

        // 0. Bento Quick-Status Summary Strip
        StaggeredLuxuryEntrance(index = 0) {
            SettingsBentoSummaryStrip(
                quota = quota,
                hasUsagePerm = hasUsagePerm,
                appLanguage = appLanguage,
                onEditPlanClick = {
                    haptics.performConfirm()
                    showPlanConfigSheet = true
                },
                onUsageAccessClick = {
                    haptics.performSegmentSwitch()
                    onRequestUsagePermission()
                }
            )
        }

        // 1. Language & Appearance Card
        StaggeredLuxuryEntrance(index = 1) {
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                // Language Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.Language,
                        contentDescription = null,
                        size = 34.dp,
                        iconSize = 17.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = AppStrings.appLanguageSection(appLanguage),
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                val englishLabel = if (isArabic) "الإنغليزية" else "English"
                LuxurySegmentedControl(
                    options = listOf("العربية", englishLabel),
                    selectedIndex = if (isArabic) 0 else 1,
                    onSelect = { idx ->
                        haptics.performSegmentSwitch()
                        viewModel.setAppLanguage(if (idx == 0) AppLanguage.ARABIC else AppLanguage.ENGLISH)
                    },
                    optionModifier = { idx ->
                        Modifier.testTag(if (idx == 0) "language_option_arabic" else "language_option_english")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Theme Appearance Mode (System / Cloud Luxury / Obsidian Night)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.Palette,
                        contentDescription = null,
                        size = 34.dp,
                        iconSize = 17.dp,
                        tintColor = theme.chartSparkline
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isArabic) "مظهر التطبيق" else "Appearance",
                            color = theme.textPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = appThemeMode.getDisplayName(appLanguage),
                            color = theme.textSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LuxurySegmentedControl(
                    options = listOf(
                        AppStrings.themeSystem(appLanguage),
                        AppThemeMode.LIGHT_MODE.getDisplayName(appLanguage),
                        AppThemeMode.DARK_MODE.getDisplayName(appLanguage)
                    ),
                    selectedIndex = when (appThemeMode) {
                        AppThemeMode.SYSTEM -> 0
                        AppThemeMode.LIGHT_MODE -> 1
                        AppThemeMode.DARK_MODE -> 2
                    },
                    onSelect = { idx ->
                        haptics.performSegmentSwitch()
                        val selected = when (idx) {
                            0 -> AppThemeMode.SYSTEM
                            1 -> AppThemeMode.LIGHT_MODE
                            else -> AppThemeMode.DARK_MODE
                        }
                        viewModel.setAppThemeMode(selected)
                    },
                    optionModifier = { idx ->
                        Modifier.testTag(
                            when (idx) {
                                0 -> "theme_option_system"
                                1 -> "theme_option_light"
                                else -> "theme_option_dark"
                            }
                        )
                    }
                )
            }
        }
        }

        // 1.5 LiquidGlass Bottom & Top Bar Settings Card
        StaggeredLuxuryEntrance(index = 2) {
            LiquidGlassSettingsCard(
                appSettings = appSettings,
                appLanguage = appLanguage,
                onToggleLiquidGlass = {
                    haptics.performSegmentSwitch()
                    viewModel.setLiquidGlass(it)
                },
                onToggleGlassPerformance = {
                    haptics.performSegmentSwitch()
                    viewModel.setGlassPerformance(it)
                },
                onToggleProgressiveBlur = {
                    haptics.performSegmentSwitch()
                    viewModel.setProgressiveBlur(it)
                },
                onToggleReduceDynamicBlur = {
                    haptics.performSegmentSwitch()
                    viewModel.setReduceDynamicBlur(it)
                },
                onToggleReduceAnimation = {
                    haptics.performSegmentSwitch()
                    viewModel.setReduceAnimation(it)
                }
            )
        }

        // 2. Plan Quota & Smart Alerts Card
        StaggeredLuxuryEntrance(index = 3) {
            SettingsPlanAlertsCard(
                quota = quota,
                appLanguage = appLanguage,
                onEditPlanClick = { showPlanConfigSheet = true },
                onToggleAlert80 = { viewModel.toggleAlert80(it) },
                onToggleAlert95 = { viewModel.toggleAlert95(it) }
            )
        }

        // 3. Power Saving, Permissions & Updates Card
        StaggeredLuxuryEntrance(index = 4) {
            SettingsSystemUpdatesCard(
                powerSavingMode = powerSavingMode,
                hasUsagePerm = hasUsagePerm,
                appUpdateState = appUpdateState,
                appLanguage = appLanguage,
                onTogglePowerSaving = { viewModel.togglePowerSavingMode(it) },
                onRequestUsagePermission = onRequestUsagePermission,
                onOpenRestrictedGuide = { showRestrictedGuide = true },
                onCheckUpdates = { viewModel.checkForAppUpdate(manual = true) }
            )
        }
    }
}
