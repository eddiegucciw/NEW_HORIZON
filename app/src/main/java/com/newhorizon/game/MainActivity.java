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

public class MainActivity extends Activity {
    private HorizonEngine engine;
    private GameSurface gameSurface;
    private FrameLayout root;
    private final Handler handler = new Handler();
    
    private final int CYAN = Color.rgb(0, 217, 255);
    private final int WHITE = Color.WHITE;
    private final int AMBER = Color.rgb(255, 180, 0);
    private final int DARK_GLASS = Color.argb(200, 15, 20, 30);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        engine = HorizonEngine.initialize(this);
        root = new FrameLayout(this);
        gameSurface = new GameSurface(this);
        
        // Add the 3D Surface FIRST so it renders behind the UI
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

    private void showMainMenu() {
        root.removeAllViews();
        
        // Re-add the 3D surface as the background
        root.addView(gameSurface);

        // Top Left: Logo
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_main);
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        FrameLayout.LayoutParams logoParams = new FrameLayout.LayoutParams(350, 160);
        logoParams.leftMargin = 40;
        logoParams.topMargin = 20;
        root.addView(logo, logoParams);

        // Left Side: Main Menu Buttons
        LinearLayout menuContainer = new LinearLayout(this);
        menuContainer.setOrientation(LinearLayout.VERTICAL);
        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, 
                FrameLayout.LayoutParams.WRAP_CONTENT);
        menuParams.leftMargin = 40;
        menuParams.topMargin = 220; 
        menuContainer.setLayoutParams(menuParams);

        menuContainer.addView(createMenuButton("FREE ROAM", this::showWorld));
        menuContainer.addView(createMenuButton("RACES", this::showWorld));
        menuContainer.addView(createMenuButton("GARAGE", this::showGarage));
        menuContainer.addView(createMenuButton("CHARACTER", this::showCharacter));
        menuContainer.addView(createMenuButton("MULTIPLAYER", this::showMultiplayer));
        
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(250, 55);
        settingsParams.topMargin = 60;
        Button settingsBtn = createMenuButton("SETTINGS", this::showSettings);
        settingsBtn.setLayoutParams(settingsParams);
        menuContainer.addView(settingsBtn);

        root.addView(menuContainer);

        // Top Right: Profile Panel
        LinearLayout profilePanel = new LinearLayout(this);
        profilePanel.setOrientation(LinearLayout.HORIZONTAL);
        profilePanel.setGravity(Gravity.CENTER_VERTICAL);
        
        ImageView pfp = new ImageView(this);
        pfp.setImageResource(R.drawable.logo_main);
        pfp.setBackgroundColor(Color.DKGRAY);
        LinearLayout.LayoutParams pfpParams = new LinearLayout.LayoutParams(60, 60);
        pfpParams.rightMargin = 12;
        profilePanel.addView(pfp, pfpParams);

        LinearLayout nameLevelContainer = new LinearLayout(this);
        nameLevelContainer.setOrientation(LinearLayout.VERTICAL);
        TextView name = createText("EDWIN", 16, WHITE, Gravity.START);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        TextView level = createText("LVL 24", 12, CYAN, Gravity.START);
        nameLevelContainer.addView(name);
        nameLevelContainer.addView(level);
        profilePanel.addView(nameLevelContainer);

        FrameLayout.LayoutParams profileParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, 
                FrameLayout.LayoutParams.WRAP_CONTENT);
        profileParams.gravity = Gravity.TOP | Gravity.RIGHT;
        profileParams.rightMargin = 40;
        profileParams.topMargin = 30;
        root.addView(profilePanel, profileParams);

        // Top Right: Currency Display
        LinearLayout currencyPanel = new LinearLayout(this);
        currencyPanel.setOrientation(LinearLayout.HORIZONTAL);
        TextView cash = createText("$ 124,500", 16, WHITE, Gravity.END);
        TextView gold = createText(" 350", 16, AMBER, Gravity.END);
        currencyPanel.addView(cash);
        currencyPanel.addView(gold);
        
        FrameLayout.LayoutParams currencyParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, 
                FrameLayout.LayoutParams.WRAP_CONTENT);
        currencyParams.gravity = Gravity.TOP | Gravity.RIGHT;
        currencyParams.rightMargin = 40;
        currencyParams.topMargin = 100;
        root.addView(currencyPanel, currencyParams);
        
        // Bottom Right: "Tap to select"
        TextView tapSelect = createText("TAP TO SELECT", 12, Color.GRAY, Gravity.END);
        FrameLayout.LayoutParams tapParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, 
                FrameLayout.LayoutParams.WRAP_CONTENT);
        tapParams.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        tapParams.rightMargin = 40;
        tapParams.bottomMargin = 30;
        root.addView(tapSelect, tapParams);
    }

    // --- UI Helper Methods ---
    private TextView createText(String value, int size, int color, int gravity) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size);
        text.setGravity(gravity);
        text.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        return text;
    }

    private Button createMenuButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(WHITE);
        button.setTextSize(16);
        button.setAllCaps(true);
        button.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        button.setPadding(40, 0, 0, 0);
        button.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        button.setLetterSpacing(0.05f);

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(DARK_GLASS); 
        shape.setStroke(2, CYAN); 
        shape.setCornerRadius(4f);
        button.setBackground(shape);

        button.setOnClickListener(v -> action.run());
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(350, 60);
        params.topMargin = 12;
        button.setLayoutParams(params);
        return button;
    }

    // --- Sub-Menus ---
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
                "AVAILABLE IN FUTURE UPDATE", "BACK",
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

    private void showPage(String title, String line1, String line2,
                          String line3, String line4, String actionLabel,
                          Runnable action) {
        root.removeAllViews();
        
        // Re-add 3D background for sub-menus
        root.addView(gameSurface);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        
        panel.addView(createText(title, 32, WHITE, Gravity.CENTER));
        panel.addView(createText(line1, 18, CYAN, Gravity.CENTER));
        panel.addView(createText(line2, 14, WHITE, Gravity.CENTER));
        panel.addView(createText(line3, 14, WHITE, Gravity.CENTER));
        panel.addView(createText(line4, 14, WHITE, Gravity.CENTER));
        
        Button actionBtn = createMenuButton(actionLabel, action);
        actionBtn.setGravity(Gravity.CENTER); 
        panel.addView(actionBtn);
        
        Button backBtn = createMenuButton("MAIN MENU", this::showMainMenu);
        backBtn.setGravity(Gravity.CENTER);
        panel.addView(backBtn);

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
