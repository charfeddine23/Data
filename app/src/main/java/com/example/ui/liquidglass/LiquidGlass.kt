package com.example.ui.liquidglass

import android.graphics.BlurMaskFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.AppSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared live backdrop state recorded by the root screen container so floating bars
 * and top fade blurs can sample, blur, saturate, and refract scrolling content behind them.
 */
@Immutable
data class LiquidBackdropState(
    val backdropLayer: GraphicsLayer?,
    val rootOffsetProvider: () -> Offset
)

val LocalLiquidBackdropState = staticCompositionLocalOf {
    LiquidBackdropState(backdropLayer = null, rootOffsetProvider = { Offset.Zero })
}

object LiquidGlass {
    // 2. Colors & Vibrancy
    const val VIBRANCY = 1.0f
    const val SATURATION = 1f + 0.5f * VIBRANCY // 1.5f
    const val SURFACE_OPACITY = 0.40f
    const val DARK_INDICATOR_OPACITY = 0.14f
    const val LIGHT_INDICATOR_OPACITY = 0.50f

    val LIGHT_SURFACE_BASE = Color(0xFFFAFAFA)
    val DARK_SURFACE_BASE = Color(0xFF121212)

    val LIGHT_SURFACE_COLOR = LIGHT_SURFACE_BASE.copy(alpha = SURFACE_OPACITY)
    val DARK_SURFACE_COLOR = DARK_SURFACE_BASE.copy(alpha = SURFACE_OPACITY)

    val LIGHT_CONTENT_COLOR = Color(0xFF000000)
    val DARK_CONTENT_COLOR = Color(0xFFFFFFFF)

    val LIGHT_INDICATOR_COLOR = Color(0xFFFFFFFF).copy(alpha = LIGHT_INDICATOR_OPACITY)
    val DARK_INDICATOR_COLOR = Color(0xFFFFFFFF).copy(alpha = DARK_INDICATOR_OPACITY)

    // 3. Blur & Resolution Scale
    val BLUR_RADIUS_DP = 8.dp
    const val GLASS_RESOLUTION_SCALE = 0.33f

    val FROST_BLUR_RADIUS_DP = 16.dp
    const val FROST_RESOLUTION_SCALE = 0.25f

    // 5. Edges
    val GLASS_EDGE_WIDTH = 0.5.dp
    val GLASS_EDGE_COLOR = Color(0xFFFFFFFF).copy(alpha = 0.10f)

    fun surfaceColor(isDark: Boolean, solidFallback: Boolean = false): Color {
        val base = if (isDark) DARK_SURFACE_BASE else LIGHT_SURFACE_BASE
        val alpha = if (solidFallback) 0.94f else SURFACE_OPACITY
        return base.copy(alpha = alpha)
    }

    fun glassContentColor(isDark: Boolean): Color =
        if (isDark) DARK_CONTENT_COLOR else LIGHT_CONTENT_COLOR

    fun glassIndicatorColor(isDark: Boolean): Color =
        if (isDark) DARK_INDICATOR_COLOR else LIGHT_INDICATOR_COLOR

    fun activeResolutionScale(glassPerformance: Boolean): Float =
        if (glassPerformance) FROST_RESOLUTION_SCALE else GLASS_RESOLUTION_SCALE

    fun activeBlurRadiusDp(glassPerformance: Boolean): Dp =
        if (glassPerformance) FROST_BLUR_RADIUS_DP else BLUR_RADIUS_DP

    fun blurPx(density: Density, glassPerformance: Boolean): Float = with(density) {
        activeBlurRadiusDp(glassPerformance).toPx() * activeResolutionScale(glassPerformance)
    }
}

/**
 * Applies LiquidGlass rendering (shadow, downscaled live backdrop blur + saturation 1.5,
 * optional Android 13+ AGSL refraction lens with 7-band chromatic aberration, 0.5dp edge,
 * and 45° Plus-blended Highlight.Default) with graceful fallback when liquidGlass=false,
 * reduceDynamicBlur=true, or API < 31.
 */
