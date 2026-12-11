package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.theme.CyanTelecom
import com.example.ui.theme.LiquidGlassStyle
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RoyalBlueActive
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.RoyalBlueLightPill
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.theme.RoyalHeaderGradient
import com.example.ui.theme.RoyalHeaderGradientDark
import com.example.ui.theme.TelecomBorder
import com.example.ui.theme.TelecomCardWhite
import com.example.ui.theme.TelecomTextPrimary
import com.example.ui.theme.TelecomTextSecondary
import com.example.ui.theme.TelecomWellBg

@Immutable
data class TelecomChromeActions(
    val onOpenForecast: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onNavigateBack: () -> Unit = {},
    val onOpenUsageTip: () -> Unit = {},
    val isForecastActive: Boolean = false,
    val isSettingsActive: Boolean = false
)

val LocalTelecomChromeActions = staticCompositionLocalOf { TelecomChromeActions() }

fun royalHeaderBrush(glassStyle: LiquidGlassStyle): Brush {
    return if (glassStyle.isDark) {
        RoyalHeaderGradientDark
    } else {
        RoyalHeaderGradient
    }
}

fun telecomCardBackground(glassStyle: LiquidGlassStyle): Color {
    return if (glassStyle.isDark) glassStyle.surfaceColor else TelecomCardWhite
}

fun telecomWellBackground(glassStyle: LiquidGlassStyle): Color {
    return if (glassStyle.isDark) glassStyle.cardSubtleBg else TelecomWellBg
}

fun telecomHairlineBorder(glassStyle: LiquidGlassStyle): Color {
    return if (glassStyle.isDark) glassStyle.borderColor.copy(alpha = 0.45f) else TelecomBorder
}

/**
 * Pure-white 40dp visual / 48dp hit-target circular button anchored inside the Royal Cobalt top band.
 */
