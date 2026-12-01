
package com.newhorizon.game;

public class SceneManager {

    public enum Scene {
        LOADING,
        MAIN_MENU,
        GARAGE,
        CHARACTER,
        WORLD,
        DRIVING
    }

    private Scene currentScene = Scene.LOADING;

    public Scene getCurrentScene() {
        return currentScene;
    }

    public void changeScene(Scene nextScene) {
        if (nextScene != null) {
            currentScene = nextScene;
        }
    }
}
