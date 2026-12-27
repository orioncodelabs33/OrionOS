package com.orioncodelabs.boot;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.FrameLayout;

/** "Arrancar sistema" desde la fila de apps de Google TV: la animacion completa con voz y pasa a la PC. */
public class ArrancarActivity extends Activity {
    private Cine v;
    private boolean done;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Orion.init(this);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);
        v = new Cine(this, R.raw.arrancar, 0, Orion.flag("voz", true) ? (Orion.night() ? 0.5f : 1f) : 0f, new Cine.Aviso() { public void termino(boolean bien) { go(); } }); v.setZOrderOnTop(true);
        root.addView(v, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        setContentView(root);
    }

    private void go() {
        if (done) return;
        done = true;
        v.cortar();
        Orion.switchInput(this, Orion.pcInput());
        finish();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_UP) return true;
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) { done = true; v.cortar(); finish(); }
        else if (e.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER || e.getKeyCode() == KeyEvent.KEYCODE_ENTER) go();
        return true;
    }

    @Override protected void onStop() { super.onStop(); if (!done) { done = true; v.cortar(); finish(); } }
}
