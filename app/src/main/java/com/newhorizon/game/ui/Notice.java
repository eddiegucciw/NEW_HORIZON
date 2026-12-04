package com.newhorizon.game.ui;

import android.app.Activity;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

/** Short message that slides in at the bottom centre and fades out. */
public final class Notice {
    private Notice() {}

    public static void show(Activity activity, String message) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        TextView t = Ui.text(activity, message, 20, Ui.TEXT, Ui.BOLD);
        t.setGravity(Gravity.CENTER);
        int pad = Ui.ipx(14);
        t.setPadding(pad * 2, pad, pad * 2, pad);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xE0101820);
        bg.setStroke(Math.max(1, Ui.ipx(1.5f)), Ui.CYAN);
        bg.setCornerRadius(Ui.px(6));
        t.setBackground(bg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        lp.bottomMargin = Ui.ipx(120);
        root.addView(t, lp);
        t.setAlpha(0f);
        t.setTranslationY(Ui.px(20));
        t.animate().alpha(1f).translationY(0).setDuration(180).withEndAction(() ->
                t.animate().alpha(0f).setStartDelay(1800).setDuration(300)
                        .withEndAction(() -> root.removeView(t)).start()).start();
    }
}
