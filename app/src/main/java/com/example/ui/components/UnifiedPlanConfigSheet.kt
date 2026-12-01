package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLiquidGlass

/**
 * Unified Apple iOS 26 Liquid Glass / Neumorphic Bottom Sheet for configuring:
 * 1. Monthly Plan Data Cap (text input, stepped -10/-1/+1/+10, slider, quick chips)
 * 2. Billing Cycle Reset Day (1..31)
 * 3. Smart Quota Threshold Alerts (80% & 95%)
 * With real-time Live Preview recalculating usage %, progress bar, and cycle runway.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedPlanConfigSheet(
    quota: DataPlanQuota,
    mobileTodayBytes: Long,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (limitGB: Float, billingCycleDay: Int, alert80: Boolean, alert95: Boolean) -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val haptics = rememberAppHaptics()
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var limitValue by remember(quota.planLimitGB) {
        mutableStateOf(quota.planLimitGB.coerceIn(0.5f, 1000f))
    }
    var textInput by remember(quota.planLimitGB) {
        mutableStateOf(
            if (quota.planLimitGB % 1f == 0f) quota.planLimitGB.toInt().toString()
            else "%.1f".format(quota.planLimitGB)
        )
    }
    var cycleDay by remember(quota.billingCycleStartDay) {
        mutableIntStateOf(quota.billingCycleStartDay.coerceIn(1, 31))
    }
    var alert80 by remember(quota.alertThreshold80) { mutableStateOf(quota.alertThreshold80) }
    var alert95 by remember(quota.alertThreshold95) { mutableStateOf(quota.alertThreshold95) }

    val parsedCapGB = (textInput.toFloatOrNull() ?: limitValue).coerceIn(0.1f, 10000f)
    val previewLimitBytes = (parsedCapGB * 1024L * 1024L * 1024L).toLong().coerceAtLeast(1L)
    val previewPct = ((quota.usedBytes.toDouble() / previewLimitBytes.toDouble()) * 100.0).toFloat()
    val previewStatusColor by animateColorAsState(
        targetValue = when {
            previewPct >= 95f -> glassStyle.statusDanger
            previewPct >= 80f -> glassStyle.statusWarning
            else -> glassStyle.accentPrimary
        },
        animationSpec = tween(240),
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
        containerColor = if (glassStyle.isNeumorphic) glassStyle.surfaceColor else glassStyle.surfaceTranslucent.copy(alpha = 0.96f),
        contentColor = glassStyle.textPrimary,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        scrimColor = Color.Black.copy(alpha = 0.45f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(glassStyle.textTertiary.copy(alpha = 0.45f))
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
            // 1. Header Row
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
                        icon = Icons.Default.PieChart,
                        contentDescription = AppStrings.planConfigSheetTitle(appLanguage),
                        size = 40.dp,
                        iconSize = 20.dp,
                        tintColor = glassStyle.accentPrimary,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = AppStrings.planConfigSheetTitle(appLanguage),
                            color = glassStyle.textPrimary,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.billingCycleDayShort(cycleDay, appLanguage),
                            color = glassStyle.textSecondary,
                            fontSize = 11.5.sp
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

            // 2. Live Preview Telemetry Card
            val sectionShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sectionShape)
                    .background(previewStatusColor.copy(alpha = if (glassStyle.isDark) 0.12f else 0.08f))
                    .border(1.dp, previewStatusColor.copy(alpha = 0.40f), sectionShape)
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(previewStatusColor.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = AppStrings.planConfigLivePreview(appLanguage),
                                color = previewStatusColor,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = "%.1f%%".format(previewPct),
                            fontFamily = HyperMonoFontFamily,
                            color = previewStatusColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (appLanguage == AppLanguage.ARABIC) "المستهلك / السقف الجديد" else "Used / New Cap",
                                color = glassStyle.textSecondary,
                                fontSize = 10.5.sp
                            )
                            Text(
                                text = "${FormatUtils.formatBytes(quota.usedBytes)} / ${if (parsedCapGB % 1f == 0f) "${parsedCapGB.toInt()} GB" else "%.1f GB".format(parsedCapGB)}",
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = AppStrings.forecastDaysToDeplete(appLanguage),
                                color = glassStyle.textSecondary,
                                fontSize = 10.5.sp
                            )
                            Text(
                                text = AppStrings.forecastDays(liveForecastPreview.predictedDaysRemaining, appLanguage),
                                fontFamily = HyperMonoFontFamily,
                                color = previewStatusColor,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(9.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(glassStyle.progressTrackBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((previewPct / 100f).coerceIn(0.02f, 1f))
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(glassStyle.accentSecondary, previewStatusColor)
                                    )
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Monthly Cap Input + Stepper + Slider + Presets
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sectionShape)
                    .background(glassStyle.cardSubtleBg)
                    .border(0.9.dp, glassStyle.borderColor.copy(alpha = 0.55f), sectionShape)
                    .padding(14.dp)
            ) {
                Column {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { newVal ->
                            if (newVal.all { it.isDigit() || it == '.' }) {
                                textInput = newVal
                                val parsed = newVal.toFloatOrNull()
                                if (parsed != null && parsed in 0.1f..10000f) {
                                    limitValue = parsed.coerceIn(1f, 1000f)
                                }
                            }
                        },
                        label = {
                            Text(
                                AppStrings.customLimitLabel(appLanguage),
                                color = glassStyle.textTertiary,
                                fontSize = 11.sp
                            )
                        },
                        trailingIcon = {
                            Text(
                                text = "GB",
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.accentPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = HyperMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = glassStyle.accentPrimary,
                            unfocusedBorderColor = glassStyle.borderColor,
                            focusedContainerColor = glassStyle.surfaceColor.copy(alpha = 0.45f),
                            unfocusedContainerColor = glassStyle.surfaceColor.copy(alpha = 0.35f),
                            focusedTextColor = glassStyle.textPrimary,
                            unfocusedTextColor = glassStyle.textPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_quota_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Fine-grained quick delta steppers (-10G, -1G, +1G, +10G)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(-10f to "-10G", -1f to "-1G", 1f to "+1G", 10f to "+10G").forEach { (delta, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .iosLiquidGlassSurface(
                                        shape = RoundedCornerShape(11.dp),
                                        tintColor = glassStyle.accentSecondary,
                                        isFilledAccent = false,
                                        elevation = 0.dp
                                    )
                                    .clickable {
                                        haptics.performSegmentSwitch()
                                        val next = (parsedCapGB + delta).coerceIn(1f, 10000f)
                                        limitValue = next.coerceIn(1f, 1000f)
                                        textInput = if (next % 1f == 0f) next.toInt().toString() else "%.1f".format(next)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = HyperMonoFontFamily,
                                    color = glassStyle.accentSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Slider(
                        value = limitValue.coerceIn(1f, 1000f),
                        onValueChange = {
                            limitValue = it
                            textInput = if (it % 1f == 0f) it.toInt().toString() else "%.1f".format(it)
                        },
                        valueRange = 1f..1000f,
                        colors = SliderDefaults.colors(
                            thumbColor = glassStyle.accentPrimary,
                            activeTrackColor = glassStyle.accentPrimary,
                            inactiveTrackColor = glassStyle.progressTrackBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quota_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(10f, 50f, 100f, 250f, 500f, 1000f).forEach { preset ->
                            val isSelected = (kotlin.math.abs(parsedCapGB - preset) < 0.5f)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 36.dp)
                                    .iosLiquidGlassSurface(
                                        shape = RoundedCornerShape(10.dp),
                                        tintColor = if (isSelected) glassStyle.accentPrimary else glassStyle.cardSubtleBg,
                                        isFilledAccent = isSelected,
                                        elevation = if (isSelected) 3.dp else 0.dp
                                    )
                                    .clickable {
                                        haptics.performSegmentSwitch()
                                        limitValue = preset
                                        textInput = preset.toInt().toString()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (preset >= 1000f) "1T" else "${preset.toInt()}G",
                                    fontFamily = HyperMonoFontFamily,
                                    color = if (isSelected) glassStyle.onAccentPrimary else glassStyle.textSecondary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Billing Cycle Start Day + Smart Alerts in one Apple Grouped Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sectionShape)
                    .background(glassStyle.cardSubtleBg)
                    .border(0.9.dp, glassStyle.borderColor.copy(alpha = 0.55f), sectionShape)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Cycle Day Stepper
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
                                icon = Icons.Default.CalendarToday,
                                contentDescription = null,
                                size = 32.dp,
                                iconSize = 16.dp,
                                tintColor = glassStyle.accentPrimary,
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = AppStrings.billingCycleSection(appLanguage),
                                    color = glassStyle.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = AppStrings.billingCycleDay(cycleDay, appLanguage),
                                    color = glassStyle.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IosLiquidGlassIconButton(
                                onClick = {
                                    haptics.performSegmentSwitch()
                                    cycleDay = if (cycleDay <= 1) 31 else cycleDay - 1
                                },
                                icon = Icons.Default.Remove,
                                contentDescription = "Decrease Day",
                                visualSize = 36.dp,
                                iconSize = 17.dp,
                                tintColor = glassStyle.accentPrimary,
                                shape = CircleShape
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$cycleDay",
                                fontFamily = HyperMonoFontFamily,
                                color = glassStyle.accentPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IosLiquidGlassIconButton(
                                onClick = {
                                    haptics.performSegmentSwitch()
                                    cycleDay = if (cycleDay >= 31) 1 else cycleDay + 1
                                },
                                icon = Icons.Default.Add,
                                contentDescription = "Increase Day",
                                visualSize = 36.dp,
                                iconSize = 17.dp,
                                tintColor = glassStyle.accentPrimary,
                                shape = CircleShape
                            )
                        }
                    }

                    IosLiquidGlassInsetDivider(startIndent = 0.dp)

                    // Alert 80% & Alert 95%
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
                                size = 30.dp,
                                iconSize = 15.dp,
                                tintColor = glassStyle.statusWarning,
                                shape = RoundedCornerShape(9.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = AppStrings.alert80Title(appLanguage),
                                color = glassStyle.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IosLiquidGlassSwitch(
                            checked = alert80,
                            onCheckedChange = {
                                haptics.performSegmentSwitch()
                                alert80 = it
                            },
                            accentColor = glassStyle.statusWarning
                        )
                    }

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
                                size = 30.dp,
                                iconSize = 15.dp,
                                tintColor = glassStyle.statusDanger,
                                shape = RoundedCornerShape(9.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = AppStrings.alert95Title(appLanguage),
                                color = glassStyle.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IosLiquidGlassSwitch(
                            checked = alert95,
                            onCheckedChange = {
                                haptics.performSegmentSwitch()
                                alert95 = it
                            },
                            accentColor = glassStyle.statusDanger
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IosLiquidGlassButton(
                    onClick = onDismiss,
                    containerColor = glassStyle.cardSubtleBg,
                    contentColor = glassStyle.textSecondary,
                    isFilledAccent = false,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AppStrings.perAppCancelBtn(appLanguage),
                        color = glassStyle.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                IosLiquidGlassButton(
                    onClick = {
                        haptics.performConfirm()
                        onSave(parsedCapGB, cycleDay, alert80, alert95)
                        onDismiss()
                    },
                    containerColor = glassStyle.accentPrimary,
                    contentColor = glassStyle.onAccentPrimary,
                    isFilledAccent = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = glassStyle.onAccentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.saveConfigBtn(appLanguage),
                        color = glassStyle.onAccentPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
