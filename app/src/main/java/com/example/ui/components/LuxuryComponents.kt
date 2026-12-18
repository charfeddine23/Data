package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.tactileSpringPress(
    pressedScale: Float = 0.96f,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tactile_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
}

/**
 * Living atmospheric mesh backdrop that slowly breathes and drifts behind all screens,
 * giving both Cloud Luxury and Obsidian Night a bespoke luminous depth.
 */
@Composable
fun LivingLuxuryBackdrop(
    modifier: Modifier = Modifier,
    moodAccent: Color? = null
) {
    val theme = LocalLuxuryTheme.current
    val resolvedMoodPrimary = if (moodAccent != null) {
        lerp(theme.auroraPrimary, moodAccent, if (theme.isDark) 0.42f else 0.35f)
    } else {
        theme.auroraPrimary
    }
    val resolvedMoodWarm = if (moodAccent != null) {
        lerp(theme.auroraWarm, moodAccent, 0.45f)
    } else {
        theme.auroraWarm
    }
    val transition = rememberInfiniteTransition(label = "living_backdrop")
    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_drift"
    )
    val breathAlpha by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_breath"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(brush = theme.backdropBrush)
    ) {
        val w = size.width
        val h = size.height
        val baseAlphaPrimary = (if (theme.isDark) 0.17f else 0.13f) * breathAlpha
        val baseAlphaSecondary = (if (theme.isDark) 0.12f else 0.08f) * breathAlpha
        val baseAlphaWarm = (if (theme.isDark) 0.08f else 0.07f) * breathAlpha

        val orb1Center = Offset(
            x = w * (0.24f + 0.08f * cos(driftPhase)),
            y = h * (0.16f + 0.04f * sin(driftPhase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(resolvedMoodPrimary.copy(alpha = baseAlphaPrimary), Color.Transparent),
                center = orb1Center,
                radius = w * 0.80f
            ),
            radius = w * 0.80f,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = w * (0.82f + 0.07f * sin(driftPhase * 0.8f)),
            y = h * (0.36f + 0.05f * cos(driftPhase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.auroraSecondary.copy(alpha = baseAlphaSecondary), Color.Transparent),
                center = orb2Center,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = orb2Center
        )

        val orb3Center = Offset(
            x = w * (0.48f + 0.10f * cos(driftPhase + 1.8f)),
            y = h * (0.86f + 0.04f * sin(driftPhase + 1.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(resolvedMoodWarm.copy(alpha = baseAlphaWarm), Color.Transparent),
                center = orb3Center,
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = orb3Center
        )
    }
}

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 11.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    containerColor: Color? = null,
    highlightBorder: Color? = null,
    accentGlow: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (containerColor != null) {
        SolidColor(containerColor)
    } else {
        Brush.linearGradient(
            colors = listOf(theme.cardSheenTop, theme.cardBackground, theme.cardSheenBottom)
        )
    }
    val topSpec = highlightBorder ?: if (theme.isDark) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.96f)
    }
    val midSpec = accentGlow?.copy(alpha = 0.18f) ?: theme.borderColor.copy(alpha = 0.55f)
    val borderBrush = Brush.verticalGradient(
        colors = listOf(topSpec, midSpec, theme.borderColor.copy(alpha = 0.50f))
    )
    val baseMod = modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = accentGlow?.copy(alpha = 0.20f) ?: theme.cardShadowColor,
            spotColor = accentGlow?.copy(alpha = 0.24f) ?: theme.cardShadowColor
        )
        .clip(shape)
        .background(brush = bgBrush)
        .border(width = 0.75.dp, brush = borderBrush, shape = shape)
        .then(
            if (onClick != null) {
                Modifier.tactileSpringPress(pressedScale = 0.985f, onClick = onClick)
            } else {
                Modifier
            }
        )
        .padding(contentPadding)

    Column(modifier = baseMod, content = content)
}

/**
 * High-contrast velvet Obsidian hero card with subtle aurora corner glow and hairline rim,
 * used selectively for featured hardware/forecast spotlights to break monotonous white card repetition.
 */
