package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ForecastStatus
import com.example.ui.MainViewModel
import com.example.ui.components.ForecastHorizonGauge
import com.example.ui.components.LuxuryCircleButton
import com.example.ui.components.LuxuryPillCtaButton
import com.example.ui.components.LuxurySubscreenHeader
import com.example.ui.components.StaggeredLuxuryEntrance
import com.example.ui.components.UnifiedPlanConfigSheet
import com.example.ui.components.rememberAppHaptics
import com.example.ui.navigation.LocalFloatingChromePadding
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLuxuryTheme

@Composable
fun SmartForecastScreen(
    viewModel: MainViewModel,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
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
            StaggeredLuxuryEntrance(index = 1) {
                ForecastMetricPairRow(
                    dataForecast = dataForecast,
                    runwayFraction = runwayFraction,
                    appLanguage = appLanguage
                )
            }
        }

        // 3. Consolidated Obsidian Spotlight: Cycle Timeline, Remaining & Margin Forecast, and Advisory
        item(key = "forecast_advisory_card") {
            StaggeredLuxuryEntrance(index = 2) {
                ForecastAdvisoryObsidianCard(
                    dataForecast = dataForecast,
                    quota = quota,
                    statusColor = statusColor,
                    appLanguage = appLanguage
                )
            }
        }

        // 4. Clean What-If Daily Budget Simulator Card
        item(key = "forecast_whatif_card") {
            StaggeredLuxuryEntrance(index = 3) {
                ForecastWhatIfSimulatorCard(
                    dataForecast = dataForecast,
                    quota = quota,
                    appLanguage = appLanguage
                )
            }
        }
    }
}