@Composable
fun RoyalHeaderCircleButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = RoyalBlueActive,
    isActive: Boolean = false,
    containerColor: Color = Color.White,
    testTagName: String? = null
) {
    val activeBg = if (isActive) CyanTelecom else containerColor
    val activeTint = if (isActive) Color.White else tint
    val hitModifier = if (testTagName != null) {
        modifier.testTag(testTagName)
    } else {
        modifier
    }

    Box(
        modifier = hitModifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(elevation = 4.dp, shape = CircleShape, spotColor = Color(0x28061E5C))
                .clip(CircleShape)
                .background(activeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = activeTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Standard right-side top action bar rendered inside every screen's Royal Blue Header Band:
 * optional Tip lightbulb (`analytics_tip_lightbulb`), Forecast (`top_bar_smart_forecast_button`),
 * and Settings (`top_bar_settings_menu_button`).
 */
@Composable
fun RoyalHeaderActionCluster(
    appLanguage: AppLanguage,
    chromeActions: TelecomChromeActions = LocalTelecomChromeActions.current,
    showUsageTip: Boolean = false,
    extraAction: (@Composable () -> Unit)? = null
) {
    val haptics = rememberAppHaptics()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (extraAction != null) {
            extraAction()
        }

        if (showUsageTip) {
            RoyalHeaderCircleButton(
                onClick = {
                    haptics.performConfirm()
                    chromeActions.onOpenUsageTip()
                },
                icon = Icons.Default.Lightbulb,
                contentDescription = "Usage Tip",
                tint = Color(0xFFD97706),
                testTagName = "analytics_tip_lightbulb"
            )
        }

        RoyalHeaderCircleButton(
            onClick = {
                haptics.performSegmentSwitch()
                chromeActions.onOpenForecast()
            },
            icon = Icons.Default.AutoAwesome,
            contentDescription = AppStrings.navForecast(appLanguage),
            isActive = chromeActions.isForecastActive,
            tint = RoyalBlueActive,
            testTagName = "top_bar_smart_forecast_button"
        )

        RoyalHeaderCircleButton(
            onClick = {
                haptics.performSegmentSwitch()
                chromeActions.onOpenSettings()
            },
            icon = Icons.Default.Menu,
            contentDescription = AppStrings.openSettingsMenu(appLanguage),
            isActive = chromeActions.isSettingsActive,
            tint = RoyalBlueActive,
            testTagName = "top_bar_settings_menu_button"
        )
    }
}

/**
 * Clean Royal Cobalt Top Navigation Row used inside [RoyalBlueHeroHeader].
 */
@Composable
fun RoyalTopBarRow(
    title: String,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    showUsageTip: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
    extraAction: (@Composable () -> Unit)? = null
) {
    val chromeActions = LocalTelecomChromeActions.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton && onBackClick != null) {
                RoyalHeaderCircleButton(
                    onClick = onBackClick,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = RoyalBlueActive
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        RoyalHeaderActionCluster(
            appLanguage = appLanguage,
            chromeActions = chromeActions,
            showUsageTip = showUsageTip,
            extraAction = extraAction
        )
    }
}

/**
 * Overlapping Royal Cobalt Blue Hero Header Shell matching the telecom fintech screenshots literally:
 * - Renders an edge-to-edge Royal Blue vertical gradient behind `statusBarsPadding()` + [headerContent].
 * - Bridges [heroCardContent] cleanly across the bottom edge of the Royal Blue band onto the crisp canvas
 *   so the upper portion of the elevated white card rests over Royal Blue and the lower portion rests over off-white.
 */
@Composable
fun RoyalBlueHeroHeader(
    modifier: Modifier = Modifier,
    overlapDp: Dp = 46.dp,
    bottomPaddingAfterHero: Dp = 6.dp,
    headerContent: @Composable ColumnScope.() -> Unit,
    heroCardContent: (@Composable () -> Unit)? = null
) {
    val glassStyle = LocalLiquidGlass.current
    val gradient = royalHeaderBrush(glassStyle)

    if (heroCardContent == null) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(brush = gradient)
                .statusBarsPadding()
                .padding(top = 6.dp, bottom = 18.dp),
            content = headerContent
        )
    } else {
        Layout(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = bottomPaddingAfterHero),
            content = {
                // 0: Blue background band (measured precisely to cover header + overlapDp into hero card)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brush = gradient)
                )
                // 1: Top bar + metrics inside blue band
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 6.dp),
                    content = headerContent
                )
                // 2: Pure-white elevated card bridging across the seam
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    heroCardContent()
                }
            }
        ) { measurables, constraints ->
            val maxW = constraints.maxWidth
            val overlapPx = overlapDp.roundToPx()
            val gapAfterHeaderPx = 14.dp.roundToPx()

            val headerPlaceable = measurables[1].measure(
                constraints.copy(minWidth = maxW, maxWidth = maxW, minHeight = 0)
            )
            val heroPlaceable = measurables[2].measure(
                constraints.copy(minWidth = maxW, maxWidth = maxW, minHeight = 0)
            )

            val safeOverlapPx = overlapPx.coerceAtMost(heroPlaceable.height)
            val heroTopY = headerPlaceable.height + gapAfterHeaderPx
            val blueBandHeight = heroTopY + safeOverlapPx

            val bgPlaceable = measurables[0].measure(
                constraints.copy(
                    minWidth = maxW,
                    maxWidth = maxW,
                    minHeight = blueBandHeight,
                    maxHeight = blueBandHeight
                )
            )

            val totalHeight = maxOf(blueBandHeight, heroTopY + heroPlaceable.height)
            layout(maxW, totalHeight) {
                bgPlaceable.placeRelative(0, 0)
                headerPlaceable.placeRelative(0, 0)
                heroPlaceable.placeRelative(0, heroTopY)
            }
        }
    }
}

/**
 * Clean crisp Telecom Fintech card: pure white (#FFFFFF) in light mode, clean elevated surface in dark mode,
 * subtle 1dp #E2E8F0 hairline border, soft crisp elevation, zero blur.
 */
@Composable
fun TelecomCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val glassStyle = LocalLiquidGlass.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = backgroundColor ?: telecomCardBackground(glassStyle)
    val border = borderColor ?: telecomHairlineBorder(glassStyle)

    val clickMod = if (onClick != null) {
        Modifier.tactileSpringPress(pressedScale = 0.98f, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(clickMod)
            .shadow(
                elevation = elevation,
                shape = shape,
                spotColor = Color(0x140F172A),
                ambientColor = Color(0x0A0F172A)
            )
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Clean crisp hairline divider (#E2E8F0 light / subtle slate dark).
 */
@Composable
fun TelecomHairlineDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 0.dp
) {
    val glassStyle = LocalLiquidGlass.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent)
            .height(1.dp)
            .background(telecomHairlineBorder(glassStyle))
    )
}

/**
 * Clean horizontal section header with optional right-side Royal Blue link ("View All", "Manage", etc.).
 */
@Composable
fun TelecomSectionTitleRow(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val glassStyle = LocalLiquidGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (glassStyle.isDark) glassStyle.textPrimary else TelecomTextPrimary,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    color = if (glassStyle.isDark) glassStyle.accentPrimary else RoyalBlueActive,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Subtle rounded pill badge matching Screenshot 1/2 micro chips.
 */
@Composable
fun TelecomBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalBlueLightPill,
    contentColor: Color = RoyalBlueActive
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
