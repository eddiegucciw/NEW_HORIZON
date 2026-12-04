package com.newhorizon.game.screens;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.data.GameSettings;
import com.newhorizon.game.ui.BackgroundView;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.Dropdown;
import com.newhorizon.game.ui.GlassPanel;
import com.newhorizon.game.ui.Icons;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.Notice;
import com.newhorizon.game.ui.Slider;
import com.newhorizon.game.ui.Toggle;
import com.newhorizon.game.ui.Ui;

/** Settings from design/settings.jpg. Edits a copy; APPLY saves it, BACK discards it. */
public class SettingsScreen extends Screen {
    private GameSettings draft;
    private MenuButton apply;
    private DesignLayout d;

    public SettingsScreen(MainActivity app) {
        super(app);
        draft = engine.getSettings().copy();
    }

    @Override
    protected View create() {
        d = new DesignLayout(app);
        d.fill(new BackgroundView(app, R.drawable.bg_settings).carbon(true));
        d.put(new GlassPanel(app).faded(0.4f), 34, 184, 150, 436, Kit.S, Kit.C);
        d.put(new GlassPanel(app).faded(0.4f), 1194, 184, 148, 436, Kit.E, Kit.C);
        d.put(Kit.emblem(app), 960, 6, 210, 172, Kit.C, Kit.S);
        d.put(new GlassPanel(app), 182, 184, 1012, 448, Kit.C, Kit.C);
        build();
        return d;
    }

    private void build() {
        // Gameplay
        heading("GAMEPLAY", 220, 208);
        box(210, 240, 336, 178);
        label("Controls", 222, 252);
        d.put(new Dropdown(app, GameSettings.CONTROLS, draft.controls, i -> { draft.controls = i; changed(); })
                .leadingIcon(Icons.GAMEPAD), 320, 250, 206, 32, Kit.C, Kit.C);
        label("Difficulty", 222, 288);
        slider(320, 290, 206, draft.difficulty, 0, v -> draft.difficulty = v);
        label("Assists", 222, 324);
        String[] assists = {"ABS", "TCS", "STM"};
        boolean[] on = {draft.abs, draft.tcs, draft.stm};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            TextView t = Ui.text(app, assists[i], 18, Ui.TEXT, Ui.REGULAR);
            t.setGravity(Gravity.CENTER);
            d.put(t, 316 + i * 75, 322, 58, 26, Kit.C, Kit.C);
            d.put(new Toggle(app, on[i], v -> {
                if (k == 0) draft.abs = v; else if (k == 1) draft.tcs = v; else draft.stm = v;
                changed();
            }), 318 + i * 75, 356, 52, 28, Kit.C, Kit.C);
        }

        // Graphics
        heading("GRAPHICS", 566, 208);
        box(556, 240, 350, 178);
        label("Resolution", 566, 252);
        d.put(new Dropdown(app, GameSettings.RESOLUTIONS, draft.resolution, i -> { draft.resolution = i; changed(); }),
                714, 250, 174, 32, Kit.C, Kit.C);
        label("Quality Presets", 566, 288);
        slider(714, 290, 174, draft.quality / 3f, 4, v -> draft.quality = Math.round(v * 3));
        label("HDR", 566, 324);
        toggle(838, 322, draft.hdr, v -> draft.hdr = v);
        label("Field of View", 566, 360);
        slider(714, 362, 174, draft.fov, 0, v -> draft.fov = v);

        // Audio
        heading("AUDIO", 928, 208);
        box(918, 240, 262, 178);
        label("Master Volume", 928, 252);
        slider(1060, 254, 110, draft.masterVolume, 0, v -> draft.masterVolume = v);
        label("Music Volume", 928, 288);
        slider(1060, 290, 110, draft.musicVolume, 0, v -> draft.musicVolume = v);
        label("SFX Volume", 928, 324);
        slider(1060, 326, 110, draft.sfxVolume, 0, v -> draft.sfxVolume = v);
        label("Engine Audio", 928, 360);
        toggle(1118, 358, draft.engineAudio, v -> draft.engineAudio = v);

        // Controller
        heading("CONTROLLER", 220, 424);
        box(210, 456, 464, 164);
        label("Keybindings", 222, 468);
        MenuButton edit = new MenuButton(app, "Edit", MenuButton.PLAIN);
        edit.onTap(() -> Kit.message(app, "Keybindings",
                "Touch: left side steers, right side throttle and brake.\nGamepad: left stick steer, RT throttle, LT brake, A handbrake."));
        d.put(edit, 472, 464, 192, 34, Kit.C, Kit.C);
        label("Rumble", 222, 506);
        toggle(612, 504, draft.rumble, v -> draft.rumble = v);
        label("Deadzone", 222, 544);
        slider(472, 546, 192, draft.deadzone, 0, v -> draft.deadzone = v);

