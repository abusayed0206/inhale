package dev.abusayed.inhale;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;

final class BreathingView extends View {
    private static final int PHASE_MS = 4000;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d, sp;
    // Elapsed while paused, uptime of the cycle origin while running.
    private long clock;
    private int announced = -1;

    BreathingView(Context context) {
        super(context);
        setContentDescription("Box breathing. Tap to start or pause");
        setBackgroundColor(0xff0e1116);
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        sp = metrics.scaledDensity;
        d = metrics.density;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(.04f);
        setFocusable(true);
        setClickable(true);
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

        float w = getWidth(), h = getHeight();
        float max = Math.min(Math.min(w, h) * .62f, 400 * d);
        float edge = max / 2, corner = max * .28f;
        canvas.translate(w / 2, h / 2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f * d);
        paint.setColor(0x4d7fd1b9);
        canvas.drawRoundRect(-edge, -edge, edge, edge, corner, corner, paint);

        float side = max * (.4f + .6f * growth);
        float half = side / 2, radius = side * .28f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x2e7fd1b9);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * d);
        paint.setColor(0xff7fd1b9);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, paint);

        // Each side is a straight segment followed by one quarter circle.
        float c = edge - corner;
        float u = time % PHASE_MS / (float) PHASE_MS;
        float s = u * (2 * c + 1.5708f * corner) - 2 * c;
        float x = s < 0 ? c + s : c + corner * (float) Math.sin(s / corner);
        float y = s < 0 ? -edge : -c - corner * (float) Math.cos(s / corner);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xffe6edf3);
        canvas.rotate(90 * phase);
        canvas.drawCircle(x, y, 5 * d, paint);
        canvas.rotate(-90 * phase);

        if (!running) {
            paint.setColor(0xb3e6edf3);
            paint.setTextSize(16 * sp);
            canvas.drawText("Tap to breathe", 0, edge + 40 * d, paint);
            return;
        }
        String word = phase == 0 ? "Inhale" : phase == 2 ? "Exhale" : "Hold";
        paint.setTextSize(Math.min(28 * sp, max * .09f));
        canvas.drawText(word, 0, -sp, paint);
        paint.setColor(0xff7fd1b9);
        paint.setTextSize(18 * sp);
        canvas.drawText("4321", second, second + 1, 0, 28 * sp, paint);
        if (phase != announced) {
            announced = phase;
            announceForAccessibility(word);
        }
        postInvalidateOnAnimation();
    }
}
