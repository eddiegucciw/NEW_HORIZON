package com.newhorizon.game.screens;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.ui.BackgroundView;
import com.newhorizon.game.ui.BitmapCache;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.Glass;
import com.newhorizon.game.ui.Ui;

/** Splash art with a progress bar while the menu art is decoded in the background. */
public class LoadingScreen extends Screen {
    private static final int[] ART = {
            R.drawable.bg_menu, R.drawable.logo_emblem, R.drawable.avatar_player, R.drawable.bg_garage,
            R.drawable.car_paint_mask, R.drawable.bg_settings, R.drawable.car_thumb_0,
            R.drawable.car_thumb_1, R.drawable.car_thumb_2, R.drawable.car_thumb_3,
    };
    private static final String[] STEPS = {
            "INITIALIZING HORIZON ENGINE", "LOADING WORLD", "LOADING PROFILE", "PREPARING GARAGE",
            "PREPARING GARAGE", "LOADING SETTINGS", "LOADING CARS", "LOADING CARS", "LOADING CARS",
            "LOADING CARS",
    };

    private final Runnable done;
    private Bar bar;
    private TextView status;
    private final Handler main = new Handler(Looper.getMainLooper());

    public LoadingScreen(MainActivity app, Runnable done) {
        super(app);
        this.done = done;
    }

    @Override
    protected View create() {
        DesignLayout d = new DesignLayout(app);
        d.fill(new BackgroundView(app, R.drawable.bg_splash).focus(0.5f, 0.35f));
        status = Ui.text(app, STEPS[0], 18, Ui.CYAN, Ui.HEAVY);
        status.setGravity(android.view.Gravity.CENTER);
        d.put(status, 438, 640, 500, 30, Kit.C, Kit.E);
        bar = new Bar(app);
        d.put(bar, 488, 678, 400, 14, Kit.C, Kit.E);
        return d;
    }

    @Override
    public void onShow() {
        final long start = System.currentTimeMillis();
        new Thread(() -> {
            for (int i = 0; i < ART.length; i++) {
                BitmapCache.get(app.getResources(), ART[i]);
                final int step = i;
                main.post(() -> {
                    bar.setProgress((step + 1) / (float) ART.length);
                    status.setText(STEPS[Math.min(step + 1, STEPS.length - 1)]);
                });
            }
            // Keep the splash up long enough to be seen.
            long wait = Math.max(0, 1200 - (System.currentTimeMillis() - start));
            main.postDelayed(() -> {
                status.setText("HORIZON READY");
                main.postDelayed(done, 250);
            }, wait);
        }, "art-loader").start();
    }

    private static class Bar extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private float progress;

        Bar(Context c) {
            super(c);
        }

        void setProgress(float v) {
            progress = v;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float h = getHeight(), w = getWidth();
            float th = h * 0.45f, cy = h / 2;
            p.setColor(0x80000000);
            r.set(0, cy - th / 2, w, cy + th / 2);
            c.drawRoundRect(r, th / 2, th / 2, p);
            p.setColor(Ui.CYAN);
            r.set(0, cy - th / 2, w * progress, cy + th / 2);
            c.drawRoundRect(r, th / 2, th / 2, p);
            if (progress > 0) {
                Glass.glow(c, r, th / 2, 0.5f);
            }
        }
    }
}
