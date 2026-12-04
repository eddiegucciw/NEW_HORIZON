package com.newhorizon.game;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.newhorizon.game.screens.LoadingScreen;
import com.newhorizon.game.screens.MainMenuScreen;
import com.newhorizon.game.screens.Screen;
import com.newhorizon.game.ui.Ui;

import java.util.ArrayDeque;

/** Hosts the screens and moves between them. */
public class MainActivity extends Activity {
    private HorizonEngine engine;
    private FrameLayout root;
    private final ArrayDeque<Screen> stack = new ArrayDeque<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        Ui.init(this);
        engine = HorizonEngine.initialize(this);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        setContentView(root);
        hideSystemBars();
        replaceAll(new LoadingScreen(this, () -> replaceAll(new MainMenuScreen(this))));
    }

    public HorizonEngine getEngine() {
        return engine;
    }

    @SuppressWarnings("deprecation")
    public void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    public void push(Screen next) {
        Screen current = stack.peek();
        stack.push(next);
        show(next, current, false);
    }

    public void replaceAll(Screen next) {
        Screen current = stack.peek();
        stack.clear();
        stack.push(next);
        show(next, current, true);
    }

    /** Back arrow, BACK button and the system back gesture all come here. */
    public void goBack() {
        Screen top = stack.peek();
        if (top == null || top.onBack()) return;
        if (stack.size() <= 1) {
            finish();
            return;
        }
        stack.pop();
        show(stack.peek(), top, true);
    }

    private void show(Screen next, Screen previous, boolean dropPrevious) {
        if (previous != null) previous.onHide();
        View in = next.view();
        if (in.getParent() != null) ((FrameLayout) in.getParent()).removeView(in);
        root.addView(in, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        in.setAlpha(0f);
        in.animate().alpha(1f).setDuration(200).start();
        if (previous != null) {
            View out = previous.view();
            out.animate().alpha(0f).setDuration(200).withEndAction(() -> {
                root.removeView(out);
                out.setAlpha(1f);
            }).start();
            if (dropPrevious) previous.onPause();
        }
        next.onShow();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        goBack();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Screen top = stack.peek();
        if (top != null) top.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        Screen top = stack.peek();
        if (top != null) top.onResume();
    }
}
