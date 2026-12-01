
package com.newhorizon.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;

public class GameLogo extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GameLogo(Context context) {
        super(context);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4f);
        paint.setColor(0xFF00D9FF);

        canvas.drawCircle(centerX, centerY - 25, 35, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(
                "sans-serif-condensed",
                Typeface.BOLD
        ));
        paint.setTextSize(35f);

        canvas.drawText(
                "NEW HORIZON",
                centerX,
                centerY + 55,
                paint
        );

        paint.setColor(0xFF00D9FF);
        paint.setTextSize(11f);
        paint.setTypeface(Typeface.create(
                "sans-serif",
                Typeface.NORMAL
        ));

        canvas.drawText(
                "BEYOND THE LIMIT",
                centerX,
                centerY + 78,
                paint
        );
    }
}
