package com.example.ui.liquidglass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppSettings
import kotlin.math.abs
import kotlin.math.exp

/**
 * Exact spring physics, handover timing, squash & stretch, and lifted lens parameters
 * for the floating navigation pill.
 */
object GlassSelectionPill {
    val PILL_GROW_HEIGHT = 9.dp

    // Lifted Capsule Lens
    val PILL_LENS_HEIGHT = 12.dp // glassPresence
    val PILL_LENS_AMOUNT = 14.dp // material
    const val PILL_CHROMATIC_ABERRATION = true

    val PILL_SHADOW = GlassShadow.Pill // radius = 12.dp, offset = (0, 2).dp, #000000 @ 0.30

    // Spring Physics
    const val TRAVEL_STIFFNESS = 280.0f
    const val TRAVEL_DAMPING = 31.4f

    const val LIFT_STIFFNESS = 250.0f
    const val LIFT_DAMPING_X = 19.0f
    const val LIFT_DAMPING_Y = 22.1f

    const val MATERIAL_STIFFNESS = 1000.0f
    const val MATERIAL_DAMPING = 63.3f

    const val HANDOVER_START = 0.92f
    const val HANDOVER_TAU = 0.09f
    const val GLASS_RETURN_TAU = 0.05f
    const val FOLLOW_TAU = 0.05f
    const val SIGN_TAU = 0.25f

    // Squash & Stretch
    const val SAMPLE_WINDOW = 0.3f // seconds
    const val SENSITIVITY = 0.00007f
    const val MAX_DEFORMATION = 0.12f // ±12%
    const val RESPONSE_TIME = 0.18f // seconds

    const val STRETCH = 0.16f
    const val SQUASH = 0.5f

    val LiftedLens = Lens(
        refractionHeight = PILL_LENS_HEIGHT,
        refractionAmount = PILL_LENS_AMOUNT,
        depthEffect = true,
        chromaticAberration = PILL_CHROMATIC_ABERRATION
    )
}

@Immutable
data class PillPhysicsState(
    val centerX: Float = 0f,
    val velocityX: Float = 0f,
    val liftX: Float = 0f,
    val liftVelX: Float = 0f,
    val liftY: Float = 0f,
    val liftVelY: Float = 0f,
    val glassPresence: Float = 0f,
    val materialFactor: Float = 0f,
    val followCenterX: Float = 0f,
    val directionSign: Float = 1f,
    val smoothedDeformation: Float = 0f,
    val recentVelocitySum: Float = 0f,
    val settled: Boolean = true
)

internal fun stepSpring(
    position: Float,
    velocity: Float,
    target: Float,
    stiffness: Float,
    damping: Float,
    dtSec: Float
): Pair<Float, Float> {
    val accel = stiffness * (target - position) - damping * velocity
    val nextVel = velocity + accel * dtSec
    val nextPos = position + nextVel * dtSec
    return nextPos to nextVel
}

internal fun stepTau(current: Float, target: Float, tau: Float, dtSec: Float): Float {
    if (tau <= 0.0001f) return target
    val alpha = 1f - exp(-dtSec / tau)
    return current + (target - current) * alpha
}

internal fun computePillDeformation(
    velocityPxPerSec: Float,
    baseStretch: Float = GlassSelectionPill.STRETCH,
    baseSquash: Float = GlassSelectionPill.SQUASH
): Float {
    val raw = abs(velocityPxPerSec) * GlassSelectionPill.SENSITIVITY * (1f + baseStretch - 0.16f)
    return raw.coerceIn(0f, GlassSelectionPill.MAX_DEFORMATION)
}

@androidx.compose.runtime.Composable
fun GlassSelectionPillView(
    cornerRadius: Dp,
    isDark: Boolean,
    appSettings: AppSettings,
    glassPresence: Float,
    materialFactor: Float,
    scaleX: Float,
    scaleY: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val indicatorColor = LiquidGlass.glassIndicatorColor(isDark)
    val liftBlend = glassPresence.coerceIn(0f, 1f)
    val materialBlend = materialFactor.coerceIn(0f, 1f)

    // When lifted during travel/drag, transition toward clear glass lens + lifted shadow
    val pillTintColor = indicatorColor.copy(
        alpha = (indicatorColor.alpha * (1f - 0.45f * liftBlend)).coerceIn(0.08f, 0.70f)
    )
    val dynamicLens = if (appSettings.liquidGlass && !appSettings.glassPerformance && liftBlend > 0.05f) {
        GlassSelectionPill.LiftedLens.copy(
            refractionHeight = GlassSelectionPill.PILL_LENS_HEIGHT * liftBlend,
            refractionAmount = GlassSelectionPill.PILL_LENS_AMOUNT * (0.4f + 0.6f * materialBlend)
        )
    } else {
        null
    }

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
            }
            .drawGlassShadow(
                shadow = GlassSelectionPill.PILL_SHADOW,
                cornerRadius = cornerRadius,
                alphaMultiplier = (0.35f + 0.65f * liftBlend).coerceIn(0f, 1f)
            )
            .liquidGlassSurface(
                cornerRadius = cornerRadius,
                isDark = isDark,
                appSettings = appSettings,
                lens = dynamicLens,
                highlight = Highlight.Default.copy(
                    alphaMultiplierFallback = (0.45f + 0.55f * liftBlend)
                ),
                shadow = GlassShadow(radius = 0.dp, color = Color.Transparent),
                surfaceColorOverride = pillTintColor,
                glassPresence = liftBlend.coerceAtLeast(if (appSettings.liquidGlass) 0.35f else 0f),
                enableEdgeAndHighlight = true
            )
            .clip(shape)
            .background(Color.Transparent)
            .border(
                width = LiquidGlass.GLASS_EDGE_WIDTH,
                color = accentColor.copy(alpha = 0.16f + 0.18f * liftBlend),
                shape = shape
            )
    ) {
        Box(modifier = Modifier.fillMaxSize())
    }
}

private fun Highlight.copy(alphaMultiplierFallback: Float): Highlight =
    copy(frameAlpha = (frameAlpha * alphaMultiplierFallback).coerceIn(0f, 1f))