        // Account
        heading("ACCOUNT", 718, 424);
        box(708, 456, 472, 164);
        label("Profile", 720, 468);
        String name = engine.getProfile().getName();
        d.put(new Dropdown(app, new String[] {name, "Rename..."}, 0, i -> {
            if (i == 1) {
                Kit.askText(app, "Player name", engine.getProfile().getName(), 16, false, text -> {
                    engine.getProfile().setName(text);
                    Notice.show(app, "NAME CHANGED TO " + text.toUpperCase());
                });
            }
        }), 928, 464, 238, 34, Kit.C, Kit.C);
        label("Cloud Save", 720, 504);
        toggle(1118, 502, draft.cloudSave, v -> draft.cloudSave = v);
        label("Linked Accounts", 720, 540);
        MenuButton link = new MenuButton(app, "Manage", MenuButton.PLAIN);
        link.onTap(() -> Notice.show(app, "ACCOUNT LINKING COMES WITH ONLINE SERVICES"));
        d.put(link, 928, 538, 238, 34, Kit.C, Kit.C);
        label("Credits", 720, 578);
        MenuButton credits = new MenuButton(app, "Credits", MenuButton.PLAIN);
        credits.onTap(() -> Kit.message(app, "NEW HORIZON",
                "Beyond the Limit\n\nVersion " + versionName() + "\nBuilt on the Horizon Engine (OpenGL ES)."));
        d.put(credits, 928, 576, 238, 34, Kit.C, Kit.C);

        MenuButton back = new MenuButton(app, "BACK", MenuButton.ACTION).accent(true);
        back.onTap(app::goBack);
        d.put(back, 556, 660, 266, 70, Kit.C, Kit.E);
        apply = new MenuButton(app, "APPLY", MenuButton.ACTION);
        apply.onTap(() -> {
            engine.getSettings().applyFrom(draft);
            Notice.show(app, "SETTINGS SAVED");
            changed();
        });
        d.put(apply, 916, 660, 256, 70, Kit.C, Kit.E);
        changed();
    }

    private String versionName() {
        try {
            return app.getPackageManager().getPackageInfo(app.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public boolean onBack() {
        if (!draft.sameAs(engine.getSettings())) {
            Notice.show(app, "CHANGES DISCARDED");
        }
        return false;
    }

    private void changed() {
        boolean dirty = !draft.sameAs(engine.getSettings());
        apply.dim(!dirty);
        apply.accent(dirty);
    }

    private void heading(String text, float x, float y) {
        d.put(Ui.text(app, text, 25, Ui.TEXT, Ui.HEAVY), x, y, 300, 32, Kit.C, Kit.C);
    }

    private void label(String text, float x, float y) {
        TextView t = Ui.text(app, text, 19, Ui.TEXT, Ui.REGULAR);
        t.setSingleLine(true);
        d.put(t, x, y, 160, 30, Kit.C, Kit.C);
    }

    private void box(float x, float y, float w, float h) {
        d.put(new SectionBox(app), x, y, w, h, Kit.C, Kit.C);
    }

    private interface FloatSet { void set(float v); }
    private interface BoolSet { void set(boolean v); }

    private void slider(float x, float y, float w, float value, int steps, FloatSet set) {
        d.put(new Slider(app, value, steps, v -> { set.set(v); changed(); }), x, y, w, 26, Kit.C, Kit.C);
    }

    private void toggle(float x, float y, boolean value, BoolSet set) {
        d.put(new Toggle(app, value, v -> { set.set(v); changed(); }), x, y, 52, 28, Kit.C, Kit.C);
    }

    /** Thin cyan outline grouping one settings section. */
    private static class SectionBox extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        SectionBox(android.content.Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas c) {
            float in = Ui.px(1);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x22000000);
            c.drawRoundRect(in, in, getWidth() - in, getHeight() - in, Ui.px(4), Ui.px(4), p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, Ui.px(1.2f)));
            p.setColor(0x6040D6F5);
            c.drawRoundRect(in, in, getWidth() - in, getHeight() - in, Ui.px(4), Ui.px(4), p);
        }
    }
}
