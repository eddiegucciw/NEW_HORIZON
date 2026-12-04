package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Label and value on one line with a bar underneath (garage overview). */
public class StatRow extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final String label;
    private String value;
    private float fraction;
    private boolean bar = true;

    public StatRow(Context c, String label, String value, float fraction) {
        super(c);
        this.label = label;
        this.value = value;
        this.fraction = Math.max(0, Math.min(1, fraction));
    }

    public StatRow noBar() {
        bar = false;
        return this;
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float base = bar ? h * 0.5f : h * 0.66f;
        p.setTypeface(Ui.HEAVY);
        p.setTextSkewX(-0.1f);
        p.setTextSize(Ui.px(17));
        p.setColor(Ui.TEXT_DIM);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText(label, Ui.px(4), base, p);
        p.setTypeface(Ui.BOLD);
        p.setTextSkewX(0);
        p.setTextSize(Ui.px(bar ? 19 : 22));
        p.setColor(bar ? Ui.TEXT : Ui.CYAN);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText(value, w - Ui.px(4), base, p);
        if (bar) {
            float th = Math.max(2f, Ui.px(5));
            float y = h * 0.74f;
            p.setColor(0x40FFFFFF);
            r.set(Ui.px(4), y - th / 2, w - Ui.px(4), y + th / 2);
            c.drawRoundRect(r, th / 2, th / 2, p);
            p.setColor(Ui.CYAN);
            r.right = r.left + (w - Ui.px(8)) * fraction;
            c.drawRoundRect(r, th / 2, th / 2, p);
        }
    }
}
