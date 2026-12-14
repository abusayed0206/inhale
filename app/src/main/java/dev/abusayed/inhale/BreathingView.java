package dev.abusayed.inhale;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;

final class BreathingView extends View {
    private static final int PHASE_MS = 4000;
    private static final String[] COUNT = {"4", "3", "2", "1"};
    private final Paint square = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint timer = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] phases;
    private final String prompt;
    private long started, elapsed;
    private int announced = -1;
    private boolean running;

    BreathingView(Context context) {
        super(context);
        String hold = context.getString(R.string.hold);
        phases = new String[]{context.getString(R.string.app_name), hold,
                context.getString(R.string.exhale), hold};
        prompt = context.getString(R.string.start);
        setContentDescription(context.getString(R.string.description));
        setBackgroundColor(context.getColor(R.color.background));
        square.setColor(context.getColor(R.color.mint));
        square.setStrokeWidth(3 * getResources().getDisplayMetrics().density);
        label.setTextAlign(Paint.Align.CENTER);
        label.setColor(context.getColor(R.color.text));
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setTextSize(sp(28));
        timer.setTextAlign(Paint.Align.CENTER);
        timer.setColor(square.getColor());
        timer.setTextSize(sp(18));
        setFocusable(true);
        setOnClickListener(v -> {
            if (running) {
                pause();
            } else {
                started = SystemClock.uptimeMillis() - elapsed;
                running = true;
                setKeepScreenOn(true);
                invalidate();
            }
        });
    }

    private float sp(int size) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size,
                getResources().getDisplayMetrics());
    }

    void pause() {
        if (!running) return;
        elapsed = SystemClock.uptimeMillis() - started;
        running = false;
        announced = -1;
        setKeepScreenOn(false);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        long time = running ? SystemClock.uptimeMillis() - started : 0;
        int phase = (int) (time / PHASE_MS % 4);
        int offset = (int) (time % PHASE_MS);
        float growth = 0;
        if (phase == 1) growth = 1;
        if (phase == 0 || phase == 2) {
            growth = (float) (0.5 - 0.5 * Math.cos(Math.PI * offset / PHASE_MS));
            if (phase == 2) growth = 1 - growth;
        }

        float side = Math.min(getWidth(), getHeight()) * .7f * (.4f + .6f * growth);
        float half = side / 2, radius = side * .28f;
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        square.setStyle(Paint.Style.FILL);
        square.setAlpha(46);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, square);
        square.setStyle(Paint.Style.STROKE);
        square.setAlpha(255);
        canvas.drawRoundRect(-half, -half, half, half, radius, radius, square);

        float baseline = -(label.ascent() + label.descent()) / 2;
        if (!running) {
            int split = prompt.lastIndexOf(' ');
            if (split > 0 && label.measureText(prompt) > side * .9f) {
                float gap = label.getTextSize() * .55f;
                canvas.drawText(prompt, 0, split, 0, baseline - gap, label);
                canvas.drawText(prompt, split + 1, prompt.length(), 0, baseline + gap, label);
            } else {
                canvas.drawText(prompt, 0, baseline, label);
            }
            return;
        }
        canvas.drawText(phases[phase], 0, baseline - timer.getTextSize() * .65f, label);
        canvas.drawText(COUNT[offset / 1000], 0, label.getTextSize(), timer);
        if (phase != announced) {
            announced = phase;
            announceForAccessibility(phases[phase]);
        }
        postInvalidateOnAnimation();
    }
}
