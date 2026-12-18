package com.example.ui.liquidglass

import androidx.compose.runtime.Immutable

/**
 * Directional lighting style for perimeter glass highlights.
 */
@Immutable
sealed interface HighlightStyle {
    @Immutable
    data class Ambient(
        val angle: Float = 45f,
        val falloff: Float = 1.0f
    ) : HighlightStyle

    @Immutable
    data object Plain : HighlightStyle
}
