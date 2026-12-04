package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

/** Field showing the chosen option with a chevron; tapping opens the option list below it. */
public class Dropdown extends View {
    public interface Listener {
        void onChosen(int index);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final String[] options;
    private int index;
    private int leadingIcon = Icons.NONE;
    private final Listener listener;

    public Dropdown(Context context, String[] options, int index, Listener listener) {
        super(context);
        this.options = options;
        this.index = Math.max(0, Math.min(options.length - 1, index));
        this.listener = listener;
        setClickable(true);
        setOnClickListener(v -> open());
    }

    public Dropdown leadingIcon(int icon) {
        leadingIcon = icon;
        return this;
    }

    public int getIndex() {
        return index;
    }

    private void open() {
        LinearLayout list = new LinearLayout(getContext());
        list.setOrientation(LinearLayout.VERTICAL);
        PopupWindow popup = new PopupWindow(list, getWidth(), LinearLayout.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(0xF0121820));
        popup.setOutsideTouchable(true);
        for (int i = 0; i < options.length; i++) {
            final int choice = i;
            MenuButton item = new MenuButton(getContext(), options[i], MenuButton.SMALL);
            item.setSelected(i == index);
            item.setOnClickListener(v -> {
                popup.dismiss();
                index = choice;
                invalidate();
                if (listener != null) {
                    listener.onChosen(choice);
                }
            });
            list.addView(item, new LinearLayout.LayoutParams(getWidth(), Math.max(getHeight(), Ui.ipx(40))));
        }
        popup.showAsDropDown(this, 0, Ui.ipx(2), Gravity.START);
    }

    @Override
    protected void onDraw(Canvas c) {
        float in = Ui.px(1);
        r.set(in, in, getWidth() - in, getHeight() - in);
        Glass.plate(c, r, Ui.px(3), 0xA0283038, 0xC0141A20, 0x70FFFFFF);
        float h = getHeight();
        float x = Ui.px(10);
        if (leadingIcon != Icons.NONE) {
            float s = h * 0.72f;
            Icons.draw(c, leadingIcon, new RectF(x, h / 2 - s / 2, x + s, h / 2 + s / 2), Ui.TEXT);
            x += s + Ui.px(8);
        }
        paint.setTypeface(Ui.REGULAR);
        paint.setTextSize(h * 0.52f);
        paint.setColor(Ui.TEXT);
        paint.setTextAlign(Paint.Align.LEFT);
        String label = options[index];
        if (leadingIcon == Icons.NONE || !label.isEmpty()) {
            c.drawText(label, x, h / 2 - (paint.descent() + paint.ascent()) / 2, paint);
        }
        float s = h * 0.7f;
        paint.setColor(0x60FFFFFF);
        c.drawRect(getWidth() - s - Ui.px(14), h * 0.2f, getWidth() - s - Ui.px(13), h * 0.8f, paint);
        Icons.draw(c, Icons.CHEVRON, new RectF(getWidth() - s - Ui.px(6), h / 2 - s / 2,
                getWidth() - Ui.px(6), h / 2 + s / 2), Ui.TEXT);
    }
}
