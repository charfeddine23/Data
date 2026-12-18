package com.example.ui.liquidglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Specular edge highlight specification:
 * - width: 0.5.dp
 * - blurRadius: 0.25.dp (width / 2)
 * - color: #FFFFFF @ 0.50 (with frame alpha = 1.0)
 * - blendMode: BlendMode.Plus
 * - angle: 45°
 * - falloff: 1.0
 */
@Immutable
data class Highlight(
    val width: Dp = 0.5.dp,
    val blurRadius: Dp = 0.25.dp,
    val color: Color = Color(0xFFFFFFFF).copy(alpha = 0.50f),
    val frameAlpha: Float = 1.0f,
    val blendMode: BlendMode = BlendMode.Plus,
    val style: HighlightStyle = HighlightStyle.Ambient(
        angle = 45f,
        falloff = 1.0f
    )
) {
    companion object {
        val Default = Highlight(
            width = 0.5.dp,
            blurRadius = 0.25.dp,
            color = Color(0xFFFFFFFF).copy(alpha = 0.50f),
            frameAlpha = 1.0f,
            blendMode = BlendMode.Plus,
            style = HighlightStyle.Ambient(
                angle = 45f,
                falloff = 1.0f
            )
        )
    }
}
