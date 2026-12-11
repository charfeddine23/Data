package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
import com.example.ui.theme.LiquidGlassStyle
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.RoyalBlueActive
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.theme.contrastOnColor
import com.example.ui.theme.heroUsesDarkSurface
import kotlin.math.cos
import kotlin.math.sin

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

fun heroForegroundPrimary(glassStyle: LiquidGlassStyle): Color {
    return if (heroUsesDarkSurface(glassStyle)) Color.White else glassStyle.textPrimary
}

fun heroForegroundSecondary(glassStyle: LiquidGlassStyle): Color {
    return if (heroUsesDarkSurface(glassStyle)) Color.White.copy(alpha = 0.80f) else glassStyle.textSecondary
}

fun heroBadgeSurface(glassStyle: LiquidGlassStyle): Color {
    return if (heroUsesDarkSurface(glassStyle)) Color.White.copy(alpha = 0.16f)
    else glassStyle.accentPrimary.copy(alpha = 0.10f)
}

fun heroBadgeBorder(glassStyle: LiquidGlassStyle): Color {
    return if (heroUsesDarkSurface(glassStyle)) Color.White.copy(alpha = 0.24f)
    else glassStyle.accentPrimary.copy(alpha = 0.22f)
}

/**
 * Generates an adaptive vertical hero gradient tinted to the active theme's
 * [accentPrimary] and [accentSecondary] while honoring light/neumorphic vs dark/royal palettes.
 */
fun royalHeaderBrush(glassStyle: LiquidGlassStyle): Brush {
    if (!heroUsesDarkSurface(glassStyle)) {
        val topColor = lerp(glassStyle.neumorphicBase, glassStyle.accentPrimary, 0.14f)
        val bottomColor = lerp(glassStyle.cardBackground, glassStyle.accentSecondary, 0.08f)
        return Brush.verticalGradient(colors = listOf(topColor, bottomColor))
    }
    if (!glassStyle.isDark && glassStyle.accentPrimary == RoyalBlueActive) {
        return Brush.verticalGradient(colors = listOf(RoyalBlueDeep, RoyalBluePrimary))
    }
    val anchorDark = if (glassStyle.isDark) Color(0xFF060E20) else Color(0xFF071A40)
    val primaryBlendFraction = if (glassStyle.accentPrimary.luminance() > 0.25f) 0.36f else 0.62f
    val secondaryBlendFraction = if (glassStyle.accentSecondary.luminance() > 0.25f) 0.30f else 0.52f
    val topColor = lerp(anchorDark, glassStyle.accentPrimary, primaryBlendFraction)
    val bottomColor = lerp(Color(0xFF0B224D), glassStyle.accentSecondary, secondaryBlendFraction)
    return Brush.verticalGradient(colors = listOf(topColor, bottomColor))
}

fun telecomCardBackground(glassStyle: LiquidGlassStyle): Color {
    return if (glassStyle.iosLiquidGlassEnabled && glassStyle.blurRadius > 0.dp) {
        glassStyle.surfaceTranslucent
    } else {
        glassStyle.surfaceColor
    }
}

fun telecomWellBackground(glassStyle: LiquidGlassStyle): Color {
    return glassStyle.cardSubtleBg
}

fun telecomHairlineBorder(glassStyle: LiquidGlassStyle): Color {
    return glassStyle.borderColor.copy(alpha = if (glassStyle.isDark) 0.48f else 0.78f)
}

fun telecomSoftPillBackground(glassStyle: LiquidGlassStyle, accent: Color = glassStyle.accentPrimary): Color {
    return accent.copy(alpha = if (glassStyle.isDark) 0.20f else 0.13f)
}

/**
 * Circular 40dp visual / 48dp hit-target button anchored inside the Hero Top Band.
 * Honors Liquid Glass translucency & rim highlights when enabled.
 */
