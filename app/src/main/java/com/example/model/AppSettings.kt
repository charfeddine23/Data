package com.example.model

import android.os.Build

/**
 * LiquidGlass & Motion configuration model.
 *
 * System Requirements:
 * - Android 12+ (API 31 / RenderEffect) for real-time glass blur & vibrancy
 * - Android 13+ (API 33 / AGSL RuntimeShader) for lens refraction, chromatic aberration & directional highlight
 */
data class AppSettings(
    val liquidGlass: Boolean = false,
    val glassPerformance: Boolean = false,
    val progressiveBlur: Boolean = false,
    val reduceDynamicBlur: Boolean = false,
    val reduceAnimation: Boolean = false
) {
    companion object {
        val Default = AppSettings()

        /** Android 12+ (API 31+) supports RenderEffect blur & saturation */
        val isBlurSupported: Boolean
            get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        /** Android 13+ (API 33+) supports AGSL RuntimeShader for lens refraction & directional lighting */
        val isLensShaderSupported: Boolean
            get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }
}
