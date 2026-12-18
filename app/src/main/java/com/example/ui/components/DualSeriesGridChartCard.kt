package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FormatUtils
import com.example.ui.theme.HyperDisplayFontFamily
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLuxuryTheme
import kotlin.math.roundToInt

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
