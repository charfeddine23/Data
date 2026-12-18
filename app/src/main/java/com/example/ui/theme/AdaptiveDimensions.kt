package com.example.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class AppDimensions(
    val widthClass: WindowWidthClass,
    val screenPaddingHorizontal: Dp,
    val contentMaxWidth: Dp,
    val bottomNavMaxWidth: Dp,
    val isTablet: Boolean,
    val isExpanded: Boolean
)

val LocalAppDimensions = staticCompositionLocalOf {
    defaultAppDimensions()
}

fun defaultAppDimensions(): AppDimensions = AppDimensions(
    widthClass = WindowWidthClass.COMPACT,
    screenPaddingHorizontal = 16.dp,
    contentMaxWidth = 600.dp,
    bottomNavMaxWidth = 520.dp,
    isTablet = false,
    isExpanded = false
)

/**
 * Reads active layout dimension resources dynamically, adapting to sw600dp and sw720dp qualifiers,
 * while also factoring in container width constraints.
 */
@Composable
fun rememberAppDimensions(availableWidth: Dp? = null): AppDimensions {
    val screenPadH = dimensionResource(id = R.dimen.screen_padding_horizontal)
    val contentMaxW = dimensionResource(id = R.dimen.screen_content_max_width)
    val navMaxW = dimensionResource(id = R.dimen.bottom_nav_max_width)

    val widthDp = availableWidth ?: (screenPadH * 2 + 360.dp)
    val widthClass = when {
        widthDp >= 840.dp -> WindowWidthClass.EXPANDED
        widthDp >= 600.dp -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.COMPACT
    }

    val isTablet = widthClass != WindowWidthClass.COMPACT || screenPadH >= 24.dp
    val isExpanded = widthClass == WindowWidthClass.EXPANDED || screenPadH >= 36.dp

    return AppDimensions(
        widthClass = widthClass,
        screenPaddingHorizontal = screenPadH,
        contentMaxWidth = contentMaxW,
        bottomNavMaxWidth = navMaxW,
        isTablet = isTablet,
        isExpanded = isExpanded
    )
}

/**
 * Adaptive content container that centers content and enforces max width on tablets and wide screens,
 * preventing awkward horizontal stretching while preserving fluid responsiveness on phones.
 */
@Composable
fun AdaptiveScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable (AppDimensions) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val dimensions = rememberAppDimensions(availableWidth = maxWidth)
        CompositionLocalProvider(LocalAppDimensions provides dimensions) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = dimensions.contentMaxWidth)
                ) {
                    content(dimensions)
                }
            }
        }
    }
}
