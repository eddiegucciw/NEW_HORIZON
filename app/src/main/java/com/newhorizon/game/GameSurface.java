package com.newhorizon.game;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

/** GL view for the 3D car; drag to orbit, pinch to zoom. */
public class GameSurface extends GLSurfaceView {
    private final GameRenderer renderer;
    private final ScaleGestureDetector scale;
    private float lastX, lastY;

    public GameSurface(Context context) {
        super(context);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 8, 16, 0);
        renderer = new GameRenderer();
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        scale = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector d) {
                renderer.zoom(d.getScaleFactor());
                return true;
            }
        });
    }

    public GameRenderer getGameRenderer() {
        return renderer;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        scale.onTouchEvent(e);
        if (e.getPointerCount() == 1) {
            if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                float k = 4f / getWidth();
                renderer.orbit((e.getX() - lastX) * k, (e.getY() - lastY) * k);
            }
            lastX = e.getX();
            lastY = e.getY();
        }
        return true;
    }
}