@Composable
fun RoyalHeaderCircleButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalLiquidGlass.current.accentPrimary,
    isActive: Boolean = false,
    containerColor: Color = Color.Unspecified,
    testTagName: String? = null
) {
    val glassStyle = LocalLiquidGlass.current
    val darkHero = heroUsesDarkSurface(glassStyle)
    val resolvedContainer = when {
        containerColor != Color.Unspecified -> containerColor
        !darkHero -> glassStyle.surfaceColor.copy(alpha = if (glassStyle.iosLiquidGlassEnabled) 0.88f else 1f)
        glassStyle.iosLiquidGlassEnabled -> Color.White.copy(alpha = if (isActive) 0.96f else 0.18f)
        glassStyle.isDark -> glassStyle.surfaceColor
        else -> Color.White
    }
    val activeBg = if (isActive) glassStyle.accentSecondary else resolvedContainer
    val activeTint = when {
        isActive -> contrastOnColor(glassStyle.accentSecondary)
        darkHero && glassStyle.iosLiquidGlassEnabled && containerColor == Color.Unspecified -> Color.White
        else -> tint
    }
    val rimColor = when {
        isActive -> Color.Transparent
        !darkHero -> telecomHairlineBorder(glassStyle)
        glassStyle.iosLiquidGlassEnabled -> Color.White.copy(alpha = 0.38f)
        else -> Color.Transparent
    }

    val hitModifier = if (testTagName != null) {
        modifier.testTag(testTagName)
    } else {
        modifier
    }

    Box(
        modifier = hitModifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .tactileSpringPress(pressedScale = 0.92f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(
                    elevation = if (glassStyle.iosLiquidGlassEnabled) 2.dp else 4.dp,
                    shape = CircleShape,
                    spotColor = Color(0x28061E5C)
                )
                .clip(CircleShape)
                .background(activeBg)
                .then(
                    if (rimColor != Color.Transparent) {
                        Modifier.border(1.dp, rimColor, CircleShape)
                    } else {
                        Modifier
                    }
                ),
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
 * Standard right-side top action bar rendered inside every screen's Hero Header Band:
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
    val glassStyle = LocalLiquidGlass.current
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
                tint = glassStyle.statusWarning,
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
            tint = glassStyle.accentPrimary,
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
            tint = glassStyle.accentPrimary,
            testTagName = "top_bar_settings_menu_button"
        )
    }
}

/**
 * Clean Top Navigation Row used inside [RoyalBlueHeroHeader].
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
    val glassStyle = LocalLiquidGlass.current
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
                    contentDescription = AppStrings.backToPrevious(appLanguage),
                    tint = glassStyle.accentPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(10.dp))
            }

            val titleColor = heroForegroundPrimary(glassStyle)
            val subtitleColor = heroForegroundSecondary(glassStyle)
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = subtitleColor,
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
 * Ambient animated aurora backdrop drawn silently inside [RoyalBlueHeroHeader].
 */
