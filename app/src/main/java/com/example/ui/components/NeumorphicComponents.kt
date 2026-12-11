package com.example.ui.components

import android.graphics.Paint as NativePaint
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * GPU-accelerated tactile spring physics modifier for cards, pills, and interactive surfaces.
 * Uses [graphicsLayer] scaling driven by [animateFloatAsState] + spring damping so 60/120fps
 * touch interactions never trigger relayout or recomposition.
 */
fun Modifier.tactileSpringPress(
    pressedScale: Float = 0.965f,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tactile_spring_press"
    )
    val base = this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
    if (onClick != null) {
        base.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        base
    }
}

/**
 * Modifier that renders modern Neumorphic (Soft UI) dual shadows via [drawBehind]:
 * - A soft lighter highlight shadow on top-left (-offset, -offset)
 * - A deep ambient dark shadow on bottom-right (+offset, +offset)
 * When [surfaceColor] is specified (e.g. `#EEF2F6` in the Neumorphism theme), it renders smooth
 * blurred shadow layers using native `setShadowLayer`; when [isPressed] is true, it renders an
 * indented pressed-in well.
 */
fun Modifier.neumorphicDepth(
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    lightColor: Color = Color(0x384E699A),
    darkColor: Color = Color(0xE603050B),
    offsetDp: Dp = 4.dp,
    isPressed: Boolean = false,
    surfaceColor: Color = Color.Unspecified,
    blurDp: Dp = 10.dp
): Modifier = this.drawBehind {
    val cornerRadius = shape.topStart.toPx(size, this)
    val offset = offsetDp.toPx()
    val blurPx = blurDp.toPx().coerceAtLeast(1f)

    if (!isPressed) {
        if (surfaceColor != Color.Unspecified && surfaceColor.alpha >= 0.9f) {
            drawIntoCanvas { canvas ->
                val nativeCanvas = canvas.nativeCanvas
                val lightPaint = NativePaint().apply {
                    isAntiAlias = true
                    color = surfaceColor.toArgb()
                    setShadowLayer(blurPx, -offset, -offset, lightColor.toArgb())
                }
                val darkPaint = NativePaint().apply {
                    isAntiAlias = true
                    color = surfaceColor.toArgb()
                    setShadowLayer(blurPx, offset, offset, darkColor.toArgb())
                }
                nativeCanvas.drawRoundRect(
                    0f, 0f, size.width, size.height,
                    cornerRadius, cornerRadius,
                    darkPaint
                )
                nativeCanvas.drawRoundRect(
                    0f, 0f, size.width, size.height,
                    cornerRadius, cornerRadius,
                    lightPaint
                )
            }
        } else {
            drawRoundRect(
                color = lightColor,
                topLeft = Offset(-offset, -offset),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )
            drawRoundRect(
                color = darkColor,
                topLeft = Offset(offset, offset),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )
        }
    } else {
        drawRoundRect(
            color = darkColor.copy(alpha = if (surfaceColor != Color.Unspecified) 0.55f else 0.7f),
            topLeft = Offset(-1.5f, -1.5f),
            size = Size(size.width + 3f, size.height + 3f),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )
        drawRoundRect(
            color = lightColor.copy(alpha = 0.65f),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

