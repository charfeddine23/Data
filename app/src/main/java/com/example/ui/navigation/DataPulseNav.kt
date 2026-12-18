package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppStrings
import com.example.model.QuotaStatus
import com.example.ui.MainViewModel
import com.example.ui.components.AnalyticsTipPopupDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.LivingLuxuryBackdrop
import com.example.ui.components.LocalAppSettings
import com.example.ui.components.LocalSkipEntranceStagger
import com.example.ui.liquidglass.FloatingBarTabItem
import com.example.ui.liquidglass.FloatingBottomBar
import com.example.ui.liquidglass.LiquidBackdropState
import com.example.ui.liquidglass.LocalLiquidBackdropState
import com.example.ui.liquidglass.TopProgressiveBlurOverlay
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RankScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartForecastScreen
import com.example.ui.screens.SpeedMeterScreen
import com.example.ui.theme.AdaptiveScreenContainer
import com.example.ui.theme.LocalLuxuryTheme
import com.example.update.AppUpdateUiState

val LocalFloatingChromePadding = staticCompositionLocalOf {
    PaddingValues(top = 0.dp, bottom = 92.dp)
}

enum class NavDestination(val icon: ImageVector, val tag: String) {
    DASHBOARD(Icons.Default.Home, "nav_dashboard"),
    USAGE(Icons.Default.BarChart, "nav_usage"),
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

fun NavDestination.getDockLabel(lang: AppLanguage): String = when (this) {
    NavDestination.DASHBOARD -> if (lang == AppLanguage.ARABIC) "الرئيسية" else "Home"
    NavDestination.USAGE -> if (lang == AppLanguage.ARABIC) "الاستهلاك" else "Usage"
    NavDestination.SPEED -> if (lang == AppLanguage.ARABIC) "السرعة" else "Speed"
    NavDestination.SETTINGS -> if (lang == AppLanguage.ARABIC) "الإعدادات" else "Settings"
    else -> getLabel(lang)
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
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val targetNavDestination by viewModel.targetNavDestination.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val saveableStateHolder = rememberSaveableStateHolder()
    val visitedScreens = remember { mutableStateMapOf<NavDestination, Boolean>() }

    fun NavDestination.dockTabIndex(): Int = when (this) {
        NavDestination.DASHBOARD -> 0
        NavDestination.USAGE -> 1
        NavDestination.SPEED -> 2
        NavDestination.SETTINGS -> 3
        else -> -1
    }

    fun navigateTo(dest: NavDestination) {
        if (dest == currentDestination) return
        when (dest) {
            NavDestination.DASHBOARD -> {
                backStack.clear()
                backStack.add(NavDestination.DASHBOARD)
            }
            NavDestination.USAGE, NavDestination.SPEED, NavDestination.SETTINGS -> {
                backStack.clear()
                backStack.add(NavDestination.DASHBOARD)
                backStack.add(dest)
            }
            NavDestination.FORECAST, NavDestination.RANK -> {
                backStack.remove(dest)
                backStack.add(dest)
            }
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

    val theme = LocalLuxuryTheme.current
    val quota by viewModel.dataPlanQuota.collectAsStateWithLifecycle()
    val targetMoodAccent = when (quota.status) {
        QuotaStatus.SAFE -> theme.statusSafe
        QuotaStatus.WARNING -> theme.statusWarning
        QuotaStatus.CRITICAL, QuotaStatus.EXCEEDED -> theme.statusDanger
    }
    val animatedMoodAccent by animateColorAsState(
        targetValue = targetMoodAccent,
        animationSpec = tween(durationMillis = 800),
        label = "living_mood_accent"
    )
    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }
    val bottomPaddingDp = with(density) { bottomBarHeightPx.toDp() }.coerceAtLeast(80.dp)
    val floatingChromePadding = remember(bottomPaddingDp) {
        PaddingValues(top = 0.dp, bottom = bottomPaddingDp + 16.dp)
    }

    val backdropLayer = rememberGraphicsLayer()
    var backdropRootOffset by remember { mutableStateOf(Offset.Zero) }
    val liquidBackdropState = remember(backdropLayer) {
        LiquidBackdropState(
            backdropLayer = backdropLayer,
            rootOffsetProvider = { backdropRootOffset }
        )
    }

    val dockItems = remember(appLanguage) {
        listOf(
            NavDestination.DASHBOARD,
            NavDestination.USAGE,
            NavDestination.SPEED,
            NavDestination.SETTINGS
        ).map { dest ->
            FloatingBarTabItem(
                id = dest,
                icon = dest.icon,
                label = dest.getDockLabel(appLanguage),
                testTag = dest.tag
            )
        }
    }

    val shouldRecordBackdrop = (appSettings.liquidGlass || appSettings.progressiveBlur) &&
        !appSettings.reduceDynamicBlur &&
        AppSettings.isBlurSupported

    LaunchedEffect(currentDestination) {
        kotlinx.coroutines.delay(280)
        visitedScreens[currentDestination] = true
    }

    CompositionLocalProvider(
        LocalFloatingChromePadding provides floatingChromePadding,
        LocalLiquidBackdropState provides liquidBackdropState,
        LocalAppSettings provides appSettings
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            // Recorded live backdrop + screen content layer sampled by LiquidGlass & TopFadeBlur when active
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        backdropRootOffset = coords.positionInRoot()
                    }
                    .drawWithContent {
                        if (shouldRecordBackdrop) {
                            backdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(backdropLayer)
                        } else {
                            drawContent()
                        }
                    }
            ) {
                LivingLuxuryBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    moodAccent = animatedMoodAccent
                )
                AdaptiveScreenContainer(modifier = Modifier.fillMaxSize()) { _ ->
                    AnimatedContent(
                        targetState = currentDestination,
                        transitionSpec = {
                            if (appSettings.reduceAnimation) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val fromTab = initialState.dockTabIndex()
                                val toTab = targetState.dockTabIndex()
                                val isForward = when {
                                    fromTab >= 0 && toTab >= 0 -> toTab > fromTab
                                    toTab < 0 -> true // pushing into FORECAST / RANK subscreen
                                    else -> false // returning from subscreen back to dock tab
                                }
                                val dirSign = if (isForward) 1 else -1
                                val rtlSign = if (isRtl) -dirSign else dirSign
                                val enterTween = tween<androidx.compose.ui.unit.IntOffset>(
                                    durationMillis = 220,
                                    easing = FastOutSlowInEasing
                                )
                                val exitTween = tween<androidx.compose.ui.unit.IntOffset>(
                                    durationMillis = 180,
                                    easing = FastOutSlowInEasing
                                )
                                (fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                    slideInHorizontally(animationSpec = enterTween) { width -> (width * 0.14f * rtlSign).toInt() }) togetherWith
                                    (fadeOut(animationSpec = tween(150, easing = FastOutSlowInEasing)) +
                                        slideOutHorizontally(animationSpec = exitTween) { width -> -(width * 0.10f * rtlSign).toInt() })
                            }
                        },
                        label = "screen_animated_transition"
                    ) { dest ->
                        val skipEntrance = remember(dest) { visitedScreens[dest] == true }
                        CompositionLocalProvider(LocalSkipEntranceStagger provides skipEntrance) {
                            saveableStateHolder.SaveableStateProvider(dest.name) {
                                when (dest) {
                                    NavDestination.DASHBOARD -> DashboardScreen(
                                        viewModel = viewModel,
                                        onRequestUsagePermission = onRequestUsagePermission,
                                        onOpenAppInfo = onOpenAppInfo,
                                        onNavigateToForecast = { navigateTo(NavDestination.FORECAST) },
                                        onNavigateToRank = { navigateTo(NavDestination.RANK) },
                                        onNavigateToAnalytics = { navigateTo(NavDestination.USAGE) }
                                    )
                                    NavDestination.USAGE -> AnalyticsScreen(
                                        viewModel = viewModel,
                                        onRequestUsagePermission = onRequestUsagePermission,
                                        onOpenAppInfo = onOpenAppInfo,
                                        onNavigateBack = { navigateBack() },
                                        onShowUsageTip = { showUsageTipPopup = true }
                                    )
                                    NavDestination.SPEED -> SpeedMeterScreen(
                                        viewModel = viewModel,
                                        onNavigateBack = { navigateBack() },
                                        onNavigateToSettings = { navigateTo(NavDestination.SETTINGS) }
                                    )
                                    NavDestination.FORECAST -> SmartForecastScreen(
                                        viewModel = viewModel,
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
                                        onOpenAppInfo = onOpenAppInfo,
                                        onNavigateBack = { navigateBack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Progressive Blur Overlay across top status/header zone when progressiveBlur is enabled
            TopProgressiveBlurOverlay(
                appSettings = appSettings,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // LiquidGlass Floating Bottom Bar with spring physics & lifted refractive selection pill
            FloatingBottomBar(
                items = dockItems,
                selectedItem = currentDestination,
                appSettings = appSettings,
                onSelect = { navigateTo(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { size ->
                        bottomBarHeightPx = size.height.toFloat()
                    }
            )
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
            onStartUpdate = { info -> viewModel.startInAppUpdateDownload(info) },
            onInstallNow = { ready -> viewModel.installDownloadedUpdate(ready) },
            onRequestInstallPermission = { viewModel.requestInstallPermission() }
        )
    }
}
