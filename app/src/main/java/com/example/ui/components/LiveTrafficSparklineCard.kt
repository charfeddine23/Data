package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.FormatUtils
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.roundToInt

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
