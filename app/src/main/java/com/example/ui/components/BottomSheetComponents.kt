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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.model.SmartDataForecast
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.roundToInt

@Composable
internal fun PlanConfigLivePreviewBox(
    quota: DataPlanQuota,
    parsedCapGB: Float,
    previewPct: Float,
    previewStatusColor: Color,
    liveForecastPreview: SmartDataForecast,
    appLanguage: AppLanguage
) {
    val theme = LocalLuxuryTheme.current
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
            .border(0.75.dp, theme.borderColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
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

        BentoProgressTrack(
            fraction = animatedBarFraction.coerceAtLeast(0.03f),
            fillColor = previewStatusColor,
            height = 7.dp
        )
    }
}

@Composable
internal fun StepCircleChip(label: String, onClick: () -> Unit) {
    val theme = LocalLuxuryTheme.current
    val haptics = rememberAppHaptics()
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(theme.wellBackground)
            .border(0.75.dp, theme.borderColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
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
internal fun AlertSwitchRow(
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

@Composable
internal fun AppTrafficSplitBox(
    appItem: AppUsageItem,
    cellularRatio: Float,
    appLanguage: AppLanguage
) {
    val theme = LocalLuxuryTheme.current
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
}
