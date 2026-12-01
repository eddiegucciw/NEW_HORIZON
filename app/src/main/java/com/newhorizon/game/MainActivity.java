package com.newhorizon.game;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
    private HorizonEngine engine;
    private GameSurface gameSurface;
    private FrameLayout root;
    private final Handler handler = new Handler();
    private final int CYAN = Color.rgb(0, 217, 255);
    private final int WHITE = Color.WHITE;
    private final int DARK_TITANIUM = Color.rgb(10, 15, 25);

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
            engine.getScenes().changeScene(SceneManager.Scene.MAIN_MENU);
            showMainMenu();
        }, 1800);
    }

    private TextView createText(String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(WHITE);
        text.setTextSize(size);
        text.setGravity(Gravity.CENTER);
        text.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return text;
    }

    private Button createMenuButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(WHITE);
        button.setTextSize(14);
        button.setAllCaps(true);
        button.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        button.setPadding(40, 0, 0, 0);
        button.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));

        // Create glass-like gradient background
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(Color.argb(180, 10, 20, 35)); // Dark titanium glass
        shape.setStroke(2, Color.argb(100, 0, 217, 255)); // Cyan border
        shape.setCornerRadius(4f);
        button.setBackground(shape);

        button.setOnClickListener(v -> action.run());
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(400, 60);
        params.topMargin = 12;
        button.setLayoutParams(params);
        return button;
    }

    private void showMainMenu() {
        root.removeAllViews();
        
        // 1. Background Environment
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.bg_splash);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 
                FrameLayout.LayoutParams.MATCH_PARENT));

        // 2. Main Container
        LinearLayout mainContainer = new LinearLayout(this);
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.setPadding(80, 40, 0, 40); // Push content to the left

        // 3. Top Logo
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_main);
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(450, 200);
        logoParams.bottomMargin = 30;
        mainContainer.addView(logo, logoParams);

        // 4. Menu Buttons
        mainContainer.addView(createMenuButton("ENTER HORIZON", this::showWorld));
        mainContainer.addView(createMenuButton("GARAGE", this::showGarage));
        mainContainer.addView(createMenuButton("CHARACTER", this::showCharacter));
        mainContainer.addView(createMenuButton("SETTINGS", this::showSettings));

        // 5. Version Text (Bottom Left)
        TextView version = createText("v0.1.0 // PROTOTYPE", 12);
        version.setGravity(Gravity.START);
        version.setTextColor(Color.GRAY);
        LinearLayout.LayoutParams versionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        versionParams.topMargin = 50;
        mainContainer.addView(version, versionParams);

        // Add main container over the background
        root.addView(mainContainer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private void showGarage() {
        engine.getScenes().changeScene(SceneManager.Scene.GARAGE);
        showPage("HORIZON GARAGE", "APEX GT", "CATEGORY: HYPERCAR",
                "POWER: " + engine.getVehicle().getHorsepower() + " HP",
                "PAINT: " + engine.getVehicle().getPaint(), "UPGRADE VEHICLE",
                () -> { engine.getVehicle().upgrade(); showGarage(); });
    }

    private void showCharacter() {
        engine.getScenes().changeScene(SceneManager.Scene.CHARACTER);
        showPage("CHARACTER STUDIO", "IDENTITY: UNKNOWN",
                "PRESENTATION: " + engine.getCharacters().getGender(),
                "OUTFIT: " + engine.getCharacters().getOutfit(),
                "APPEARANCE: " + engine.getCharacters().getAppearance(),
                "SWITCH CHARACTER", () -> {
                    CharacterSystem.Gender current = engine.getCharacters().getGender();
                    engine.getCharacters().selectGender(
                            current == CharacterSystem.Gender.MALE
                                    ? CharacterSystem.Gender.FEMALE
                                    : CharacterSystem.Gender.MALE);
                    showCharacter();
                });
    }

    private void showWorld() {
        engine.getScenes().changeScene(SceneManager.Scene.WORLD);
        showPage("THE HORIZON", "OPEN WORLD", "FICTIONAL WORLD",
                "CITIES • HIGHWAYS • MOUNTAINS",
                "YOUR NEXT DESTINATION AWAITS", "START DRIVING TEST",
                this::showDriving);
    }

    private void showDriving() {
        engine.getScenes().changeScene(SceneManager.Scene.DRIVING);
        showPage("DRIVING SESSION", "APEX GT", "ENGINE: ONLINE",
                "DRIVING MODE: PROTOTYPE",
                "PHYSICS SYSTEM: UNDER DEVELOPMENT", "RETURN TO WORLD",
                this::showWorld);
    }

    private void showSettings() {
        showPage("SETTINGS", "GRAPHICS: AUTO", "RENDERER: OPENGL ES 2.0",
                "AUDIO: DEFAULT", "VERSION: 0.1.0", "BACK TO MENU",
                this::showMainMenu);
    }

    // Sub-menus keep the background environment but dim it
    private void showPage(String title, String line1, String line2,
                          String line3, String line4, String actionLabel,
                          Runnable action) {
        root.removeAllViews();
        
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.bg_splash);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bg.setAlpha(0.3f); // Dim the background for readability
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 
                FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        
        panel.addView(createText(title, 32));
        panel.addView(createText(line1, 18));
        panel.addView(createText(line2, 14));
        panel.addView(createText(line3, 14));
        panel.addView(createText(line4, 14));
        panel.addView(createMenuButton(actionLabel, action));
        panel.addView(createMenuButton("MAIN MENU", this::showMainMenu));

        root.addView(panel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameSurface != null) gameSurface.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameSurface != null) gameSurface.onResume();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
