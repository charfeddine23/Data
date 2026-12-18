package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Screen 2 Signature Hero Gauge:
 * Ultra-luxury 270° Swiss Chronograph jewel dial with brushed metallic glass bezel,
 * 48 precision watchmaker ticks, backlit multi-gradient sweep arc, inner Mobile/Wi-Fi
 * dual-tone balance ring, pulsing jewel tip orb, and bottom telemetry readout.
 */
@Composable
fun SegmentedArchGauge(
    usageFraction: Float,
    topCaption: String,
    centerValue: String,
    bottomCaption: String,
    modifier: Modifier = Modifier,
    mobileSummary: String? = null,
    wifiSummary: String? = null,
    mobileShareFraction: Float = 0.5f
) {
    val theme = LocalLuxuryTheme.current
    val animatedFraction by animateFloatAsState(
        targetValue = usageFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "arch_gauge_progress"
    )
    val animatedMobileShare by animateFloatAsState(
        targetValue = mobileShareFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "arch_mobile_share"
    )
    val archTransition = rememberInfiniteTransition(label = "arch_breath")
    val archBreath by archTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arch_halo_breath"
    )
    val orbitAngle by archTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arch_orbit_glint"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(274.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(264.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val dialR = size.minDimension * 0.455f
                val innerBezelR = size.minDimension * 0.434f
                val tickOuterR = size.minDimension * 0.415f
                val arcR = size.minDimension * 0.345f
                val innerTrackR = size.minDimension * 0.278f

                val startAngle = 135f
                val totalSweep = 270f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            theme.accentPrimary.copy(alpha = (if (theme.isDark) 0.24f else 0.15f) * archBreath),
                            theme.chartSparkline.copy(alpha = (if (theme.isDark) 0.12f else 0.08f) * archBreath),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.56f
                    ),
                    radius = size.minDimension * 0.56f,
                    center = center
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (theme.isDark) {
                            listOf(Color(0xFF141E36), Color(0xFF0C1324))
                        } else {
                            listOf(Color.White, theme.cardBackground.copy(alpha = 0.94f))
                        },
                        center = Offset(center.x, center.y - dialR * 0.25f),
                        radius = dialR * 1.25f
                    ),
                    radius = dialR,
                    center = center
                )
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (theme.isDark) Color.White.copy(alpha = 0.26f) else Color.White,
                            theme.borderColor.copy(alpha = 0.70f),
                            theme.accentPrimary.copy(alpha = 0.24f)
                        )
                    ),
                    radius = dialR,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = theme.dividerColor.copy(alpha = 0.65f),
                    radius = innerBezelR,
                    center = center,
                    style = Stroke(width = 0.75.dp.toPx())
                )

                val totalTicks = 48
                for (i in 0..totalTicks) {
                    val t = i.toFloat() / totalTicks.toFloat()
                    val deg = startAngle + totalSweep * t
                    val rad = deg * PI / 180.0
                    val isMajor = (i % 4 == 0)
                    val tickLen = if (isMajor) 7.dp.toPx() else 3.5.dp.toPx()
                    val tickStroke = if (isMajor) 1.6.dp.toPx() else 0.9.dp.toPx()
                    val isLit = t <= animatedFraction
                    val tickColor = if (isLit) {
                        lerp(theme.accentPrimary, theme.accentBright, t).copy(
                            alpha = if (isMajor) 0.92f else 0.58f
                        )
                    } else {
                        theme.textTertiary.copy(alpha = if (isMajor) 0.32f else 0.18f)
                    }
                    val outerX = center.x + (tickOuterR * cos(rad)).toFloat()
                    val outerY = center.y + (tickOuterR * sin(rad)).toFloat()
                    val innerX = center.x + ((tickOuterR - tickLen) * cos(rad)).toFloat()
                    val innerY = center.y + ((tickOuterR - tickLen) * sin(rad)).toFloat()
                    drawLine(
                        color = tickColor,
                        start = Offset(innerX, innerY),
                        end = Offset(outerX, outerY),
                        strokeWidth = tickStroke,
                        cap = StrokeCap.Round
                    )
                }

                val arcSize = Size(arcR * 2f, arcR * 2f)
                val arcTopLeft = Offset(center.x - arcR, center.y - arcR)
                drawArc(
                    color = if (theme.isDark) Color(0xFF1A2540) else theme.wellBackground,
                    startAngle = startAngle,
                    sweepAngle = totalSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = theme.borderColor.copy(alpha = 0.45f),
                    startAngle = startAngle,
                    sweepAngle = totalSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                )

                val activeSweep = (totalSweep * animatedFraction).coerceAtLeast(0f)
                if (animatedFraction > 0.004f) {
                    rotate(degrees = startAngle, pivot = center) {
                        drawArc(
                            color = theme.accentPrimary.copy(alpha = 0.14f + 0.08f * archBreath),
                            startAngle = 0f,
                            sweepAngle = activeSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = 19.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                0.00f to theme.accentPrimary,
                                0.45f to theme.accentBright,
                                0.78f to theme.chartSparkline,
                                1.00f to theme.accentPrimary,
                                center = center
                            ),
                            startAngle = 0f,
                            sweepAngle = activeSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    val tipRad = ((startAngle + activeSweep) * PI / 180.0)
                    val tipX = center.x + (arcR * cos(tipRad)).toFloat()
                    val tipY = center.y + (arcR * sin(tipRad)).toFloat()
                    drawCircle(
                        color = theme.accentBright.copy(alpha = 0.24f + 0.16f * archBreath),
                        radius = (8.5f + 2.0f * archBreath).dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                    drawCircle(
                        color = theme.accentBright,
                        radius = 4.8.dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.4.dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                }

                drawCircle(
                    color = theme.dividerColor.copy(alpha = 0.55f),
                    radius = innerTrackR,
                    center = center,
                    style = Stroke(width = 0.75.dp.toPx())
                )
                drawArc(
                    color = theme.accentBright.copy(alpha = 0.30f),
                    startAngle = orbitAngle,
                    sweepAngle = 38f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerTrackR, center.y - innerTrackR),
                    size = Size(innerTrackR * 2f, innerTrackR * 2f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
                if (mobileSummary != null && wifiSummary != null) {
                    val splitTopLeft = Offset(center.x - innerTrackR, center.y - innerTrackR)
                    val splitSize = Size(innerTrackR * 2f, innerTrackR * 2f)
                    val mobileSweep = 136f * animatedMobileShare
                    val wifiSweep = 136f * (1f - animatedMobileShare)
                    if (mobileSweep > 2f) {
                        drawArc(
                            color = theme.accentPrimary,
                            startAngle = 202f,
                            sweepAngle = mobileSweep,
                            useCenter = false,
                            topLeft = splitTopLeft,
                            size = splitSize,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    if (wifiSweep > 2f) {
                        drawArc(
                            color = theme.chartSecondary,
                            startAngle = 202f + mobileSweep + 2f,
                            sweepAngle = (wifiSweep - 2f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = splitTopLeft,
                            size = splitSize,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 36.dp)
            ) {
                LuxuryBadgePill(
                    text = topCaption,
                    containerColor = theme.accentSoftPill,
                    contentColor = theme.accentPrimary
                )
                Spacer(modifier = Modifier.height(7.dp))
                AnimatedMetricValue(
                    text = centerValue,
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = bottomCaption,
                    color = theme.textSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (mobileSummary != null && wifiSummary != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                        .clip(CircleShape)
                        .background(theme.wellBackground.copy(alpha = 0.90f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(theme.accentPrimary)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = mobileSummary,
                            color = theme.textPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(theme.textTertiary.copy(alpha = 0.5f))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(theme.chartSecondary)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = wifiSummary,
                            color = theme.textPrimary,
                            fontFamily = HyperMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
