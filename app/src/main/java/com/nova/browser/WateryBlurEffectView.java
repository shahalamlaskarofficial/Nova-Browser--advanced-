package com.nova.browser;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Choreographer;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * WateryBlurEffectView — Reusable Liquid-Glass Watery Diffusion Blur Engine.
 *
 * Recreates the organic watery, stippled, softly-blurred AI edit animation:
 *  - Android 13+ (API 33+): Real GPU AGSL RuntimeShader chained with RenderEffect
 *    Gaussian blur for live multi-wave liquid displacement, animated stippled grain,
 *    and drifting pearlescent caustics at native 60-120Hz with ~0 MB heap overhead.
 *  - Android 12 (API 31-32): Native GPU RenderEffect blur + Canvas caustic shimmer.
 *  - Android 7-11 (API 24-30): Lightweight frosted fluid Canvas fallback.
 *
 * Usage anywhere in your browser:
 *   wateryEffectView.startEffect(targetView, "Reading page...");
 *   wateryEffectView.setProgress(48, "Refining textures...");
 *   wateryEffectView.crystallize(null);
 */
public class WateryBlurEffectView extends View {

    // Pure float-math AGSL shader (zero implicit half/float type mismatches on any Android GPU)
    private static final String WATERY_DIFFUSION_AGSL =
            "uniform shader content;\n"
            + "uniform float2 resolution;\n"
            + "uniform float time;\n"
            + "uniform float intensity;\n"
            + "uniform float reveal;\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 res = max(resolution, float2(1.0, 1.0));\n"
            + "    float2 uv = fragCoord / res;\n"
            + "    float sweepMask = clamp(1.0 - smoothstep(reveal - 0.28, reveal + 0.06, uv.y), 0.0, 1.0);\n"
            + "    float eff = intensity * sweepMask;\n"
            + "    if (eff <= 0.002) {\n"
            + "        return content.eval(fragCoord);\n"
            + "    }\n"
            + "    float t = time * 1.45;\n"
            + "    float w1 = sin(uv.y * 13.0 + t * 1.6 + cos(uv.x * 8.5 - t * 1.1));\n"
            + "    float w2 = cos(uv.x * 12.0 - t * 1.4 + sin(uv.y * 9.5 + t * 1.25));\n"
            + "    float w3 = sin((uv.x + uv.y) * 16.0 - t * 2.0);\n"
            + "    float2 rippleOff = float2(w1 + 0.42 * w3, w2 - 0.42 * w3) * (13.0 * eff);\n"
            + "    float2 cell = floor(fragCoord * 0.45) + float2(floor(time * 16.0) * 1.37, floor(time * 13.0) * 0.91);\n"
            + "    float n1 = fract(sin(dot(cell, float2(12.9898, 78.233))) * 43758.5453);\n"
            + "    float n2 = fract(sin(dot(cell + float2(17.3, 9.1), float2(39.346, 11.135))) * 24634.6345);\n"
            + "    float2 stippleOff = (float2(n1, n2) - float2(0.5, 0.5)) * (17.0 * eff);\n"
            + "    float2 samplePos = clamp(fragCoord + rippleOff + stippleOff, float2(1.0, 1.0), res - float2(1.0, 1.0));\n"
            + "    float4 col = float4(content.eval(samplePos));\n"
            + "    float caustic = 0.5 + 0.5 * sin(uv.x * 7.2 + uv.y * 5.8 - t * 1.85 + w1);\n"
            + "    float shimmer = smoothstep(0.58, 0.98, caustic) * 0.14 * eff;\n"
            + "    float edgeBand = exp(-pow((uv.y - reveal) * 9.0, 2.0)) * 0.22 * intensity * step(0.01, reveal) * step(reveal, 1.25);\n"
            + "    float grain = (n1 - 0.5) * 0.095 * eff;\n"
            + "    float blend = 0.5 + 0.5 * sin(t * 0.8 + uv.x * 3.14);\n"
            + "    float3 tint = mix(float3(0.74, 0.86, 1.0), float3(0.86, 0.78, 1.0), blend);\n"
            + "    float3 outRgb = clamp(col.rgb + tint * (shimmer + edgeBand) + float3(grain, grain, grain), 0.0, 1.0);\n"
            + "    return half4(half3(outRgb), half(col.a));\n"
            + "}\n";

