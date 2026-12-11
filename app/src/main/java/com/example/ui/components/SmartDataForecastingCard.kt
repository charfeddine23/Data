package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ForecastStatus
import com.example.model.FormatUtils
import com.example.model.SmartDataForecast
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLiquidGlass

/**
 * Clean Crisp Pure-White Telecom Fintech "Smart Data Forecasting" Card.
 */
@Composable
fun SmartDataForecastingCard(
    forecast: SmartDataForecast,
    appLanguage: AppLanguage,
    onConfigurePlanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    val statusColor = when (forecast.status) {
        ForecastStatus.CRITICAL_DEPLETION, ForecastStatus.EXHAUSTED -> glassStyle.statusDanger
        ForecastStatus.EARLY_DEPLETION -> glassStyle.statusWarning
        ForecastStatus.SUSTAINABLE -> glassStyle.accentPrimary
    }

    GlassContainer(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_data_forecasting_card"),
        shape = RoundedCornerShape(22.dp),
        borderColor = if (forecast.status == ForecastStatus.SUSTAINABLE) null else statusColor.copy(alpha = 0.45f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Header Row + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosLiquidGlassIconBadge(
                        icon = Icons.Default.AutoAwesome,
                        contentDescription = AppStrings.smartForecastTitle(appLanguage),
                        size = 40.dp,
                        iconSize = 19.dp,
                        tintColor = statusColor,
                        shape = CircleShape
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = AppStrings.smartForecastTitle(appLanguage),
                            color = glassStyle.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = AppStrings.smartForecastSubtitle(appLanguage),
                            color = glassStyle.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                val statusLabel = when (forecast.status) {
                    ForecastStatus.CRITICAL_DEPLETION -> AppStrings.statusCritical(appLanguage)
                    ForecastStatus.EARLY_DEPLETION -> AppStrings.statusEarlyWarning(appLanguage)
                    ForecastStatus.SUSTAINABLE -> AppStrings.statusSustainable(appLanguage)
                    ForecastStatus.EXHAUSTED -> AppStrings.statusExhausted(appLanguage)
                }

                TelecomBadgePill(
                    text = statusLabel,
                    containerColor = telecomSoftPillBackground(glassStyle, statusColor),
                    contentColor = statusColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Callout Status Banner
            val bannerBg = statusColor.copy(alpha = if (glassStyle.isDark) 0.12f else 0.08f)
            val bannerBorder = statusColor.copy(alpha = 0.30f)

            val bannerText = when (forecast.status) {
                ForecastStatus.EXHAUSTED -> AppStrings.exhaustedBanner(appLanguage)
                ForecastStatus.CRITICAL_DEPLETION -> AppStrings.warningCriticalBanner(
                    days = forecast.predictedDaysRemaining,
                    planCapGB = forecast.planLimitGB,
                    lang = appLanguage
                )
                ForecastStatus.EARLY_DEPLETION -> AppStrings.warningEarlyBanner(
                    days = forecast.predictedDaysRemaining,
                    cycleDays = forecast.daysRemainingInCycle,
                    lang = appLanguage
                )
                ForecastStatus.SUSTAINABLE -> {
                    val surplusFormatted = FormatUtils.formatBytes(forecast.projectedSurplusDeficitBytes.coerceAtLeast(0L))
                    AppStrings.safeBanner(
                        surplusFormatted = surplusFormatted,
                        daysLeft = forecast.daysRemainingInCycle,
                        lang = appLanguage
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bannerBg)
                    .border(1.dp, bannerBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (forecast.status == ForecastStatus.SUSTAINABLE) Icons.Default.AutoAwesome else Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = bannerText,
                        color = glassStyle.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Three Symmetrical Fintech Metric Wells
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForecastMetricChip(
                    title = AppStrings.forecastBurnRate(appLanguage),
                    value = FormatUtils.formatBytes(forecast.dailyBurnRateBytes),
                    unit = if (appLanguage == AppLanguage.ARABIC) "/يوم" else "/day",
                    icon = Icons.Default.LocalFireDepartment,
                    accentColor = glassStyle.statusWarning,
                    modifier = Modifier.weight(1f)
                )

                val depletionValue = if (forecast.status == ForecastStatus.EXHAUSTED) {
                    if (appLanguage == AppLanguage.ARABIC) "منفدة" else "0 Days"
                } else {
                    AppStrings.forecastDays(forecast.predictedDaysRemaining, appLanguage)
                }
                ForecastMetricChip(
                    title = AppStrings.forecastDaysToDeplete(appLanguage),
                    value = depletionValue,
                    unit = "",
                    icon = Icons.Default.DateRange,
                    accentColor = statusColor,
                    modifier = Modifier.weight(1f)
                )

                val endProjectionFormatted = FormatUtils.formatBytes(forecast.projectedEndOfCycleUsageBytes)
                ForecastMetricChip(
                    title = AppStrings.forecastEndOfCycle(appLanguage),
                    value = endProjectionFormatted,
                    unit = "",
                    icon = if (forecast.isSurplus) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                    accentColor = if (forecast.isSurplus) glassStyle.statusSafe else glassStyle.statusDanger,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Clean Consumption Runway Bar (Animated)
            val limit = forecast.planLimitBytes.toFloat().coerceAtLeast(1f)
            val targetUsedFraction = (forecast.usedBytes.toFloat() / limit).coerceIn(0f, 1f)
            val targetProjectedFraction = (forecast.projectedEndOfCycleUsageBytes.toFloat() / limit).coerceIn(0f, 1f)
            val animatedUsedFraction by animateFloatAsState(
                targetValue = targetUsedFraction,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                label = "forecast_card_used"
            )
            val animatedProjectedFraction by animateFloatAsState(
                targetValue = targetProjectedFraction,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
                label = "forecast_card_projected"
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${AppStrings.used(appLanguage)}: ${FormatUtils.formatBytes(forecast.usedBytes)} / ${forecast.planLimitGB.toInt()} GB",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    val deltaText = if (forecast.isSurplus) {
                        "+${FormatUtils.formatBytes(forecast.projectedSurplusDeficitBytes)} ${AppStrings.forecastSurplus(appLanguage)}"
                    } else {
                        "-${FormatUtils.formatBytes(-forecast.projectedSurplusDeficitBytes)} ${AppStrings.forecastDeficit(appLanguage)}"
                    }
                    Text(
                        text = deltaText,
                        fontFamily = HyperMonoFontFamily,
                        color = if (forecast.isSurplus) glassStyle.statusSafe else glassStyle.statusDanger,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(glassStyle.progressTrackBg)
                ) {
                    if (animatedProjectedFraction > animatedUsedFraction) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProjectedFraction)
                                .height(9.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.25f))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedUsedFraction)
                            .height(9.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        glassStyle.accentSecondary,
                                        statusColor
                                    )
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosLiquidGlassButton(
                    onClick = onConfigurePlanClick,
                    containerColor = glassStyle.accentPrimary,
                    contentColor = glassStyle.accentPrimary,
                    isFilledAccent = false,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${AppStrings.editCap(appLanguage)} (${forecast.planLimitGB.toInt()} GB)",
                        color = glassStyle.accentPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ForecastMetricChip(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    Box(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    color = glassStyle.textTertiary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    fontFamily = HyperMonoFontFamily,
                    color = glassStyle.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = unit,
                        color = glassStyle.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
