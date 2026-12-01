
package com.newhorizon.game;

import android.content.Context;

public class HorizonEngine {

    private static HorizonEngine instance;

    private final SceneManager sceneManager;
    private final CharacterSystem characterSystem;
    private final Vehicle vehicle;

    private boolean initialized = false;

    private HorizonEngine(Context context) {
        sceneManager = new SceneManager();
        characterSystem = new CharacterSystem();
        vehicle = new Vehicle();
        initialized = true;
    }

    public static synchronized HorizonEngine initialize(
            Context context) {

        if (instance == null) {
            instance = new HorizonEngine(context);
        }

        return instance;
    }

    public static HorizonEngine getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                "Engine has not been initialized"
            );
        }
        return instance;
    }

    public SceneManager getScenes() {
        return sceneManager;
    }

    public CharacterSystem getCharacters() {
        return characterSystem;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public boolean isInitialized() {
        return initialized;
    }
}
