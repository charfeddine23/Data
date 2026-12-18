package com.example.ui.liquidglass

import android.graphics.BlurMaskFilter
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * Ambient drop shadow configuration for LiquidGlass bars & floating selection pills.
 * - Shadow.Default: radius = 24.dp, offset = (0.dp, 4.dp), color = #000000 @ 0.10
 * - PILL_SHADOW:    radius = 12.dp, offset = (0.dp, 2.dp), color = #000000 @ 0.30
 */
@Immutable
data class GlassShadow(
    val radius: Dp = 24.dp,
    val offset: DpOffset = DpOffset(0.dp, 4.dp),
    val color: Color = Color(0xFF000000).copy(alpha = 0.10f)
) {
    companion object {
        val Default = GlassShadow(
            radius = 24.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color(0xFF000000).copy(alpha = 0.10f)
        )

        val Pill = GlassShadow(
            radius = 12.dp,
            offset = DpOffset(0.dp, 2.dp),
            color = Color(0xFF000000).copy(alpha = 0.30f)
        )
    }
}

fun Modifier.drawGlassShadow(
    shadow: GlassShadow,
    cornerRadius: Dp,
    alphaMultiplier: Float = 1f
): Modifier = drawBehind {
    val effectiveAlpha = (shadow.color.alpha * alphaMultiplier).coerceIn(0f, 1f)
    if (effectiveAlpha <= 0.001f || shadow.radius <= 0.dp) return@drawBehind

    val radiusPx = shadow.radius.toPx().coerceAtLeast(1f)
    val offsetX = shadow.offset.x.toPx()
    val offsetY = shadow.offset.y.toPx()
    val cornerPx = cornerRadius.toPx().coerceAtMost(minOf(size.width, size.height) / 2f)

    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.isAntiAlias = true
        frameworkPaint.color = shadow.color.copy(alpha = effectiveAlpha).toArgb()
        try {
            frameworkPaint.maskFilter = BlurMaskFilter(radiusPx, BlurMaskFilter.Blur.NORMAL)
        } catch (_: Throwable) {
            // Safe fallback if BlurMaskFilter is unavailable in test environment
        }

        canvas.drawRoundRect(
            left = offsetX,
            top = offsetY,
            right = size.width + offsetX,
            bottom = size.height + offsetY,
            radiusX = cornerPx,
            radiusY = cornerPx,
            paint = paint
        )
    }
}
