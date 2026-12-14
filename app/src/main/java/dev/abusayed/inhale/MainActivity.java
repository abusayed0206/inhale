package dev.abusayed.inhale;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

public final class MainActivity extends Activity {
    private BreathingView breathing;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window window = getWindow();
        window.setStatusBarColor(0);
        window.setNavigationBarColor(0);
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        breathing = new BreathingView(this);
        setContentView(breathing);
    }

    @Override protected void onPause() {
        breathing.pause();
        super.onPause();
    }
}
