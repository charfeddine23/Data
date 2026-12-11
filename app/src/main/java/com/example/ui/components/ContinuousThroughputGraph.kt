package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.FormatUtils
import com.example.ui.theme.HyperMonoFontFamily
import com.example.ui.theme.LocalLiquidGlass
import kotlin.math.sin

/**
 * Clean Pure-White Telecom Fintech Continuous Throughput Chart matching Screenshot 1 & 2:
 * - White 22dp card with subtle #E2E8F0 border
 * - Smooth Download (#0D47CC Royal Blue) & Upload (#06B6D4 Cyan) curves with subtle gradient fill
 * - Crisp horizontal gridlines + live node dots + bottom dot legend ("DOWNLOAD" / "UPLOAD")
 */
@Composable
fun ContinuousThroughputGraph(
    dataPoints: List<Float>,
    currentSpeedBps: Double,
    isOffline: Boolean,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    uploadDataPoints: List<Float> = emptyList(),
    currentUploadBps: Double = 0.0
) {
    val glassStyle = LocalLiquidGlass.current
    val downloadColor = glassStyle.accentPrimary
    val uploadColor = glassStyle.accentSecondary

    val targetDownloadColor = if (isOffline) glassStyle.textTertiary else downloadColor
    val animatedDownloadColor by animateColorAsState(
        targetValue = targetDownloadColor,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "graph_download_color"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "wave_motion")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_pill_pulse"
    )

    GlassContainer(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IosLiquidGlassIconBadge(
                        icon = if (isOffline) Icons.Default.WifiOff else Icons.Default.TrendingUp,
                        contentDescription = null,
                        size = 36.dp,
                        iconSize = 18.dp,
                        tintColor = animatedDownloadColor,
                        shape = CircleShape
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (appLanguage == AppLanguage.ARABIC) "تدفق البيانات المباشر" else "Live Throughput",
                            color = glassStyle.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isOffline) {
                                if (appLanguage == AppLanguage.ARABIC) "الشبكة غير متصلة" else "Network Offline"
                            } else {
                                if (appLanguage == AppLanguage.ARABIC) "قياس التحميل والرفع اللحظي" else "Real-time Download & Upload"
                            },
                            color = glassStyle.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Live Download Rate Pill with pulsing telemetry dot
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isOffline) telecomWellBackground(glassStyle)
                            else telecomSoftPillBackground(glassStyle, downloadColor)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isOffline) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(animatedDownloadColor.copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isOffline) {
                            if (appLanguage == AppLanguage.ARABIC) "متوقف" else "Offline"
                        } else {
                            "↓ ${FormatUtils.formatSpeed(currentSpeedBps)}"
                        },
                        fontFamily = HyperMonoFontFamily,
                        color = animatedDownloadColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clean Chart Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(telecomWellBackground(glassStyle))
                    .border(1.dp, telecomHairlineBorder(glassStyle), RoundedCornerShape(16.dp))
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                    // 3 subtle horizontal reference lines matching Screenshot 1
                    listOf(0.25f, 0.55f, 0.85f).forEach { fraction ->
                        val y = h * fraction
                        drawLine(
                            color = glassStyle.textTertiary.copy(alpha = 0.18f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 0.9.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    if (isOffline) {
                        val baselineY = h * 0.78f
                        drawLine(
                            color = glassStyle.textTertiary.copy(alpha = 0.45f),
                            start = Offset(0f, baselineY),
                            end = Offset(w, baselineY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    } else if (dataPoints.isNotEmpty()) {
                        val combinedMax = maxOf(
                            dataPoints.maxOrNull() ?: 1f,
                            uploadDataPoints.maxOrNull() ?: 0f,
                            1f
                        )

                        // Upload curve first (Cyan #06B6D4)
                        if (uploadDataPoints.size >= 2) {
                            val upStepX = w / (uploadDataPoints.size - 1).coerceAtLeast(1)
                            val upPoints = uploadDataPoints.mapIndexed { i, value ->
                                val x = i * upStepX
                                val norm = (value / combinedMax).coerceIn(0f, 1f)
                                val harmonic = sin((wavePhase * 1.1f + (i * 0.5f)).toDouble()).toFloat() * 1.5.dp.toPx()
                                val y = (h - (norm * (h * 0.74f)) - (h * 0.10f) + harmonic)
                                    .coerceIn(6.dp.toPx(), h - 6.dp.toPx())
                                Offset(x, y)
                            }
                            val upPath = Path().apply {
                                moveTo(upPoints.first().x, upPoints.first().y)
                                for (i in 0 until upPoints.size - 1) {
                                    val p0 = upPoints[i]
                                    val p1 = upPoints[i + 1]
                                    val cx = (p0.x + p1.x) / 2f
                                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                }
                            }
                            drawPath(
                                path = upPath,
                                color = uploadColor.copy(alpha = 0.20f),
                                style = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = upPath,
                                color = uploadColor,
                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val lastUp = upPoints.last()
                            drawCircle(
                                color = uploadColor,
                                radius = 3.5.dp.toPx(),
                                center = lastUp
                            )
                        }

                        // Download curve (theme accentPrimary)
                        val stepX = w / (dataPoints.size - 1).coerceAtLeast(1)
                        val points = dataPoints.mapIndexed { i, value ->
                            val x = i * stepX
                            val norm = (value / combinedMax).coerceIn(0f, 1f)
                            val harmonic = sin((wavePhase + (i * 0.45f)).toDouble()).toFloat() * 1.6.dp.toPx()
                            val y = (h - (norm * (h * 0.74f)) - (h * 0.10f) + harmonic)
                                .coerceIn(6.dp.toPx(), h - 6.dp.toPx())
                            Offset(x, y)
                        }

                        val wavePath = Path()
                        val fillPath = Path()
                        wavePath.moveTo(points.first().x, points.first().y)
                        fillPath.moveTo(points.first().x, h)
                        fillPath.lineTo(points.first().x, points.first().y)

                        for (i in 0 until points.size - 1) {
                            val p0 = points[i]
                            val p1 = points[i + 1]
                            val cx = (p0.x + p1.x) / 2f
                            wavePath.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                            fillPath.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                        }

                        fillPath.lineTo(w, h)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    animatedDownloadColor.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            )
                        )

                        // Ambient glow under download curve
                        drawPath(
                            path = wavePath,
                            color = animatedDownloadColor.copy(alpha = 0.20f),
                            style = Stroke(width = 7.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = wavePath,
                            color = animatedDownloadColor,
                            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Vertical highlight hairline & clean endpoint ring matching Screenshot 1
                        val lastPt = points.last()
                        drawLine(
                            color = animatedDownloadColor.copy(alpha = 0.28f),
                            start = Offset(lastPt.x, 4.dp.toPx()),
                            end = Offset(lastPt.x, h - 4.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawCircle(
                            color = animatedDownloadColor,
                            radius = 5.dp.toPx(),
                            center = lastPt
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.3.dp.toPx(),
                            center = lastPt
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Clean Legend Footer matching Screenshot 2 ("DOWNLOAD" #0D47CC / "UPLOAD" #06B6D4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(animatedDownloadColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.download(appLanguage).uppercase(),
                        color = glassStyle.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(uploadColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${AppStrings.upload(appLanguage).uppercase()} (${FormatUtils.formatSpeed(currentUploadBps)})",
                        color = glassStyle.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                }
            }
        }
    }
}
