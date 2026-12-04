package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

/** Thin track with a cyan fill and a round knob; value 0..1, optional notches. */
public class Slider extends View {
    public interface Listener {
        void onChanged(float value);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float value;
    private int steps; // 0 = continuous
    private final Listener listener;

    public Slider(Context context, float initial, int steps, Listener listener) {
        super(context);
        this.value = clamp(initial);
        this.steps = steps;
        this.listener = listener;
        setClickable(true);
    }

    public float getValue() {
        return value;
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private float knobRadius() {
        return Math.min(getHeight() * 0.45f, Ui.px(10));
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float k = knobRadius();
        float v = clamp((e.getX() - k) / (getWidth() - 2 * k));
        if (steps > 1) {
            v = Math.round(v * (steps - 1)) / (float) (steps - 1);
        }
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                // fall through
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                if (v != value) {
                    value = v;
                    invalidate();
                    if (listener != null) {
                        listener.onChanged(value);
                    }
                }
                return true;
            default:
                return true;
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        float k = knobRadius();
        float cy = getHeight() / 2f;
        float th = Math.max(2f, Ui.px(4));
        float left = k, right = getWidth() - k;
        paint.setShader(null);
        paint.setColor(0x60FFFFFF);
        r.set(left, cy - th / 2, right, cy + th / 2);
        c.drawRoundRect(r, th / 2, th / 2, paint);
        if (steps > 1) {
            for (int i = 0; i < steps; i++) {
                float x = left + (right - left) * i / (steps - 1);
                c.drawCircle(x, cy, th * 0.9f, paint);
            }
        }
        float x = left + (right - left) * value;
        paint.setShader(new LinearGradient(left, 0, x, 0, Ui.CYAN_DEEP, Ui.CYAN, Shader.TileMode.CLAMP));
        r.set(left, cy - th / 2, x, cy + th / 2);
        c.drawRoundRect(r, th / 2, th / 2, paint);
        paint.setShader(null);
        paint.setColor(0x4040D6F5);
        c.drawCircle(x, cy, k * 1.35f, paint);
        paint.setColor(0xFFE8ECF0);
        c.drawCircle(x, cy, k, paint);
        paint.setColor(0xFF8090A0);
        c.drawCircle(x, cy, k * 0.35f, paint);
    }
}
