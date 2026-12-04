package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

/** Glass button in the styles of the design: menu entries, list entries and big action buttons. */
public class MenuButton extends View {
    /** Large italic label on the left, icon on the right (main menu). */
    public static final int MAIN = 0;
    /** Medium italic label on the left (garage lists). */
    public static final int LIST = 1;
    /** Small label on the left (secondary entries). */
    public static final int SMALL = 2;
    /** Large italic label centred (BACK / APPLY). */
    public static final int ACTION = 3;
    /** Upright label centred (Edit, Credits). */
    public static final int PLAIN = 4;
    /** Square tile with icon above a small label (Events, Mail, Shop). */
    public static final int TILE = 5;

    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int style;
    private String label;
    private String detail;
    private int icon;
    private boolean selected;
    private boolean accent;
    private boolean pressed;
    private boolean dim;
    private boolean iconLeft;
    private int swatch;

    public MenuButton(Context context, String label, int style) {
        super(context);
        this.label = label;
        this.style = style;
        setClickable(true);
        setFocusable(true);
        setContentDescription(label);
        text.setTypeface(style == PLAIN || style == TILE ? Ui.BOLD : Ui.HEAVY);
    }

    public MenuButton icon(int type) {
        icon = type;
        invalidate();
        return this;
    }

    /** Draws the icon before the label instead of at the right end. */
    public MenuButton iconLeft(int type) {
        icon = type;
        iconLeft = true;
        invalidate();
        return this;
    }

    /** Colour chip at the right end (paint options). */
    public MenuButton swatch(int color) {
        swatch = color;
        invalidate();
        return this;
    }

    public MenuButton accent(boolean on) {
        accent = on;
        invalidate();
        return this;
    }

    /** Secondary text on the right (price, value). */
    public MenuButton detail(String value) {
        detail = value;
        invalidate();
        return this;
    }

    public MenuButton onTap(Runnable action) {
        setOnClickListener(v -> action.run());
        return this;
    }

    public MenuButton dim(boolean value) {
        dim = value;
        invalidate();
        return this;
    }

    public void setLabel(String value) {
        label = value;
        setContentDescription(value);
        invalidate();
    }

    @Override
    public void setSelected(boolean value) {
        super.setSelected(value);
        selected = value;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pressed = true;
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                pressed = false;
                invalidate();
                break;
            default:
                break;
        }
        return super.onTouchEvent(e);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float inset = Ui.px(2);
        rect.set(inset, inset, w - inset, h - inset);
        float radius = Ui.px(style == ACTION ? 5 : 4);

        int top = Ui.PANEL_TOP, bottom = Ui.PANEL_BOTTOM;
        if (selected) {
            top = 0xB0305868;
            bottom = 0xC0102A36;
        }
        if (style == ACTION) {
            top = 0xD0343C44;
            bottom = 0xE0151A20;
        }
        if (pressed) {
            top = 0xD0407888;
            bottom = 0xE0183844;
        }
        Glass.plate(c, rect, radius, top, bottom, selected ? 0x00000000 : 0x60FFFFFF);
        if (selected || pressed) {
            Glass.glow(c, rect, radius, pressed && !selected ? 0.6f : 1f);
            // Light sweep from the left, like the highlighted FREE ROAM entry.
            fill.setShader(new LinearGradient(rect.left, 0, rect.right, 0, 0x5540D6F5, 0x0040D6F5,
                    Shader.TileMode.CLAMP));
            c.drawRoundRect(rect, radius, radius, fill);
            fill.setShader(null);
        }
        if (accent) {
            Glass.accent(c, rect);
        }