@Composable
fun LuxuryObsidianHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentGlow: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalLuxuryTheme.current
    val glow = accentGlow ?: theme.accentBright
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0C1222),
            Color(0xFF141E36),
            Color(0xFF0F172A)
        )
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            glow.copy(alpha = 0.30f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Column(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = glow.copy(alpha = 0.25f),
                spotColor = Color(0x66060A14)
            )
            .clip(shape)
            .background(brush = surfaceBrush)
            .drawWithContent {
                drawContent()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.16f),
                        radius = size.maxDimension * 0.62f
                    ),
                    radius = size.maxDimension * 0.62f,
                    center = Offset(size.width * 0.86f, size.height * 0.16f)
                )
            }
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.tactileSpringPress(pressedScale = 0.985f, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LuxuryCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    containerColor: Color? = null,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    testTagName: String? = null
) {
    val theme = LocalLuxuryTheme.current
    val resolvedTint = tint ?: theme.textPrimary
    val bgBrush = if (containerColor != null) {
        SolidColor(containerColor)
    } else {
        Brush.verticalGradient(listOf(theme.cardSheenTop, theme.cardBackground))
    }
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            if (theme.isDark) Color.White.copy(alpha = 0.18f) else Color.White,
            theme.borderColor
        )
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .tactileSpringPress(pressedScale = 0.90f, onClick = onClick)
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = theme.cardShadowColor,
                    spotColor = theme.cardShadowColor
                )
                .clip(CircleShape)
                .background(brush = bgBrush)
                .border(1.dp, rimBrush, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun LuxuryDashboardHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    isLive: Boolean = true,
    trailingActions: @Composable RowScope.() -> Unit = {}
) {
    val theme = LocalLuxuryTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .defaultMinSize(minHeight = com.example.ui.liquidglass.FrostedTopBar.TopBarContentHeight)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(com.example.ui.liquidglass.FrostedTopBar.TopBarContentGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand Signature Mascot Emblem linking external app icon to internal UI
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(13.dp),
                        ambientColor = theme.cardShadowColor,
                        spotColor = theme.cardShadowColor
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.verticalGradient(listOf(theme.cardSheenTop, theme.cardBackground))
                    )
                    .border(
                        width = 0.75.dp,
                        color = if (theme.isDark) Color.White.copy(alpha = 0.18f) else Color.White,
                        shape = RoundedCornerShape(13.dp)
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_brand_logo),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isLive) theme.statusSafe.copy(alpha = 0.14f)
                                else theme.wellBackground
                            )
                            .border(
                                width = 0.75.dp,
                                color = if (isLive) theme.statusSafe.copy(alpha = 0.30f) else theme.borderColor,
                                shape = CircleShape
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LivePulseDot(
                            color = if (isLive) theme.statusSafe else theme.textTertiary,
                            isActive = isLive,
                            size = 5.5.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = theme.textSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            modifier = Modifier.padding(end = com.example.ui.liquidglass.FrostedTopBar.ACTION_EDGE_INSET),
            horizontalArrangement = Arrangement.spacedBy(com.example.ui.liquidglass.FrostedTopBar.ACTION_GAP),
            verticalAlignment = Alignment.CenterVertically,
            content = trailingActions
        )
    }
}

