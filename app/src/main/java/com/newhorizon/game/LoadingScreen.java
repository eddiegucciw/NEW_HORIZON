
package com.newhorizon.game;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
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
        setBackgroundColor(Color.rgb(3, 7, 20));
        setPadding(40, 30, 40, 30);

        GameLogo logo = new GameLogo(context);
        addView(logo, new LayoutParams(
                LayoutParams.MATCH_PARENT, 170
        ));

        status = new TextView(context);
        status.setText("INITIALIZING HORIZON ENGINE");
        status.setTextColor(Color.WHITE);
        status.setTextSize(12);
        status.setGravity(Gravity.CENTER);

        LayoutParams statusParams = new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
        );
        statusParams.topMargin = 30;
        addView(status, statusParams);

        progress = new ProgressBar(
                context,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(100);
        progress.setProgress(0);

        LayoutParams progressParams = new LayoutParams(
                260, 8
        );
        progressParams.topMargin = 18;
        addView(progress, progressParams);
    }

    public void setProgress(int value) {
        progress.setProgress(value);

        if (value >= 100) {
            status.setText("HORIZON READY");
        }
    }
}