fun Modifier.liquidGlassSurface(
    cornerRadius: Dp,
    isDark: Boolean,
    appSettings: AppSettings,
    lens: Lens? = Lens.Default,
    highlight: Highlight = Highlight.Default,
    shadow: GlassShadow = GlassShadow.Default,
    surfaceColorOverride: Color? = null,
    glassPresence: Float = 1f,
    enableEdgeAndHighlight: Boolean = true
): Modifier = composed {
    val density = LocalDensity.current
    val backdropState = LocalLiquidBackdropState.current
    val glassLayer = rememberGraphicsLayer()
    var myRootOffset by remember { mutableStateOf(Offset.Zero) }

    val lensShader = remember(appSettings.liquidGlass, appSettings.glassPerformance, appSettings.reduceDynamicBlur) {
        if (AppSettings.isLensShaderSupported &&
            appSettings.liquidGlass &&
            !appSettings.glassPerformance &&
            !appSettings.reduceDynamicBlur
        ) {
            Shaders.createRoundedRectLensShaderOrNull()
        } else {
            null
        }
    }

    val useDynamicGlass = appSettings.liquidGlass &&
        !appSettings.reduceDynamicBlur &&
        AppSettings.isBlurSupported &&
        backdropState.backdropLayer != null &&
        glassPresence > 0.01f

    val resolutionScale = LiquidGlass.activeResolutionScale(appSettings.glassPerformance)
    val blurPx = LiquidGlass.blurPx(density, appSettings.glassPerformance)
    val useLens = useDynamicGlass &&
        !appSettings.glassPerformance &&
        lens != null &&
        lensShader != null

    val solidFallback = !appSettings.liquidGlass || appSettings.reduceDynamicBlur || !AppSettings.isBlurSupported
    val resolvedSurfaceColor = surfaceColorOverride ?: LiquidGlass.surfaceColor(
        isDark = isDark,
        solidFallback = solidFallback
    )

    this
        .drawGlassShadow(shadow = shadow, cornerRadius = cornerRadius)
        .onGloballyPositioned { coords ->
            myRootOffset = coords.positionInRoot()
        }
        .drawWithContent {
            val w = size.width
            val h = size.height
            val rPx = cornerRadius.toPx().coerceAtMost(minOf(w, h) / 2f)
            val shapePath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = w,
                        bottom = h,
                        cornerRadius = CornerRadius(rPx, rPx)
                    )
                )
            }

            if (useDynamicGlass && w >= 2f && h >= 2f) {
                val backdropLayer = backdropState.backdropLayer
                if (backdropLayer != null) {
                    val rootOffset = backdropState.rootOffsetProvider()
                    val dx = -(myRootOffset.x - rootOffset.x)
                    val dy = -(myRootOffset.y - rootOffset.y)

                    val scaledW = (w * resolutionScale).roundToInt().coerceAtLeast(1)
                    val scaledH = (h * resolutionScale).roundToInt().coerceAtLeast(1)
                    val scaledCorner = rPx * resolutionScale

                    val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        buildNativeGlassRenderEffect(
                            blurPx = blurPx,
                            saturation = LiquidGlass.SATURATION,
                            scaledWidth = scaledW.toFloat(),
                            scaledHeight = scaledH.toFloat(),
                            scaledCornerRadius = scaledCorner,
                            lens = if (useLens) lens else null,
                            lensShader = if (useLens) lensShader else null,
                            density = density,
                            resolutionScale = resolutionScale
                        )
                    } else {
                        null
                    }

                    glassLayer.renderEffect = effect
                    glassLayer.alpha = glassPresence.coerceIn(0f, 1f)
                    glassLayer.record(size = IntSize(scaledW, scaledH)) {
                        scale(scaleX = resolutionScale, scaleY = resolutionScale, pivot = Offset.Zero) {
                            translate(left = dx, top = dy) {
                                drawLayer(backdropLayer)
                            }
                        }
                    }

                    clipPath(shapePath) {
                        scale(scaleX = 1f / resolutionScale, scaleY = 1f / resolutionScale, pivot = Offset.Zero) {
                            drawLayer(glassLayer)
                        }
                        drawRect(color = resolvedSurfaceColor)
                    }
                } else {
                    clipPath(shapePath) {
                        drawRect(color = resolvedSurfaceColor)
                    }
                }
            } else {
                clipPath(shapePath) {
                    drawRect(color = resolvedSurfaceColor)
                }
            }

            if (enableEdgeAndHighlight) {
                drawGlassEdgeAndHighlight(
                    size = size,
                    cornerRadiusPx = rPx,
                    highlight = highlight
                )
            }

            drawContent()
        }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun buildNativeGlassRenderEffect(
    blurPx: Float,
    saturation: Float,
    scaledWidth: Float,
    scaledHeight: Float,
    scaledCornerRadius: Float,
    lens: Lens?,
    lensShader: android.graphics.RuntimeShader?,
    density: Density,
    resolutionScale: Float
): androidx.compose.ui.graphics.RenderEffect? {
    return try {
        val blurEffect = if (blurPx > 0.1f) {
            AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
        } else {
            null
        }

        val satMatrix = ColorMatrix().apply { setSaturation(saturation) }
        val satFilter = ColorMatrixColorFilter(satMatrix)
        val vibrantBlur = if (blurEffect != null) {
            AndroidRenderEffect.createColorFilterEffect(satFilter, blurEffect)
        } else {
            AndroidRenderEffect.createColorFilterEffect(satFilter)
        }

        val finalEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            lens != null &&
            lensShader != null
        ) {
            lensShader.setFloatUniform("size", scaledWidth, scaledHeight)
            lensShader.setFloatUniform("cornerRadius", scaledCornerRadius)
            lensShader.setFloatUniform("refractionHeight", lens.effectiveHeightPx(density, resolutionScale))
            lensShader.setFloatUniform("refractionAmount", lens.effectiveAmountPx(density, resolutionScale))
            lensShader.setFloatUniform("depthEffect", if (lens.depthEffect) 1f else 0f)
            lensShader.setFloatUniform("chromaticAberration", if (lens.chromaticAberration) 1f else 0f)

            AndroidRenderEffect.createChainEffect(
                AndroidRenderEffect.createRuntimeShaderEffect(lensShader, "content"),
                vibrantBlur
            )
        } else {
            vibrantBlur
        }

        finalEffect.asComposeRenderEffect()
    } catch (_: Throwable) {
        null
    }
}

