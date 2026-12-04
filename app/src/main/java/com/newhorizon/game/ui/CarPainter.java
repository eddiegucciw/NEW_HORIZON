package com.newhorizon.game.ui;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.SparseArray;

import com.newhorizon.game.R;

/**
 * Repaints the car in the garage art in any colour: pixels under car_paint_mask take the new hue,
 * keeping the original shading and reflections. Results are cached per colour.
 */
public class CarPainter implements BackgroundView.Overlay {
    /** Where the mask sits in the 1376x768 garage image (see tools/make_ui_art.py CAR_BOX). */
    private static final int BOX_X = 592, BOX_Y = 360;
    /** The colour the car is painted in the art; it needs no overlay. */
    public static final int ORIGINAL = 0xFF1FA8D8;

    private final Bitmap source;
    private final Bitmap mask;
    private final SparseArray<Bitmap> painted = new SparseArray<>();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Runnable onReady;
    private int color = ORIGINAL;

    public CarPainter(Resources res, Bitmap garage, Runnable onReady) {
        this.source = garage;
        this.mask = BitmapCache.get(res, R.drawable.car_paint_mask);
        this.onReady = onReady;
    }

    public void setColor(int value) {
        if (value == color) {
            return;
        }
        color = value;
        if (value == ORIGINAL) {
            onReady.run();
            return;
        }
        synchronized (painted) {
            if (painted.get(value) != null) {
                onReady.run();
                return;
            }
        }
        final int target = value;
        new Thread(() -> {
            Bitmap b = paint(target);
            synchronized (painted) {
                painted.put(target, b);
            }
            main.post(onReady);
        }, "car-painter").start();
    }

    private Bitmap paint(int target) {
        int w = mask.getWidth(), h = mask.getHeight();
        int[] src = new int[w * h];
        int[] m = new int[w * h];
        source.getPixels(src, 0, w, BOX_X, BOX_Y, w, h);
        mask.getPixels(m, 0, w, 0, 0, w, h);
        float[] t = new float[3];
        Color.colorToHSV(target, t);
        float satScale = t[1] / 0.75f;
        float valScale = (0.25f + 0.85f * t[2]) / 0.8f;
        float[] hsv = new float[3];
        for (int i = 0; i < src.length; i++) {
            int a = Color.red(m[i]); // grey mask
            if (a == 0) {
                src[i] = 0;
                continue;
            }
            Color.colorToHSV(src[i], hsv);
            hsv[0] = t[0];
            hsv[1] = Math.min(1f, hsv[1] * satScale);
            hsv[2] = Math.min(1f, hsv[2] * valScale);
            src[i] = Color.HSVToColor(a, hsv);
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(src, 0, w, 0, 0, w, h);
        return out;
    }

    @Override
    public void draw(Canvas c, RectF image, float scale) {
        if (color == ORIGINAL) {
            return;
        }
        Bitmap b;
        synchronized (painted) {
            b = painted.get(color);
        }
        if (b == null) {
            return;
        }
        float l = image.left + BOX_X * scale, t = image.top + BOX_Y * scale;
        c.drawBitmap(b, new Rect(0, 0, b.getWidth(), b.getHeight()),
                new RectF(l, t, l + b.getWidth() * scale, t + b.getHeight() * scale), paint);
    }
}
