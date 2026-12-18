package com.example.ui.liquidglass

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * AGSL RuntimeShaders for Android 13+ (API 33+):
 * - Rounded-rectangle SDF lens refraction with inward gradient depth effect
 * - 7-sample spectral RGB chromatic aberration (Red, Orange, Yellow, Green, Cyan, Blue, Violet)
 * - Directional 45° perimeter highlight falloff
 */
object Shaders {

    const val RoundedRectLensShaderCode = """
        uniform shader content;
        uniform float2 size;
        uniform float cornerRadius;
        uniform float refractionHeight;
        uniform float refractionAmount;
        uniform float depthEffect;
        uniform float chromaticAberration;

        float sdRoundedRect(float2 p, float2 halfSize, float r) {
            float2 q = abs(p) - halfSize + float2(r, r);
            return length(max(q, float2(0.0, 0.0))) + min(max(q.x, q.y), 0.0) - r;
        }

        float2 sdfNormal(float2 p, float2 halfSize, float r) {
            float eps = 1.0;
            float dx = sdRoundedRect(p + float2(eps, 0.0), halfSize, r) - sdRoundedRect(p - float2(eps, 0.0), halfSize, r);
            float dy = sdRoundedRect(p + float2(0.0, eps), halfSize, r) - sdRoundedRect(p - float2(0.0, eps), halfSize, r);
            float2 g = float2(dx, dy);
            float len = length(g);
            return len > 0.0001 ? (g / len) : float2(0.0, 0.0);
        }

        float4 sampleClamped(float2 pos) {
            float2 maxPos = max(size - float2(0.5, 0.5), float2(0.5, 0.5));
            return float4(content.eval(clamp(pos, float2(0.5, 0.5), maxPos)));
        }

        half4 main(float2 coord) {
            float2 halfSize = max(size * 0.5, float2(1.0, 1.0));
            float r = min(cornerRadius, min(halfSize.x, halfSize.y));
            float2 p = coord - halfSize;

            float sd = sdRoundedRect(p, halfSize, r);
            if (sd > 0.0) {
                return half4(sampleClamped(coord));
            }

            float inwardDist = -sd;
            float band = max(refractionHeight, 0.001);
            if (inwardDist >= band) {
                return half4(sampleClamped(coord));
            }

            float edgeT = clamp(1.0 - (inwardDist / band), 0.0, 1.0);
            float curve = 1.0 - sqrt(max(0.0, 1.0 - edgeT * edgeT));

            float2 grad = sdfNormal(p, halfSize, r);
            float2 inwardDir = -grad;
            if (depthEffect > 0.5) {
                float2 centerDir = normalize(-p + float2(0.0001, 0.0001));
                inwardDir = normalize(mix(inwardDir, centerDir, 0.35 * (1.0 - edgeT)));
            }

            float2 displacement = inwardDir * (refractionAmount * curve);

            float4 sampled;
            if (chromaticAberration > 0.5) {
                // 7 spectral RGB samples: Red, Orange, Yellow, Green, Cyan, Blue, Violet
                float4 cRed    = sampleClamped(coord - displacement * 1.18);
                float4 cOrange = sampleClamped(coord - displacement * 1.12);
                float4 cYellow = sampleClamped(coord - displacement * 1.06);
                float4 cGreen  = sampleClamped(coord - displacement * 1.00);
                float4 cCyan   = sampleClamped(coord - displacement * 0.94);
                float4 cBlue   = sampleClamped(coord - displacement * 0.88);
                float4 cViolet = sampleClamped(coord - displacement * 0.82);

                float rSum = cRed.r * 1.0 + cOrange.r * 1.0 + cYellow.r * 1.0 + cViolet.r * 0.6;
                float gSum = cOrange.g * 0.5 + cYellow.g * 1.0 + cGreen.g * 1.0 + cCyan.g * 1.0 + cBlue.g * 0.5;
                float bSum = cCyan.b * 1.0 + cBlue.b * 1.0 + cViolet.b * 1.0;
                float aSum = cRed.a + cOrange.a + cYellow.a + cGreen.a + cCyan.a + cBlue.a + cViolet.a;

                sampled = float4(rSum / 3.6, gSum / 4.0, bSum / 3.0, aSum / 7.0);
            } else {
                sampled = sampleClamped(coord - displacement);
            }

            if (depthEffect > 0.5) {
                float rimSpec = pow(edgeT, 2.5) * 0.06;
                sampled.rgb = clamp(sampled.rgb + float3(rimSpec), 0.0, 1.0);
            }

            return half4(sampled);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createRoundedRectLensShaderOrNull(): RuntimeShader? {
        return try {
            RuntimeShader(RoundedRectLensShaderCode)
        } catch (_: Throwable) {
            null
        }
    }
}
