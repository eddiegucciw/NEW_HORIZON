package com.newhorizon.game.screens;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.ui.BitmapCache;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.Icons;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.PlayerHud;
import com.newhorizon.game.ui.Ui;

/** Pieces shared by several screens. */
final class Kit {
    private Kit() {}

    static final int S = DesignLayout.START, E = DesignLayout.END, C = DesignLayout.CENTER;

    /** Back arrow plate and title in the top-left corner, as on the garage design. */
    static TextView header(DesignLayout d, MainActivity app, String title) {
        MenuButton back = new MenuButton(app, "", MenuButton.PLAIN).icon(Icons.BACK);
        back.setContentDescription("Back");
        back.onTap(app::goBack);
        d.put(back, 18, 18, 64, 42, S, S);
        TextView t = Ui.text(app, title, 28, Ui.TEXT, Ui.HEAVY);
        d.put(t, 98, 18, 420, 42, S, S);
        return t;
    }

    static PlayerHud hud(DesignLayout d, MainActivity app) {
        PlayerHud hud = new PlayerHud(app, app.getEngine().getProfile());
        d.put(hud, PlayerHud.X, PlayerHud.Y, PlayerHud.W, PlayerHud.H, E, S);
        return hud;
    }

    static ImageView emblem(Context c) {
        ImageView logo = new ImageView(c);
        logo.setImageBitmap(BitmapCache.get(c.getResources(), R.drawable.logo_emblem));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return logo;
    }

    /** Vertical list inside a scroll view; rows are added with {@link #row}. */
    static LinearLayout list(DesignLayout d, float x, float y, float w, float h, int hAnchor) {
        ScrollView scroll = new ScrollView(d.getContext());
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        LinearLayout list = new LinearLayout(d.getContext());
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.ipx(6);
        list.setPadding(pad, pad, pad, pad);
        scroll.addView(list);
        d.put(scroll, x - 6, y - 6, w + 12, h + 12, hAnchor, C);
        return list;
    }

    static <T extends View> T row(LinearLayout list, T view, float height, float gapBefore) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.ipx(height));
        lp.topMargin = list.getChildCount() == 0 ? 0 : Ui.ipx(gapBefore);
        list.addView(view, lp);
        return view;
    }

    /** "$18K" style short prices for tight rows. */
    static String shortPrice(long value) {
        if (value == 0) return "FREE";
        if (value >= 1000 && value % 1000 == 0) return "$" + value / 1000 + "K";
        if (value >= 1000) return String.format(java.util.Locale.US, "$%.1fK", value / 1000f);
        return "$" + value;
    }

    interface TextResult {
        void onText(String value);
    }

    /** Simple text entry dialog (names, licence plates). */
    static void askText(MainActivity app, String title, String current, int maxLength, boolean caps,
                        TextResult result) {
        EditText input = new EditText(app);
        input.setText(current);
        input.setSingleLine(true);
        input.setSelectAllOnFocus(true);
        input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(maxLength)});
        if (caps) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        }
        int pad = Ui.ipx(20);
        LinearLayout box = new LinearLayout(app);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(app, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(title)
                .setView(box)
                .setPositiveButton("OK", (dlg, which) -> {
                    String v = input.getText().toString().trim();
                    if (!v.isEmpty()) {
                        result.onText(caps ? v.toUpperCase(java.util.Locale.US) : v);
                    }
                    app.hideSystemBars();
                })
                .setNegativeButton("Cancel", (dlg, which) -> app.hideSystemBars())
                .show();
    }

    static void message(MainActivity app, String title, String body) {
        new AlertDialog.Builder(app, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(title)
                .setMessage(body)
                .setPositiveButton("OK", (dlg, which) -> app.hideSystemBars())
                .show();
    }
}
