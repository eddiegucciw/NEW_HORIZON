
package com.newhorizon.game;

import android.content.Context;
import android.opengl.GLSurfaceView;

public class GameSurface extends GLSurfaceView {

    private final GameRenderer renderer;

    public GameSurface(Context context) {
        super(context);

        setEGLContextClientVersion(2);

        renderer = new GameRenderer();

        setRenderer(renderer);

        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }

    public GameRenderer getGameRenderer() {
        return renderer;
    }
}
