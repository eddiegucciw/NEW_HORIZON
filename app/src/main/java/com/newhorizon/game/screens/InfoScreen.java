package com.newhorizon.game.screens;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.data.PlayerProfile;
import com.newhorizon.game.ui.BackgroundView;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.GlassPanel;
import com.newhorizon.game.ui.Icons;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.Notice;
import com.newhorizon.game.ui.PlayerHud;
import com.newhorizon.game.ui.Ui;

/** Free Roam, Races, Multiplayer, Events, Mail and Shop: a titled list over the menu art. */
public class InfoScreen extends Screen {
    private final String title;
    private LinearLayout list;
    private PlayerHud hud;

    private InfoScreen(MainActivity app, String title) {
        super(app);
        this.title = title;
    }

    public static InfoScreen create(MainActivity app, String title) {
        return new InfoScreen(app, title);
    }

    @Override
    protected View create() {
        DesignLayout d = new DesignLayout(app);
        d.fill(new BackgroundView(app, R.drawable.bg_menu).focus(0.8f, 0.5f).leftShade(0.65f));
        Kit.header(d, app, title);
        hud = Kit.hud(d, app);
        d.put(new GlassPanel(app), 34, 122, 460, 498, Kit.S, Kit.C);
        list = Kit.list(d, 50, 140, 428, 464, Kit.S);
        MenuButton back = new MenuButton(app, "BACK", MenuButton.ACTION).accent(true);
        back.onTap(app::goBack);
        d.put(back, 62, 660, 266, 70, Kit.S, Kit.E);
        rebuild();
        return d;
    }

    private void rebuild() {
        list.removeAllViews();
        PlayerProfile p = engine.getProfile();
        switch (title) {
            case "FREE ROAM":
                text("Cruise the coastal highway, mountain passes and the city in your "
                        + engine.getGarage().active().name + ".");
                action("START DRIVING", "CLASS " + engine.getGarage().active().performanceClass(),
                        () -> app.push(new DrivingScreen(app)));
                break;
            case "RACES":
                locked("COASTAL SPRINT", "CLASS A");
                locked("MOUNTAIN PASS", "CLASS S");
                locked("CITY CIRCUIT", "CLASS B");
                locked("HIGHWAY RUN", "CLASS S");
                text("Race events open when racing physics is finished.");
                break;
            case "MULTIPLAYER":
                locked("QUICK MATCH", "");
                locked("CREWS", "");
                locked("LEADERBOARDS", "");
                text("Online play arrives in a future update.");
                break;
            case "EVENTS": {
                boolean claimed = engine.claimedToday("daily");
                action("DAILY BONUS", claimed ? "CLAIMED" : "$5,000", () -> {
                    if (engine.claimedToday("daily")) {
                        Notice.show(app, "COME BACK TOMORROW");
                        return;
                    }
                    engine.markClaimedToday("daily");
                    p.addCash(5000);
                    Notice.show(app, "+$5,000");
                    refresh();
                });
                locked("WEEKLY CHALLENGE", "");
                break;
            }
            case "MAIL": {
                boolean read = engine.flag("mail.welcome");
                action("WELCOME TO NEW HORIZON", read ? "CLAIMED" : "50 GOLD", () -> {
                    if (engine.flag("mail.welcome")) {
                        Kit.message(app, "Welcome", "Thanks for playing NEW HORIZON. More is on the way.");
                        return;
                    }
                    engine.setFlag("mail.welcome");
                    engine.addGold(50);
                    Notice.show(app, "+50 GOLD");
                    refresh();
                });
                break;
            }
            default: // SHOP
                exchange(50, 25_000);
                exchange(100, 55_000);
                exchange(250, 150_000);
                text("Exchange gold for cash to spend in the garage.");
                break;
        }
    }

    private void refresh() {
        hud.refresh();
        rebuild();
    }

    private void exchange(long gold, long cash) {
        action("$" + Ui.money(cash), gold + " GOLD", () -> {
            if (!engine.getProfile().spendGold(gold)) {
                Notice.show(app, "NOT ENOUGH GOLD");
                return;
            }
            engine.getProfile().addCash(cash);
            Notice.show(app, "+$" + Ui.money(cash));
            refresh();
        });
    }

    private void action(String label, String detail, Runnable run) {
        MenuButton b = new MenuButton(app, label, MenuButton.LIST).detail(detail).accent(true);
        b.onTap(run);
        Kit.row(list, b, 64, 10);
    }

    private void locked(String label, String detail) {
        MenuButton b = new MenuButton(app, label, MenuButton.LIST).icon(Icons.LOCK).detail(detail).dim(true);
        b.onTap(() -> Notice.show(app, "COMING SOON"));
        Kit.row(list, b, 64, 10);
    }

    private void text(String value) {
        TextView t = Ui.text(app, value, 17, Ui.TEXT_DIM, Ui.REGULAR);
        t.setPadding(Ui.ipx(6), Ui.ipx(6), Ui.ipx(6), Ui.ipx(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.ipx(10);
        list.addView(t, lp);
    }

    @Override
    public void onShow() {
        if (hud != null) refresh();
    }
}
