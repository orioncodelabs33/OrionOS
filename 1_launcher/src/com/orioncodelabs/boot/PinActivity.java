package com.orioncodelabs.boot;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.FrameLayout;

/** Pide el PIN antes de abrir una app bloqueada (la abran desde donde la abran). */
public class PinActivity extends Activity {
    private PinPad pad;
    private String pkg;
    private int tries;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Orion.init(this);
        Ui.init(this);
        pkg = getIntent().getStringExtra("pkg");
        FrameLayout root = new FrameLayout(this);
        Backdrop bd = new Backdrop(this);
        root.addView(bd, Ui.flp(-1, -1, Gravity.CENTER));
        String name = pkg;
        try { name = String.valueOf(getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0))); } catch (Exception ignored) { }
        pad = new PinPad(this, name + " está bloqueada", "Ingresá tu PIN para abrirla", new PinPad.Done() { public void onPin(String p) {
            if (Orion.checkPin(p)) { Orion.unlock(pkg); Orion.log("desbloqueada " + pkg); finish(); }
            else { tries++; pad.shake(); pad.setTexts("PIN incorrecto", tries >= 3 ? "Si lo olvidaste: RESTABLECER_PIN.bat en la PC" : "Probá de nuevo"); }
        }});
        root.addView(pad, Ui.flp(-2, -2, Gravity.CENTER));
        setContentView(root);
        bd.setRunning(true);
        pad.firstKey().requestFocus();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (pad.key(e)) return true;
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK && e.getAction() == KeyEvent.ACTION_UP) { Orion.home(this, null, null); finish(); return true; }
        return super.dispatchKeyEvent(e);
    }
}
