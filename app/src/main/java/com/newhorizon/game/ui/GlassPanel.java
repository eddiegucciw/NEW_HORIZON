package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.widget.FrameLayout;

/** A frosted glass panel that can hold other views. */
public class GlassPanel extends FrameLayout {
    private final RectF rect = new RectF();

    public GlassPanel(Context context) {
        super(context);
        setWillNotDraw(false);
    }

    public GlassPanel faded(float a) {
        setAlpha(a);
        return this;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float inset = Ui.px(1);
        rect.set(inset, inset, getWidth() - inset, getHeight() - inset);
        Glass.panel(canvas, rect);
    }
}
