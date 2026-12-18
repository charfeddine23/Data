package com.example.ui.components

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettings
import com.example.ui.liquidglass.FrostedTopBar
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

val LocalAppSettings = staticCompositionLocalOf { AppSettings.Default }
val LocalSkipEntranceStagger = staticCompositionLocalOf { false }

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
    val appSettings = LocalAppSettings.current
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
    val (driftPhase, breathAlpha) = if (appSettings.reduceAnimation) {
        0f to 0.90f
    } else {
        val transition = rememberInfiniteTransition(label = "living_backdrop")
        val drift by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aurora_drift"
        )
        val breath by transition.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aurora_breath"
        )
        drift to breath
    }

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
            .defaultMinSize(minHeight = FrostedTopBar.TopBarContentHeight)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(FrostedTopBar.TopBarContentGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
            modifier = Modifier.padding(end = FrostedTopBar.ACTION_EDGE_INSET),
            horizontalArrangement = Arrangement.spacedBy(FrostedTopBar.ACTION_GAP),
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
            .defaultMinSize(minHeight = FrostedTopBar.TopBarContentHeight)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(FrostedTopBar.TopBarContentGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LuxuryCircleButton(
            icon = leftIcon,
            contentDescription = leftContentDescription,
            onClick = onLeftClick,
            size = FrostedTopBar.TOP_CONTROL_SIZE,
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
            modifier = Modifier.padding(end = FrostedTopBar.ACTION_EDGE_INSET),
            contentAlignment = Alignment.Center
        ) {
            rightAction()
        }
    }
}

/**
 * Smooth staggered vertical-glide + fade entrance for cards on first visit,
 * skipping redundant fade-in delays when revisiting tabs or when reduceAnimation is enabled.
 */
@Composable
fun StaggeredLuxuryEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val appSettings = LocalAppSettings.current
    val skipStagger = LocalSkipEntranceStagger.current || appSettings.reduceAnimation
    if (skipStagger) {
        Box(modifier = modifier) {
            content()
        }
        return
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, 3) * 28L)
        if (delayMs > 0L) delay(delayMs)
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "stagger_alpha"
    )
    val offsetDp by animateDpAsState(
        targetValue = if (visible) 0.dp else 10.dp,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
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
