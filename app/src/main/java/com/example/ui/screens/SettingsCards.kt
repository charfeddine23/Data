package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppStrings
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.BentoProgressTrack
import com.example.ui.components.LivePulseDot
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxurySwitch
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme

@Composable
internal fun SettingsBentoSummaryStrip(
    quota: DataPlanQuota,
    hasUsagePerm: Boolean,
    appLanguage: AppLanguage,
    onEditPlanClick: () -> Unit,
    onUsageAccessClick: () -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val planLimitBytes = (quota.planLimitGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val usedFraction = (quota.usedBytes.toDouble() / planLimitBytes.toDouble()).toFloat().coerceIn(0f, 1f)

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
            onClick = onEditPlanClick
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
            onClick = onUsageAccessClick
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

@Composable
internal fun LiquidGlassSettingsCard(
    appSettings: AppSettings,
    appLanguage: AppLanguage,
    onToggleLiquidGlass: (Boolean) -> Unit,
    onToggleGlassPerformance: (Boolean) -> Unit,
    onToggleProgressiveBlur: (Boolean) -> Unit,
    onToggleReduceDynamicBlur: (Boolean) -> Unit,
    onToggleReduceAnimation: (Boolean) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)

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
                            AppSettings.isLensShaderSupported ->
                                if (isArabic) "AGSL + RenderEffect (API 33+)" else "AGSL Lens + Blur Ready"
                            AppSettings.isBlurSupported ->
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
                onCheckedChange = onToggleLiquidGlass,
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
                onCheckedChange = onToggleGlassPerformance,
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
                onCheckedChange = onToggleProgressiveBlur,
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
                onCheckedChange = onToggleReduceDynamicBlur,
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
                onCheckedChange = onToggleReduceAnimation,
                testTagName = "settings_reduce_animation_switch"
            )
        }
    }
}

@Composable
internal fun SettingsToggleRow(
    icon: ImageVector,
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
