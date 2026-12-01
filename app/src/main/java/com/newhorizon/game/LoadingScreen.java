package com.newhorizon.game;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class LoadingScreen extends LinearLayout {
    private final TextView status;
    private final ProgressBar progress;

    public LoadingScreen(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.BLACK);
        setPadding(0, 0, 0, 0);

        // Splash Background
        ImageView bg = new ImageView(context);
        bg.setImageResource(R.drawable.bg_splash);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(bg, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // Loading UI Overlay
        LinearLayout overlay = new LinearLayout(context);
        overlay.setOrientation(VERTICAL);
        overlay.setGravity(Gravity.CENTER);
        
        status = new TextView(context);
        status.setText("INITIALIZING HORIZON ENGINE");
        status.setTextColor(Color.rgb(0, 217, 255)); // Cyan
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setTypeface(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD));
        
        progress = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        progress.getProgressDrawable().setTint(Color.rgb(0, 217, 255)); // Cyan tint

        LayoutParams statusParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        statusParams.bottomMargin = 20;
        overlay.addView(status, statusParams);

        LayoutParams progressParams = new LayoutParams(400, 8);
        overlay.addView(progress, progressParams);

        addView(overlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    public void setProgress(int value) {
        progress.setProgress(value);
        if (value >= 100) status.setText("HORIZON READY");
    }
            }
