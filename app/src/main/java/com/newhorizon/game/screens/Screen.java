package com.newhorizon.game.screens;

import android.view.View;

import com.newhorizon.game.HorizonEngine;
import com.newhorizon.game.MainActivity;

/** One full-screen page. The view is built once and kept while the screen is on the stack. */
public abstract class Screen {
    protected final MainActivity app;
    protected final HorizonEngine engine;
    private View view;

    protected Screen(MainActivity app) {
        this.app = app;
        this.engine = app.getEngine();
    }

    protected abstract View create();

    public final View view() {
        if (view == null) {
            view = create();
        }
        return view;
    }

    /** Called every time the screen comes to the front, including on return from another screen. */
    public void onShow() {}

    public void onHide() {}

    /** Back pressed. Return true if the screen handled it (e.g. closed a sub-view). */
    public boolean onBack() {
        return false;
    }

    public void onPause() {}

    public void onResume() {}
}
