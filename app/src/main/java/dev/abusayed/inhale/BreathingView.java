package dev.abusayed.inhale;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;

final class BreathingView extends View {
    private static final int PHASE_MS = 4000;
    private final Paint square = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float sp;
    private static final String PROMPT = "Tap to start";
    // Elapsed while paused, uptime of the cycle origin while running.
    private long clock;
    private int announced = -1;

    BreathingView(Context context) {
        super(context);
        setContentDescription("Box breathing. Tap to start or pause");
        setBackgroundColor(context.getColor(R.color.background));
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        sp = metrics.scaledDensity;
        square.setStrokeWidth(3 * metrics.density);
        label.setTextAlign(Paint.Align.CENTER);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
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
        int time = running ? (int) ((SystemClock.uptimeMillis() - clock) % 16000) : 0;
        int phase = time / PHASE_MS;
        int second = time % PHASE_MS / 1000;
        float t = Math.min(1f, (time % 8000) / 4000f);
        if (phase >= 2) t = 1 - t;
        float growth = t * t * (3 - 2 * t);

        float side = Math.min(getWidth(), getHeight()) * .7f * (.4f + .6f * growth);
        float half = side / 2, radius = side * .28f;
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        square.setStyle(Paint.Style.FILL);
        square.setColor(0x2e7fd1b9);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, square);
        square.setStyle(Paint.Style.STROKE);
        square.setColor(0xff7fd1b9);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, square);

        label.setColor(0xffe6edf3);
        if (!running) {
            label.setTextSize(Math.min(18 * sp, side / 6));
            canvas.drawText(PROMPT, 0, -(label.ascent() + label.descent()) / 2, label);
            return;
        }
        String word = phase == 0 ? "Inhale" : phase == 2 ? "Exhale" : "Hold";
        label.setTextSize(28 * sp);
        canvas.drawText(word, 0, -sp, label);
        label.setColor(0xff7fd1b9);
        label.setTextSize(18 * sp);
        canvas.drawText("4321", second, second + 1, 0, 28 * sp, label);
        if (phase != announced) {
            announced = phase;
            announceForAccessibility(word);
        }
        postInvalidateOnAnimation();
    }
}
