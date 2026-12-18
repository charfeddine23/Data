package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalLuxuryTheme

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
