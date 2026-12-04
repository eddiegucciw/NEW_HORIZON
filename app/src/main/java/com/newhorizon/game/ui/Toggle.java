package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Pill switch as in the settings design: grey knob when off, cyan track when on. */
public class Toggle extends View {
    public interface Listener {
        void onChanged(boolean value);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private boolean on;
    private Listener listener;

    public Toggle(Context context, boolean initial, Listener listener) {
        super(context);
        on = initial;
        this.listener = listener;
        setClickable(true);
        setOnClickListener(v -> {
            on = !on;
            invalidate();
            if (this.listener != null) {
                this.listener.onChanged(on);
            }
        });
    }

    public boolean isOn() {
        return on;
    }

    @Override
    protected void onDraw(Canvas c) {
        float h = Math.min(getHeight(), Ui.px(28));
        float w = Math.min(getWidth(), h * 1.75f);
        float l = getWidth() - w, t = (getHeight() - h) / 2;
        r.set(l, t, l + w, t + h);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(on ? 0xC02AA8C8 : 0x90202830);
        c.drawRoundRect(r, h / 2, h / 2, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.px(1.2f));
        paint.setColor(on ? Ui.CYAN : 0x80FFFFFF);
        c.drawRoundRect(r, h / 2, h / 2, paint);
        paint.setStyle(Paint.Style.FILL);
        float knob = h * 0.38f;
        float cx = on ? r.right - h / 2 : r.left + h / 2;
        paint.setColor(on ? 0xFFFFFFFF : 0xFFB8C0C8);
        c.drawCircle(cx, r.centerY(), knob, paint);
    }
}
