package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.DataForecastCalculator
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedPlanConfigSheet(
    quota: DataPlanQuota,
    mobileTodayBytes: Long,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (limitGB: Float, billingCycleDay: Int, alert80: Boolean, alert95: Boolean) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var limitValue by remember(quota.planLimitGB) {
        mutableStateOf(quota.planLimitGB.coerceIn(0.5f, 1000f))
    }
    var textInput by remember(quota.planLimitGB) {
        mutableStateOf(
            if (quota.planLimitGB % 1f == 0f) quota.planLimitGB.toInt().toString()
            else FormatUtils.formatDecimal(quota.planLimitGB, 1)
        )
    }
    var cycleDay by remember(quota.billingCycleStartDay) {
        mutableIntStateOf(quota.billingCycleStartDay.coerceIn(1, 31))
    }
    var alert80 by remember(quota.alertThreshold80) { mutableStateOf(quota.alertThreshold80) }
    var alert95 by remember(quota.alertThreshold95) { mutableStateOf(quota.alertThreshold95) }

    val normalizedInput = textInput.replace(',', '.').replace('٫', '.')
    val parsedCapGB = (normalizedInput.toFloatOrNull() ?: limitValue).coerceIn(0.1f, 10000f)
    val previewLimitBytes = (parsedCapGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val previewPct = ((quota.usedBytes.toDouble() / previewLimitBytes.toDouble()) * 100.0).toFloat()
    val previewStatusColor by animateColorAsState(
        targetValue = when {
            previewPct >= 95f -> theme.statusDanger
            previewPct >= 80f -> theme.statusWarning
            else -> theme.accentPrimary
        },
        animationSpec = tween(220),
        label = "preview_status_color"
    )
    val liveForecastPreview = remember(quota.usedBytes, parsedCapGB, cycleDay, quota.daysRemaining, mobileTodayBytes) {
        DataForecastCalculator.calculate(
            usedMobileBytes = quota.usedBytes,
            planLimitGB = parsedCapGB,
            billingCycleStartDay = cycleDay,
            daysRemainingInCycle = quota.daysRemaining.coerceAtLeast(1),
            mobileTodayBytes = mobileTodayBytes
        )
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    LuxuryIconBadge(
                        icon = Icons.Default.PieChart,
                        contentDescription = null,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = AppStrings.planConfigSheetTitle(appLanguage),
                            color = theme.textPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppStrings.billingCycleDayShort(cycleDay, appLanguage),
                            color = theme.textSecondary,
                            fontSize = 12.sp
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

            // Live Preview Box
            val animatedBarFraction by animateFloatAsState(
                targetValue = (previewPct / 100f).coerceIn(0f, 1f),
                animationSpec = tween(240, easing = FastOutSlowInEasing),
                label = "preview_bar_fraction"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.wellBackground)
                    .border(1.dp, theme.borderColor, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.planConfigLivePreview(appLanguage),
                        color = theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    LuxuryBadgePill(
                        text = FormatUtils.formatPercent(previewPct, 1),
                        containerColor = previewStatusColor.copy(alpha = 0.14f),
                        contentColor = previewStatusColor
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${FormatUtils.formatBytes(quota.usedBytes)} / ${FormatUtils.formatGb(parsedCapGB)}",
                        color = theme.textPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.forecastDays(liveForecastPreview.predictedDaysRemaining, appLanguage),
                        color = theme.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(theme.ringTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedBarFraction.coerceAtLeast(0.03f))
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(previewStatusColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Data Cap Input & Stepper
            Text(
                text = AppStrings.customLimitLabel(appLanguage),
                color = theme.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepCircleChip(label = "-10", onClick = {
                    val next = (parsedCapGB - 10f).coerceAtLeast(1f)
                    limitValue = next
                    textInput = if (next % 1f == 0f) next.toInt().toString() else FormatUtils.formatDecimal(next, 1)
                })
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { raw ->
                        textInput = raw.filter { it.isDigit() || it == '.' || it == ',' }
                        textInput.replace(',', '.').toFloatOrNull()?.let {
                            limitValue = it.coerceIn(0.5f, 1000f)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    suffix = { Text("GB", color = theme.accentPrimary, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.accentPrimary,
                        unfocusedBorderColor = theme.borderColor,
                        focusedTextColor = theme.textPrimary,
                        unfocusedTextColor = theme.textPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("plan_cap_input")
                )
                StepCircleChip(label = "+10", onClick = {
                    val next = (parsedCapGB + 10f).coerceAtMost(1000f)
                    limitValue = next
                    textInput = if (next % 1f == 0f) next.toInt().toString() else FormatUtils.formatDecimal(next, 1)
                })
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = limitValue.coerceIn(1f, 500f),
                onValueChange = { raw ->
                    val snapped = raw.roundToInt().toFloat()
                    limitValue = snapped
                    textInput = snapped.toInt().toString()
                },
                valueRange = 1f..500f,
                colors = SliderDefaults.colors(
                    thumbColor = theme.accentPrimary,
                    activeTrackColor = theme.accentPrimary,
                    inactiveTrackColor = theme.ringTrack
                )
            )

            // Quick Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(10f, 30f, 50f, 100f, 250f).forEach { preset ->
                    val selected = kotlin.math.abs(parsedCapGB - preset) < 0.2f
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 38.dp)
                            .clip(CircleShape)
                            .background(if (selected) theme.accentPrimary else theme.wellBackground)
                            .border(1.dp, if (selected) theme.accentPrimary else theme.borderColor, CircleShape)
                            .tactileSpringPress {
                                haptics.performSegmentSwitch()
                                limitValue = preset
                                textInput = preset.toInt().toString()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${preset.toInt()}G",
                            color = if (selected) Color.White else theme.textSecondary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            LuxuryHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // Billing Cycle Day Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    LuxuryIconBadge(
                        icon = Icons.Default.CalendarToday,
                        contentDescription = null,
                        size = 34.dp,
                        iconSize = 16.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.billingCycleSection(appLanguage),
                            color = theme.textPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = AppStrings.billingCycleDay(cycleDay, appLanguage),
                            color = theme.textSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LuxuryCircleButton(
                        icon = Icons.Default.Remove,
                        contentDescription = "Decrease Day",
                        onClick = {
                            haptics.performSegmentSwitch()
                            cycleDay = if (cycleDay <= 1) 31 else cycleDay - 1
                        },
                        size = 36.dp,
                        iconSize = 16.dp
                    )
                    Text(
                        text = cycleDay.toString(),
                        color = theme.accentPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    LuxuryCircleButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Increase Day",
                        onClick = {
                            haptics.performSegmentSwitch()
                            cycleDay = if (cycleDay >= 31) 1 else cycleDay + 1
                        },
                        size = 36.dp,
                        iconSize = 16.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            LuxuryHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            // 80% & 95% Alerts
            AlertSwitchRow(
                label = AppStrings.alert80Title(appLanguage),
                checked = alert80,
                onCheckedChange = { alert80 = it }
            )
            AlertSwitchRow(
                label = AppStrings.alert95Title(appLanguage),
                checked = alert95,
                onCheckedChange = { alert95 = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LuxuryPillCtaButton(
                text = AppStrings.saveConfigBtn(appLanguage),
                leadingIcon = Icons.Default.Check,
                onClick = {
                    haptics.performConfirm()
                    onSave(parsedCapGB, cycleDay, alert80, alert95)
                },
                modifier = Modifier.fillMaxWidth(),
                testTagName = "save_plan_config_button"
            )

            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(12.dp)
            )
        }
    }
}

@Composable
private fun StepCircleChip(label: String, onClick: () -> Unit) {
    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(theme.wellBackground)
            .border(1.dp, theme.borderColor, RoundedCornerShape(14.dp))
            .tactileSpringPress {
                haptics.performSegmentSwitch()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = theme.accentPrimary,
            fontFamily = HyperMonoFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AlertSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = null,
                tint = theme.accentPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = theme.textPrimary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        LuxurySwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
