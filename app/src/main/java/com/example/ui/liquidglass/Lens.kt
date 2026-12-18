package com.example.ui.liquidglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lens refraction parameters matching the exact LiquidGlass specification:
 * - LENS_HEIGHT = 0.5
 * - LENS_AMOUNT = 0.5
 * - LENS_MAX_DP = 48.dp
 * - Effective height = (0.5 * 48).dp * 0.33 = 24.dp * 0.33
 * - Effective amount = (0.5 * 48).dp * 0.33 = 24.dp * 0.33
 * - depthEffect = true
 * - chromaticAberration = true
 */
@Immutable
data class Lens(
    val refractionHeight: Dp = (LENS_HEIGHT * LENS_MAX_DP.value).dp,
    val refractionAmount: Dp = (LENS_AMOUNT * LENS_MAX_DP.value).dp,
    val depthEffect: Boolean = true,
    val chromaticAberration: Boolean = true
) {
    fun effectiveHeightPx(density: Density, resolutionScale: Float = LiquidGlass.GLASS_RESOLUTION_SCALE): Float {
        return with(density) { refractionHeight.toPx() * resolutionScale }
    }

    fun effectiveAmountPx(density: Density, resolutionScale: Float = LiquidGlass.GLASS_RESOLUTION_SCALE): Float {
        return with(density) { refractionAmount.toPx() * resolutionScale }
    }

    companion object {
        const val LENS_HEIGHT = 0.5f
        const val LENS_AMOUNT = 0.5f
        val LENS_MAX_DP = 48.dp

        /** Default bar lens: 24.dp height, 24.dp amount (scaled by 0.33 -> 24.dp * 0.33) */
        val Default = Lens(
            refractionHeight = (LENS_HEIGHT * LENS_MAX_DP.value).dp,
            refractionAmount = (LENS_AMOUNT * LENS_MAX_DP.value).dp,
            depthEffect = true,
            chromaticAberration = true
        )

        /** Lifted selection pill lens: LENS_HEIGHT = 12.dp, LENS_AMOUNT = 14.dp, chromaticAberration = true */
        val PillLifted = Lens(
            refractionHeight = 12.dp,
            refractionAmount = 14.dp,
            depthEffect = true,
            chromaticAberration = true
        )
    }
}
