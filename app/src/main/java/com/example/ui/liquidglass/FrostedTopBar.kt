package com.example.ui.liquidglass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.AppSettings
import com.example.ui.theme.LocalLuxuryTheme

/**
 * FrostedTopBar layout tokens matching the exact specification:
 * - TopBarContentHeight: 52.dp
 * - TopBarContentGap: 12.dp
 * - TOP_CONTROL_SIZE: 44.dp
 * - ACTION_GAP: 10.dp
 * - ACTION_EDGE_INSET: 1.5.dp
 */
object FrostedTopBar {
    val TopBarContentHeight = 52.dp
    val TopBarContentGap = 12.dp
    val TOP_CONTROL_SIZE = 44.dp
    val ACTION_GAP = 10.dp
    val ACTION_EDGE_INSET = 1.5.dp
}

/**
 * Non-interactive top progressive fade blur overlay that renders seamlessly over the status bar
 * and top header transition band when AppSettings.progressiveBlur is enabled.
 */
@Composable
fun TopProgressiveBlurOverlay(
    appSettings: AppSettings,
    modifier: Modifier = Modifier
) {
    if (!appSettings.progressiveBlur || appSettings.reduceDynamicBlur) return

    val theme = LocalLuxuryTheme.current
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val totalHeight = maxOf(statusBarHeight, FrostedTopBar.TopBarContentHeight * 0.5f) + TopFadeBlur.FADE_RUN

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .topFadeBlur(
                appSettings = appSettings,
                isDark = theme.isDark
            )
    )
}