        int color = dim ? Ui.TEXT_DIM : Ui.TEXT;
        text.setColor(color);
        text.setTextSkewX(style == PLAIN || style == TILE ? 0f : -0.12f);
        switch (style) {
            case TILE: {
                float iconSize = h * 0.42f;
                RectF box = new RectF(w / 2 - iconSize / 2, h * 0.14f, w / 2 + iconSize / 2,
                        h * 0.14f + iconSize);
                Icons.draw(c, icon, box, color);
                text.setTextSize(h * 0.15f);
                text.setTextAlign(Paint.Align.CENTER);
                c.drawText(label, w / 2, h * 0.84f, text);
                break;
            }
            case ACTION:
            case PLAIN: {
                if (label.isEmpty() && icon != Icons.NONE) {
                    float is = h * 0.62f;
                    Icons.draw(c, icon, new RectF(w / 2 - is / 2, h / 2 - is / 2, w / 2 + is / 2, h / 2 + is / 2), color);
                    break;
                }
                text.setTextSize(style == ACTION ? h * 0.5f : h * 0.5f);
                text.setTextAlign(Paint.Align.CENTER);
                if (style == ACTION) {
                    text.setShader(new LinearGradient(0, h * 0.25f, 0, h * 0.75f, 0xFFFFFFFF, 0xFFAEB8C2,
                            Shader.TileMode.CLAMP));
                }
                c.drawText(label, w / 2, h / 2 - (text.descent() + text.ascent()) / 2, text);
                text.setShader(null);
                break;
            }
            default: {
                float size = style == MAIN ? h * 0.46f : style == LIST ? h * 0.46f : h * 0.42f;
                text.setTextSize(size);
                text.setTextAlign(Paint.Align.LEFT);
                float x = style == MAIN ? Ui.px(22) : Ui.px(16);
                boolean rightIcon = icon != Icons.NONE && !iconLeft;
                if (iconLeft) {
                    float is = h * 0.5f;
                    Icons.draw(c, icon, new RectF(x, h / 2 - is / 2, x + is, h / 2 + is / 2), color);
                    x += is + Ui.px(10);
                }
                if (swatch != 0) {
                    float sh = h * 0.42f;
                    RectF chip = new RectF(w - Ui.px(14) - sh * 1.4f, h / 2 - sh / 2, w - Ui.px(14), h / 2 + sh / 2);
                    fill.setColor(swatch);
                    c.drawRoundRect(chip, Ui.px(3), Ui.px(3), fill);
                    fill.setStyle(Paint.Style.STROKE);
                    fill.setStrokeWidth(Ui.px(1));
                    fill.setColor(0x90FFFFFF);
                    c.drawRoundRect(chip, Ui.px(3), Ui.px(3), fill);
                    fill.setStyle(Paint.Style.FILL);
                }
                float rightReserve = rightIcon ? 58 : swatch != 0 ? 22 + h / Ui.S * 0.6f : 14;
                float maxW = w - x - Ui.px(rightReserve);
                if (detail != null) {
                    maxW -= text.measureText(detail) * 0.75f + Ui.px(10);
                }
                drawFitted(c, label, x, h / 2 - (text.descent() + text.ascent()) / 2, maxW, size);
                if (rightIcon) {
                    float is = h * 0.44f;
                    RectF box = new RectF(w - Ui.px(18) - is, h / 2 - is / 2, w - Ui.px(18), h / 2 + is / 2);
                    Icons.draw(c, icon, box, color);
                }
                if (detail != null) {
                    text.setTextSize(size * 0.72f);
                    text.setTypeface(Ui.BOLD);
                    text.setTextSkewX(0);
                    text.setTextAlign(Paint.Align.RIGHT);
                    text.setColor(selected ? Ui.CYAN : Ui.TEXT_DIM);
                    float right = w - Ui.px(rightReserve + 2);
                    c.drawText(detail, right, h / 2 - (text.descent() + text.ascent()) / 2, text);
                    text.setTypeface(Ui.HEAVY);
                }
                break;
            }
        }
    }

    /** Draws a label, wrapping to two lines or shrinking if it does not fit. */
    private void drawFitted(Canvas c, String value, float x, float baseline, float maxW, float size) {
        if (text.measureText(value) <= maxW) {
            c.drawText(value, x, baseline, text);
            return;
        }
        int space = value.indexOf(' ');
        if (space > 0) {
            text.setTextSize(size * 0.82f);
            String a = value.substring(0, space), b = value.substring(space + 1);
            float lh = text.getTextSize() * 0.98f;
            c.drawText(a, x, baseline - lh / 2, text);
            c.drawText(b, x, baseline + lh / 2, text);
            text.setTextSize(size);
            return;
        }
        text.setTextSize(size * maxW / text.measureText(value));
        c.drawText(value, x, baseline, text);
        text.setTextSize(size);
    }
}
