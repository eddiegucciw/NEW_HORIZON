package com.newhorizon.game.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;

/**
 * Shared look of the interface. All layout is expressed in the coordinates of the 1376x768 design
 * images in design/; {@link #S} converts design pixels to screen pixels.
 */
public final class Ui {
    public static final float DESIGN_W = 1376f;
    public static final float DESIGN_H = 768f;

    public static final int CYAN = Color.rgb(64, 214, 245);
    public static final int CYAN_DEEP = Color.rgb(0, 170, 220);
    public static final int ORANGE = Color.rgb(245, 160, 40);
    public static final int GOLD = Color.rgb(240, 192, 40);
    public static final int TEXT = Color.rgb(232, 236, 240);
    public static final int TEXT_DIM = Color.rgb(160, 172, 184);
    public static final int GREEN = Color.rgb(96, 220, 96);
    public static final int PANEL_TOP = Color.argb(150, 44, 54, 66);
    public static final int PANEL_BOTTOM = Color.argb(185, 14, 20, 28);
    public static final int BORDER = Color.argb(70, 255, 255, 255);

    /** Design pixel to screen pixel. */
    public static float S = 1f;

    public static Typeface HEAVY;   // menu labels: bold condensed italic
    public static Typeface BOLD;    // headings without slant
    public static Typeface REGULAR; // body text

    private Ui() {}

    public static void init(Activity activity) {
        Point size = new Point();
        activity.getWindowManager().getDefaultDisplay().getRealSize(size);
        float w = Math.max(size.x, size.y);
        float h = Math.min(size.x, size.y);
        S = Math.min(h / DESIGN_H, w / DESIGN_W);
        HEAVY = Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC);
        BOLD = Typeface.create("sans-serif-condensed", Typeface.BOLD);
        REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);
    }

    public static float px(float design) {
        return design * S;
    }

    public static int ipx(float design) {
        return Math.round(design * S);
    }

    public static TextView text(android.content.Context c, String value, float designSize,
                                int color, Typeface face) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextColor(color);
        t.setTypeface(face);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, px(designSize));
        t.setIncludeFontPadding(false);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setSingleLine(false);
        return t;
    }

    public static String money(long value) {
        return String.format(java.util.Locale.US, "%,d", value);
    }
}
