package com.newhorizon.game.ui;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

/** Draws the frosted glass plates, cyan glow and orange corner accents used across the UI. */
public final class Glass {
    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        stroke.setStyle(Paint.Style.STROKE);
    }

    private Glass() {}

    public static void plate(Canvas c, RectF r, float radius, int top, int bottom, int border) {
        fill.setShader(new LinearGradient(0, r.top, 0, r.bottom, top, bottom, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, radius, radius, fill);
        fill.setShader(null);
        // Sheen along the top edge.
        fill.setShader(new LinearGradient(0, r.top, 0, r.top + r.height() * 0.45f,
                0x22FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, radius, radius, fill);
        fill.setShader(null);
        stroke.setStrokeWidth(Math.max(1f, Ui.px(1.2f)));
        stroke.setColor(border);
        c.drawRoundRect(r, radius, radius, stroke);
    }

    public static void panel(Canvas c, RectF r) {
        plate(c, r, Ui.px(6), Ui.PANEL_TOP, Ui.PANEL_BOTTOM, Ui.BORDER);
    }

    /** Cyan selection glow around r, strength 0..1. */
    public static void glow(Canvas c, RectF r, float radius, float strength) {
        float[] widths = {14, 9, 5, 2.2f};
        int[] alphas = {18, 34, 70, 255};
        RectF g = new RectF();
        for (int i = 0; i < widths.length; i++) {
            stroke.setStrokeWidth(Ui.px(widths[i]));
            int a = Math.round(alphas[i] * strength);
            stroke.setColor((a << 24) | (Ui.CYAN & 0x00FFFFFF));
            g.set(r);
            c.drawRoundRect(g, radius, radius, stroke);
        }
    }

    /** Small orange bar in the top-right corner, as on the design's buttons. */
    public static void accent(Canvas c, RectF r) {
        fill.setColor(Ui.ORANGE);
        float w = Ui.px(16), h = Math.max(2f, Ui.px(3));
        float x = r.right - Ui.px(8) - w;
        float y = r.top + Ui.px(5);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), h / 2, h / 2, fill);
        fill.setColor(0x55F5A028);
        c.drawRoundRect(new RectF(x - Ui.px(2), y - Ui.px(2), x + w + Ui.px(2), y + h + Ui.px(2)),
                h, h, fill);
    }
}
