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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryHairlineDivider
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import com.example.update.AppUpdateUiState

@Composable
internal fun SettingsPlanAlertsCard(
    quota: DataPlanQuota,
    appLanguage: AppLanguage,
    onEditPlanClick: () -> Unit,
    onToggleAlert80: (Boolean) -> Unit,
    onToggleAlert95: (Boolean) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()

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
                        onEditPlanClick()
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

            SettingsToggleRow(
                icon = Icons.Default.NotificationsActive,
                iconTint = theme.statusWarning,
                title = AppStrings.alert80Title(appLanguage),
                subtitle = AppStrings.alert80Desc(appLanguage),
                checked = quota.alertThreshold80,
                onCheckedChange = {
                    haptics.performSegmentSwitch()
                    onToggleAlert80(it)
                },
                testTagName = "settings_alert_80_switch"
            )

            Spacer(modifier = Modifier.height(8.dp))
            LuxuryHairlineDivider()
            Spacer(modifier = Modifier.height(8.dp))

            SettingsToggleRow(
                icon = Icons.Default.NotificationsActive,
                iconTint = theme.statusDanger,
                title = AppStrings.alert95Title(appLanguage),
                subtitle = AppStrings.alert95Desc(appLanguage),
                checked = quota.alertThreshold95,
                onCheckedChange = {
                    haptics.performSegmentSwitch()
                    onToggleAlert95(it)
                },
                testTagName = "settings_alert_95_switch"
            )
        }
    }
}

@Composable
internal fun SettingsSystemUpdatesCard(
    powerSavingMode: Boolean,
    hasUsagePerm: Boolean,
    appUpdateState: AppUpdateUiState,
    appLanguage: AppLanguage,
    onTogglePowerSaving: (Boolean) -> Unit,
    onRequestUsagePermission: () -> Unit,
    onOpenRestrictedGuide: () -> Unit,
    onCheckUpdates: () -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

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
                    onTogglePowerSaving(it)
                },
                testTagName = "settings_power_saving_switch"
            )

            Spacer(modifier = Modifier.height(10.dp))
            LuxuryHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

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
                            onOpenRestrictedGuide()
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

            val updateStatusText = when (appUpdateState) {
                is AppUpdateUiState.Checking -> if (isArabic) "جاري التحقق..." else "Checking..."
                is AppUpdateUiState.UpToDate -> if (isArabic) "التطبيق محدث" else "Up to date"
                is AppUpdateUiState.Available -> if (isArabic) "تحديث جديد متاح" else "Update available"
                is AppUpdateUiState.Error -> if (isArabic) appUpdateState.messageAr else appUpdateState.messageEn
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
                        onCheckUpdates()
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
