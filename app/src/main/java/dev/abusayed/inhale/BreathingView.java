package dev.abusayed.inhale;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;

final class BreathingView extends View {
    private static final int[] PAL = { 0xFF0C3F4D, 0xFF051A22, 0xFF6FE3C4,  0xFF1A3675, 0xFF09132E, 0xFF9DBAFF,
                               0xFF5A1E3D, 0xFF200716, 0xFFFF9EC0,  0xFF5C3210, 0xFF200F04, 0xFFFFC27A };

    private static int mix(int a, int b, float k) {         // per-channel lerp in sRGB; alpha stays 0xFF
        int r = 0xFF000000;
        for (int s = 0; s < 24; s += 8) { int x = a >> s & 255; r |= (int) (x + ((b >> s & 255) - x) * k) << s; }
        return r;
    }

    private static final int PHASE_MS = 4000;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private float centerX, centerY, trackLimit, backgroundRadius;
    // Elapsed while paused, uptime of the cycle origin while running.
    private long clock;
    private int announced = -1;

    BreathingView(Context context) {
        super(context);
        setContentDescription("Box breathing. Tap to start or pause");
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(.04f);
        setFocusable(true);
        setClickable(true);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        centerX = w / 2f;
        centerY = h / 2f;
        trackLimit = Math.min(w, h) * .62f;
        backgroundRadius = .6f * (float) Math.hypot(w, h);
    }

    @Override public boolean performClick() {
        super.performClick();
        toggle();
        return true;
    }

    void pause() {
        if (getKeepScreenOn()) toggle();
    }

    private void toggle() {
        clock = SystemClock.uptimeMillis() - clock;
        announced = -1;
        setKeepScreenOn(!getKeepScreenOn());
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        boolean running = getKeepScreenOn();
        int time = (int) ((running ? SystemClock.uptimeMillis() - clock : clock) % 16000);
        int phase = time / PHASE_MS;
        int second = time % PHASE_MS / 1000;
        float t = Math.min(1f, (time % 8000) / 4000f);
        if (phase >= 2) t = 1 - t;
        float growth = t * t * (3 - 2 * t);

        // Density can change without a change in pixel dimensions.
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        float d = metrics.density, sp = metrics.scaledDensity;
        float max = Math.min(trackLimit, 400 * d);
        float edge = max / 2, corner = max * .28f;
        float f = Math.max(0, (time % PHASE_MS - 2800) / 1200f);
        float k = f * f * (3 - 2 * f);                  // same smoothstep as the square
        int next = (phase + 1) & 3;
        int bgIn  = mix(PAL[phase * 3],     PAL[next * 3],     k);
        int bgOut = mix(PAL[phase * 3 + 1], PAL[next * 3 + 1], k);
        int acc   = mix(PAL[phase * 3 + 2], PAL[next * 3 + 2], k);
        float side = max * (.4f + .6f * growth);
        canvas.translate(centerX, centerY);
        paint.setColor(0xffffffff);
        paint.setShader(new RadialGradient(0, 0, backgroundRadius,
                bgIn, bgOut, Shader.TileMode.CLAMP));
        canvas.drawPaint(paint);
        float glow = side * .95f;
        paint.setShader(new RadialGradient(0, 0, glow, acc & 0xffffff | 0x24000000,
                acc & 0xffffff, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, glow, paint);
        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f * d);
        paint.setColor(0x38ffffff);
        canvas.drawRoundRect(-edge, -edge, edge, edge, corner, corner, paint);

        float half = side / 2, radius = side * .28f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(acc & 0xffffff | 0x1a000000);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * d);
        paint.setColor(acc);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, paint);

        // Each side is a straight segment followed by one quarter circle.
        float c = edge - corner;
        float u = time % PHASE_MS / (float) PHASE_MS;
        float s = u * (2 * c + 1.5708f * corner) - 2 * c;
        float x = s < 0 ? c + s : c + corner * (float) Math.sin(s / corner);
        float y = s < 0 ? -edge : -c - corner * (float) Math.cos(s / corner);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xffffffff);
        canvas.rotate(90 * phase);
        canvas.drawCircle(x, y, 5 * d, paint);
        canvas.rotate(-90 * phase);

        if (!running) {
            paint.setColor(0xccf7f9fb);
            paint.setTextSize(16 * sp);
            canvas.drawText("Tap to breathe", 0, edge + 40 * d, paint);
            return;
        }
        paint.setColor(0xfff7f9fb);
        String word = phase == 0 ? "Inhale" : phase == 2 ? "Exhale" : "Hold";
        paint.setTextSize(Math.min(28 * sp, max * .09f));
        canvas.drawText(word, 0, -sp, paint);
        paint.setColor(0xd9f7f9fb);
        paint.setTextSize(18 * sp);
        canvas.drawText("4321", second, second + 1, 0, 28 * sp, paint);
        if (phase != announced) {
            announced = phase;
            announceForAccessibility(word);
        }
        postInvalidateOnAnimation();
    }
}
