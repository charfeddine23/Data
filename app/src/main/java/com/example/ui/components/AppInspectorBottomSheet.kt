package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppUsageItem
import com.example.model.FormatUtils
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.contrastOnColor
import com.example.util.CachedAppIcon
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Crisp Pure-White Telecom Bottom Sheet for per-app Cellular vs Wi-Fi inspection & daily cap editing.
 */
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
    val glassStyle = LocalLiquidGlass.current
    val haptics = rememberAppHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val primaryAccent = glassStyle.accentPrimary
    val secondaryAccent = glassStyle.accentSecondary

    // 0 = MB mode (when < 1 GB initially), 1 = GB mode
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
    val wifiRatio = (1f - cellularRatio).coerceIn(0f, 1f)

    val limitBytes = (dailyLimitGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val usageVsLimitFraction = (appItem.totalBytes.toFloat() / limitBytes.toFloat()).coerceIn(0f, 1f)
    val animatedUsageFraction by animateFloatAsState(
        targetValue = usageVsLimitFraction,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "inspector_limit_fraction"
    )
    val usageVsLimitColor = when {
        appItem.totalBytes >= limitBytes -> glassStyle.statusDanger
        usageVsLimitFraction >= 0.80f -> glassStyle.statusWarning
        else -> primaryAccent
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = telecomCardBackground(glassStyle),
        contentColor = glassStyle.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        scrimColor = Color(0x700F172A),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(telecomHairlineBorder(glassStyle))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // 1. Header: App Icon, Name, Package & Close Button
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
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(telecomWellBackground(glassStyle))
                            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CachedAppIcon(
                            packageName = appItem.packageName,
                            appName = appItem.appName,
                            drawable = appItem.icon,
                            fallbackAccent = primaryAccent,
                            size = 38.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appItem.appName,
                            color = glassStyle.textPrimary,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = appItem.packageName,
                            color = glassStyle.textTertiary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IosLiquidGlassIconButton(
                    onClick = onDismiss,
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    visualSize = 38.dp,
                    iconSize = 18.dp,
                    tintColor = glassStyle.textSecondary,
                    shape = CircleShape
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Network Telemetry Breakdown Well (Cellular vs Wi-Fi Split Bar)
            val sectionShape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sectionShape)
                    .background(telecomWellBackground(glassStyle))
                    .border(1.dp, telecomHairlineBorder(glassStyle), sectionShape)
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.perAppCurrentUsage(appLanguage),
                            color = glassStyle.textSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = FormatUtils.formatBytes(appItem.totalBytes),
                            fontFamily = HyperMonoFontFamily,
                            color = primaryAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Stacked Cellular vs Wi-Fi proportion bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(glassStyle.progressTrackBg)
                    ) {
                        if (cellularRatio > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .weight(cellularRatio.coerceAtLeast(0.03f))
                                    .height(8.dp)
                                    .background(primaryAccent)
                            )
                        }
                        if (wifiRatio > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .weight(wifiRatio.coerceAtLeast(0.03f))
                                    .height(8.dp)
                                    .background(secondaryAccent)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SignalCellularAlt,
                                contentDescription = AppStrings.filterCellular(appLanguage),
                                tint = primaryAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${FormatUtils.formatBytes(appItem.mobileBytes)} (${(cellularRatio * 100f).roundToInt()}%)",
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Wifi,
                                contentDescription = AppStrings.filterWifi(appLanguage),
                                tint = secondaryAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${FormatUtils.formatBytes(appItem.wifiBytes)} (${(wifiRatio * 100f).roundToInt()}%)",
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Daily Quota Editor with MB / GB Unit Segmented Switch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sectionShape)
                    .background(telecomWellBackground(glassStyle))
                    .border(1.dp, telecomHairlineBorder(glassStyle), sectionShape)
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.perAppDailyLimit(appLanguage),
                            color = glassStyle.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IosLiquidGlassSegmentedControl(
                            options = listOf(AppStrings.unitMB(appLanguage), AppStrings.unitGB(appLanguage)),
                            selectedIndex = unitIndex,
                            onSelect = { newUnit ->
                                haptics.performSegmentSwitch()
                                unitIndex = newUnit
                                if (newUnit == 0 && dailyLimitGB >= 1.0f) {
                                    dailyLimitGB = 0.5f
                                } else if (newUnit == 1 && dailyLimitGB < 1.0f) {
                                    dailyLimitGB = 1.0f
                                }
                            },
                            modifier = Modifier.width(136.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Value + Plus/Minus Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IosLiquidGlassIconButton(
                            onClick = {
                                haptics.performSegmentSwitch()
                                val step = if (unitIndex == 0) (50f / 1024f) else 0.5f
                                dailyLimitGB = (dailyLimitGB - step).coerceAtLeast(0.05f)
                            },
                            icon = Icons.Default.Remove,
                            contentDescription = "Decrease limit",
                            visualSize = 42.dp,
                            iconSize = 19.dp,
                            tintColor = primaryAccent,
                            shape = CircleShape
                        )

                        val displayLimitText = if (unitIndex == 0 || dailyLimitGB < 1f) {
                            val mb = (dailyLimitGB * 1024f).roundToInt()
                            "$mb MB"
                        } else if (dailyLimitGB % 1f == 0f) {
                            "${dailyLimitGB.toInt()} GB"
                        } else {
                            "%.1f GB".format(dailyLimitGB)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = displayLimitText,
                                fontFamily = HyperMonoFontFamily,
                                color = primaryAccent,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${FormatUtils.formatBytes(appItem.totalBytes)} / $displayLimitText",
                                fontFamily = HyperMonoFontFamily,
                                color = usageVsLimitColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        IosLiquidGlassIconButton(
                            onClick = {
                                haptics.performSegmentSwitch()
                                val step = if (unitIndex == 0) (50f / 1024f) else 0.5f
                                dailyLimitGB = (dailyLimitGB + step).coerceAtMost(50f)
                            },
                            icon = Icons.Default.Add,
                            contentDescription = "Increase limit",
                            visualSize = 42.dp,
                            iconSize = 19.dp,
                            tintColor = primaryAccent,
                            shape = CircleShape
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Usage vs Chosen Daily Limit Live Progress Bar (Animated)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(glassStyle.progressTrackBg)
                    ) {
                        if (animatedUsageFraction > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedUsageFraction)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(secondaryAccent, usageVsLimitColor)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val presets = if (unitIndex == 0) {
                        listOf(
                            (100f / 1024f) to "100M",
                            (250f / 1024f) to "250M",
                            (500f / 1024f) to "500M",
                            (750f / 1024f) to "750M"
                        )
                    } else {
                        listOf(
                            1.0f to "1 GB",
                            2.0f to "2 GB",
                            3.0f to "3 GB",
                            5.0f to "5 GB"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        presets.forEach { (presetGB, label) ->
                            val isSelected = abs(dailyLimitGB - presetGB) < 0.03f
                            val chipShape = RoundedCornerShape(12.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(chipShape)
                                    .background(
                                        if (isSelected) telecomSoftPillBackground(glassStyle, primaryAccent)
                                        else telecomCardBackground(glassStyle)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) primaryAccent else telecomHairlineBorder(glassStyle),
                                        chipShape
                                    )
                                    .clickable {
                                        haptics.performSegmentSwitch()
                                        dailyLimitGB = presetGB
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = HyperMonoFontFamily,
                                    color = if (isSelected) primaryAccent else glassStyle.textSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Daily Alert Switch Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sectionShape)
                    .background(telecomWellBackground(glassStyle))
                    .border(1.dp, telecomHairlineBorder(glassStyle), sectionShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IosLiquidGlassIconBadge(
                            icon = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            size = 32.dp,
                            iconSize = 16.dp,
                            tintColor = primaryAccent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.perAppAlertToggle(appLanguage),
                                color = glassStyle.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = AppStrings.perAppAlertDesc(appLanguage),
                                color = glassStyle.textTertiary,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IosLiquidGlassSwitch(
                        checked = alertEnabled,
                        onCheckedChange = {
                            haptics.performSegmentSwitch()
                            alertEnabled = it
                        },
                        accentColor = primaryAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Remove Custom Limit option (only if custom limit already exists)
            if (hasCustomLimit && onRemoveCustomLimit != null) {
                IosLiquidGlassButton(
                    onClick = {
                        haptics.performConfirm()
                        onRemoveCustomLimit()
                        onDismiss()
                    },
                    containerColor = glassStyle.statusDanger,
                    contentColor = glassStyle.statusDanger,
                    isFilledAccent = false,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = glassStyle.statusDanger,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.removeCustomLimit(appLanguage),
                        color = glassStyle.statusDanger,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 6. Cancel / Save Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IosLiquidGlassButton(
                    onClick = onDismiss,
                    containerColor = telecomWellBackground(glassStyle),
                    contentColor = glassStyle.textSecondary,
                    isFilledAccent = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AppStrings.perAppCancelBtn(appLanguage),
                        color = glassStyle.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val saveBg = primaryAccent
                val saveFg = contrastOnColor(saveBg)
                IosLiquidGlassButton(
                    onClick = {
                        haptics.performConfirm()
                        onSave(dailyLimitGB, alertEnabled)
                        onDismiss()
                    },
                    containerColor = saveBg,
                    contentColor = saveFg,
                    isFilledAccent = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.35f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = saveFg,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.perAppSaveBtn(appLanguage),
                        color = saveFg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
