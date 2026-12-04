package com.newhorizon.game.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Line icons drawn in code, so they stay sharp at every screen size. */
public final class Icons {
    public static final int NONE = 0, FLAG = 1, WRENCH = 2, PERSON = 3, PEOPLE = 4, GEAR = 5,
            TROPHY = 6, MAIL = 7, CART = 8, BACK = 9, GAMEPAD = 10, CHEVRON = 11, SIGNAL = 12,
            WIFI = 13, BATTERY = 14, CASH = 15, GOLD = 16, CAR = 17, CHECK = 18, LOCK = 19;

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path path = new Path();
    private static final RectF r = new RectF();

    private Icons() {}

    /** Draws icon type inside box (square-ish) in colour. */
    public static void draw(Canvas c, int type, RectF box, int color) {
        float s = Math.min(box.width(), box.height());
        float cx = box.centerX(), cy = box.centerY();
        float u = s / 24f; // icons are designed on a 24-unit grid
        float x0 = cx - 12 * u, y0 = cy - 12 * u;
        p.setColor(color);
        p.setStrokeWidth(Math.max(1.5f, 1.9f * u));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStyle(Paint.Style.STROKE);
        path.reset();
        switch (type) {
            case FLAG: {
                c.drawLine(x0 + 5 * u, y0 + 3 * u, x0 + 5 * u, y0 + 22 * u, p);
                p.setStyle(Paint.Style.FILL);
                float cell = 3.5f * u;
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 4; col++) {
                        if ((row + col) % 2 == 0) {
                            float l = x0 + 6 * u + col * cell, t = y0 + 4 * u + row * cell;
                            c.drawRect(l, t, l + cell, t + cell, p);
                        }
                    }
                }
                p.setStyle(Paint.Style.STROKE);
                c.drawRect(x0 + 6 * u, y0 + 4 * u, x0 + 6 * u + 4 * cell, y0 + 4 * u + 3 * cell, p);
                break;
            }
            case WRENCH: {
                c.drawLine(x0 + 5 * u, y0 + 19 * u, x0 + 14 * u, y0 + 10 * u, p);
                r.set(x0 + 12 * u, y0 + 3 * u, x0 + 21 * u, y0 + 12 * u);
                c.drawArc(r, 100, 290, false, p);
                c.drawLine(x0 + 19 * u, y0 + 19 * u, x0 + 10 * u, y0 + 10 * u, p);
                r.set(x0 + 3 * u, y0 + 3 * u, x0 + 11 * u, y0 + 11 * u);
                c.drawArc(r, -80, 290, false, p);
                break;
            }
            case PERSON: {
                c.drawCircle(x0 + 10 * u, y0 + 7.5f * u, 4 * u, p);
                r.set(x0 + 3 * u, y0 + 13 * u, x0 + 17 * u, y0 + 27 * u);
                c.drawArc(r, 180, 180, false, p);
                // Pencil to the right (edit person).
                c.drawLine(x0 + 16 * u, y0 + 20 * u, x0 + 22 * u, y0 + 14 * u, p);
                break;
            }
            case PEOPLE: {
                c.drawCircle(x0 + 9 * u, y0 + 8 * u, 3.6f * u, p);
                r.set(x0 + 2.5f * u, y0 + 14 * u, x0 + 15.5f * u, y0 + 27 * u);
                c.drawArc(r, 180, 180, false, p);
                c.drawCircle(x0 + 16.5f * u, y0 + 7 * u, 3 * u, p);
                r.set(x0 + 13 * u, y0 + 12.5f * u, x0 + 23 * u, y0 + 23 * u);
                c.drawArc(r, 200, 140, false, p);
                break;
            }
            case GEAR: {
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 8; i++) {
                    c.save();
                    c.rotate(i * 45f, cx, cy);
                    c.drawRoundRect(new RectF(cx - 2.2f * u, cy - 10.5f * u, cx + 2.2f * u, cy - 6 * u),
                            u, u, p);
                    c.restore();
                }
                c.drawCircle(cx, cy, 7.5f * u, p);
                p.setColor(0xFF10161D);
                c.drawCircle(cx, cy, 3.2f * u, p);
                p.setColor(color);
                break;
            }
            case TROPHY: {
                path.moveTo(x0 + 7 * u, y0 + 3 * u);
                path.lineTo(x0 + 17 * u, y0 + 3 * u);
                path.lineTo(x0 + 17 * u, y0 + 9 * u);
                path.quadTo(x0 + 17 * u, y0 + 15 * u, x0 + 12 * u, y0 + 15 * u);
                path.quadTo(x0 + 7 * u, y0 + 15 * u, x0 + 7 * u, y0 + 9 * u);
                path.close();
                c.drawPath(path, p);
                r.set(x0 + 2.5f * u, y0 + 4.5f * u, x0 + 8 * u, y0 + 10.5f * u);
                c.drawArc(r, 90, 180, false, p);
                r.set(x0 + 16 * u, y0 + 4.5f * u, x0 + 21.5f * u, y0 + 10.5f * u);
                c.drawArc(r, -90, 180, false, p);
                c.drawLine(x0 + 12 * u, y0 + 15 * u, x0 + 12 * u, y0 + 19 * u, p);
                c.drawLine(x0 + 7.5f * u, y0 + 21 * u, x0 + 16.5f * u, y0 + 21 * u, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x0 + 12 * u, y0 + 8.5f * u, 1.8f * u, p);
                break;
            }
            case MAIL: {
                r.set(x0 + 2.5f * u, y0 + 5.5f * u, x0 + 21.5f * u, y0 + 18.5f * u);
                c.drawRoundRect(r, 1.5f * u, 1.5f * u, p);
                path.moveTo(x0 + 3 * u, y0 + 6.5f * u);
                path.lineTo(x0 + 12 * u, y0 + 13 * u);
                path.lineTo(x0 + 21 * u, y0 + 6.5f * u);
                c.drawPath(path, p);
                break;
            }
            case CART: {
                path.moveTo(x0 + 2 * u, y0 + 4 * u);
                path.lineTo(x0 + 5 * u, y0 + 4 * u);
                path.lineTo(x0 + 7.5f * u, y0 + 15 * u);
                path.lineTo(x0 + 19 * u, y0 + 15 * u);
                path.lineTo(x0 + 21.5f * u, y0 + 7 * u);
                path.lineTo(x0 + 6 * u, y0 + 7 * u);
                c.drawPath(path, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x0 + 9 * u, y0 + 19.5f * u, 1.8f * u, p);
                c.drawCircle(x0 + 17.5f * u, y0 + 19.5f * u, 1.8f * u, p);
                break;
            }
            case BACK: {
                path.moveTo(x0 + 15 * u, y0 + 4 * u);
                path.lineTo(x0 + 7 * u, y0 + 12 * u);
                path.lineTo(x0 + 15 * u, y0 + 20 * u);
                p.setStrokeWidth(2.8f * u);
                c.drawPath(path, p);
                break;
            }
            case CHEVRON: {
                path.moveTo(x0 + 6 * u, y0 + 9 * u);
                path.lineTo(x0 + 12 * u, y0 + 15 * u);
                path.lineTo(x0 + 18 * u, y0 + 9 * u);
                c.drawPath(path, p);
                break;
            }
            case GAMEPAD: {
                path.moveTo(x0 + 7 * u, y0 + 7 * u);
                path.lineTo(x0 + 17 * u, y0 + 7 * u);
                path.quadTo(x0 + 22 * u, y0 + 7 * u, x0 + 22.5f * u, y0 + 15 * u);
                path.quadTo(x0 + 23 * u, y0 + 19.5f * u, x0 + 19 * u, y0 + 18 * u);
                path.lineTo(x0 + 16 * u, y0 + 15 * u);
                path.lineTo(x0 + 8 * u, y0 + 15 * u);
                path.lineTo(x0 + 5 * u, y0 + 18 * u);
                path.quadTo(x0 + 1 * u, y0 + 19.5f * u, x0 + 1.5f * u, y0 + 15 * u);
                path.quadTo(x0 + 2 * u, y0 + 7 * u, x0 + 7 * u, y0 + 7 * u);
                path.close();
                c.drawPath(path, p);
                c.drawLine(x0 + 5 * u, y0 + 11 * u, x0 + 9 * u, y0 + 11 * u, p);
                c.drawLine(x0 + 7 * u, y0 + 9 * u, x0 + 7 * u, y0 + 13 * u, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x0 + 16 * u, y0 + 10.5f * u, 1.1f * u, p);
                c.drawCircle(x0 + 18.5f * u, y0 + 12.5f * u, 1.1f * u, p);
                break;
            }
            case SIGNAL: {
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 4; i++) {
                    float h = (5 + i * 4.5f) * u;
                    float l = x0 + (3 + i * 5) * u;
                    c.drawRoundRect(new RectF(l, y0 + 21 * u - h, l + 3.2f * u, y0 + 21 * u), u * 0.6f,
                            u * 0.6f, p);
                }
                break;
            }
            case WIFI: {
                for (int i = 1; i <= 3; i++) {
                    float rad = i * 5.5f * u;
                    r.set(cx - rad, y0 + 19 * u - rad, cx + rad, y0 + 19 * u + rad);
                    c.drawArc(r, 225, 90, false, p);
                }
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, y0 + 19 * u, 1.8f * u, p);
                break;
            }
            case CASH: {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFFB8C2CC);
                c.drawCircle(cx, cy, 11 * u, p);
                p.setColor(0xFF39424C);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Ui.BOLD);
                p.setTextSize(17 * u);
                c.drawText("$", cx, cy + 6 * u, p);
                break;
            }
            case GOLD: {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFFE2B230);
                c.drawCircle(cx, cy, 11 * u, p);
                p.setColor(0xFFF7D464);
                c.drawCircle(cx, cy, 8 * u, p);
                p.setColor(0xFF9A6B10);
                c.drawRect(cx - 4.5f * u, cy - 2.5f * u, cx + 4.5f * u, cy + 3 * u, p);
                break;
            }
            case CAR: {
                path.moveTo(x0 + 2 * u, y0 + 16 * u);
                path.lineTo(x0 + 3 * u, y0 + 12 * u);
                path.lineTo(x0 + 8 * u, y0 + 11 * u);
                path.lineTo(x0 + 12 * u, y0 + 7.5f * u);
                path.lineTo(x0 + 17 * u, y0 + 8 * u);
                path.lineTo(x0 + 21.5f * u, y0 + 12 * u);
                path.lineTo(x0 + 22 * u, y0 + 16 * u);
                path.close();
                c.drawPath(path, p);
                c.drawCircle(x0 + 7 * u, y0 + 16.5f * u, 2.4f * u, p);
                c.drawCircle(x0 + 17 * u, y0 + 16.5f * u, 2.4f * u, p);
                break;
            }
            case CHECK: {
                path.moveTo(x0 + 5 * u, y0 + 12.5f * u);
                path.lineTo(x0 + 10 * u, y0 + 17.5f * u);
                path.lineTo(x0 + 19 * u, y0 + 7 * u);
                p.setStrokeWidth(2.6f * u);
                c.drawPath(path, p);
                break;
            }
            case LOCK: {
                r.set(x0 + 5 * u, y0 + 11 * u, x0 + 19 * u, y0 + 21 * u);
                c.drawRoundRect(r, 1.5f * u, 1.5f * u, p);
                r.set(x0 + 8 * u, y0 + 4 * u, x0 + 16 * u, y0 + 16 * u);
                c.drawArc(r, 180, 180, false, p);
                c.drawLine(x0 + 8 * u, y0 + 10 * u, x0 + 8 * u, y0 + 11 * u, p);
                c.drawLine(x0 + 16 * u, y0 + 10 * u, x0 + 16 * u, y0 + 11 * u, p);
                break;
            }
            default:
                break;
        }
        p.setStyle(Paint.Style.STROKE);
    }

    /** Battery outline with a fill level 0..1 (green above 20 percent). */
    public static void battery(Canvas c, RectF box, float level, int color) {
        float h = box.height() * 0.55f;
        float w = h * 1.9f;
        float l = box.centerX() - w / 2, t = box.centerY() - h / 2;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.2f, h * 0.1f));
        p.setColor(color);
        r.set(l, t, l + w, t + h);
        c.drawRoundRect(r, h * 0.2f, h * 0.2f, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRect(l + w, t + h * 0.3f, l + w + h * 0.15f, t + h * 0.7f, p);
        float in = h * 0.18f;
        p.setColor(level > 0.2f ? Ui.GREEN : 0xFFE04040);
        c.drawRect(l + in, t + in, l + in + (w - 2 * in) * Math.max(0.05f, level), t + h - in, p);
        p.setStyle(Paint.Style.STROKE);
    }
}
