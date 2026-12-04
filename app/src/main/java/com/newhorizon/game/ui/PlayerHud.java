package com.newhorizon.game.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.BatteryManager;
import android.view.View;

import com.newhorizon.game.R;
import com.newhorizon.game.data.PlayerProfile;

/**
 * Top-right player strip: avatar, name, level with XP bar, device status, cash and gold.
 * Occupies design rectangle (862, 12, 488 x 96).
 */
public class PlayerHud extends View {
    public static final float X = 862, Y = 12, W = 488, H = 96;

    private final PlayerProfile profile;
    private final Bitmap avatar;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Rect src = new Rect();

    public PlayerHud(Context context, PlayerProfile profile) {
        super(context);
        this.profile = profile;
        this.avatar = BitmapCache.get(getResources(), R.drawable.avatar_player);
    }

    private float x(float design) {
        return (design - X) * Ui.S;
    }

    private float y(float design) {
        return (design - Y) * Ui.S;
    }

    @Override
    protected void onDraw(Canvas c) {
        // Soft dark backing so the strip reads over bright skies.
        paint.setShader(null);
        paint.setColor(0x40000000);
        r.set(x(866), y(14), x(1348), y(104));
        c.drawRoundRect(r, Ui.px(10), Ui.px(10), paint);

        // Avatar with a thin frame.
        r.set(x(870), y(18), x(922), y(70));
        if (avatar != null) {
            src.set(0, 0, avatar.getWidth(), avatar.getHeight());
            c.drawBitmap(avatar, src, r, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.px(1.5f));
        paint.setColor(0x90FFFFFF);
        c.drawRect(r, paint);
        paint.setStyle(Paint.Style.FILL);

        // Name and level.
        paint.setTypeface(Ui.BOLD);
        paint.setTextSkewX(0);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(Ui.TEXT);
        paint.setTextSize(Ui.px(24));
        c.drawText(profile.getName(), x(935), y(41), paint);
        paint.setTypeface(Ui.REGULAR);
        paint.setTextSize(Ui.px(14));
        paint.setColor(Ui.TEXT_DIM);
        c.drawText("LVL " + profile.getLevel(), x(935), y(62), paint);

        // XP bar.
        float bl = x(998), br = x(1340), by = y(56);
        paint.setColor(0x50FFFFFF);
        r.set(bl, by - Ui.px(2), br, by + Ui.px(2));
        c.drawRoundRect(r, Ui.px(2), Ui.px(2), paint);
        float fx = bl + (br - bl) * profile.getXpProgress();
        paint.setColor(Ui.CYAN);
        r.set(bl, by - Ui.px(2.5f), fx, by + Ui.px(2.5f));
        c.drawRoundRect(r, Ui.px(2.5f), Ui.px(2.5f), paint);
        paint.setColor(Ui.GOLD);
        c.drawRect(fx - Ui.px(1.5f), by - Ui.px(6), fx + Ui.px(1.5f), by + Ui.px(6), paint);

        // Device status: signal, wifi, battery.
        Icons.draw(c, Icons.SIGNAL, box(1232, 24, 26), Ui.TEXT);
        Icons.draw(c, Icons.WIFI, box(1268, 22, 28), Ui.TEXT);
        Icons.battery(c, box(1300, 18, 40), batteryLevel(), Ui.TEXT);

        // Currencies.
        Icons.draw(c, Icons.CASH, box(1101, 70, 28), Ui.TEXT);
        paint.setTypeface(Ui.REGULAR);
        paint.setTextSize(Ui.px(25));
        paint.setColor(Ui.TEXT);
        c.drawText(Ui.money(profile.getCash()), x(1136), y(94), paint);
        paint.setColor(0x60FFFFFF);
        c.drawRect(x(1246), y(72), x(1247.5f), y(98), paint);
        Icons.draw(c, Icons.GOLD, box(1258, 70, 28), Ui.GOLD);
        paint.setColor(Ui.GOLD);
        c.drawText(Ui.money(profile.getGold()), x(1295), y(94), paint);
    }

    private RectF box(float dx, float dy, float size) {
        return new RectF(x(dx), y(dy), x(dx + size), y(dy + size));
    }

    private float batteryLevel() {
        BatteryManager bm = (BatteryManager) getContext().getSystemService(Context.BATTERY_SERVICE);
        if (bm == null) {
            return 1f;
        }
        int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        return pct <= 0 ? 1f : pct / 100f;
    }

    /** Redraws after the profile changed (cash spent, name edited). */
    public void refresh() {
        invalidate();
    }
}
