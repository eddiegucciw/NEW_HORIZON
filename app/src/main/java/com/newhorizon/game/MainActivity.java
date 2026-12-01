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
import android.graphics.drawable.GradientDrawable;
import android.view.View;

public class MainActivity extends Activity {
    private HorizonEngine engine;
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

    private void showMainMenu() {
        root.removeAllViews();

        // 1. SET THE EXACT BACKGROUND IMAGE
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.menu_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 
                FrameLayout.LayoutParams.MATCH_PARENT));

        // 2. CREATE INVISIBLE CLICKABLE HOTSPOTS
        // We use margins to align them exactly with the image.
        // (Values based on a 1920x1080 landscape screen)
        
        // Left Menu Buttons (Width ~420, Height ~85)
        addInvisibleButton(45, 250, 400, 80, this::showWorld);      // Free Roam
        addInvisibleButton(45, 340, 400, 80, this::showWorld);      // Races
        addInvisibleButton(45, 430, 400, 80, this::showGarage);     // Garage
        addInvisibleButton(45, 520, 400, 80, this::showCharacter);  // Character
        addInvisibleButton(45, 610, 400, 80, this::showMultiplayer);// Multiplayer
        addInvisibleButton(45, 730, 220, 80, this::showSettings);   // Settings

        // Top Right Icons (Events, Mail, Shop)
        // (Width ~100, Height ~100)
        addInvisibleButton(1400, 30, 100, 100, () -> {}); // Events
        addInvisibleButton(1520, 30, 100, 100, () -> {}); // Mail
        addInvisibleButton(1640, 30, 100, 100, () -> {}); // Shop
    }

    // Helper to create a transparent button at specific coordinates
    private void addInvisibleButton(int leftMargin, int topMargin, int width, int height, Runnable action) {
        Button btn = new Button(this);
        btn.setBackgroundColor(Color.TRANSPARENT); // Invisible
        // btn.setText("X"); // Debugging: Uncomment to see where buttons are
        
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        params.leftMargin = leftMargin;
        params.topMargin = topMargin;
        btn.setLayoutParams(params);
        
        btn.setOnClickListener(v -> action.run());
        root.addView(btn);
    }

    private TextView createText(String value, int size, int color, int gravity) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size);
        text.setGravity(gravity);
        text.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        return text;
    }

    // --- Sub-Menus ---
    // Since we are using the image for the main menu, sub-menus will use a sleek glass panel

    private void showGarage() {
        engine.getScenes().changeScene(SceneManager.Scene.GARAGE);
        showPage("HORIZON GARAGE", "APEX GT", "CATEGORY: HYPERCAR",
                "POWER: " + engine.getVehicle().getHorsepower() + " HP",
                "PAINT: " + engine.getVehicle().getPaint(), "UPGRADE VEHICLE",
                () -> { engine.getVehicle().upgrade(); showGarage(); });
    }

    private void showCharacter() {
        engine.getScenes().changeScene(SceneManager.Scene.CHARACTER);
        showPage("CHARACTER STUDIO", "IDENTITY: EDWIN",
                "GENDER: " + engine.getCharacters().getGender(),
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
    
    private void showMultiplayer() {
        showPage("MULTIPLAYER", "ONLINE", "CONNECTING TO SERVERS...",
                "MODE: UNDER CONSTRUCTION",
                "AVAILABLE IN FUTURE UPDATE", "BACK TO MENU",
                this::showMainMenu);
    }

    private void showDriving() {
        engine.getScenes().changeScene(SceneManager.Scene.DRIVING);
        showPage("DRIVING SESSION", "APEX GT", "ENGINE: ONLINE",
                "DRIVING MODE: PROTOTYPE",
                "PHYSICS SYSTEM: UNDER DEVELOPMENT", "RETURN TO WORLD",
                this::showWorld);
    }

    private void showSettings() {
        showPage("SETTINGS", "GRAPHICS: HIGH", "RENDERER: OPENGL ES 2.0",
                "AUDIO: DEFAULT", "VERSION: 0.1.0", "BACK TO MENU",
                this::showMainMenu);
    }

    // Sub-menu layout
    private void showPage(String title, String line1, String line2,
                          String line3, String line4, String actionLabel,
                          Runnable action) {
        root.removeAllViews();
        
        // Keep the menu background dimmed
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.menu_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bg.setAlpha(0.2f); 
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 
                FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        
        panel.addView(createText(title, 40, WHITE, Gravity.CENTER));
        panel.addView(createText(line1, 22, CYAN, Gravity.CENTER));
        panel.addView(createText(line2, 16, WHITE, Gravity.CENTER));
        panel.addView(createText(line3, 16, WHITE, Gravity.CENTER));
        panel.addView(createText(line4, 16, WHITE, Gravity.CENTER));
        
        // Standard UI buttons for sub-menus
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(Color.argb(200, 15, 20, 30)); 
        shape.setStroke(2, CYAN); 
        shape.setCornerRadius(4f);

        Button actionBtn = new Button(this);
        actionBtn.setText(actionLabel);
        actionBtn.setTextColor(WHITE);
        actionBtn.setTextSize(16);
        actionBtn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        actionBtn.setBackground(shape);
        actionBtn.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(400, 65);
        btnParams.topMargin = 30;
        panel.addView(actionBtn, btnParams);
        
        Button backBtn = new Button(this);
        backBtn.setText("MAIN MENU");
        backBtn.setTextColor(WHITE);
        backBtn.setTextSize(16);
        backBtn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        backBtn.setBackground(shape);
        backBtn.setOnClickListener(v -> showMainMenu());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(400, 65);
        backParams.topMargin = 15;
        panel.addView(backBtn, backParams);

        root.addView(panel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