@Composable
fun LuxurySubscreenHeader(
    title: String,
    onLeftClick: () -> Unit,
    modifier: Modifier = Modifier,
    leftIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
    leftContentDescription: String = "Back",
    leftTestTag: String? = null,
    rightAction: @Composable () -> Unit = { Spacer(modifier = Modifier.size(48.dp)) }
) {
    val theme = LocalLuxuryTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .defaultMinSize(minHeight = com.example.ui.liquidglass.FrostedTopBar.TopBarContentHeight)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(com.example.ui.liquidglass.FrostedTopBar.TopBarContentGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LuxuryCircleButton(
            icon = leftIcon,
            contentDescription = leftContentDescription,
            onClick = onLeftClick,
            size = com.example.ui.liquidglass.FrostedTopBar.TOP_CONTROL_SIZE,
            testTagName = leftTestTag
        )
        Text(
            text = title,
            color = theme.textPrimary,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        Box(
            modifier = Modifier.padding(end = com.example.ui.liquidglass.FrostedTopBar.ACTION_EDGE_INSET),
            contentAlignment = Alignment.Center
        ) {
            rightAction()
        }
    }
}

@Composable
fun LuxuryPillCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    containerBrush: Brush? = null,
    contentColor: Color = Color.White,
    testTagName: String? = null
) {
    val theme = LocalLuxuryTheme.current
    val resolvedBrush = containerBrush ?: Brush.horizontalGradient(
        colors = listOf(theme.accentPrimary, theme.accentBright)
    )
    val shape = CircleShape
    val shimmerTransition = rememberInfiniteTransition(label = "cta_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cta_shimmer_pos"
    )

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = theme.accentPrimary.copy(alpha = 0.38f),
                spotColor = theme.accentPrimary.copy(alpha = 0.50f)
            )
            .clip(shape)
            .background(resolvedBrush)
            .drawWithContent {
                drawContent()
                val bandWidth = size.width * 0.42f
                val startX = shimmerProgress * (size.width + bandWidth) - bandWidth
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(startX + bandWidth, size.height)
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.06f))
                ),
                shape = shape
            )
            .tactileSpringPress(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp)
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.9f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun LuxuryBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val theme = LocalLuxuryTheme.current
    val bg = containerColor ?: theme.accentSoftPill
    val fg = contentColor ?: theme.accentPrimary

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .border(0.75.dp, fg.copy(alpha = 0.24f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LuxuryIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    tintColor: Color? = null,
    backgroundColor: Color? = null,
    shape: Shape = RoundedCornerShape(11.dp)
) {
    val theme = LocalLuxuryTheme.current
    val tint = tintColor ?: theme.accentPrimary
    val bgBrush = if (backgroundColor != null) {
        SolidColor(backgroundColor)
    } else {
        Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = if (theme.isDark) 0.24f else 0.16f),
                tint.copy(alpha = if (theme.isDark) 0.12f else 0.08f)
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(brush = bgBrush)
            .border(0.75.dp, tint.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun LuxurySegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    optionModifier: ((Int) -> Modifier)? = null
) {
    val theme = LocalLuxuryTheme.current
    val outerShape = RoundedCornerShape(16.dp)
    val count = options.size.coerceAtLeast(1)
    val safeSelected = selectedIndex.coerceIn(0, count - 1)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(theme.wellBackground)
            .border(1.dp, theme.borderColor, outerShape)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / count
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * safeSelected,
            animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium),
            label = "segmented_sliding_pill"
        )

        // Sliding elevated capsule behind active item
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .height(40.dp)
                .shadow(
                    elevation = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = theme.cardShadowColor,
                    spotColor = theme.cardShadowColor
                )
                .clip(RoundedCornerShape(12.dp))
                .background(theme.cardBackground)
                .border(
                    width = 0.75.dp,
                    color = if (theme.isDark) Color.White.copy(alpha = 0.12f) else theme.borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = index == safeSelected
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) theme.accentPrimary else theme.textSecondary,
                    animationSpec = tween(180),
                    label = "seg_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .tactileSpringPress(pressedScale = 0.96f) { onSelect(index) }
                        .then(optionModifier?.invoke(index) ?: Modifier)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = textColor,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun LuxurySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color? = null
) {
    val theme = LocalLuxuryTheme.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) (activeColor ?: theme.accentPrimary) else theme.wellBackground,
        animationSpec = tween(200),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "switch_thumb"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = if (checked) Color.Transparent else theme.borderColor,
                    shape = CircleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 3.dp)
                    .size(22.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun LuxurySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(theme.cardBackground)
            .border(1.dp, theme.borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = placeholder,
            tint = theme.textTertiary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = theme.textTertiary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(theme.accentPrimary),
                modifier = textFieldModifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(theme.wellBackground)
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear",
                    tint = theme.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun LuxurySectionLabel(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val theme = LocalLuxuryTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 3.dp, height = 13.dp)
                    .clip(CircleShape)
                    .background(theme.accentPrimary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun LuxuryHairlineDivider(modifier: Modifier = Modifier) {
    val theme = LocalLuxuryTheme.current
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = theme.dividerColor
    )
}

@Composable
fun LivePulseDot(
    color: Color,
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
    size: Dp = 8.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse_dot")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 2.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (isActive) 0.55f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier.size(size * 2.2f),
        contentAlignment = Alignment.Center
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun AnimatedMetricValue(
    text: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = HyperDisplayFontFamily,
    fontWeight: FontWeight = FontWeight.Bold
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 4 }) togetherWith
                (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 4 })
        },
        modifier = modifier,
        label = "animated_metric_value"
    ) { value ->
        Text(
            text = value,
            color = color,
            style = TextStyle(
                fontFamily = fontFamily,
                fontSize = fontSize,
                fontWeight = fontWeight,
                fontFeatureSettings = "tnum",
                letterSpacing = if (fontSize.value >= 20f) (-0.4).sp else 0.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BentoProgressTrack(
    fraction: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp,
    trackColor: Color? = null
) {
    val theme = LocalLuxuryTheme.current
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "bento_progress_track"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor ?: theme.ringTrack.copy(alpha = 0.7f))
    ) {
        if (animated > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.03f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(fillColor.copy(alpha = 0.80f), fillColor)
                        )
                    ),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(height)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.55f))
                )
            }
        }
    }
}

