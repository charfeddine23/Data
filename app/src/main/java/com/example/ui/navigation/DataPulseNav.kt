package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.QuotaStatus
import com.example.ui.MainViewModel
import com.example.ui.components.AnalyticsTipPopupDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.LivingLuxuryBackdrop
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.tactileSpringPress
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
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalAppDimensions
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

    CompositionLocalProvider(
        LocalFloatingChromePadding provides floatingChromePadding,
        LocalLiquidBackdropState provides liquidBackdropState
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            // Recorded live backdrop + screen content layer sampled by LiquidGlass & TopFadeBlur
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        backdropRootOffset = coords.positionInRoot()
                    }
                    .drawWithContent {
                        backdropLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(backdropLayer)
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
                                fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
                            } else {
                                (fadeIn(animationSpec = tween(240)) +
                                    scaleIn(initialScale = 0.985f, animationSpec = tween(240)) +
                                    slideInVertically(animationSpec = tween(240)) { it / 32 }) togetherWith
                                    fadeOut(animationSpec = tween(150))
                            }
                        },
                        label = "screen_animated_transition"
                    ) { dest ->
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
                                onOpenAppInfo = onOpenAppInfo,
                                onNavigateBack = { navigateBack() }
                            )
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

@Composable
fun ObsidianFloatingDock(
    currentDestination: NavDestination,
    appLanguage: AppLanguage,
    onSelectDestination: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val dimensions = LocalAppDimensions.current
    val haptics = rememberAppHaptics()

    val dockItems = remember {
        listOf(
            NavDestination.DASHBOARD,
            NavDestination.USAGE,
            NavDestination.SPEED,
            NavDestination.SETTINGS
        )
    }

    val dockShape = RoundedCornerShape(28.dp)
    val selectedDockIndex = dockItems.indexOf(currentDestination)
    val rimBorderBrush = Brush.verticalGradient(
        colors = listOf(Color.White.copy(alpha = 0.28f), theme.dockBorder)
    )
    val dockSurfaceBrush = Brush.verticalGradient(
        colors = listOf(theme.dockTopHighlight, theme.dockBackground)
    )
    val dockBreathTransition = rememberInfiniteTransition(label = "dock_breath")
    val dockBreathAlpha by dockBreathTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dock_halo_breath"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = dimensions.bottomNavMaxWidth)
                .shadow(
                    elevation = 22.dp,
                    shape = dockShape,
                    ambientColor = Color(0x52090D1A),
                    spotColor = Color(0x6E090D1A)
                )
                .clip(dockShape)
                .background(brush = dockSurfaceBrush)
                .border(0.75.dp, rimBorderBrush, dockShape)
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            val itemCount = dockItems.size.coerceAtLeast(1)
            val slotWidth = maxWidth / itemCount
            val hasSelection = selectedDockIndex >= 0
            val safeIndex = selectedDockIndex.coerceIn(0, itemCount - 1)
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * safeIndex,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "dock_sliding_pill"
            )
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (hasSelection) 1f else 0f,
                animationSpec = tween(200),
                label = "dock_pill_alpha"
            )

            // Sliding glowing breathing halo capsule behind active dock item
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .height(48.dp)
                    .graphicsLayer { alpha = indicatorAlpha }
                    .padding(horizontal = 3.dp, vertical = 1.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                theme.dockActiveTint.copy(alpha = dockBreathAlpha),
                                theme.dockActiveTint.copy(alpha = 0.06f)
                            )
                        )
                    )
                    .border(
                        width = 0.75.dp,
                        color = theme.dockActiveTint.copy(alpha = dockBreathAlpha + 0.16f),
                        shape = RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 3.dp)
                        .width(16.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(theme.dockActiveTint.copy(alpha = 0.92f))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockItems.forEach { destination ->
                    val isSelected = destination == currentDestination
                    val itemTint by animateColorAsState(
                        targetValue = if (isSelected) Color.White else theme.dockInactiveTint,
                        animationSpec = tween(180),
                        label = "dock_item_tint"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) theme.dockActiveTint else theme.dockInactiveTint,
                        animationSpec = tween(180),
                        label = "dock_icon_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                        label = "dock_icon_scale"
                    )
                    val label = destination.getDockLabel(appLanguage)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .tactileSpringPress(
                                pressedScale = 0.92f,
                                onClick = {
                                    haptics.performSegmentSwitch()
                                    onSelectDestination(destination)
                                }
                            )
                            .padding(vertical = 4.dp)
                            .testTag(destination.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = label,
                            tint = iconTint,
                            modifier = Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            color = itemTint,
                            fontFamily = HyperDisplayFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
