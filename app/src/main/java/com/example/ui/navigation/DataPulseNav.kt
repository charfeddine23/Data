package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.AnalyticsTipPopupDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.LocalRootFlameOverlay
import com.example.ui.components.LocalTelecomChromeActions
import com.example.ui.components.RootFlameOverlayCanvas
import com.example.ui.components.RootFlameOverlayController
import com.example.ui.components.TelecomChromeActions
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
import com.example.ui.components.telecomCardBackground
import com.example.ui.components.telecomHairlineBorder
import com.example.ui.components.telecomSoftPillBackground
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RankScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartForecastScreen
import com.example.ui.screens.SpeedMeterScreen
import com.example.ui.theme.AdaptiveScreenContainer
import com.example.ui.theme.LocalAppDimensions
import com.example.ui.theme.LocalLiquidGlass
import com.example.update.AppUpdateUiState

/**
 * Provides clean bottom dock clearance padding for scrollable screens.
 * Top spacing is now handled directly by each screen's edge-to-edge Royal Blue Hero Header.
 */
val LocalFloatingChromePadding = staticCompositionLocalOf {
    PaddingValues(top = 0.dp, bottom = 84.dp)
}

enum class NavDestination(val icon: ImageVector, val tag: String) {
    DASHBOARD(Icons.Default.GraphicEq, "nav_dashboard"),
    USAGE(Icons.Default.Equalizer, "nav_usage"),
    SPEED(Icons.Default.Speed, "nav_speed"),
    FORECAST(Icons.Default.AutoAwesome, "nav_forecast"),
    SETTINGS(Icons.Default.Settings, "nav_settings"),
    RANK(Icons.Default.EmojiEvents, "nav_rank")
}

fun NavDestination.getLabel(lang: AppLanguage): String = when (this) {
    NavDestination.DASHBOARD -> AppStrings.navPulse(lang)
    NavDestination.USAGE -> AppStrings.navUsage(lang)
    NavDestination.SPEED -> AppStrings.navSpeed(lang)
    NavDestination.FORECAST -> AppStrings.navForecast(lang)
    NavDestination.SETTINGS -> AppStrings.navSettings(lang)
    NavDestination.RANK -> AppStrings.navRank(lang)
}

