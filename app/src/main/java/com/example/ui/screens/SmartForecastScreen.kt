package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.DataPlanQuota
import com.example.model.ForecastStatus
import com.example.model.FormatUtils
import com.example.model.SmartDataForecast
import com.example.ui.MainViewModel
import com.example.ui.components.GlassContainer
import com.example.ui.components.IosLiquidGlassIconBadge
import com.example.ui.components.IosLiquidGlassIconButton
import com.example.ui.components.RoyalBlueHeroHeader
import com.example.ui.components.RoyalTopBarRow
import com.example.ui.components.SmartDataForecastingCard
import com.example.ui.components.TelecomBadgePill
import com.example.ui.components.TelecomCard
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.components.telecomWellBackground
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import kotlin.math.roundToInt

/**
 * Dedicated Smart Analytics & Forecast screen in the Royal Cobalt + Crisp White Fintech aesthetic.
 */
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
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val chromePadding = LocalFloatingChromePadding.current
    val haptics = rememberAppHaptics()

    var showPlanConfigSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 0.dp,
            bottom = chromePadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Royal Cobalt Hero Header + Overlapping White Insight Summary & Runway Curve Card
        item(key = "insight_royal_hero") {
            RoyalBlueHeroHeader(
                overlapDp = 44.dp,
                bottomPaddingAfterHero = 4.dp,
                headerContent = {
                    RoyalTopBarRow(
                        title = AppStrings.smartAnalyticsTitle(appLanguage),
                        subtitle = AppStrings.smartAnalyticsSubtitle(appLanguage),
                        appLanguage = appLanguage,
                        showBackButton = (onNavigateBack != null),
                        onBackClick = onNavigateBack
                    )
                },
                heroCardContent = {
                    InsightHeroCurveCard(
                        quota = quota,
                        forecast = dataForecast,
                        appLanguage = appLanguage
                    )
                }
            )
        }

        if (dimensions.isTablet) {
            item(key = "forecast_tablet_grid") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.screenPaddingHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.gridSpacing)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SmartDataForecastingCard(
                            forecast = dataForecast,
                            appLanguage = appLanguage,
                            onConfigurePlanClick = {
                                haptics.performConfirm()
                                showPlanConfigSheet = true
                            }
                        )
                        WhatIfRunwaySimulatorCard(
                            forecast = dataForecast,
                            remainingBytes = quota.remainingBytes,
                            appLanguage = appLanguage
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CycleRunwayCard(
                            forecast = dataForecast,
                            appLanguage = appLanguage
                        )
                        SmartRunwayTipsCard(
                            forecast = dataForecast,
                            appLanguage = appLanguage
                        )
                    }
                }
            }
        } else {
            item(key = "forecast_main_card") {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    SmartDataForecastingCard(
                        forecast = dataForecast,
                        appLanguage = appLanguage,
                        onConfigurePlanClick = {
                            haptics.performConfirm()
                            showPlanConfigSheet = true
                        }
                    )
                }
            }

            item(key = "forecast_what_if") {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    WhatIfRunwaySimulatorCard(
                        forecast = dataForecast,
                        remainingBytes = quota.remainingBytes,
                        appLanguage = appLanguage
                    )
                }
            }

            item(key = "forecast_cycle_runway") {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    CycleRunwayCard(
                        forecast = dataForecast,
                        appLanguage = appLanguage
                    )
                }
            }

            item(key = "forecast_tips") {
                Box(modifier = Modifier.padding(horizontal = dimensions.screenPaddingHorizontal)) {
                    SmartRunwayTipsCard(
                        forecast = dataForecast,
                        appLanguage = appLanguage
                    )
                }
            }
        }
    }

    if (showPlanConfigSheet) {
        UnifiedPlanConfigSheet(
            quota = quota,
            mobileTodayBytes = usageSummary.mobileTodayBytes,
            appLanguage = appLanguage,
            onDismiss = { showPlanConfigSheet = false },
            onSave = { limitGB, billingDay, alert80, alert95 ->
                viewModel.saveUnifiedPlanConfig(limitGB, billingDay, alert80, alert95)
            }
        )
    }
}

/**
 * Hero Insight Card matching Screenshot 1 (Bottom Right "125 GB Used" multi-line curve)
 * & Screenshot 2 (Right screen crisp headline + circular % mini gauge).
 */
