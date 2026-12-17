package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import com.example.util.CachedAppIcon
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppInspectorBottomSheet(
    appItem: AppUsageItem,
    initialDailyLimitGB: Float,
    initialAlertEnabled: Boolean,
    hasCustomLimit: Boolean,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (dailyLimitGB: Float, alertEnabled: Boolean) -> Unit,
    onRemoveCustomLimit: (() -> Unit)? = null
) {
    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var unitIndex by remember(initialDailyLimitGB) {
        mutableIntStateOf(if (initialDailyLimitGB < 0.99f) 0 else 1)
    }
    var dailyLimitGB by remember(initialDailyLimitGB) {
        mutableFloatStateOf(initialDailyLimitGB.coerceIn(0.05f, 100f))
    }
    var alertEnabled by remember(initialAlertEnabled) {
        mutableStateOf(initialAlertEnabled)
    }

    val totalAppBytes = appItem.totalBytes.coerceAtLeast(1L)
    val cellularRatio = (appItem.mobileBytes.toFloat() / totalAppBytes.toFloat()).coerceIn(0f, 1f)
    val limitBytes = (dailyLimitGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val usageVsLimitFraction = (appItem.totalBytes.toFloat() / limitBytes.toFloat()).coerceIn(0f, 1f)
    val animatedUsageFraction by animateFloatAsState(
        targetValue = usageVsLimitFraction,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "inspector_limit_fraction"
    )
    val usageVsLimitColor = when {
        appItem.totalBytes >= limitBytes -> theme.statusDanger
        usageVsLimitFraction >= 0.80f -> theme.statusWarning
        else -> theme.accentPrimary
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.cardBackground,
        contentColor = theme.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        scrimColor = Color(0x660D1220),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(theme.borderColor)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // App Identity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(theme.wellBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        CachedAppIcon(
                            packageName = appItem.packageName,
                            appName = appItem.appName,
                            drawable = appItem.icon,
                            fallbackAccent = theme.accentPrimary,
                            size = 34.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = appItem.appName,
                            color = theme.textPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = appItem.packageName,
                            color = theme.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                LuxuryCircleButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    size = 36.dp,
                    iconSize = 16.dp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mobile vs Wi-Fi Split Box with Dual-Tone Split Ratio Track
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.wellBackground)
                    .border(0.75.dp, theme.borderColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SignalCellularAlt,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.filterCellular(appLanguage),
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.formatBytes(appItem.mobileBytes),
                            color = theme.textPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${(cellularRatio * 100f).roundToInt()}%",
                            color = theme.accentPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Wifi,
                                contentDescription = null,
                                tint = theme.chartSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.filterWifi(appLanguage),
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.formatBytes(appItem.wifiBytes),
                            color = theme.textPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${((1f - cellularRatio) * 100f).roundToInt()}%",
                            color = theme.chartSecondary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                DualSplitProgressTrack(
                    totalFraction = 1f,
                    primaryShareOfTotal = cellularRatio,
                    primaryColor = theme.accentPrimary,
                    secondaryColor = theme.chartSecondary,
                    height = 4.dp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Limit Configuration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.perAppDailyLimit(appLanguage),
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LuxurySegmentedControl(
                    options = listOf(AppStrings.unitMB(appLanguage), AppStrings.unitGB(appLanguage)),
                    selectedIndex = unitIndex,
                    onSelect = { idx ->
                        haptics.performSegmentSwitch()
                        unitIndex = idx
                    },
                    modifier = Modifier.width(148.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val formattedLimit = if (unitIndex == 0) {
                "${(dailyLimitGB * 1024f).roundToInt()} MB"
            } else {
                FormatUtils.formatGb(dailyLimitGB)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.wellBackground)
                    .border(0.75.dp, theme.borderColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LuxuryCircleButton(
                    icon = Icons.Default.Remove,
                    contentDescription = "Decrease Limit",
                    onClick = {
                        haptics.performSegmentSwitch()
                        val step = if (unitIndex == 0) (100f / 1024f) else 0.5f
                        dailyLimitGB = (dailyLimitGB - step).coerceAtLeast(0.05f)
                    },
                    size = 38.dp,
                    iconSize = 18.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formattedLimit,
                        color = usageVsLimitColor,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${AppStrings.perAppCurrentUsage(appLanguage)} ${FormatUtils.formatBytes(appItem.totalBytes)}",
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp
                    )
                }

                LuxuryCircleButton(
                    icon = Icons.Default.Add,
                    contentDescription = "Increase Limit",
                    onClick = {
                        haptics.performSegmentSwitch()
                        val step = if (unitIndex == 0) (100f / 1024f) else 0.5f
                        dailyLimitGB = (dailyLimitGB + step).coerceAtMost(100f)
                    },
                    size = 38.dp,
                    iconSize = 18.dp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Daily Limit Preset Chips (>= 48.dp touch target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0.5f to "0.5G", 1f to "1G", 2f to "2G", 5f to "5G", 10f to "10G").forEach { (presetGb, label) ->
                    val selected = kotlin.math.abs(dailyLimitGB - presetGb) < 0.05f
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(if (selected) theme.accentPrimary else theme.wellBackground)
                            .border(
                                width = 0.75.dp,
                                color = if (selected) theme.accentPrimary else theme.borderColor.copy(alpha = 0.65f),
                                shape = CircleShape
                            )
                            .tactileSpringPress {
                                haptics.performSegmentSwitch()
                                dailyLimitGB = presetGb
                                unitIndex = if (presetGb < 0.99f) 0 else 1
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else theme.textSecondary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            BentoProgressTrack(
                fraction = animatedUsageFraction.coerceAtLeast(0.03f),
                fillColor = usageVsLimitColor,
                height = 6.dp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.perAppAlertToggle(appLanguage),
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                LuxurySwitch(
                    checked = alertEnabled,
                    onCheckedChange = {
                        haptics.performSegmentSwitch()
                        alertEnabled = it
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasCustomLimit && onRemoveCustomLimit != null) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(theme.statusDanger.copy(alpha = 0.12f))
                            .tactileSpringPress {
                                haptics.performConfirm()
                                onRemoveCustomLimit()
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = AppStrings.removeCustomLimit(appLanguage),
                                tint = theme.statusDanger,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "إزالة" else "Reset",
                                color = theme.statusDanger,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                LuxuryPillCtaButton(
                    text = AppStrings.perAppSaveBtn(appLanguage),
                    leadingIcon = Icons.Default.Check,
                    onClick = {
                        haptics.performConfirm()
                        onSave(dailyLimitGB, alertEnabled)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(12.dp)
            )
        }
    }
}
