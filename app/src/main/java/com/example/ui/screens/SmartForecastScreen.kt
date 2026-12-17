package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ForecastStatus
import com.example.model.FormatUtils
import com.example.ui.MainViewModel
import com.example.ui.components.AnimatedMetricValue
import com.example.ui.components.BentoProgressTrack
import com.example.ui.components.ForecastHorizonGauge
import com.example.ui.components.LuxuryBadgePill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryIconBadge
import com.example.ui.components.LuxuryObsidianHeroCard
import com.example.ui.components.LuxuryPillCtaButton
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.rememberAppHaptics
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.roundToInt

@Composable
fun SmartForecastScreen(
    viewModel: MainViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }

    val dataForecast by viewModel.dataForecast.collectAsStateWithLifecycle()
    val quota by viewModel.dataPlanQuota.collectAsStateWithLifecycle()
    val usageSummary by viewModel.usageSummary.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()
    val isArabic = (appLanguage == AppLanguage.ARABIC)

    var showPlanConfigSheet by remember { mutableStateOf(false) }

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

    val statusColor = when (dataForecast.status) {
        ForecastStatus.EXHAUSTED, ForecastStatus.CRITICAL_DEPLETION -> theme.statusDanger
        ForecastStatus.EARLY_DEPLETION -> theme.statusWarning
        ForecastStatus.SUSTAINABLE -> theme.statusSafe
    }
    val statusLabel = when (dataForecast.status) {
        ForecastStatus.EXHAUSTED -> AppStrings.statusExhausted(appLanguage)
        ForecastStatus.CRITICAL_DEPLETION -> AppStrings.statusCritical(appLanguage)
        ForecastStatus.EARLY_DEPLETION -> AppStrings.statusEarlyWarning(appLanguage)
        ForecastStatus.SUSTAINABLE -> AppStrings.statusSustainable(appLanguage)
    }

    val runwayFraction = if (dataForecast.daysRemainingInCycle > 0) {
        (dataForecast.predictedDaysRemaining.toFloat() / dataForecast.daysRemainingInCycle.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 0.dp,
            bottom = chromePadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "forecast_header") {
            LuxurySubscreenHeader(
                title = AppStrings.smartAnalyticsTitle(appLanguage),
                onLeftClick = {
                    haptics.performSegmentSwitch()
                    onNavigateBack?.invoke()
                },
                leftContentDescription = AppStrings.backToPrevious(appLanguage),
                rightAction = {
                    LuxuryCircleButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = AppStrings.refresh(appLanguage),
                        onClick = {
                            haptics.performSegmentSwitch()
                            viewModel.refreshAll()
                        },
                        tint = theme.accentPrimary
                    )
                }
            )
        }

        // 1. Bespoke 180° Aviator Runway Horizon Gauge + Plan CTA
        item(key = "forecast_hero_gauge") {
            StaggeredLuxuryEntrance(index = 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.screenPaddingHorizontal),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ForecastHorizonGauge(
                        runwayFraction = runwayFraction,
                        heroValue = AppStrings.forecastDays(dataForecast.predictedDaysRemaining, appLanguage),
                        subtitle = AppStrings.forecastDaysToDeplete(appLanguage),
                        statusLabel = statusLabel,
                        statusColor = statusColor,
                        startLabel = if (isArabic) "اليوم" else "Today",
                        endLabel = AppStrings.daysRemaining(dataForecast.daysRemainingInCycle, appLanguage)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    LuxuryPillCtaButton(
                        text = AppStrings.editCap(appLanguage),
                        leadingIcon = Icons.Default.Tune,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = {
                            haptics.performConfirm()
                            showPlanConfigSheet = true
                        }
                    )
                }
            }
        }

        // 2. Equal-Height Burn Rate & Safe Daily Runway Pair
        item(key = "forecast_two_cards") {
            val burnRatio = (dataForecast.dailyBurnRateBytes.toFloat() /
                dataForecast.recommendedSafeDailyBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            val burnAccent = if (dataForecast.burnRateVelocityRatio > 1.05f) theme.statusWarning else theme.accentPrimary

            StaggeredLuxuryEntrance(index = 1) {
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
                            .fillMaxHeight(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LuxuryIconBadge(
                                icon = Icons.Default.Speed,
                                contentDescription = null,
                                size = 28.dp,
                                iconSize = 15.dp,
                                tintColor = theme.accentPrimary,
                                shape = CircleShape
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.forecastBurnRate(appLanguage),
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedMetricValue(
                            text = dataForecast.dailyBurnRateFormatted(appLanguage),
                            color = theme.textPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (dataForecast.burnRateVelocityRatio > 1.05f) {
                                AppStrings.burnVelocityFast(appLanguage)
                            } else {
                                AppStrings.burnVelocityOptimal(appLanguage)
                            },
                            color = if (dataForecast.burnRateVelocityRatio > 1.05f) theme.statusWarning else theme.statusSafe,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BentoProgressTrack(
                            fraction = burnRatio,
                            fillColor = burnAccent,
                            height = 4.dp
                        )
                    }

                    LuxuryCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LuxuryIconBadge(
                                icon = Icons.Default.Timeline,
                                contentDescription = null,
                                size = 28.dp,
                                iconSize = 15.dp,
                                tintColor = theme.statusSafe,
                                shape = CircleShape
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.safeRunwayBudget(appLanguage),
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedMetricValue(
                            text = dataForecast.recommendedSafeDailyFormatted(appLanguage),
                            color = theme.textPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.safeRunwayDesc(dataForecast.daysRemainingInCycle, appLanguage),
                            color = theme.textSecondary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BentoProgressTrack(
                            fraction = runwayFraction,
                            fillColor = theme.statusSafe,
                            height = 4.dp
                        )
                    }
                }
            }
        }

        // 3. Consolidated Obsidian Spotlight: Cycle Timeline, Remaining & Margin Forecast, and Advisory
        item(key = "forecast_advisory_card") {
            val projectedUsageRemaining = dataForecast.dailyBurnRateBytes * dataForecast.daysRemainingInCycle.toLong()
            val projectedMarginBytes = quota.remainingBytes - projectedUsageRemaining
            val isSurplus = projectedMarginBytes >= 0L
            val absMarginBytes = kotlin.math.abs(projectedMarginBytes)

            StaggeredLuxuryEntrance(index = 2) {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    LuxuryObsidianHeroCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp,
                        accentGlow = statusColor,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.cycleProgress(appLanguage),
                                color = Color.White,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppStrings.cycleDaysElapsed(
                                    dataForecast.daysElapsedInCycle,
                                    dataForecast.totalCycleDays,
                                    appLanguage
                                ),
                                color = theme.accentBright,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        BentoProgressTrack(
                            fraction = dataForecast.cycleProgressPercent.coerceAtLeast(0.04f),
                            fillColor = theme.accentBright,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            height = 6.dp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = AppStrings.remaining(appLanguage),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 11.sp
                                )
                                AnimatedMetricValue(
                                    text = FormatUtils.formatBytes(quota.remainingBytes),
                                    color = Color.White,
                                    fontFamily = HyperMonoFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isArabic) "توقع نهاية الدورة" else "Projected Margin",
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontFamily = HyperDisplayFontFamily,
                                    fontSize = 11.sp
                                )
                                AnimatedMetricValue(
                                    text = (if (isSurplus) "+" else "-") + FormatUtils.formatBytes(absMarginBytes),
                                    color = if (isSurplus) theme.statusSafe else theme.statusWarning,
                                    fontFamily = HyperMonoFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color.White.copy(alpha = 0.10f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val advice = when (dataForecast.status) {
                            ForecastStatus.EXHAUSTED -> AppStrings.exhaustedBanner(appLanguage)
                            ForecastStatus.CRITICAL_DEPLETION -> AppStrings.recCritical(appLanguage)
                            ForecastStatus.EARLY_DEPLETION -> AppStrings.recWarning(appLanguage)
                            ForecastStatus.SUSTAINABLE -> AppStrings.recSafe(appLanguage)
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (dataForecast.status == ForecastStatus.SUSTAINABLE) Icons.Default.AutoAwesome else Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = advice,
                                color = Color(0xFFCBD5E1),
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }

        // 4. Clean What-If Daily Budget Simulator Card
        item(key = "forecast_whatif_card") {
            val safeDailyGb = (dataForecast.recommendedSafeDailyBytes / (1024f * 1024f * 1024f)).coerceIn(0.2f, 10f)
            val burnDailyGb = (dataForecast.dailyBurnRateBytes / (1024f * 1024f * 1024f)).coerceIn(0.2f, 15f)
            var hypotheticalDailyGb by remember(burnDailyGb) {
                mutableFloatStateOf(burnDailyGb.coerceIn(0.2f, 10f))
            }
            val simBytesPerDay = (hypotheticalDailyGb * 1024f * 1024f * 1024f).toLong().coerceAtLeast(1L)
            val simDays = (quota.remainingBytes / simBytesPerDay).toInt().coerceAtLeast(0)

            StaggeredLuxuryEntrance(index = 3) {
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.whatIfTitle(appLanguage),
                                color = theme.textPrimary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AppStrings.whatIfSubtitle(appLanguage),
                                color = theme.textSecondary,
                                fontFamily = HyperDisplayFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        LuxuryBadgePill(
                            text = AppStrings.forecastDays(simDays, appLanguage),
                            containerColor = if (simDays >= dataForecast.daysRemainingInCycle) {
                                theme.statusSafe.copy(alpha = 0.14f)
                            } else {
                                theme.statusWarning.copy(alpha = 0.14f)
                            },
                            contentColor = if (simDays >= dataForecast.daysRemainingInCycle) theme.statusSafe else theme.statusWarning
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.whatIfTargetBudget(appLanguage),
                            color = theme.textSecondary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${FormatUtils.formatDecimal(hypotheticalDailyGb, 1)} GB / " +
                                (if (isArabic) "يوم" else "day"),
                            color = theme.accentPrimary,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = hypotheticalDailyGb,
                        onValueChange = { raw ->
                            val snapped = (raw * 10f).roundToInt() / 10f
                            if (snapped != hypotheticalDailyGb) {
                                haptics.performSegmentSwitch()
                                hypotheticalDailyGb = snapped
                            }
                        },
                        valueRange = 0.2f..10.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = theme.accentPrimary,
                            activeTrackColor = theme.accentPrimary,
                            inactiveTrackColor = theme.ringTrack
                        )
                    )

                    Text(
                        text = (if (isArabic) "الموصى به حالياً: " else "Recommended safe pace: ") +
                            "${FormatUtils.formatDecimal(safeDailyGb, 1)} GB",
                        color = theme.textTertiary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
            }
        }
    }
}