@Composable
fun DataPulseApp(
    viewModel: MainViewModel,
    onRequestUsagePermission: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = remember { mutableStateListOf(NavDestination.DASHBOARD) }
    val currentDestination = backStack.lastOrNull() ?: NavDestination.DASHBOARD
    var showUsageTipPopup by remember { mutableStateOf(false) }
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val targetNavDestination by viewModel.targetNavDestination.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val density = LocalDensity.current

    fun navigateTo(dest: NavDestination) {
        if (dest == NavDestination.DASHBOARD) {
            backStack.clear()
            backStack.add(NavDestination.DASHBOARD)
        } else if (dest != currentDestination) {
            backStack.remove(dest)
            backStack.add(dest)
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        navigateBack()
    }

    LaunchedEffect(targetNavDestination) {
        targetNavDestination?.let { destString ->
            val mapped = when (destString.uppercase()) {
                "FORECAST" -> NavDestination.FORECAST
                "USAGE" -> NavDestination.USAGE
                "DASHBOARD" -> NavDestination.DASHBOARD
                "SPEED" -> NavDestination.SPEED
                "SETTINGS" -> NavDestination.SETTINGS
                "RANK" -> NavDestination.RANK
                else -> null
            }
            if (mapped != null) {
                navigateTo(mapped)
            }
            viewModel.setTargetNavDestination(null)
        }
    }

    val glassStyle = LocalLiquidGlass.current
    val rootFlameController = remember { RootFlameOverlayController() }
    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }

    val bottomPaddingDp = with(density) { bottomBarHeightPx.toDp() }.coerceAtLeast(72.dp)
    val floatingChromePadding = remember(bottomPaddingDp) {
        PaddingValues(top = 0.dp, bottom = bottomPaddingDp + 12.dp)
    }

    val chromeActions = remember(currentDestination) {
        TelecomChromeActions(
            onOpenForecast = {
                if (currentDestination == NavDestination.FORECAST) navigateBack()
                else navigateTo(NavDestination.FORECAST)
            },
            onOpenSettings = {
                if (currentDestination == NavDestination.SETTINGS) navigateBack()
                else navigateTo(NavDestination.SETTINGS)
            },
            onNavigateBack = { navigateBack() },
            onOpenUsageTip = { showUsageTipPopup = true },
            isForecastActive = (currentDestination == NavDestination.FORECAST),
            isSettingsActive = (currentDestination == NavDestination.SETTINGS)
        )
    }

    CompositionLocalProvider(
        LocalRootFlameOverlay provides rootFlameController,
        LocalFloatingChromePadding provides floatingChromePadding,
        LocalTelecomChromeActions provides chromeActions
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(brush = glassStyle.backdropBrush)
        ) {
            // Main Screen Stage with edge-to-edge Royal Blue Top Hero Headers
            AdaptiveScreenContainer(modifier = Modifier.fillMaxSize()) { _ ->
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) + slideInVertically(animationSpec = tween(220)) { it / 28 }) togetherWith
                            fadeOut(animationSpec = tween(150))
                    },
                    label = "screen_animated_transition"
                ) { dest ->
                    when (dest) {
                        NavDestination.DASHBOARD -> DashboardScreen(
                            viewModel = viewModel,
                            onRequestUsagePermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo,
                            onNavigateToSettings = { navigateTo(NavDestination.SETTINGS) },
                            onNavigateToAnalytics = { navigateTo(NavDestination.USAGE) }
                        )
                        NavDestination.USAGE -> AnalyticsScreen(
                            viewModel = viewModel,
                            onRequestUsagePermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo
                        )
                        NavDestination.SPEED -> SpeedMeterScreen(
                            viewModel = viewModel
                        )
                        NavDestination.FORECAST -> SmartForecastScreen(
                            viewModel = viewModel,
                            onNavigateToSettings = { navigateTo(NavDestination.SETTINGS) },
                            onNavigateBack = { navigateBack() }
                        )
                        NavDestination.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            onRequestUsagePermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo,
                            onNavigateBack = { navigateBack() }
                        )
                        NavDestination.RANK -> RankScreen(
                            viewModel = viewModel,
                            onRequestUsagePermission = onRequestUsagePermission,
                            onOpenAppInfo = onOpenAppInfo
                        )
                    }
                }
            }

            // Solid Pure-White Docked Bottom Navigation Bar matching Screenshot 1 & 2
            LiquidGlassBottomNav(
                currentDestination = currentDestination,
                appLanguage = appLanguage,
                onSelectDestination = { navigateTo(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { size ->
                        bottomBarHeightPx = size.height.toFloat()
                    }
            )

            // Pull-to-refresh flame indicator
            if (currentDestination == NavDestination.DASHBOARD) {
                RootFlameOverlayCanvas(
                    controller = rootFlameController,
                    topBarHeightPx = 0f,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }

    if (showUsageTipPopup) {
        AnalyticsTipPopupDialog(
            appLanguage = appLanguage,
            onDismiss = { showUsageTipPopup = false }
        )
    }

    if (appUpdateState is AppUpdateUiState.Available ||
        appUpdateState is AppUpdateUiState.Downloading ||
        appUpdateState is AppUpdateUiState.ReadyToInstall ||
        appUpdateState is AppUpdateUiState.NeedsInstallPermission ||
        (appUpdateState is AppUpdateUiState.Error && (appUpdateState as AppUpdateUiState.Error).info != null)
    ) {
        AppUpdateDialog(
            state = appUpdateState,
            appLanguage = appLanguage,
            onDismiss = { viewModel.dismissUpdateDialog() },
            onStartUpdate = { info -> viewModel.startInAppUpdateDownload(context, info) },
            onInstallNow = { ready -> viewModel.installDownloadedUpdate(context, ready) },
            onRequestInstallPermission = { viewModel.requestInstallPermission(context) }
        )
    }
}

/**
 * Floating iOS 26 Liquid Glass / Theme-Adaptive Capsule Bottom Navigation Bar:
 * - Translucent frosted capsule with specular rim border when Apple iOS 26 Liquid Glass is active
 * - Crisp elevated card when Liquid Glass is toggled off
 * - Honors all 67 themes' accentPrimary & surface tokens
 */
@Composable
fun LiquidGlassBottomNav(
    currentDestination: NavDestination,
    appLanguage: AppLanguage,
    onSelectDestination: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val glassStyle = LocalLiquidGlass.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()

    val navigationItems = remember {
        listOf(
            NavDestination.DASHBOARD,
            NavDestination.USAGE,
            NavDestination.SPEED,
            NavDestination.RANK
        )
    }

    val barShape = RoundedCornerShape(28.dp)
    val barBg = if (glassStyle.iosLiquidGlassEnabled) {
        glassStyle.surfaceTranslucent
    } else {
        telecomCardBackground(glassStyle)
    }
    val activeCapsuleColor = telecomSoftPillBackground(glassStyle, glassStyle.accentPrimary)
    val activeContentColor = glassStyle.accentPrimary
    val inactiveContentColor = glassStyle.textSecondary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = dimensions.bottomNavMaxWidth)
                .shadow(
                    elevation = if (glassStyle.iosLiquidGlassEnabled) 14.dp else 8.dp,
                    shape = barShape,
                    spotColor = if (glassStyle.isDark) Color(0x55000000) else Color(0x220F172A)
                )
                .clip(barShape)
                .background(barBg)
                .then(
                    if (glassStyle.iosLiquidGlassEnabled) {
                        Modifier.border(1.dp, glassStyle.rimLightBrush, barShape)
                    } else {
                        Modifier.border(1.dp, telecomHairlineBorder(glassStyle), barShape)
                    }
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navigationItems.forEach { destination ->
                        val isSelected = (destination == currentDestination)
                        val destLabel = destination.getLabel(appLanguage)

                        val tintColor by animateColorAsState(
                            targetValue = if (isSelected) activeContentColor else inactiveContentColor,
                            animationSpec = tween(180),
                            label = "nav_item_tint"
                        )
                        val pillBgColor by animateColorAsState(
                            targetValue = if (isSelected) activeCapsuleColor else Color.Transparent,
                            animationSpec = tween(180),
                            label = "nav_pill_bg"
                        )

                        Row(
                            modifier = Modifier
                                .then(if (isSelected) Modifier.weight(1.35f) else Modifier.weight(1f))
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(pillBgColor)
                                .tactileSpringPress(
                                    pressedScale = 0.94f,
                                    onClick = {
                                        haptics.performSegmentSwitch()
                                        onSelectDestination(destination)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag(destination.tag),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destLabel,
                                tint = tintColor,
                                modifier = Modifier.size(20.dp)
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = destLabel,
                                    color = tintColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