/**
 * Minimalist dual-tone split ratio track displaying Mobile Data vs Wi-Fi share at a glance.
 */
@Composable
fun DualSplitProgressTrack(
    totalFraction: Float,
    primaryShareOfTotal: Float,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 3.5.dp,
    trackColor: Color? = null
) {
    val theme = LocalLuxuryTheme.current
    val animTotal by animateFloatAsState(
        targetValue = totalFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "split_total"
    )
    val animPrimaryShare by animateFloatAsState(
        targetValue = primaryShareOfTotal.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "split_primary"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor ?: theme.ringTrack.copy(alpha = 0.55f))
    ) {
        if (animTotal > 0.01f) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(animTotal.coerceAtLeast(0.05f))
                    .fillMaxHeight()
                    .clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(1.5.dp)
            ) {
                if (animPrimaryShare > 0.02f) {
                    Box(
                        modifier = Modifier
                            .weight(animPrimaryShare.coerceAtLeast(0.02f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(primaryColor)
                    )
                }
                val secShare = 1f - animPrimaryShare
                if (secShare > 0.02f) {
                    Box(
                        modifier = Modifier
                            .weight(secShare.coerceAtLeast(0.02f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(secondaryColor)
                    )
                }
            }
        }
    }
}

/**
 * Smooth staggered vertical-glide + fade entrance for cards so screens feel alive & choreographed.
 */
@Composable
fun StaggeredLuxuryEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, 6) * 40L)
        if (delayMs > 0L) delay(delayMs)
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "stagger_alpha"
    )
    val offsetDp by animateDpAsState(
        targetValue = if (visible) 0.dp else 14.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "stagger_offset"
    )

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetDp.toPx()
        }
    ) {
        content()
    }
}

/**
 * Diagonal luminous shimmer skeleton placeholders for app traffic rows during active refresh.
 */
@Composable
fun LuxuryShimmerAppListPlaceholder(
    rowCount: Int = 4,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val transition = rememberInfiniteTransition(label = "luxury_shimmer")
    val shimmerShift by transition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val baseColor = theme.wellBackground
    val highlightColor = if (theme.isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(shimmerShift * 500f, 0f),
        end = Offset(shimmerShift * 500f + 220f, 120f)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rowCount) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(11.dp)
                            .clip(CircleShape)
                            .background(shimmerBrush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(shimmerBrush)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .width(54.dp)
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(shimmerBrush)
                )
            }
            if (idx < rowCount - 1) {
                LuxuryHairlineDivider()
            }
        }
    }
}

/**
 * Designed empty-state medallion for lists/tables when no traffic matches or has been recorded yet.
 */
@Composable
fun LuxuryEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 26.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            theme.accentPrimary.copy(alpha = if (theme.isDark) 0.24f else 0.14f),
                            theme.wellBackground
                        )
                    )
                )
                .border(0.75.dp, theme.accentPrimary.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = theme.accentPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            color = theme.textPrimary,
            fontFamily = HyperDisplayFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
