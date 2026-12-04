package com.newhorizon.game;

/** Which part of the game is active. */
public class SceneManager {
    public enum Scene { LOADING, MAIN_MENU, GARAGE, CHARACTER, WORLD, DRIVING, SETTINGS }

    private Scene currentScene = Scene.LOADING;

    public Scene getCurrentScene() { return currentScene; }

    public void changeScene(Scene nextScene) {
        if (nextScene != null) currentScene = nextScene;
    }
}
