package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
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
import androidx.compose.ui.graphics.vector.ImageVector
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

    Box(
        modifier = modifier.size(236.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerDotRadius = size.minDimension * 0.455f
            val mainRingRadius = size.minDimension * 0.375f
            val innerDashRadius = size.minDimension * 0.325f

            // 1. Outer orbit of 40 crisp circular dots
            val totalDots = 40
            val litDots = (totalDots * animatedProgress).roundToInt()
            for (i in 0 until totalDots) {
                val angleRad = ((-90.0 + i * (360.0 / totalDots)) * PI / 180.0)
                val x = center.x + (outerDotRadius * cos(angleRad)).toFloat()
                val y = center.y + (outerDotRadius * sin(angleRad)).toFloat()
                val isLit = i < litDots
                val dotColor = if (isLit) theme.accentPrimary.copy(alpha = 0.72f) else theme.ringDotLit.copy(alpha = 0.25f)
                val dotRadius = if (i % 10 == 0) 3.4.dp.toPx() else 2.4.dp.toPx()
                drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
            }

            // 2. Soft inner dashed ring
            drawCircle(
                color = theme.ringTrack.copy(alpha = 0.85f),
                radius = innerDashRadius,
                center = center,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()), 0f)
                )
            )

            // 3. Main ring background + active Electric Blue progress arc
            drawCircle(
                color = theme.cardBackground.copy(alpha = if (theme.isDark) 0.5f else 0.82f),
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
                    style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Center Typography & Pill
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(theme.accentPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = centerIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = heroValue,
                color = theme.textPrimary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                maxLines = 1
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
 * 16-segment 220° arch radial gauge with inner fine dotted arc, usage percentage,
 * huge formatted GB metric, and allocation subtitle.
 */
@Composable
fun SegmentedArchGauge(
    usageFraction: Float,
    topCaption: String,
    centerValue: String,
    bottomCaption: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalLuxuryTheme.current
    val animatedFraction by animateFloatAsState(
        targetValue = usageFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "arch_gauge_progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(240.dp)) {
            val center = Offset(size.width / 2f, size.height * 0.58f)
            val totalSegments = 16
            val startAngle = 158f
            val totalSweep = 224f
            val segmentPitch = totalSweep / totalSegments
            val segmentSweep = segmentPitch * 0.72f
            val outerR = size.minDimension * 0.43f
            val innerR = size.minDimension * 0.305f
            val litCount = (totalSegments * animatedFraction).roundToInt()

            // 16 thick capsule-like arc segments
            for (i in 0 until totalSegments) {
                val segStart = startAngle + i * segmentPitch
                val isLit = i < litCount
                val segColor = if (isLit) {
                    if (i % 2 == 0) theme.accentPrimary else theme.accentBright
                } else {
                    if (theme.isDark) theme.wellBackground else Color.White.copy(alpha = 0.85f)
                }

                drawArc(
                    color = segColor,
                    startAngle = segStart,
                    sweepAngle = segmentSweep,
                    useCenter = false,
                    topLeft = Offset(center.x - outerR, center.y - outerR),
                    size = Size(outerR * 2f, outerR * 2f),
                    style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Butt)
                )
            }

            // Subtle inner dotted guide arc
            val dotSteps = 22
            for (i in 0..dotSteps) {
                val deg = startAngle + (totalSweep * i / dotSteps)
                val rad = deg * PI / 180.0
                val x = center.x + (innerR * cos(rad)).toFloat()
                val y = center.y + (innerR * sin(rad)).toFloat()
                drawCircle(
                    color = theme.accentPrimary.copy(alpha = 0.45f),
                    radius = 1.8.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 42.dp)
        ) {
            Text(
                text = topCaption,
                color = theme.accentPrimary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = centerValue,
                color = theme.textPrimary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                maxLines = 1
            )
            Text(
                text = bottomCaption,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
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
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = null,
                tint = theme.textTertiary,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.width(86.dp)) {
                Text(
                    text = headlineValue,
                    color = theme.textPrimary,
                    fontFamily = HyperMonoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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

                val normPrimary = when {
                    primarySeries.isEmpty() -> List(6) { 0f }
                    primarySeries.size == 1 -> listOf(primarySeries[0], primarySeries[0])
                    else -> primarySeries
                }
                val normSecondary = when {
                    secondarySeries.isEmpty() -> List(6) { 0f }
                    secondarySeries.size == 1 -> listOf(secondarySeries[0], secondarySeries[0])
                    else -> secondarySeries
                }
                val maxVal = (normPrimary + normSecondary).maxOrNull()?.coerceAtLeast(0.05f) ?: 1f

                fun drawCurve(points: List<Float>, lineColor: Color) {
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
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                drawCurve(normSecondary, theme.chartSecondary)
                drawCurve(normPrimary, theme.accentPrimary)

                // Highlight marker near right end only when primary series has actual usage
                if (normPrimary.size >= 2 && normPrimary.any { it > 0f }) {
                    val idx = (normPrimary.size - 2).coerceAtLeast(0)
                    val stepX = w / (normPrimary.size - 1).coerceAtLeast(1)
                    val x = idx * stepX
                    val norm = (normPrimary[idx] / maxVal).coerceIn(0.04f, 0.92f)
                    val y = h - norm * h * 0.82f - h * 0.08f
                    drawLine(
                        color = theme.accentPrimary.copy(alpha = 0.35f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    drawCircle(color = theme.cardBackground, radius = 4.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = theme.accentPrimary, radius = 2.6.dp.toPx(), center = Offset(x, y))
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
                text = cardTitle,
                color = theme.textSecondary,
                fontFamily = HyperDisplayFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = null,
                tint = theme.textTertiary,
                modifier = Modifier.size(16.dp)
            )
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
                    Text(
                        text = primarySpeed,
                        color = theme.textPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = secondaryStat1Value,
                        color = theme.statusSafe,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$secondaryStat2Label: ",
                        color = theme.textSecondary,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = secondaryStat2Value,
                        color = theme.accentPrimary,
                        fontFamily = HyperMonoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val points = when {
            samples.size >= 2 -> samples
            samples.size == 1 -> listOf(samples[0], samples[0])
            else -> List(6) { 0f }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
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
                        theme.chartSparkline.copy(alpha = 0.28f),
                        theme.chartSparkline.copy(alpha = 0.01f)
                    )
                )
            )
            drawPath(
                path = linePath,
                color = theme.chartSparkline,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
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
