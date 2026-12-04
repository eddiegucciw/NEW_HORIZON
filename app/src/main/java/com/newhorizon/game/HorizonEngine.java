package com.newhorizon.game;

import android.content.Context;
import android.content.SharedPreferences;

import com.newhorizon.game.data.Garage;
import com.newhorizon.game.data.GameSettings;
import com.newhorizon.game.data.PlayerProfile;

/** Holds the game's state: profile, garage, character, settings. */
public class HorizonEngine {
    private static HorizonEngine instance;

    private final SceneManager sceneManager = new SceneManager();
    private final CharacterSystem characterSystem;
    private final PlayerProfile profile;
    private final Garage garage;
    private final GameSettings settings;
    private final SharedPreferences flags;

    private HorizonEngine(Context context) {
        Context app = context.getApplicationContext();
        profile = new PlayerProfile(app.getSharedPreferences("profile", Context.MODE_PRIVATE));
        garage = new Garage(app.getSharedPreferences("garage", Context.MODE_PRIVATE));
        settings = GameSettings.load(app.getSharedPreferences("settings", Context.MODE_PRIVATE));
        characterSystem = new CharacterSystem(app.getSharedPreferences("character", Context.MODE_PRIVATE));
        flags = app.getSharedPreferences("flags", Context.MODE_PRIVATE);
    }

    public static synchronized HorizonEngine initialize(Context context) {
        if (instance == null) {
            instance = new HorizonEngine(context);
        }
        return instance;
    }

    public static HorizonEngine getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Engine has not been initialized");
        }
        return instance;
    }

    public SceneManager getScenes() { return sceneManager; }
    public CharacterSystem getCharacters() { return characterSystem; }
    public PlayerProfile getProfile() { return profile; }
    public Garage getGarage() { return garage; }
    public GameSettings getSettings() { return settings; }

    public boolean flag(String key) { return flags.getBoolean(key, false); }
    public void setFlag(String key) { flags.edit().putBoolean(key, true).apply(); }

    private static long today() { return System.currentTimeMillis() / 86_400_000L; }
    public boolean claimedToday(String key) { return flags.getLong("day." + key, -1) == today(); }
    public void markClaimedToday(String key) { flags.edit().putLong("day." + key, today()).apply(); }

    public void addGold(long amount) { profile.addGold(amount); }
}
