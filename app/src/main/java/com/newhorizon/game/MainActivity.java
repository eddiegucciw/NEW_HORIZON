
package com.newhorizon.game;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private HorizonEngine engine;
    private GameSurface gameSurface;
    private FrameLayout root;
    private final Handler handler = new Handler();

    private final int CYAN = Color.rgb(0, 217, 255);
    private final int WHITE = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        engine = HorizonEngine.initialize(this);

        root = new FrameLayout(this);

        gameSurface = new GameSurface(this);
        root.addView(gameSurface);

        setContentView(root);

        showLoadingScreen();
    }

    private void showLoadingScreen() {
        LoadingScreen loading = new LoadingScreen(this);

        root.addView(loading);

        handler.postDelayed(() -> loading.setProgress(35), 400);
        handler.postDelayed(() -> loading.setProgress(70), 900);
        handler.postDelayed(() -> loading.setProgress(100), 1400);

        handler.postDelayed(() -> {
            engine.getScenes().changeScene(
                    SceneManager.Scene.MAIN_MENU
            );

            showMainMenu();
        }, 1800);
    }

    private LinearLayout createPanel() {
        LinearLayout panel = new LinearLayout(this);

        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(24, 12, 24, 12);

        return panel;
    }

    private TextView createText(String value, int size) {
        TextView text = new TextView(this);

        text.setText(value);
        text.setTextColor(WHITE);
        text.setTextSize(size);
        text.setGravity(Gravity.CENTER);
        text.setTypeface(
                Typeface.create("sans-serif", Typeface.BOLD)
        );

        return text;
    }

    private Button createButton(String label, Runnable action) {
        Button button = new Button(this);

        button.setText(label);
        button.setTextColor(CYAN);
        button.setTextSize(13);
        button.setAllCaps(false);

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(15, 30, 48)
                )
        );

        button.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(260, 55);

        params.topMargin = 7;

        button.setLayoutParams(params);

        return button;
    }

    private void showMainMenu() {
        root.removeAllViews();
        root.addView(gameSurface);

        LinearLayout panel = createPanel();

        GameLogo logo = new GameLogo(this);
        panel.addView(logo, new LinearLayout.LayoutParams(
                340, 170
        ));

        panel.addView(createText(
                "YOUR WORLD. YOUR RULES.",
                13
        ));

        panel.addView(createButton(
                "ENTER HORIZON",
                this::showWorld
        ));

        panel.addView(createButton(
                "GARAGE",
                this::showGarage
        ));

        panel.addView(createButton(
                "CHARACTER",
                this::showCharacter
        ));

        panel.addView(createButton(
                "SETTINGS",
                this::showSettings
        ));

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                );

        root.addView(panel, params);
    }

    private void showGarage() {
        engine.getScenes().changeScene(
                SceneManager.Scene.GARAGE
        );

        showPage(
                "HORIZON GARAGE",
                "APEX GT",
                "CATEGORY: HYPERCAR",
                "POWER: " + engine.getVehicle().getHorsepower()
                        + " HP",
                "PAINT: " + engine.getVehicle().getPaint(),
                "UPGRADE VEHICLE",
                () -> {
                    engine.getVehicle().upgrade();
                    showGarage();
                }
        );
    }

    private void showCharacter() {
        engine.getScenes().changeScene(
                SceneManager.Scene.CHARACTER
        );

        showPage(
                "CHARACTER STUDIO",
                "IDENTITY: UNKNOWN",
                "PRESENTATION: "
                        + engine.getCharacters().getGender(),
                "OUTFIT: "
                        + engine.getCharacters().getOutfit(),
                "APPEARANCE: "
                        + engine.getCharacters().getAppearance(),
                "SWITCH CHARACTER",
                () -> {
                    CharacterSystem.Gender current =
                            engine.getCharacters().getGender();

                    engine.getCharacters().selectGender(
                            current == CharacterSystem.Gender.MALE
                                    ? CharacterSystem.Gender.FEMALE
                                    : CharacterSystem.Gender.MALE
                    );

                    showCharacter();
                }
        );
    }

    private void showWorld() {
        engine.getScenes().changeScene(
                SceneManager.Scene.WORLD
        );

        showPage(
                "THE HORIZON",
                "OPEN WORLD",
                "FICTIONAL WORLD",
                "CITIES • HIGHWAYS • MOUNTAINS",
                "YOUR NEXT DESTINATION AWAITS",
                "START DRIVING TEST",
                this::showDriving
        );
    }

    private void showDriving() {
        engine.getScenes().changeScene(
                SceneManager.Scene.DRIVING
        );

        showPage(
                "DRIVING SESSION",
                "APEX GT",
                "ENGINE: ONLINE",
                "DRIVING MODE: PROTOTYPE",
                "PHYSICS SYSTEM: UNDER DEVELOPMENT",
                "RETURN TO WORLD",
                this::showWorld
        );
    }

    private void showSettings() {
        showPage(
                "SETTINGS",
                "GRAPHICS: AUTO",
                "RENDERER: OPENGL ES 2.0",
                "AUDIO: DEFAULT",
                "VERSION: 0.1.0",
                "BACK TO MENU",
                this::showMainMenu
        );
    }

    private void showPage(
            String title,
            String line1,
            String line2,
            String line3,
            String line4,
            String actionLabel,
            Runnable action
    ) {
        root.removeAllViews();
        root.addView(gameSurface);

        LinearLayout panel = createPanel();

        panel.addView(createText(title, 28));

        panel.addView(createText(line1, 16));
        panel.addView(createText(line2, 14));
        panel.addView(createText(line3, 14));
        panel.addView(createText(line4, 14));

        panel.addView(createButton(actionLabel, action));

        panel.addView(createButton(
                "MAIN MENU",
                this::showMainMenu
        ));

        root.addView(panel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (gameSurface != null) {
            gameSurface.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (gameSurface != null) {
            gameSurface.onResume();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
