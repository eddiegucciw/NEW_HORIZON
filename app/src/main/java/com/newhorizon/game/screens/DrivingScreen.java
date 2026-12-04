package com.newhorizon.game.screens;

import android.view.View;

import com.newhorizon.game.GameSurface;
import com.newhorizon.game.MainActivity;
import com.newhorizon.game.data.Catalog;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.Ui;

/** 3D driving prototype with the active car in its paint colour. */
public class DrivingScreen extends Screen {
    private GameSurface surface;

    public DrivingScreen(MainActivity app) {
        super(app);
    }

    @Override
    protected View create() {
        DesignLayout d = new DesignLayout(app);
        surface = new GameSurface(app);
        surface.getGameRenderer().setCarColor(Catalog.PAINTS[engine.getGarage().active().paint].color);
        surface.getGameRenderer().setFov(engine.getSettings().fovDegrees());
        d.fill(surface);
        Kit.header(d, app, "FREE ROAM  •  " + engine.getGarage().active().name);
        d.put(Ui.text(app, "DRIVING PROTOTYPE", 16, Ui.CYAN, Ui.HEAVY), 98, 58, 300, 24, Kit.S, Kit.S);
        MenuButton back = new MenuButton(app, "BACK", MenuButton.ACTION).accent(true);
        back.onTap(app::goBack);
        d.put(back, 62, 660, 266, 70, Kit.S, Kit.E);
        return d;
    }

    @Override
    public void onPause() { if (surface != null) surface.onPause(); }

    @Override
    public void onResume() { if (surface != null) surface.onResume(); }
}
