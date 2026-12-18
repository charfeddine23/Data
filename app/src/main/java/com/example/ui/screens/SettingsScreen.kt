package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppThemeMode
import com.example.model.FormatUtils
import com.example.ui.MainViewModel
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.BentoProgressTrack
import com.example.ui.components.LivePulseDot
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxurySegmentedControl
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.LuxurySwitch
import com.example.ui.components.RestrictedSettingsGuideDialog
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.update.AppUpdateUiState

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }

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
        val planLimitBytes = (quota.planLimitGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
        val usedFraction = (quota.usedBytes.toDouble() / planLimitBytes.toDouble()).toFloat().coerceIn(0f, 1f)
        StaggeredLuxuryEntrance(index = 0) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .padding(horizontal = dimensions.screenPaddingHorizontal),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LuxuryCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = 116.dp)
                    .testTag("settings_bento_plan"),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp),
                onClick = {
                    haptics.performConfirm()
                    showPlanConfigSheet = true
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.PieChart,
                        contentDescription = null,
                        size = 26.dp,
                        iconSize = 14.dp,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.monthlyPlanTitle(appLanguage),
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedMetricValue(
                    text = FormatUtils.formatGb(quota.planLimitGB),
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                BentoProgressTrack(
                    fraction = usedFraction,
                    fillColor = theme.accentPrimary,
                    height = 4.dp
                )
            }

            LuxuryCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = 116.dp)
                    .testTag("settings_bento_status"),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp),
                onClick = {
                    haptics.performSegmentSwitch()
                    onRequestUsagePermission()
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LivePulseDot(
                        color = if (hasUsagePerm) theme.statusSafe else theme.statusWarning,
                        isActive = hasUsagePerm,
                        size = 6.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.usageAccess(appLanguage),
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryBadgePill(
                    text = if (hasUsagePerm) {
                        if (isArabic) "مفعّل" else "Active"
                    } else {
                        AppStrings.grantPerm(appLanguage)
                    },
                    containerColor = if (hasUsagePerm) theme.statusSafe.copy(alpha = 0.14f) else theme.statusWarning.copy(alpha = 0.14f),
                    contentColor = if (hasUsagePerm) theme.statusSafe else theme.statusWarning
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = AppStrings.daysRemaining(quota.daysRemaining, appLanguage),
                    color = theme.textTertiary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LuxuryIconBadge(
                            icon = Icons.Default.WaterDrop,
                            contentDescription = null,
                            size = 34.dp,
                            iconSize = 17.dp,
                            tintColor = theme.accentBright
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.liquidGlassSettingsTitle(appLanguage),
                                color = theme.textPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            val capText = when {
                                com.example.model.AppSettings.isLensShaderSupported ->
                                    if (isArabic) "AGSL + RenderEffect (API 33+)" else "AGSL Lens + Blur Ready"
                                com.example.model.AppSettings.isBlurSupported ->
                                    if (isArabic) "RenderEffect Blur (API 31+)" else "RenderEffect Blur Ready"
                                else ->
                                    if (isArabic) "وضع السطح الصلب (Android < 12)" else "Solid Fallback (Android < 12)"
                            }
                            Text(
                                text = capText,
                                color = theme.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    LuxuryBadgePill(
                        text = if (appSettings.liquidGlass) {
                            if (isArabic) "مفعّل" else "Active"
                        } else {
                            if (isArabic) "قياسي" else "Off"
                        },
                        containerColor = if (appSettings.liquidGlass) theme.accentPrimary.copy(alpha = 0.16f) else theme.wellBackground,
                        contentColor = if (appSettings.liquidGlass) theme.accentPrimary else theme.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(10.dp))

                SettingsToggleRow(
                    icon = Icons.Default.WaterDrop,
                    iconTint = theme.accentPrimary,
                    title = AppStrings.liquidGlassMainTitle(appLanguage),
                    subtitle = AppStrings.liquidGlassMainDesc(appLanguage),
                    checked = appSettings.liquidGlass,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.setLiquidGlass(it)
                    },
                    testTagName = "settings_liquid_glass_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    icon = Icons.Default.Speed,
                    iconTint = theme.statusSafe,
                    title = AppStrings.glassPerformanceTitle(appLanguage),
                    subtitle = AppStrings.glassPerformanceDesc(appLanguage),
                    checked = appSettings.glassPerformance,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.setGlassPerformance(it)
                    },
                    testTagName = "settings_glass_performance_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    icon = Icons.Default.Gradient,
                    iconTint = theme.chartSparkline,
                    title = AppStrings.progressiveBlurTitle(appLanguage),
                    subtitle = AppStrings.progressiveBlurDesc(appLanguage),
                    checked = appSettings.progressiveBlur,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.setProgressiveBlur(it)
                    },
                    testTagName = "settings_progressive_blur_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    icon = Icons.Default.BlurOn,
                    iconTint = theme.statusWarning,
                    title = AppStrings.reduceDynamicBlurTitle(appLanguage),
                    subtitle = AppStrings.reduceDynamicBlurDesc(appLanguage),
                    checked = appSettings.reduceDynamicBlur,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.setReduceDynamicBlur(it)
                    },
                    testTagName = "settings_reduce_dynamic_blur_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    icon = Icons.Default.Animation,
                    iconTint = theme.textSecondary,
                    title = AppStrings.reduceAnimationTitle(appLanguage),
                    subtitle = AppStrings.reduceAnimationDesc(appLanguage),
                    checked = appSettings.reduceAnimation,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.setReduceAnimation(it)
                    },
                    testTagName = "settings_reduce_animation_switch"
                )
            }
        }
        }

        // 2. Plan Quota & Smart Alerts Card
        StaggeredLuxuryEntrance(index = 3) {
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .tactileSpringPress {
                            haptics.performConfirm()
                            showPlanConfigSheet = true
                        }
                        .padding(vertical = 4.dp)
                        .testTag("settings_edit_plan_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LuxuryIconBadge(
                            icon = Icons.Default.PieChart,
                            contentDescription = null,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.monthlyPlanTitle(appLanguage),
                                color = theme.textPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${FormatUtils.formatGb(quota.planLimitGB)} · ${AppStrings.billingCycleDayShort(quota.billingCycleStartDay, appLanguage)}",
                                color = theme.accentPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = AppStrings.editCap(appLanguage),
                        tint = theme.textTertiary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // 80% Alert Toggle
                SettingsToggleRow(
                    icon = Icons.Default.NotificationsActive,
                    iconTint = theme.statusWarning,
                    title = AppStrings.alert80Title(appLanguage),
                    subtitle = AppStrings.alert80Desc(appLanguage),
                    checked = quota.alertThreshold80,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.toggleAlert80(it)
                    },
                    testTagName = "settings_alert_80_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(8.dp))

                // 95% Alert Toggle
                SettingsToggleRow(
                    icon = Icons.Default.NotificationsActive,
                    iconTint = theme.statusDanger,
                    title = AppStrings.alert95Title(appLanguage),
                    subtitle = AppStrings.alert95Desc(appLanguage),
                    checked = quota.alertThreshold95,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.toggleAlert95(it)
                    },
                    testTagName = "settings_alert_95_switch"
                )
            }
        }
        }

        // 3. Power Saving, Permissions & Updates Card
        StaggeredLuxuryEntrance(index = 4) {
        Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                SettingsToggleRow(
                    icon = Icons.Default.Eco,
                    iconTint = theme.statusSafe,
                    title = AppStrings.powerSavingTitle(appLanguage),
                    subtitle = if (powerSavingMode) AppStrings.powerSavingActive(appLanguage)
                    else AppStrings.powerSavingInactive(appLanguage),
                    checked = powerSavingMode,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        viewModel.togglePowerSavingMode(it)
                    },
                    testTagName = "settings_power_saving_switch"
                )

                Spacer(modifier = Modifier.height(10.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // Usage Access Permission
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .tactileSpringPress {
                            haptics.performConfirm()
                            onRequestUsagePermission()
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LuxuryIconBadge(
                            icon = Icons.Default.Security,
                            contentDescription = null,
                            tintColor = if (hasUsagePerm) theme.statusSafe else theme.statusWarning,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.usageAccess(appLanguage),
                                color = theme.textPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (hasUsagePerm) AppStrings.permGranted(appLanguage) else AppStrings.permNotGranted(appLanguage),
                                color = theme.textSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    LuxuryBadgePill(
                        text = if (hasUsagePerm) (if (isArabic) "مفعّل" else "Active") else AppStrings.grantPerm(appLanguage),
                        containerColor = if (hasUsagePerm) theme.statusSafe.copy(alpha = 0.14f) else theme.statusWarning.copy(alpha = 0.14f),
                        contentColor = if (hasUsagePerm) theme.statusSafe else theme.statusWarning
                    )
                }

                if (!hasUsagePerm) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.wellBackground)
                            .border(1.dp, theme.borderColor, RoundedCornerShape(12.dp))
                            .tactileSpringPress {
                                haptics.performSegmentSwitch()
                                showRestrictedGuide = true
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.restrictedGuideQ(appLanguage),
                                color = theme.textSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = AppStrings.viewGuide(appLanguage),
                            color = theme.accentPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                LuxuryHairlineDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // Check for Updates & Version Row
                val updateStatusText = when (val st = appUpdateState) {
                    is AppUpdateUiState.Checking -> if (isArabic) "جاري التحقق..." else "Checking..."
                    is AppUpdateUiState.UpToDate -> if (isArabic) "التطبيق محدث" else "Up to date"
                    is AppUpdateUiState.Available -> if (isArabic) "تحديث جديد متاح" else "Update available"
                    is AppUpdateUiState.Error -> if (isArabic) st.messageAr else st.messageEn
                    else -> AppStrings.appVersionInfo(appLanguage)
                }
                val updateStatusColor = if (appUpdateState is AppUpdateUiState.Error) {
                    theme.statusDanger
                } else {
                    theme.textSecondary
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .tactileSpringPress {
                            haptics.performConfirm()
                            viewModel.checkForAppUpdate(manual = true)
                        }
                        .padding(vertical = 4.dp)
                        .testTag("settings_check_updates_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LuxuryIconBadge(
                            icon = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "HyperNet · ${AppStrings.developedBy(appLanguage)}",
                                color = theme.textPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = updateStatusText,
                                color = updateStatusColor,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Check Updates",
                        tint = theme.textTertiary
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String
) {
    val theme = LocalLuxuryTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LuxuryIconBadge(
                icon = icon,
                contentDescription = null,
                tintColor = iconTint,
                size = 36.dp,
                iconSize = 18.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = theme.textSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        LuxurySwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTagName)
        )
    }
}
