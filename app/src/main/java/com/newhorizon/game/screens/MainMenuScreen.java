package com.newhorizon.game.screens;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.ui.BackgroundView;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.Icons;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.PlayerHud;
import com.newhorizon.game.ui.Ui;

/** The main menu from design/main_menu.jpg. */
public class MainMenuScreen extends Screen {
    private final MenuButton[] entries = new MenuButton[5];
    private PlayerHud hud;
    private int selected;

    public MainMenuScreen(MainActivity app) {
        super(app);
    }

    @Override
    protected View create() {
        DesignLayout d = new DesignLayout(app);
        d.fill(new BackgroundView(app, R.drawable.bg_menu).focus(0.8f, 0.5f).leftShade(0.55f));

        d.put(Kit.emblem(app), 44, 4, 252, 208, Kit.S, Kit.S);

        String[] labels = {"FREE ROAM", "RACES", "GARAGE", "CHARACTER", "MULTIPLAYER"};
        int[] icons = {Icons.NONE, Icons.FLAG, Icons.WRENCH, Icons.PERSON, Icons.PEOPLE};
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            MenuButton b = new MenuButton(app, labels[i], MenuButton.MAIN).icon(icons[i]).accent(true);
            b.onTap(() -> choose(index));
            entries[i] = b;
            d.put(b, 62, 234 + i * 84, 310, 68, Kit.S, Kit.C);
        }
        entries[selected].setSelected(true);

        MenuButton settings = new MenuButton(app, "SETTINGS", MenuButton.SMALL).iconLeft(Icons.GEAR).accent(true);
        settings.onTap(() -> app.push(new SettingsScreen(app)));
        d.put(settings, 62, 690, 186, 50, Kit.S, Kit.E);

        hud = Kit.hud(d, app);

        String[] tiles = {"EVENTS", "MAIL", "SHOP"};
        int[] tileIcons = {Icons.TROPHY, Icons.MAIL, Icons.CART};
        for (int i = 0; i < tiles.length; i++) {
            final String name = tiles[i];
            MenuButton t = new MenuButton(app, tiles[i], MenuButton.TILE).icon(tileIcons[i]);
            t.onTap(() -> app.push(InfoScreen.create(app, name)));
            d.put(t, 1122 + i * 80, 120, 70, 70, Kit.E, Kit.S);
        }

        TextView tap = Ui.text(app, "TAP TO SELECT", 18, Ui.CYAN, Ui.HEAVY);
        tap.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        d.put(tap, 1130, 712, 210, 30, Kit.E, Kit.E);
        ObjectAnimator pulse = ObjectAnimator.ofFloat(tap, View.ALPHA, 1f, 0.35f);
        pulse.setDuration(1400);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.start();
        return d;
    }

    private void choose(int index) {
        entries[selected].setSelected(false);
        selected = index;
        entries[selected].setSelected(true);
        // Let the highlight show before the next screen slides in.
        entries[index].postDelayed(() -> {
            switch (index) {
                case 0:
                    app.push(InfoScreen.create(app, "FREE ROAM"));
                    break;
                case 1:
                    app.push(InfoScreen.create(app, "RACES"));
                    break;
                case 2:
                    app.push(new GarageScreen(app));
                    break;
                case 3:
                    app.push(new CharacterScreen(app));
                    break;
                default:
                    app.push(InfoScreen.create(app, "MULTIPLAYER"));
                    break;
            }
        }, 140);
    }

    @Override
    public void onShow() {
        if (hud != null) {
            hud.refresh();
        }
    }
}
