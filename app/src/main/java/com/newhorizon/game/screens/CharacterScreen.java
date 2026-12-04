package com.newhorizon.game.screens;

import android.view.View;
import android.widget.LinearLayout;

import com.newhorizon.game.CharacterSystem;
import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.ui.BackgroundView;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.GlassPanel;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.PlayerHud;

/** Character studio: name, gender, outfit and appearance. */
public class CharacterScreen extends Screen {
    private LinearLayout list;
    private PlayerHud hud;

    public CharacterScreen(MainActivity app) {
        super(app);
    }

    @Override
    protected View create() {
        DesignLayout d = new DesignLayout(app);
        d.fill(new BackgroundView(app, R.drawable.bg_menu).focus(0.8f, 0.5f).leftShade(0.65f));
        Kit.header(d, app, "CHARACTER STUDIO");
        hud = Kit.hud(d, app);
        d.put(new GlassPanel(app), 34, 122, 360, 498, Kit.S, Kit.C);
        list = Kit.list(d, 50, 140, 328, 464, Kit.S);
        MenuButton back = new MenuButton(app, "BACK", MenuButton.ACTION).accent(true);
        back.onTap(app::goBack);
        d.put(back, 62, 660, 266, 70, Kit.S, Kit.E);
        rebuild();
        return d;
    }

    private void rebuild() {
        list.removeAllViews();
        CharacterSystem ch = engine.getCharacters();
        row("NAME", engine.getProfile().getName(), () -> Kit.askText(app, "Player name",
                engine.getProfile().getName(), 16, false, t -> {
                    engine.getProfile().setName(t);
                    hud.refresh();
                    rebuild();
                }));
        row("GENDER", ch.getGender().name(), () -> {
            ch.selectGender(ch.getGender() == CharacterSystem.Gender.MALE
                    ? CharacterSystem.Gender.FEMALE : CharacterSystem.Gender.MALE);
            rebuild();
        });
        row("OUTFIT", ch.getOutfit(), () -> { ch.nextOutfit(); rebuild(); });
        row("APPEARANCE", ch.getAppearance(), () -> { ch.nextAppearance(); rebuild(); });
        row("LEVEL", String.valueOf(engine.getProfile().getLevel()), null);
    }

    private void row(String label, String value, Runnable action) {
        MenuButton b = new MenuButton(app, label, MenuButton.LIST).detail(value).accent(action != null);
        if (action != null) b.onTap(action);
        Kit.row(list, b, 64, 10);
    }

    @Override
    public void onShow() {
        if (hud != null) hud.refresh();
    }
}
