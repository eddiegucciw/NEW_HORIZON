package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Full-screen art scaled to cover the screen around a focus point, with optional darkening on the
 * left (behind menus) and an optional carbon-weave and hexagon pattern (settings).
 */
public class BackgroundView extends View {
    private Bitmap bitmap;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Rect src = new Rect();
    private final RectF dst = new RectF();
    private float focusX = 0.5f, focusY = 0.5f;
    private float leftShade;
    private boolean carbon;
    private Overlay overlay;

    /** Something drawn over the image in image coordinates (e.g. the repainted car). */
    public interface Overlay {
        void draw(Canvas c, RectF imageOnScreen, float imageScale);
    }

    public BackgroundView(Context context, int resId) {
        super(context);
        bitmap = BitmapCache.get(getResources(), resId);
    }

    public BackgroundView focus(float x, float y) {
        focusX = x;
        focusY = y;
        return this;
    }

    /** Darkens the left part of the screen, 0..1. */
    public BackgroundView leftShade(float strength) {
        leftShade = strength;
        return this;
    }

    public BackgroundView carbon(boolean on) {
        carbon = on;
        return this;
    }

    public BackgroundView overlay(Overlay value) {
        overlay = value;
        invalidate();
        return this;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        c.drawColor(0xFF0A0E12);
        if (bitmap != null) {
            float scale = Math.max(w / (float) bitmap.getWidth(), h / (float) bitmap.getHeight());
            float dw = bitmap.getWidth() * scale, dh = bitmap.getHeight() * scale;
            float left = (w - dw) * focusX, top = (h - dh) * focusY;
            src.set(0, 0, bitmap.getWidth(), bitmap.getHeight());
            dst.set(left, top, left + dw, top + dh);
            c.drawBitmap(bitmap, src, dst, paint);
            if (overlay != null) {
                overlay.draw(c, dst, scale);
            }
        }
        if (carbon) {
            drawCarbon(c, w, h);
        }
        if (leftShade > 0) {
            int a = Math.round(leftShade * 255);
            paint.setShader(new LinearGradient(0, 0, w * 0.48f, 0, (a << 24), 0, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w * 0.48f, h, paint);
            paint.setShader(null);
        }
        // Gentle vignette at the bottom so buttons stay readable.
        paint.setShader(new LinearGradient(0, h * 0.78f, 0, h, 0x00000000, 0x70000000, Shader.TileMode.CLAMP));
        c.drawRect(0, h * 0.78f, w, h, paint);
        paint.setShader(null);
    }

    private void drawCarbon(Canvas c, int w, int h) {
        paint.setShader(null);
        paint.setColor(0x60000000);
        c.drawRect(0, 0, w, h, paint);
        // Diagonal weave.
        paint.setStrokeWidth(Ui.px(1));
        paint.setColor(0x14FFFFFF);
        float step = Ui.px(6);
        for (float x = -h; x < w; x += step) {
            c.drawLine(x, 0, x + h, h, paint);
        }
        paint.setColor(0x10000000);
        for (float x = 0; x < w + h; x += step) {
            c.drawLine(x, 0, x - h, h, paint);
        }
        // Faint hexagons in the upper part, as in the settings design.
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0x2040D6F5);
        float r = Ui.px(16);
        Path hex = new Path();
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 16; col++) {
                float cx = w * 0.12f + col * r * 1.75f + (row % 2) * r * 0.87f;
                float cy = h * 0.07f + row * r * 1.5f;
                if ((row * 7 + col * 3) % 5 == 0) {
                    continue;
                }
                hex.reset();
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI / 3 * i + Math.PI / 6;
                    float px = cx + (float) Math.cos(a) * r * 0.9f;
                    float py = cy + (float) Math.sin(a) * r * 0.9f;
                    if (i == 0) {
                        hex.moveTo(px, py);
                    } else {
                        hex.lineTo(px, py);
                    }
                }
                hex.close();
                c.drawPath(hex, paint);
            }
        }
        paint.setStyle(Paint.Style.FILL);
        // Cyan light streaks.
        paint.setShader(new LinearGradient(0, h * 0.25f, w * 0.4f, h * 0.18f, 0x0040D6F5, 0x8040D6F5,
                Shader.TileMode.CLAMP));
        c.drawRect(w * 0.05f, h * 0.245f, w * 0.38f, h * 0.249f, paint);
        paint.setShader(null);
    }
}
