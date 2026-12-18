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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Screen 1 Signature Hero Gauge:
 * Concentric outer dotted ring + dashed inner orbit + clean progress arc + center icon badge +
 * hero metric + subtitle + status pill directly on the Periwinkle cloud canvas.
 */
@Composable
fun ConcentricDottedRadialGauge(
    progressFraction: Float,
    centerIcon: ImageVector,
    heroValue: String,
    subtitle: String,
    statusLabel: String,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "radial_gauge_progress"
    )
    val glowTransition = rememberInfiniteTransition(label = "gauge_ambient_glow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = if (theme.isDark) 0.14f else 0.10f,
        targetValue = if (theme.isDark) 0.26f else 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val orbitAngle by glowTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_sweep_angle"
    )
    val breathPulse by glowTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tip_breath_pulse"
    )

    Box(
        modifier = modifier.size(246.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerDotRadius = size.minDimension * 0.455f
            val mainRingRadius = size.minDimension * 0.375f
            val innerDashRadius = size.minDimension * 0.325f

            // 0. Soft Breathing Ambient Radial Glow behind the hero gauge
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        statusColor.copy(alpha = glowAlpha),
                        theme.accentPrimary.copy(alpha = glowAlpha * 0.6f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.53f
                ),
                radius = size.minDimension * 0.53f,
                center = center
            )

            // 1. Outer orbit of 40 crisp circular dots with subtle traveling wave shimmer
            val totalDots = 40
            val litDots = (totalDots * animatedProgress).roundToInt()
            val wavePhaseRad = orbitAngle * PI / 180.0
            for (i in 0 until totalDots) {
                val angleRad = ((-90.0 + i * (360.0 / totalDots)) * PI / 180.0)
                val x = center.x + (outerDotRadius * cos(angleRad)).toFloat()
                val y = center.y + (outerDotRadius * sin(angleRad)).toFloat()
                val isLit = i < litDots
                val shimmer = 0.5f + 0.5f * sin(angleRad * 2.0 - wavePhaseRad).toFloat()
                val dotColor = if (isLit) {
                    theme.accentPrimary.copy(alpha = 0.58f + 0.34f * shimmer)
                } else {
                    theme.ringDotLit.copy(alpha = 0.18f + 0.14f * shimmer)
                }
                val dotRadius = if (i % 10 == 0) 3.4.dp.toPx() else 2.4.dp.toPx()
                drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
            }

            // 2. Soft inner dashed ring + slow rotating luminous constellation sweep
            drawCircle(
                color = theme.ringTrack.copy(alpha = 0.85f),
                radius = innerDashRadius,
                center = center,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()), 0f)
                )
            )
            drawArc(
                color = theme.accentBright.copy(alpha = 0.34f),
                startAngle = orbitAngle - 90f,
                sweepAngle = 42f,
                useCenter = false,
                topLeft = Offset(center.x - innerDashRadius, center.y - innerDashRadius),
                size = Size(innerDashRadius * 2f, innerDashRadius * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // 3. Main ring background + active Electric Blue progress arc + breathing tip orb
            drawCircle(
                color = theme.cardBackground.copy(alpha = if (theme.isDark) 0.62f else 0.90f),
                radius = mainRingRadius,
                center = center
            )
            drawCircle(
                color = theme.ringTrack,
                radius = mainRingRadius,
                center = center,
                style = Stroke(width = 4.5.dp.toPx())
            )
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(theme.accentPrimary, theme.accentBright, theme.accentPrimary),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - mainRingRadius, center.y - mainRingRadius),
                    size = Size(mainRingRadius * 2f, mainRingRadius * 2f),
                    style = Stroke(width = 6.2.dp.toPx(), cap = StrokeCap.Round)
                )
                val tipAngleRad = ((-90f + animatedProgress * 360f) * PI / 180.0)
                val tipX = center.x + (mainRingRadius * cos(tipAngleRad)).toFloat()
                val tipY = center.y + (mainRingRadius * sin(tipAngleRad)).toFloat()
                val orbGlowRadius = (6.5f + 3.0f * breathPulse).dp.toPx()
                drawCircle(
                    color = theme.accentBright.copy(alpha = 0.24f + 0.22f * breathPulse),
                    radius = orbGlowRadius,
                    center = Offset(tipX, tipY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.1.dp.toPx(),
                    center = Offset(tipX, tipY)
                )
            }
        }

        // Center Typography & Pill
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size((32f + 6f * breathPulse).dp)
                        .clip(CircleShape)
                        .background(theme.accentPrimary.copy(alpha = 0.16f - 0.08f * breathPulse))
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(theme.accentPrimary, theme.accentBright))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = centerIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedMetricValue(
                text = heroValue,
                color = theme.textPrimary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 35.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(7.dp))
            LuxuryBadgePill(
                text = statusLabel,
                containerColor = statusColor.copy(alpha = if (theme.isDark) 0.22f else 0.14f),
                contentColor = statusColor
            )
        }
    }
}