@Composable
private fun InsightHeroCurveCard(
    quota: DataPlanQuota,
    forecast: SmartDataForecast,
    appLanguage: AppLanguage
) {
    val glassStyle = LocalLiquidGlass.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val primaryAccent = glassStyle.accentPrimary
    val secondaryAccent = glassStyle.accentSecondary
    val pctClamped = (quota.usagePercent / 100f).coerceIn(0f, 1f)
    val animatedRingPct by animateFloatAsState(
        targetValue = pctClamped,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "insight_hero_ring"
    )

    var chartRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { chartRevealed = true }
    val chartAnimProgress by animateFloatAsState(
        targetValue = if (chartRevealed) 1f else 0f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "insight_curve_reveal"
    )

    TelecomCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        elevation = 6.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "إجمالي استهلاك الدورة" else "Cycle Data Used",
                        color = glassStyle.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = FormatUtils.formatBytes(quota.usedBytes),
                            fontFamily = HyperMonoFontFamily,
                            color = glassStyle.textPrimary,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "مستخدم" else "Used",
                            color = glassStyle.textSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }

                // Mini Circular % Ring Badge (Screenshot 2 right top gauge)
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sw = 5.dp.toPx()
                        val pad = sw
                        val sz = size.minDimension - pad * 2f
                        drawArc(
                            color = glassStyle.progressTrackBg,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = Size(sz, sz),
                            style = Stroke(width = sw)
                        )
                        if (animatedRingPct > 0.005f) {
                            drawArc(
                                color = secondaryAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedRingPct,
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = Size(sz, sz),
                                style = Stroke(width = sw, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        text = "${quota.usagePercent.roundToInt()}%",
                        fontFamily = HyperMonoFontFamily,
                        color = glassStyle.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Multi-point Pace vs Ideal Safe Runway Curve
            val currentFrac = ((forecast.usedBytes.toFloat() / forecast.planLimitBytes.coerceAtLeast(1L).toFloat()).coerceIn(0.02f, 1f)) * chartAnimProgress
            val projectedFrac = ((forecast.projectedEndOfCycleUsageBytes.toFloat() / forecast.planLimitBytes.coerceAtLeast(1L).toFloat()).coerceIn(0.02f, 1.15f)) * chartAnimProgress
            val cycleFrac = forecast.cycleProgressPercent.coerceIn(0.1f, 1f)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                val w = size.width
                val h = size.height
                val gridColor = glassStyle.textTertiary.copy(alpha = 0.16f)

                // Horizontal guide rules
                for (i in 1..3) {
                    val gy = h * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Ideal linear runway (0 -> 100% cap at cycle end)
                val idealPath = Path().apply {
                    moveTo(0f, h * 0.90f)
                    lineTo(w * 0.5f, h * 0.52f)
                    lineTo(w, h * 0.14f)
                }
                drawPath(
                    path = idealPath,
                    color = secondaryAccent.copy(alpha = 0.22f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = idealPath,
                    color = secondaryAccent,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Actual + Projected consumption path
                val midX = w * cycleFrac
                val midY = h * (0.90f - currentFrac * 0.76f)
                val endY = h * (0.90f - projectedFrac.coerceAtMost(1.05f) * 0.76f)

                val actualFill = Path().apply {
                    moveTo(0f, h * 0.90f)
                    lineTo(midX * 0.55f, (h * 0.90f + midY) * 0.52f)
                    lineTo(midX, midY)
                    lineTo(w, endY)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = actualFill,
                    brush = Brush.verticalGradient(
                        listOf(primaryAccent.copy(alpha = 0.20f), Color.Transparent)
                    )
                )

                val actualLine = Path().apply {
                    moveTo(0f, h * 0.90f)
                    lineTo(midX * 0.55f, (h * 0.90f + midY) * 0.52f)
                    lineTo(midX, midY)
                    lineTo(w, endY)
                }
                drawPath(
                    path = actualLine,
                    color = primaryAccent.copy(alpha = 0.24f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = actualLine,
                    color = primaryAccent,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Today intersection marker dot with glow
                drawCircle(
                    color = primaryAccent.copy(alpha = 0.28f),
                    radius = 9.dp.toPx(),
                    center = Offset(midX, midY)
                )
                drawCircle(color = primaryAccent, radius = 5.5.dp.toPx(), center = Offset(midX, midY))
                drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = Offset(midX, midY))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(primaryAccent)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "الاستهلاك الفعلي" else "ACTUAL PACE",
                    color = glassStyle.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(secondaryAccent)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "المسار الآمن" else "SAFE RUNWAY",
                    color = glassStyle.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CycleRunwayCard(
    forecast: SmartDataForecast,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val primaryBlue = glassStyle.accentPrimary
    val secondaryAccent = glassStyle.accentSecondary

    val velocityColor = when {
        forecast.status == ForecastStatus.CRITICAL_DEPLETION || forecast.status == ForecastStatus.EXHAUSTED -> glassStyle.statusDanger
        forecast.willDepleteBeforeCycleEnd -> glassStyle.statusWarning
        else -> glassStyle.statusSafe
    }

    val velocityText = when {
        forecast.status == ForecastStatus.EXHAUSTED -> AppStrings.statusExhausted(appLanguage)
        forecast.willDepleteBeforeCycleEnd -> "${AppStrings.burnVelocityFast(appLanguage)} (${FormatUtils.formatDecimal(forecast.burnRateVelocityRatio, 1)}x)"
        else -> AppStrings.burnVelocityOptimal(appLanguage)
    }

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                        icon = Icons.Default.Timeline,
                        contentDescription = null,
                        size = 34.dp,
                        iconSize = 17.dp,
                        tintColor = primaryBlue,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.cycleProgress(appLanguage),
                        color = glassStyle.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                TelecomBadgePill(
                    text = velocityText,
                    containerColor = velocityColor.copy(alpha = 0.14f),
                    contentColor = velocityColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val progressAnimated by animateFloatAsState(
                targetValue = forecast.cycleProgressPercent,
                animationSpec = tween(600, easing = FastOutSlowInEasing),
                label = "cycle_progress"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.cycleDaysElapsed(
                        elapsed = forecast.daysElapsedInCycle,
                        total = forecast.totalCycleDays,
                        lang = appLanguage
                    ),
                    color = glassStyle.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = AppStrings.forecastDays(forecast.daysRemainingInCycle, appLanguage),
                    fontFamily = HyperMonoFontFamily,
                    color = primaryBlue,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(glassStyle.progressTrackBg)
            ) {
                if (progressAnimated > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnimated)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(secondaryAccent, primaryBlue)
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RunwaySubMetricBox(
                    label = AppStrings.safeRunwayBudget(appLanguage),
                    value = forecast.recommendedSafeDailyFormatted(appLanguage),
                    subtext = AppStrings.safeRunwayDesc(forecast.daysRemainingInCycle, appLanguage),
                    accentColor = glassStyle.statusSafe,
                    modifier = Modifier.weight(1f)
                )

                val burnSubtext = if (appLanguage == AppLanguage.ARABIC) {
                    if (forecast.willDepleteBeforeCycleEnd) "يتجاوز المعدل الآمن" else "ضمن المعدل الآمن"
                } else {
                    if (forecast.willDepleteBeforeCycleEnd) "Exceeds safe runway" else "Healthy pace"
                }
                RunwaySubMetricBox(
                    label = AppStrings.forecastBurnRate(appLanguage),
                    value = forecast.dailyBurnRateFormatted(appLanguage),
                    subtext = burnSubtext,
                    accentColor = if (forecast.willDepleteBeforeCycleEnd) glassStyle.statusWarning else primaryBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val burnRatio = (forecast.dailyBurnRateBytes.toFloat() / forecast.recommendedSafeDailyBytes.coerceAtLeast(1L).toFloat())
            val clampedRatio = burnRatio.coerceIn(0f, 1.5f) / 1.5f
            val animatedClampedRatio by animateFloatAsState(
                targetValue = clampedRatio,
                animationSpec = tween(600, easing = FastOutSlowInEasing),
                label = "burn_ratio_bar"
            )
            val safeMarkerFrac = (1f / 1.5f)
            val burnBarColor = when {
                burnRatio > 1.25f -> glassStyle.statusDanger
                burnRatio > 1.0f -> glassStyle.statusWarning
                else -> glassStyle.statusSafe
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.ARABIC) "مقارنة الحرق بالميزانية الآمنة" else "Burn vs Safe Daily Budget",
                        color = glassStyle.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = FormatUtils.formatPercent(burnRatio * 100f, 0),
                        fontFamily = HyperMonoFontFamily,
                        color = burnBarColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(glassStyle.progressTrackBg)
                ) {
                    if (animatedClampedRatio > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedClampedRatio)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(secondaryAccent, burnBarColor)
                                    )
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(safeMarkerFrac)
                            .height(8.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(8.dp)
                                .background(glassStyle.textPrimary.copy(alpha = 0.75f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatIfRunwaySimulatorCard(
    forecast: SmartDataForecast,
    remainingBytes: Long,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val haptics = rememberAppHaptics()

    val bytesPerGb = 1024f * 1024f * 1024f
    val maxSliderGb = maxOf(15.0f, forecast.planLimitGB * 0.5f)
    val actualDailyGb = (forecast.dailyBurnRateBytes.toFloat() / bytesPerGb).coerceIn(0.25f, maxSliderGb)
    var hasUserAdjusted by remember { mutableStateOf(false) }
    var simulatedDailyGb by remember {
        mutableFloatStateOf(actualDailyGb)
    }

    LaunchedEffect(actualDailyGb, maxSliderGb) {
        if (!hasUserAdjusted) {
            simulatedDailyGb = actualDailyGb
        } else {
            simulatedDailyGb = simulatedDailyGb.coerceIn(0.25f, maxSliderGb)
        }
    }

    val simulatedBytesPerDay = (simulatedDailyGb * bytesPerGb).toLong().coerceAtLeast(1L)
    val simulatedDays = if (remainingBytes <= 0L) 0 else (remainingBytes / simulatedBytesPerDay).toInt().coerceIn(0, 999)
    val cycleDaysLeft = forecast.daysRemainingInCycle.coerceAtLeast(1)
    val deltaDays = simulatedDays - cycleDaysLeft
    val projectedEndBytes = remainingBytes - (simulatedBytesPerDay * cycleDaysLeft)

    val simColor = when {
        remainingBytes <= 0L || simulatedDays <= 2 -> glassStyle.statusDanger
        simulatedDays < cycleDaysLeft -> glassStyle.statusWarning
        else -> glassStyle.accentPrimary
    }

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                        icon = Icons.Default.Tune,
                        contentDescription = null,
                        size = 34.dp,
                        iconSize = 17.dp,
                        tintColor = simColor,
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.whatIfTitle(appLanguage),
                            color = glassStyle.textPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.whatIfSubtitle(appLanguage),
                            color = glassStyle.textSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IosLiquidGlassIconButton(
                    onClick = {
                        haptics.performSegmentSwitch()
                        hasUserAdjusted = false
                        simulatedDailyGb = actualDailyGb
                    },
                    icon = Icons.Default.Refresh,
                    contentDescription = "Reset Pace",
                    visualSize = 36.dp,
                    iconSize = 16.dp,
                    tintColor = glassStyle.accentPrimary,
                    shape = CircleShape
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = AppStrings.whatIfTargetBudget(appLanguage),
                        color = glassStyle.textTertiary,
                        fontSize = 10.5.sp
                    )
                    Text(
                        text = "${FormatUtils.formatDecimal(simulatedDailyGb, 2)} GB / ${if (appLanguage == AppLanguage.ARABIC) "يوم" else "day"}",
                        fontFamily = HyperMonoFontFamily,
                        color = simColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                val outcomeLabel = if (deltaDays >= 0) {
                    "${AppStrings.forecastSurplus(appLanguage)} • ${FormatUtils.formatBytes(projectedEndBytes.coerceAtLeast(0L))}"
                } else {
                    "${AppStrings.forecastDeficit(appLanguage)} (${deltaDays}d)"
                }
                TelecomBadgePill(
                    text = outcomeLabel,
                    containerColor = simColor.copy(alpha = 0.14f),
                    contentColor = simColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Slider(
                value = simulatedDailyGb.coerceIn(0.25f, maxSliderGb),
                onValueChange = {
                    hasUserAdjusted = true
                    simulatedDailyGb = it
                },
                valueRange = 0.25f..maxSliderGb,
                colors = SliderDefaults.colors(
                    thumbColor = simColor,
                    activeTrackColor = simColor,
                    inactiveTrackColor = glassStyle.progressTrackBg
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(telecomWellBackground(glassStyle))
                    .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.forecastDaysToDeplete(appLanguage),
                    color = glassStyle.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = AppStrings.forecastDays(simulatedDays, appLanguage),
                    fontFamily = HyperMonoFontFamily,
                    color = simColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun RunwaySubMetricBox(
    label: String,
    value: String,
    subtext: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    Box(
        modifier = modifier
            .heightIn(min = 82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(telecomWellBackground(glassStyle))
            .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = glassStyle.textTertiary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = value,
                fontFamily = HyperMonoFontFamily,
                color = accentColor,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtext,
                color = glassStyle.textSecondary,
                fontSize = 9.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SmartRunwayTipsCard(
    forecast: SmartDataForecast,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current

    val (tipText, tipColor, tipIcon) = when (forecast.status) {
        ForecastStatus.CRITICAL_DEPLETION, ForecastStatus.EXHAUSTED ->
            Triple(AppStrings.recCritical(appLanguage), glassStyle.statusDanger, Icons.Default.WarningAmber)
        ForecastStatus.EARLY_DEPLETION ->
            Triple(AppStrings.recWarning(appLanguage), glassStyle.statusWarning, Icons.Default.Speed)
        ForecastStatus.SUSTAINABLE ->
            Triple(AppStrings.recSafe(appLanguage), glassStyle.accentPrimary, Icons.Default.AutoAwesome)
    }

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        borderColor = tipColor.copy(alpha = 0.35f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IosLiquidGlassIconBadge(
                icon = tipIcon,
                contentDescription = null,
                size = 40.dp,
                iconSize = 19.dp,
                tintColor = tipColor,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.recommendationsTitle(appLanguage),
                    color = tipColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tipText,
                    color = glassStyle.textPrimary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}
