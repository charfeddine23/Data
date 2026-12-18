package com.example.ui.liquidglass

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.AppSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Exact Progressive Blur parameters for the Top Bar region:
 * - BLUR_MAX: 24.dp
 * - FADE_RUN: 16.dp
 * - FOOT_FADE_START: 0.60f (60%)
 * - FOOT_FADE_STOPS: 8 EaseInOut stops
 * - inputScale: 0.33f (Fixed)
 * - noiseFactor: 0.0f
 * - tints: emptyList()
 */
object TopFadeBlur {
    val BLUR_MAX = 24.dp
    val FADE_RUN = 16.dp
    const val FOOT_FADE_START = 0.60f
    const val FOOT_FADE_STOPS = 8
    const val INPUT_SCALE = 0.33f
    const val NOISE_FACTOR = 0.0f
    val TINTS: List<Color> = emptyList()

    fun easeInOut(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        return (0.5f * (1f - cos(PI * clamped).toFloat())).coerceIn(0f, 1f)
    }

    /**
     * Generates the 8-stop EaseInOut progressive fade stops starting at FOOT_FADE_START (60%).
     */
    fun buildFootFadeStops(): Array<Pair<Float, Color>> {
        val list = mutableListOf<Pair<Float, Color>>()
        list.add(0.0f to Color.Black)
        for (i in 0 until FOOT_FADE_STOPS) {
            val linearT = i.toFloat() / (FOOT_FADE_STOPS - 1).coerceAtLeast(1)
            val stopPos = FOOT_FADE_START + (1.0f - FOOT_FADE_START) * linearT
            val alpha = 1.0f - easeInOut(linearT)
            list.add(stopPos to Color.Black.copy(alpha = alpha.coerceIn(0f, 1f)))
        }
        return list.toTypedArray()
    }
}

fun Modifier.topFadeBlur(
    appSettings: AppSettings,
    isDark: Boolean
): Modifier = composed {
    if (!appSettings.progressiveBlur || appSettings.reduceDynamicBlur) {
        return@composed this
    }

    val density = LocalDensity.current
    val backdropState = LocalLiquidBackdropState.current
    val blurLayer = rememberGraphicsLayer()
    var myRootOffset by remember { mutableStateOf(Offset.Zero) }

    val scale = TopFadeBlur.INPUT_SCALE
    val blurPx = with(density) { TopFadeBlur.BLUR_MAX.toPx() * scale }
    val stops = remember { TopFadeBlur.buildFootFadeStops() }
    val fallbackTint = if (isDark) {
        Color(0xFF121212).copy(alpha = 0.55f)
    } else {
        Color(0xFFFAFAFA).copy(alpha = 0.55f)
    }

    this
        .onGloballyPositioned { coords ->
            myRootOffset = coords.positionInRoot()
        }
        .graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            val w = size.width
            val h = size.height
            val backdropLayer = backdropState.backdropLayer

            if (w >= 2f && h >= 2f && backdropLayer != null && AppSettings.isBlurSupported) {
                val rootOffset = backdropState.rootOffsetProvider()
                val dx = -(myRootOffset.x - rootOffset.x)
                val dy = -(myRootOffset.y - rootOffset.y)
                val scaledW = (w * scale).roundToInt().coerceAtLeast(1)
                val scaledH = (h * scale).roundToInt().coerceAtLeast(1)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    blurLayer.renderEffect = try {
                        AndroidRenderEffect.createBlurEffect(
                            blurPx,
                            blurPx,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    } catch (_: Throwable) {
                        null
                    }
                }
                blurLayer.record(size = IntSize(scaledW, scaledH)) {
                    scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero) {
                        translate(left = dx, top = dy) {
                            drawLayer(backdropLayer)
                        }
                    }
                }

                scale(scaleX = 1f / scale, scaleY = 1f / scale, pivot = Offset.Zero) {
                    drawLayer(blurLayer)
                }

                // Tints are intentionally emptyList() when progressive blur runs pure blur,
                // or subtle edge tint on fallback
                TopFadeBlur.TINTS.forEach { tintColor ->
                    drawRect(color = tintColor)
                }

                // 8-stop EaseInOut progressive alpha mask starting at FOOT_FADE_START (0.60)
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = stops,
                        startY = 0f,
                        endY = h
                    ),
                    blendMode = BlendMode.DstIn
                )
            } else {
                // Soft fallback scrim fade when backdropLayer or API 31 is unavailable
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to fallbackTint,
                        TopFadeBlur.FOOT_FADE_START to fallbackTint.copy(alpha = fallbackTint.alpha * 0.6f),
                        1.0f to Color.Transparent
                    )
                )
            }

            drawContent()
        }
}