@Composable
private fun HeroAuroraBackdrop(
    gradient: Brush,
    accentPrimary: Color,
    accentSecondary: Color,
    darkHero: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_aurora_motion")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_aurora_phase"
    )

    Box(modifier = modifier.background(brush = gradient)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Drifting translucent specular orbs
            val orb1X = w * (0.20f + 0.08f * cos(phase.toDouble()).toFloat())
            val orb1Y = h * (0.30f + 0.06f * sin(phase.toDouble()).toFloat())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentSecondary.copy(alpha = if (darkHero) 0.22f else 0.14f), Color.Transparent),
                    center = Offset(orb1X, orb1Y),
                    radius = w * 0.42f
                ),
                center = Offset(orb1X, orb1Y),
                radius = w * 0.42f
            )

            val orb2X = w * (0.82f + 0.06f * sin(phase.toDouble()).toFloat())
            val orb2Y = h * (0.65f + 0.08f * cos(phase.toDouble()).toFloat())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (darkHero) Color.White.copy(alpha = 0.14f) else accentPrimary.copy(alpha = 0.11f),
                        Color.Transparent
                    ),
                    center = Offset(orb2X, orb2Y),
                    radius = w * 0.36f
                ),
                center = Offset(orb2X, orb2Y),
                radius = w * 0.36f
            )

            // Subtle sweeping telecom wave arcs
            val wavePath = Path().apply {
                val baseY = h * 0.72f
                moveTo(0f, baseY)
                cubicTo(
                    w * 0.33f, baseY - 18.dp.toPx() * sin(phase.toDouble()).toFloat(),
                    w * 0.66f, baseY + 18.dp.toPx() * cos(phase.toDouble()).toFloat(),
                    w, baseY - 6.dp.toPx()
                )
            }
            drawPath(
                path = wavePath,
                color = if (darkHero) Color.White.copy(alpha = 0.10f) else accentPrimary.copy(alpha = 0.10f),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )

            drawCircle(
                color = accentPrimary.copy(alpha = if (darkHero) 0.14f else 0.10f),
                radius = w * 0.34f,
                center = Offset(w * 0.92f, h * 0.18f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

/**
 * Overlapping Theme-Aware Hero Header Shell with animated aurora waves & bridging card.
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
    val darkHero = heroUsesDarkSurface(glassStyle)

    if (heroCardContent == null) {
        Box(modifier = modifier.fillMaxWidth()) {
            HeroAuroraBackdrop(
                gradient = gradient,
                accentPrimary = glassStyle.accentPrimary,
                accentSecondary = glassStyle.accentSecondary,
                darkHero = darkHero,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 6.dp, bottom = 18.dp),
                content = headerContent
            )
        }
    } else {
        Layout(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = bottomPaddingAfterHero),
            content = {
                // 0: Animated aurora hero background band
                HeroAuroraBackdrop(
                    gradient = gradient,
                    accentPrimary = glassStyle.accentPrimary,
                    accentSecondary = glassStyle.accentSecondary,
                    darkHero = darkHero,
                    modifier = Modifier.fillMaxWidth()
                )
                // 1: Top bar + metrics inside hero band
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 6.dp),
                    content = headerContent
                )
                // 2: Elevated card bridging across the seam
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
 * Theme-Adaptive Telecom Card supporting all 67 themes, Neumorphic dual shadows,
 * and Apple iOS 26 Liquid Glass translucent layers + specular rim borders.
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

    val clickMod = if (onClick != null) {
        Modifier.tactileSpringPress(pressedScale = 0.98f, onClick = onClick)
    } else {
        Modifier
    }

    val depthMod = if (glassStyle.isNeumorphic) {
        Modifier.neumorphicDepth(
            shape = shape,
            lightColor = glassStyle.neumorphicHighlight,
            darkColor = glassStyle.neumorphicShadow,
            offsetDp = 5.dp,
            surfaceColor = bg,
            blurDp = 10.dp
        )
    } else {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            spotColor = if (glassStyle.isDark) Color(0x38000000) else Color(0x160F172A),
            ambientColor = Color(0x0A0F172A)
        )
    }

    val borderMod = if (borderColor != null) {
        Modifier.border(1.dp, borderColor, shape)
    } else if (glassStyle.iosLiquidGlassEnabled) {
        Modifier.border(1.dp, glassStyle.rimLightBrush, shape)
    } else {
        Modifier.border(1.dp, telecomHairlineBorder(glassStyle), shape)
    }

    Box(
        modifier = modifier
            .then(clickMod)
            .then(depthMod)
            .clip(shape)
            .background(bg)
            .then(borderMod)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Theme-aware hairline divider.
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
 * Theme-aware horizontal section header with optional right-side action link.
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
            color = glassStyle.textPrimary,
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
                    color = glassStyle.accentPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Theme-aware rounded pill badge.
 */
@Composable
fun TelecomBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val glassStyle = LocalLiquidGlass.current
    val resolvedContainer = containerColor ?: telecomSoftPillBackground(glassStyle)
    val resolvedContent = contentColor ?: glassStyle.accentPrimary

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(resolvedContainer)
            .then(
                if (glassStyle.iosLiquidGlassEnabled) {
                    Modifier.border(0.75.dp, resolvedContent.copy(alpha = 0.25f), CircleShape)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = resolvedContent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