/**
 * Screen 4 Signature Hero Gauge:
 * 180° Aviator Runway Horizon dial comparing predicted data runway against remaining billing cycle days.
 */
@Composable
fun ForecastHorizonGauge(
    runwayFraction: Float,
    heroValue: String,
    subtitle: String,
    statusLabel: String,
    statusColor: Color,
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val animatedRunway by animateFloatAsState(
        targetValue = runwayFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "horizon_runway_progress"
    )
    val horizonTransition = rememberInfiniteTransition(label = "horizon_breath")
    val horizonBreath by horizonTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "horizon_glow"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.size(width = 290.dp, height = 188.dp)) {
                val center = Offset(size.width / 2f, size.height * 0.86f)
                val arcR = (size.width * 0.43f).coerceAtMost(size.height * 0.78f)
                val tickR = arcR + 13.dp.toPx()
                val arcTopLeft = Offset(center.x - arcR, center.y - arcR)
                val arcSize = Size(arcR * 2f, arcR * 2f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            statusColor.copy(alpha = (if (theme.isDark) 0.22f else 0.14f) * horizonBreath),
                            theme.accentPrimary.copy(alpha = 0.06f * horizonBreath),
                            Color.Transparent
                        ),
                        center = center,
                        radius = arcR * 1.35f
                    ),
                    radius = arcR * 1.35f,
                    center = center
                )

                val ticks = 32
                for (i in 0..ticks) {
                    val t = i.toFloat() / ticks.toFloat()
                    val deg = 180f + 180f * t
                    val rad = deg * PI / 180.0
                    val isMajor = (i % 8 == 0)
                    val len = if (isMajor) 7.dp.toPx() else 3.5.dp.toPx()
                    val isLit = t <= animatedRunway
                    val c = if (isLit) {
                        statusColor.copy(alpha = if (isMajor) 0.90f else 0.55f)
                    } else {
                        theme.textTertiary.copy(alpha = if (isMajor) 0.35f else 0.20f)
                    }
                    drawLine(
                        color = c,
                        start = Offset(center.x + ((tickR - len) * cos(rad)).toFloat(), center.y + ((tickR - len) * sin(rad)).toFloat()),
                        end = Offset(center.x + (tickR * cos(rad)).toFloat(), center.y + (tickR * sin(rad)).toFloat()),
                        strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawArc(
                    color = if (theme.isDark) Color(0xFF1A2540) else theme.wellBackground,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                )

                if (animatedRunway > 0.005f) {
                    val sweep = 180f * animatedRunway
                    drawArc(
                        color = statusColor.copy(alpha = 0.16f + 0.08f * horizonBreath),
                        startAngle = 180f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(theme.accentPrimary, statusColor)
                        ),
                        startAngle = 180f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val tipRad = ((180f + sweep) * PI / 180.0)
                    val tipX = center.x + (arcR * cos(tipRad)).toFloat()
                    val tipY = center.y + (arcR * sin(tipRad)).toFloat()
                    drawCircle(
                        color = statusColor.copy(alpha = 0.28f + 0.16f * horizonBreath),
                        radius = (9f + 2f * horizonBreath).dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                    drawCircle(
                        color = statusColor,
                        radius = 5.2.dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.6.dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                }

                drawLine(
                    color = theme.dividerColor,
                    start = Offset(center.x - arcR - 10.dp.toPx(), center.y + 8.dp.toPx()),
                    end = Offset(center.x + arcR + 10.dp.toPx(), center.y + 8.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 26.dp, start = 32.dp, end = 32.dp)
            ) {
                LuxuryBadgePill(
                    text = statusLabel,
                    containerColor = statusColor.copy(alpha = if (theme.isDark) 0.22f else 0.14f),
                    contentColor = statusColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                AnimatedMetricValue(
                    text = heroValue,
                    color = theme.textPrimary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.ExtraBold
                )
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
            modifier = Modifier
                .width(268.dp)
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = startLabel,
                color = theme.textTertiary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = endLabel,
                color = theme.textTertiary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
