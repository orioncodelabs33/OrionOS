package com.orioncodelabs.remote;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.WindowManager;

/**
 * Pantalla invisible que dura un instante: el boton rapido, el gesto del asistente y el acceso directo pasan por aca. Android solo le da el
 * microfono a un servicio si la app esta a la vista cuando arranca, por eso espera a que Orion este listo antes de irse.
 */
public class Toque extends Activity {
    private boolean hecho; private long t0; private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable mira = new Runnable() { public void run() { if (Mano.lista || SystemClock.uptimeMillis() - t0 > 2500) { finish(); overridePendingTransition(0, 0); } else ui.postDelayed(this, 30); } };
    @Override protected void onResume() {
        super.onResume(); Falla.cuida(this); if (hecho) return; hecho = true; t0 = SystemClock.uptimeMillis(); getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE); String a = getIntent() == null ? null : getIntent().getAction();
        if (Mano.mic(this) && ("volver".equals(a) || Settings.canDrawOverlays(this))) { if (Mano.manda(this, "volver".equals(a) ? null : Mano.HABLAR)) { mira.run(); return; } }
        startActivity(new Intent(this, MainActivity.class).putExtra("ir", "orion").putExtra(Mano.mic(this) && Settings.canDrawOverlays(this) ? "voz" : "mano", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); finish(); overridePendingTransition(0, 0);
    }
    @Override protected void onDestroy() { ui.removeCallbacks(mira); super.onDestroy(); }
}
