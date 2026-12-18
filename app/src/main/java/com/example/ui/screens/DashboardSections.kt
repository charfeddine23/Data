package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.model.DataPlanQuota
import com.example.model.FormatUtils
import com.example.model.NetworkUsageSummary
import com.example.model.SimCardInfo
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.BentoProgressTrack
import com.example.ui.components.DualSplitProgressTrack
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxuryObsidianHeroCard
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme

@Composable
internal fun DualSimSelectorPill(
    simCards: List<SimCardInfo>,
    selectedSimIndex: Int,
    onSelectSim: (Int) -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimensions.screenPaddingHorizontal),
        horizontalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(theme.cardBackground)
                .border(1.dp, theme.borderColor, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            simCards.take(2).forEachIndexed { index, sim ->
                val selected = (selectedSimIndex == index)
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .background(if (selected) theme.accentPrimary else Color.Transparent)
                        .tactileSpringPress {
                            haptics.performSegmentSwitch()
                            onSelectSim(index)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SimCard,
                        contentDescription = null,
                        tint = if (selected) Color.White else theme.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = sim.carrierName.ifBlank { "SIM ${index + 1}" },
                        color = if (selected) Color.White else theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun DashboardBentoSummarySection(
    quota: DataPlanQuota,
    usageSummary: NetworkUsageSummary,
    remainingBytes: Long,
    healthFraction: Float,
    statusColor: Color,
    appLanguage: AppLanguage,
    onEditPlanClick: () -> Unit,
    onAnalyticsClick: () -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val totalTodayBytes = (usageSummary.mobileTodayBytes + usageSummary.wifiTodayBytes).coerceAtLeast(1L)
    val mobileShare = (usageSummary.mobileTodayBytes.toFloat() / totalTodayBytes.toFloat()).coerceIn(0f, 1f)
    val wifiShare = (1f - mobileShare).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimensions.screenPaddingHorizontal),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LuxuryObsidianHeroCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            accentGlow = statusColor,
            contentPadding = PaddingValues(18.dp),
            onClick = {
                haptics.performSegmentSwitch()
                onEditPlanClick()
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.Insights,
                        contentDescription = null,
                        size = 30.dp,
                        iconSize = 16.dp,
                        tintColor = statusColor,
                        backgroundColor = statusColor.copy(alpha = 0.18f),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.remaining(appLanguage),
                        color = Color.White.copy(alpha = 0.78f),
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                LuxuryBadgePill(
                    text = AppStrings.daysRemaining(quota.daysRemaining, appLanguage),
                    containerColor = Color.White.copy(alpha = 0.12f),
                    contentColor = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                AnimatedMetricValue(
                    text = FormatUtils.formatBytes(remainingBytes),
                    color = Color.White,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${FormatUtils.formatBytes(quota.usedBytes)} / ${FormatUtils.formatGb(quota.planLimitGB)}",
                    color = Color.White.copy(alpha = 0.68f),
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            BentoProgressTrack(
                fraction = healthFraction,
                fillColor = statusColor,
                height = 4.5.dp,
                trackColor = Color.White.copy(alpha = 0.14f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LuxuryCard(
                modifier = Modifier.weight(1.15f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp),
                accentGlow = theme.accentPrimary,
                onClick = {
                    haptics.performSegmentSwitch()
                    onAnalyticsClick()
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.SignalCellularAlt,
                        contentDescription = null,
                        size = 28.dp,
                        iconSize = 15.dp,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "الجوال اليوم" else "Today Mobile",
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedMetricValue(
                    text = FormatUtils.formatBytes(usageSummary.mobileTodayBytes),
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${FormatUtils.formatPercent(mobileShare * 100f, 0)} " +
                        (if (isArabic) "من اليوم" else "of today"),
                    color = theme.accentPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                DualSplitProgressTrack(
                    totalFraction = 1f,
                    primaryShareOfTotal = mobileShare,
                    primaryColor = theme.accentPrimary,
                    secondaryColor = theme.chartSecondary,
                    height = 4.dp
                )
            }

            LuxuryCard(
                modifier = Modifier.weight(0.85f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp),
                accentGlow = theme.chartSecondary,
                onClick = {
                    haptics.performSegmentSwitch()
                    onAnalyticsClick()
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LuxuryIconBadge(
                        icon = Icons.Default.Wifi,
                        contentDescription = null,
                        size = 28.dp,
                        iconSize = 15.dp,
                        tintColor = theme.chartSecondary,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "واي فاي" else "Wi-Fi",
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedMetricValue(
                    text = FormatUtils.formatBytes(usageSummary.wifiTodayBytes),
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isArabic) "اليوم" else "Today",
                    color = theme.chartSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                BentoProgressTrack(
                    fraction = wifiShare,
                    fillColor = theme.chartSecondary,
                    height = 4.dp
                )
            }
        }
    }
}