private fun DrawScope.drawGlassEdgeAndHighlight(
    size: Size,
    cornerRadiusPx: Float,
    highlight: Highlight
) {
    val edgeWidthPx = LiquidGlass.GLASS_EDGE_WIDTH.toPx()
    drawRoundRect(
        color = LiquidGlass.GLASS_EDGE_COLOR,
        topLeft = Offset(edgeWidthPx / 2f, edgeWidthPx / 2f),
        size = Size(
            (size.width - edgeWidthPx).coerceAtLeast(1f),
            (size.height - edgeWidthPx).coerceAtLeast(1f)
        ),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
        style = Stroke(width = edgeWidthPx)
    )

    val hlWidthPx = highlight.width.toPx()
    val hlBlurPx = highlight.blurRadius.toPx()
    val (angleDeg, falloff) = when (val st = highlight.style) {
        is HighlightStyle.Ambient -> st.angle to st.falloff
        HighlightStyle.Plain -> 45f to 1.0f
    }

    val rad = (angleDeg * PI / 180.0).toFloat()
    val dirX = cos(rad)
    val dirY = sin(rad)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val span = (size.width + size.height) * 0.5f

    val start = Offset(cx - dirX * span, cy - dirY * span)
    val end = Offset(cx + dirX * span, cy + dirY * span)
    val brightColor = highlight.color.copy(alpha = (highlight.color.alpha * highlight.frameAlpha).coerceIn(0f, 1f))
    val midColor = brightColor.copy(alpha = brightColor.alpha * (0.28f / falloff.coerceAtLeast(0.2f)))
    val oppColor = brightColor.copy(alpha = brightColor.alpha * 0.35f)

    val highlightBrush = Brush.linearGradient(
        0.0f to brightColor,
        0.35f to midColor,
        0.55f to Color.Transparent,
        0.80f to midColor.copy(alpha = midColor.alpha * 0.5f),
        1.0f to oppColor,
        start = start,
        end = end
    )

    if (hlBlurPx > 0.1f) {
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                style = PaintingStyle.Stroke
                strokeWidth = hlWidthPx
                blendMode = highlight.blendMode
            }
            val fw = paint.asFrameworkPaint()
            fw.isAntiAlias = true
            fw.color = brightColor.toArgb()
            try {
                fw.maskFilter = BlurMaskFilter(hlBlurPx, BlurMaskFilter.Blur.NORMAL)
            } catch (_: Throwable) {
            }
            canvas.drawRoundRect(
                left = hlWidthPx / 2f,
                top = hlWidthPx / 2f,
                right = (size.width - hlWidthPx / 2f).coerceAtLeast(hlWidthPx),
                bottom = (size.height - hlWidthPx / 2f).coerceAtLeast(hlWidthPx),
                radiusX = cornerRadiusPx,
                radiusY = cornerRadiusPx,
                paint = paint
            )
        }
    }

    drawRoundRect(
        brush = highlightBrush,
        topLeft = Offset(hlWidthPx / 2f, hlWidthPx / 2f),
        size = Size(
            (size.width - hlWidthPx).coerceAtLeast(1f),
            (size.height - hlWidthPx).coerceAtLeast(1f)
        ),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
        style = Stroke(width = hlWidthPx),
        blendMode = highlight.blendMode
    )
}
