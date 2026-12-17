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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.FormatUtils
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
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

                // 1. Deep atmospheric breathing halo behind the chronograph dial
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

                // 2. Sculpted glass/velvet dial plate & brushed metallic outer bezel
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

                // 3. 48 Precision Watchmaker Ticks along the 270° chronograph bezel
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

                // 4. Recessed chronograph channel + backlit luminous sweep arc (rotated for seamless sweepGradient)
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
                        // Soft OLED bloom behind lit arc
                        drawArc(
                            color = theme.accentPrimary.copy(alpha = 0.14f + 0.08f * archBreath),
                            startAngle = 0f,
                            sweepAngle = activeSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = 19.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Jewel sweep gradient arc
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

                    // Precision glowing tip orb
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

                // 5. Inner hairline orbit ring + Mobile vs Wi-Fi upper balance crown arc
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

            // Center Jewel Typography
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

            // Bottom Chronograph Opening: Live Dual-Interface Telemetry Chips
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

/**
 * Screen 2 Middle Card:
 * Crisp White Dual-Series Performance Grid Chart (Mobile Data in Electric Blue vs Wi-Fi in Amber)
 * with square gridlines, crosshair line, and bottom square-dot legend.
 */
@Composable
fun DualSeriesGridChartCard(
    title: String,
    headlineValue: String,
    headlineUnit: String,
    primarySeries: List<Float>,
    secondarySeries: List<Float>,
    primaryLabel: String,
    secondaryLabel: String,
    periodLabel: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current

    val normPrimary = remember(primarySeries) {
        when {
            primarySeries.isEmpty() -> List(6) { 0f }
            primarySeries.size == 1 -> listOf(primarySeries[0], primarySeries[0])
            else -> primarySeries
        }
    }
    val normSecondary = remember(secondarySeries) {
        when {
            secondarySeries.isEmpty() -> List(6) { 0f }
            secondarySeries.size == 1 -> listOf(secondarySeries[0], secondarySeries[0])
            else -> secondarySeries
        }
    }
    val pointCount = normPrimary.size.coerceAtLeast(2)
    var scrubbedIndex by remember(normPrimary, normSecondary) { mutableStateOf<Int?>(null) }
    var canvasWidthPx by remember { mutableFloatStateOf(1f) }
    val haptics = rememberAppHaptics()

    LaunchedEffect(scrubbedIndex) {
        if (scrubbedIndex != null) {
            haptics.performSegmentSwitch()
        }
    }

    LuxuryCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            val activeIdx = scrubbedIndex
            if (activeIdx != null && activeIdx in normPrimary.indices) {
                val pVal = normPrimary.getOrElse(activeIdx) { 0f }
                val sVal = normSecondary.getOrElse(activeIdx) { 0f }
                LuxuryBadgePill(
                    text = "${FormatUtils.formatDecimal(pVal, 1)} / ${FormatUtils.formatDecimal(sVal, 1)} MB",
                    containerColor = theme.accentSoftPill,
                    contentColor = theme.accentPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = theme.textTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.width(86.dp)) {
                AnimatedMetricValue(
                    text = headlineValue,
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = headlineUnit,
                    color = theme.textSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(104.dp)
                    .onSizeChanged { canvasWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(pointCount) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / canvasWidthPx).coerceIn(0f, 1f)
                            val idx = (frac * (pointCount - 1)).roundToInt().coerceIn(0, pointCount - 1)
                            scrubbedIndex = if (scrubbedIndex == idx) null else idx
                        }
                    }
                    .pointerInput(pointCount) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val frac = (offset.x / canvasWidthPx).coerceIn(0f, 1f)
                                scrubbedIndex = (frac * (pointCount - 1)).roundToInt().coerceIn(0, pointCount - 1)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val frac = (change.position.x / canvasWidthPx).coerceIn(0f, 1f)
                                scrubbedIndex = (frac * (pointCount - 1)).roundToInt().coerceIn(0, pointCount - 1)
                            },
                            onDragEnd = { scrubbedIndex = null },
                            onDragCancel = { scrubbedIndex = null }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                val rows = 6
                val cols = 14

                // Crisp subtle gridlines
                for (r in 0..rows) {
                    val y = h * r / rows
                    drawLine(
                        color = theme.dividerColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                for (c in 0..cols) {
                    val x = w * c / cols
                    drawLine(
                        color = theme.dividerColor,
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val maxVal = (normPrimary + normSecondary).maxOrNull()?.coerceAtLeast(0.05f) ?: 1f

                fun drawCurve(points: List<Float>, lineColor: Color, fillAlpha: Float) {
                    if (points.size < 2) return
                    val path = Path()
                    val stepX = w / (points.size - 1).coerceAtLeast(1)
                    val coords = points.mapIndexed { idx, v ->
                        val norm = (v / maxVal).coerceIn(0.04f, 0.92f)
                        Offset(idx * stepX, h - norm * h * 0.82f - h * 0.08f)
                    }
                    path.moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val midX = (coords[i].x + coords[i + 1].x) / 2f
                        path.cubicTo(
                            midX, coords[i].y,
                            midX, coords[i + 1].y,
                            coords[i + 1].x, coords[i + 1].y
                        )
                    }
                    val areaPath = Path().apply {
                        addPath(path)
                        lineTo(coords.last().x, h)
                        lineTo(coords.first().x, h)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = fillAlpha), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                drawCurve(normSecondary, theme.chartSecondary, fillAlpha = 0.11f)
                drawCurve(normPrimary, theme.accentPrimary, fillAlpha = 0.16f)

                val markerIdx = scrubbedIndex ?: if (normPrimary.any { it > 0f }) (normPrimary.size - 2).coerceAtLeast(0) else null
                if (markerIdx != null && markerIdx in normPrimary.indices) {
                    val stepX = w / (normPrimary.size - 1).coerceAtLeast(1)
                    val x = markerIdx * stepX
                    val pNorm = (normPrimary[markerIdx] / maxVal).coerceIn(0.04f, 0.92f)
                    val pY = h - pNorm * h * 0.82f - h * 0.08f
                    drawLine(
                        color = theme.accentPrimary.copy(alpha = if (scrubbedIndex != null) 0.55f else 0.35f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    if (scrubbedIndex != null && markerIdx in normSecondary.indices) {
                        val sNorm = (normSecondary[markerIdx] / maxVal).coerceIn(0.04f, 0.92f)
                        val sY = h - sNorm * h * 0.82f - h * 0.08f
                        drawCircle(color = theme.chartSecondary.copy(alpha = 0.25f), radius = 6.5.dp.toPx(), center = Offset(x, sY))
                        drawCircle(color = theme.cardBackground, radius = 4.2.dp.toPx(), center = Offset(x, sY))
                        drawCircle(color = theme.chartSecondary, radius = 2.8.dp.toPx(), center = Offset(x, sY))
                    }
                    drawCircle(color = theme.accentPrimary.copy(alpha = 0.24f), radius = 7.dp.toPx(), center = Offset(x, pY))
                    drawCircle(color = theme.cardBackground, radius = 4.5.dp.toPx(), center = Offset(x, pY))
                    drawCircle(color = theme.accentPrimary, radius = 2.8.dp.toPx(), center = Offset(x, pY))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(theme.accentPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = primaryLabel,
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(theme.chartSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = secondaryLabel,
                        color = theme.textPrimary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Text(
                text = periodLabel,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Screen 3 Middle Card:
 * Network Traffic Area Sparkline Card with Violet-Indigo curve, soft gradient fill,
 * primary speed readout, dual mini stats, and time ticks (-60s .. Now).
 */
@Composable
fun LiveTrafficSparklineCard(
    cardTitle: String,
    trafficHeading: String,
    primarySpeed: String,
    secondaryStat1Label: String,
    secondaryStat1Value: String,
    secondaryStat2Label: String,
    secondaryStat2Value: String,
    samples: List<Float>,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val isArabic = (appLanguage == AppLanguage.ARABIC)
    val points = remember(samples) {
        when {
            samples.size >= 2 -> samples
            samples.size == 1 -> listOf(samples[0], samples[0])
            else -> List(6) { 0f }
        }
    }
    var scrubbedIndex by remember { mutableStateOf<Int?>(null) }
    var sparkWidthPx by remember { mutableFloatStateOf(1f) }
    val haptics = rememberAppHaptics()
    LaunchedEffect(scrubbedIndex) {
        if (scrubbedIndex != null) {
            haptics.performSegmentSwitch()
        }
    }
    val isLive = (samples.lastOrNull() ?: 0f) > 0.001f
    val sparkTransition = rememberInfiniteTransition(label = "sparkline_live_beacon")
    val beaconPulse by sparkTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beacon_pulse"
    )

    LuxuryCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LivePulseDot(
                    color = if (isLive) theme.statusSafe else theme.textTertiary,
                    isActive = isLive,
                    size = 7.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = cardTitle,
                    color = theme.textSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            val activeIdx = scrubbedIndex
            if (activeIdx != null && activeIdx in points.indices) {
                val sampleBps = points[activeIdx] * 1_000_000.0
                LuxuryBadgePill(
                    text = FormatUtils.formatSpeed(sampleBps),
                    containerColor = theme.chartSparkline.copy(alpha = if (theme.isDark) 0.24f else 0.14f),
                    contentColor = theme.chartSparkline
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = theme.textTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trafficHeading,
                    color = theme.textSecondary,
                    fontFamily = HyperDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = theme.statusSafe,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    AnimatedMetricValue(
                        text = primarySpeed,
                        color = theme.textPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$secondaryStat1Label: ",
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = secondaryStat1Value,
                        color = theme.statusSafe,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$secondaryStat2Label: ",
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = secondaryStat2Value,
                        color = theme.accentPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .onSizeChanged { sparkWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(points.size) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / sparkWidthPx).coerceIn(0f, 1f)
                        val idx = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.size - 1)
                        scrubbedIndex = if (scrubbedIndex == idx) null else idx
                    }
                }
                .pointerInput(points.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val frac = (offset.x / sparkWidthPx).coerceIn(0f, 1f)
                            scrubbedIndex = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.size - 1)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.x / sparkWidthPx).coerceIn(0f, 1f)
                            scrubbedIndex = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.size - 1)
                        },
                        onDragEnd = { scrubbedIndex = null },
                        onDragCancel = { scrubbedIndex = null }
                    )
                }
        ) {
            val w = size.width
            val h = size.height
            val maxVal = (points.maxOrNull() ?: 0.02f).coerceAtLeast(0.02f)
            val stepX = w / (points.size - 1).coerceAtLeast(1)

            val coords = points.mapIndexed { i, v ->
                val norm = (v / maxVal).coerceIn(0.04f, 0.94f)
                Offset(i * stepX, h - norm * h * 0.85f - h * 0.06f)
            }

            val linePath = Path()
            linePath.moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val midX = (coords[i].x + coords[i + 1].x) / 2f
                linePath.cubicTo(
                    midX, coords[i].y,
                    midX, coords[i + 1].y,
                    coords[i + 1].x, coords[i + 1].y
                )
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        theme.chartSparkline.copy(alpha = 0.32f),
                        theme.chartSparkline.copy(alpha = 0.01f)
                    )
                )
            )
            // Subtle average reference dashed line
            val avgVal = points.average().toFloat()
            val avgNorm = (avgVal / maxVal).coerceIn(0.04f, 0.94f)
            val avgY = h - avgNorm * h * 0.85f - h * 0.06f
            drawLine(
                color = theme.chartSparkline.copy(alpha = 0.25f),
                start = Offset(0f, avgY),
                end = Offset(w, avgY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
            )

            drawPath(
                path = linePath,
                color = theme.chartSparkline,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Breathing live endpoint beacon on the latest ("Now") sample
            if (isLive && scrubbedIndex == null && coords.isNotEmpty()) {
                val nowPt = coords.last()
                drawCircle(
                    color = theme.chartSparkline.copy(alpha = (1f - beaconPulse) * 0.42f),
                    radius = (4f + 7f * beaconPulse).dp.toPx(),
                    center = nowPt
                )
                drawCircle(color = theme.cardBackground, radius = 4.2.dp.toPx(), center = nowPt)
                drawCircle(color = theme.chartSparkline, radius = 2.7.dp.toPx(), center = nowPt)
            }

            val activeIdx = scrubbedIndex
            if (activeIdx != null && activeIdx in coords.indices) {
                val pt = coords[activeIdx]
                drawLine(
                    color = theme.chartSparkline.copy(alpha = 0.55f),
                    start = Offset(pt.x, 0f),
                    end = Offset(pt.x, h),
                    strokeWidth = 1.4.dp.toPx()
                )
                drawCircle(color = theme.chartSparkline.copy(alpha = 0.28f), radius = 7.5.dp.toPx(), center = pt)
                drawCircle(color = theme.cardBackground, radius = 4.2.dp.toPx(), center = pt)
                drawCircle(color = theme.chartSparkline, radius = 2.8.dp.toPx(), center = pt)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val ticks = if (isArabic) {
            listOf("-60ث", "-45ث", "-30ث", "-15ث", "الآن")
        } else {
            listOf("-60s", "-45s", "-30s", "-15s", "Now")
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ticks.forEach { tick ->
                    Text(
                        text = tick,
                        color = theme.textSecondary,
                        fontFamily = HyperDisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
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

                // Soft horizon aurora glow behind semi-circle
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

                // 32 precision horizon ticks (180° -> 360°)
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

                // Recessed track
                drawArc(
                    color = if (theme.isDark) Color(0xFF1A2540) else theme.wellBackground,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                )

                // Active lit sweep + horizon glow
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

                // Hairline baseline horizon rule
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

