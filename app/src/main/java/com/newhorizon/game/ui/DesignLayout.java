package com.newhorizon.game.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * Places children at design-image coordinates. Each child is pinned to the left, right or centre
 * of the screen (and top, bottom or centre), so screens wider or taller than the 1376x768 design
 * keep the same margins as the design instead of stretching.
 */
public class DesignLayout extends ViewGroup {
    public static final int START = 0, END = 1, CENTER = 2;

    public DesignLayout(Context context) {
        super(context);
        setClipChildren(false);
    }

    public static class Params extends ViewGroup.LayoutParams {
        public float x, y, w, h;
        public int hAnchor = START, vAnchor = CENTER;

        public Params(float x, float y, float w, float h) {
            super(0, 0);
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        public Params anchor(int horizontal, int vertical) {
            hAnchor = horizontal;
            vAnchor = vertical;
            return this;
        }
    }

    /** Adds a child at design rectangle (x, y, w, h) with the given anchors. */
    public <T extends View> T put(T child, float x, float y, float w, float h, int hAnchor, int vAnchor) {
        addView(child, new Params(x, y, w, h).anchor(hAnchor, vAnchor));
        return child;
    }

    /** Adds a child that fills the whole layout. */
    public <T extends View> T fill(T child) {
        Params p = new Params(-1, -1, -1, -1);
        addView(child, p);
        return child;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(w, h);
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            Params p = (Params) child.getLayoutParams();
            int cw = p.w < 0 ? w : Ui.ipx(p.w);
            int ch = p.h < 0 ? h : Ui.ipx(p.h);
            child.measure(MeasureSpec.makeMeasureSpec(cw, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(ch, MeasureSpec.EXACTLY));
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l, h = b - t;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            Params p = (Params) child.getLayoutParams();
            if (p.w < 0) {
                child.layout(0, 0, w, h);
                continue;
            }
            int left = Math.round(place(p.x, p.hAnchor, w, Ui.DESIGN_W));
            int top = Math.round(place(p.y, p.vAnchor, h, Ui.DESIGN_H));
            child.layout(left, top, left + child.getMeasuredWidth(), top + child.getMeasuredHeight());
        }
    }

    private static float place(float v, int anchor, int size, float design) {
        switch (anchor) {
            case END:
                return size - (design - v) * Ui.S;
            case CENTER:
                return size / 2f + (v - design / 2f) * Ui.S;
            default:
                return v * Ui.S;
        }
    }

    @Override
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof Params;
    }
}
