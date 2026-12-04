package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

/** A car picture in a glass frame (garage car strip). */
public class CarThumb extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF r = new RectF();
    private Bitmap bitmap;

    public CarThumb(Context c) {
        super(c);
        setClickable(true);
    }

    public void setBitmap(Bitmap b) {
        bitmap = b;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float in = Ui.px(1);
        r.set(in, in, getWidth() - in, getHeight() - in);
        Glass.plate(c, r, Ui.px(4), 0x60202830, 0x90101418, isPressed() ? Ui.CYAN : 0x50FFFFFF);
        if (bitmap != null) {
            float bw = bitmap.getWidth(), bh = bitmap.getHeight();
            float s = Math.min((r.width() - in * 4) / bw, (r.height() - in * 4) / bh);
            float dw = bw * s, dh = bh * s;
            RectF d = new RectF(r.centerX() - dw / 2, r.centerY() - dh / 2, r.centerX() + dw / 2,
                    r.centerY() + dh / 2);
            c.drawBitmap(bitmap, new Rect(0, 0, (int) bw, (int) bh), d, p);
        }
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }
}