    private static final int PARTICLE_COUNT = 26;
    private final float[] pX = new float[PARTICLE_COUNT];
    private final float[] pY = new float[PARTICLE_COUNT];
    private final float[] pSpeed = new float[PARTICLE_COUNT];
    private final float[] pSize = new float[PARTICLE_COUNT];
    private final float[] pPhase = new float[PARTICLE_COUNT];

    private final Paint veilPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint causticPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint statusTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF borderRect = new RectF();
    private final RectF pillRect = new RectF();

    private final float density;
    private View targetView;
    private Object runtimeShaderObj; // Stored as Object to stay 100% safe on API < 33
    private boolean agslAvailable = false;

    private boolean isRunning = false;
    private boolean isCrystallizing = false;
    private long startTimeNs = 0L;
    private float currentTimeSec = 0f;
    private float intensity = 0f;
    private float revealProgress = 0f; // 0.0 = full watery blur, 1.35 = completely crystallized
    private float maxBlurDp = 11f;

    private int displayPercent = -1;
    private String statusLabel = "";
    private ValueAnimator phaseAnimator;

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (!isRunning) return;
            if (startTimeNs == 0L) startTimeNs = frameTimeNanos;
            currentTimeSec = (frameTimeNanos - startTimeNs) / 1_000_000_000f;
            applyGpuRenderEffect();
            invalidate();
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    public WateryBlurEffectView(Context context) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;
        setVisibility(GONE);
        setClickable(false);
        setFocusable(false);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2.2f * density);

        pillBgPaint.setStyle(Paint.Style.FILL);
        pillBgPaint.setColor(Color.parseColor("#CC0D1017"));

        pillStrokePaint.setStyle(Paint.Style.STROKE);
        pillStrokePaint.setStrokeWidth(1.0f * density);
        pillStrokePaint.setColor(Color.parseColor("#44FFFFFF"));

        statusTextPaint.setColor(Color.parseColor("#F4F4F5"));
        statusTextPaint.setTextSize(12.5f * density);
        statusTextPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        statusTextPaint.setTextAlign(Paint.Align.CENTER);

        // Deterministic lightweight shimmer particles (0 allocations per frame)
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float f = (i + 1) * 0.6180339f;
            pX[i] = (f * 3.17f) % 1.0f;
            pY[i] = (f * 7.43f) % 1.0f;
            pSpeed[i] = 0.045f + ((i % 5) * 0.016f);
            pSize[i] = (1.1f + (i % 4) * 0.65f) * density;
            pPhase[i] = i * 0.9f;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                runtimeShaderObj = new RuntimeShader(WATERY_DIFFUSION_AGSL);
                agslAvailable = true;
            } catch (Throwable ignored) {
                agslAvailable = false;
            }
        }
    }

    public boolean isGpuShaderActive() {
        return agslAvailable;
    }

    public boolean isActive() {
        return isRunning;
    }

    public void setMaxBlurDp(float blurDp) {
        this.maxBlurDp = Math.max(4f, Math.min(20f, blurDp));
    }

    /** Starts the watery blurry diffusion animation over targetView. */
    public void startEffect(View target, String initialStatus) {
        cancelPhaseAnimator();
        clearTargetRenderEffect();

        this.targetView = target;
        this.statusLabel = initialStatus != null ? initialStatus : "";
        this.displayPercent = -1;
        this.revealProgress = 0f;
        this.isCrystallizing = false;
        this.startTimeNs = 0L;
        this.isRunning = true;

        setVisibility(VISIBLE);
        setAlpha(1f);

        phaseAnimator = ValueAnimator.ofFloat(0f, 1f);
        phaseAnimator.setDuration(360);
        phaseAnimator.setInterpolator(new DecelerateInterpolator(1.6f));
        phaseAnimator.addUpdateListener(va -> intensity = (float) va.getAnimatedValue());
        phaseAnimator.start();

        Choreographer.getInstance().removeFrameCallback(frameCallback);
        Choreographer.getInstance().postFrameCallback(frameCallback);
    }

    /** Updates the translucent status caption (e.g. 45, "Refining textures..."). */
    public void setProgress(int percent, String stageText) {
        this.displayPercent = percent;
        this.statusLabel = stageText != null ? stageText : "";
        invalidate();
    }

    /** Smoothly crystallizes the watery blur back into crisp reality with a liquid reveal sweep. */
    public void crystallize(Runnable onComplete) {
        if (!isRunning || isCrystallizing) {
            if (onComplete != null) onComplete.run();
            return;
        }
        isCrystallizing = true;
        cancelPhaseAnimator();

        final float startInt = intensity;
        phaseAnimator = ValueAnimator.ofFloat(0f, 1f);
        phaseAnimator.setDuration(460);
        phaseAnimator.setInterpolator(new DecelerateInterpolator(1.5f));
        phaseAnimator.addUpdateListener(va -> {
            float f = (float) va.getAnimatedValue();
            revealProgress = f * 1.32f;
            intensity = startInt * (1f - f * 0.85f);
        });
        phaseAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                stopImmediately();
                if (onComplete != null) onComplete.run();
            }
        });
        phaseAnimator.start();
    }

    /** Immediately halts the effect and releases GPU RenderEffect resources. */
    public void stopImmediately() {
        cancelPhaseAnimator();
        isRunning = false;
        isCrystallizing = false;
        intensity = 0f;
        revealProgress = 0f;
        Choreographer.getInstance().removeFrameCallback(frameCallback);
        clearTargetRenderEffect();
        targetView = null;
        setVisibility(GONE);
    }

    private void cancelPhaseAnimator() {
        if (phaseAnimator != null) {
            phaseAnimator.cancel();
            phaseAnimator = null;
        }
    }

    private void clearTargetRenderEffect() {
        if (targetView != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                targetView.setRenderEffect(null);
            } catch (Throwable ignored) {}
        }
    }

    private void applyGpuRenderEffect() {
        if (targetView == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        int w = targetView.getWidth();
        int h = targetView.getHeight();
        if (w <= 0 || h <= 0) return;

        float eff = Math.max(0f, Math.min(1f, intensity));
        float blurPx = Math.max(0.5f, maxBlurDp * density * eff * (1f - revealProgress * 0.6f));

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && agslAvailable && runtimeShaderObj != null) {
                RuntimeShader shader = (RuntimeShader) runtimeShaderObj;
                shader.setFloatUniform("resolution", (float) w, (float) h);
                shader.setFloatUniform("time", currentTimeSec);
                shader.setFloatUniform("intensity", eff);
                shader.setFloatUniform("reveal", revealProgress);

                RenderEffect blurEffect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP);
                RenderEffect rippleEffect = RenderEffect.createRuntimeShaderEffect(shader, "content");
                // Blur first, then apply crisp stippled liquid ripples + caustics on top
                targetView.setRenderEffect(RenderEffect.createChainEffect(rippleEffect, blurEffect));
            } else {
                targetView.setRenderEffect(RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP));
            }
        } catch (Throwable ignored) {
            agslAvailable = false;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!isRunning || intensity <= 0.005f) return;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float fadeAlpha = intensity * Math.max(0f, 1f - Math.max(0f, revealProgress - 0.55f) * 1.4f);
        if (fadeAlpha <= 0.01f) return;

        // 1. Subtle frosted mist veil (stronger on older Android < 12 without RenderEffect)
        int veilAlpha = Math.round((Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? 32 : 128) * fadeAlpha);
        veilPaint.setColor(Color.argb(veilAlpha, 16, 20, 32));
        canvas.drawRect(0, 0, w, h, veilPaint);

        // 2. Two drifting liquid caustic light pools (soft ice-blue + pale violet mist)
        float cx1 = w * (0.5f + 0.34f * (float) Math.sin(currentTimeSec * 0.9f));
        float cy1 = h * (0.42f + 0.24f * (float) Math.cos(currentTimeSec * 0.7f));
        float r1 = Math.max(w, h) * 0.52f;
        int c1Alpha = Math.round(44 * fadeAlpha);
        causticPaint.setShader(new RadialGradient(
                cx1, cy1, r1,
                Color.argb(c1Alpha, 165, 210, 255),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, causticPaint);

        float cx2 = w * (0.5f + 0.32f * (float) Math.cos(currentTimeSec * 0.85f + 1.4f));
        float cy2 = h * (0.58f + 0.22f * (float) Math.sin(currentTimeSec * 0.65f + 0.8f));
        int c2Alpha = Math.round(38 * fadeAlpha);
        causticPaint.setShader(new RadialGradient(
                cx2, cy2, r1 * 0.9f,
                Color.argb(c2Alpha, 206, 184, 255),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, causticPaint);
        causticPaint.setShader(null);

        // 3. Soft shimmering diffusion sparkles drifting upward like fine liquid mist
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float px = ((pX[i] + 0.03f * (float) Math.sin(currentTimeSec * 1.4f + pPhase[i])) % 1f) * w;
            if (px < 0) px += w;
            float pyNorm = (pY[i] - currentTimeSec * pSpeed[i]) % 1f;
            if (pyNorm < 0) pyNorm += 1f;
            float py = pyNorm * h;
            float pulse = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(currentTimeSec * 3.4f + pPhase[i]));
            int pAlpha = Math.round(130 * pulse * fadeAlpha);
            particlePaint.setColor(Color.argb(pAlpha, 232, 240, 255));
            canvas.drawCircle(px, py, pSize[i], particlePaint);
        }

        // 4. Subtle animated liquid glass rim highlight around the viewport edge
        int rimAlpha = Math.round(115 * fadeAlpha);
        float shift = (float) Math.sin(currentTimeSec * 1.3f) * w * 0.25f;
        borderPaint.setShader(new LinearGradient(
                shift, 0, w + shift, h,
                new int[]{
                        Color.argb(rimAlpha, 148, 197, 255),
                        Color.argb(Math.round(rimAlpha * 0.4f), 255, 255, 255),
                        Color.argb(rimAlpha, 196, 181, 253)
                },
                null,
                Shader.TileMode.CLAMP));
        float pad = 2f * density;
        borderRect.set(pad, pad, w - pad, h - pad);
        canvas.drawRoundRect(borderRect, 14f * density, 14f * density, borderPaint);
        borderPaint.setShader(null);

        // 5. Sleek translucent bottom status pill (matches "14% • Reading..." aesthetic)
        if ((statusLabel != null && !statusLabel.isEmpty()) || displayPercent >= 0) {
            String caption = (displayPercent >= 0 ? (displayPercent + "%") : "")
                    + (displayPercent >= 0 && statusLabel != null && !statusLabel.isEmpty() ? "  •  " : "")
                    + (statusLabel != null ? statusLabel : "");
            if (!caption.isEmpty()) {
                float txtW = statusTextPaint.measureText(caption);
                float pillW = txtW + 32f * density;
                float pillH = 34f * density;
                float left = (w - pillW) * 0.5f;
                float top = h - 56f * density;
                pillRect.set(left, top, left + pillW, top + pillH);

                pillBgPaint.setAlpha(Math.round(215 * fadeAlpha));
                pillStrokePaint.setAlpha(Math.round(90 * fadeAlpha));
                statusTextPaint.setAlpha(Math.round(245 * fadeAlpha));

                canvas.drawRoundRect(pillRect, 17f * density, 17f * density, pillBgPaint);
                canvas.drawRoundRect(pillRect, 17f * density, 17f * density, pillStrokePaint);
                float textY = top + pillH * 0.5f - (statusTextPaint.descent() + statusTextPaint.ascent()) * 0.5f;
                canvas.drawText(caption, w * 0.5f, textY, statusTextPaint);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopImmediately();
    }
}
