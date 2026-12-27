package com.orioncodelabs.boot;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.service.dreams.DreamService;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.io.File;

/** El viaje del universo al atomo: protector de pantalla propio y animacion a pedido (app, voz). Cualquier boton lo cierra. */
public final class Viaje {
    static volatile boolean durmiendo;            // hay un protector de pantalla (este u otro) en marcha
    static volatile Protector protector; static volatile Pantalla pantalla;

    // ---------------- queda puesto como protector de la TV ----------------
    static final String YO = "com.orioncodelabs.boot/com.orioncodelabs.boot.Viaje$Protector"; static final int MINUTOS = 10;
    /** es el protector de pantalla elegido en la TV, y esta activado */
    static boolean puesto() { try { ContentResolver r = Orion.app.getContentResolver(); String s = Settings.Secure.getString(r, "screensaver_components"); return s != null && s.contains("Viaje$Protector") && !"0".equals(Settings.Secure.getString(r, "screensaver_enabled")); } catch (Exception e) { return false; } }
    /** cambiarlo desde aca necesita el permiso que da el instalador; sin el, lo elige la persona en los ajustes de la TV */
    static boolean puede() { return Orion.app.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == PackageManager.PERMISSION_GRANTED; }
    static boolean poner() {
        if (!puede()) return false; try {
            ContentResolver r = Orion.app.getContentResolver(); String s = Settings.Secure.getString(r, "screensaver_components"); boolean era = s != null && s.contains("Viaje$Protector"); Orion.log("protector: antes " + s);
            Settings.Secure.putString(r, "screensaver_components", YO); Settings.Secure.putInt(r, "screensaver_enabled", 1); Settings.Secure.putInt(r, "screensaver_activate_on_sleep", 1);
            int m = Settings.System.getInt(r, Settings.System.SCREEN_OFF_TIMEOUT, 0); if (!era || m < 60000 || m > 7200000) Settings.System.putInt(r, Settings.System.SCREEN_OFF_TIMEOUT, MINUTOS * 60000); return true;
        } catch (Exception e) { Orion.log("protector: " + e.getMessage()); return false; }
    }
    /** al arrancar: lo deja puesto una unica vez. Si despues la persona elige otro protector, o lo apaga, se respeta */
    static void alArrancar() {
        try { File f = new File(Orion.dir(), "viaje.mp4"); if (f.exists() && f.delete()) Orion.log("viaje: el video ahora va adentro, borre el archivo suelto"); } catch (Exception ignored) { }
        if (Orion.flag("viaje_puesto", false) || !puede()) return; if (puesto() || poner()) Orion.prefs.edit().putBoolean("viaje_puesto", true).apply();
    }

    static boolean activo() { return durmiendo || protector != null || pantalla != null; }

    /** saca el protector y deja la TV despierta; devuelve true si habia uno */
    static boolean despertar() {
        final boolean habia = activo(); if (!habia) return false;
        try { PowerManager.WakeLock w = ((PowerManager) Orion.app.getSystemService(Context.POWER_SERVICE)).newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP | PowerManager.ON_AFTER_RELEASE, "orion:despertar"); w.acquire(2500); } catch (Exception e) { Orion.log("despertar: " + e.getMessage()); }
        Orion.main.post(new Runnable() { public void run() { if (pantalla != null) pantalla.salir(); if (protector != null) protector.salir(); } });
        Orion.log("protector cerrado desde el control"); return true;
    }
    static boolean abrir(Context c) { Intent i = new Intent(c, Pantalla.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION); return Orion.start(c, i); }

    /** el video a pantalla completa, en bucle */
    static final class Vista extends FrameLayout implements SurfaceHolder.Callback {
        MediaPlayer mp; final boolean sonido; final SurfaceView sv; final View velo;
        Vista(Context c, boolean sonido) { super(c); this.sonido = sonido; setBackgroundColor(0xFF000000); sv = new SurfaceView(c); addView(sv, new LayoutParams(-1, -1, Gravity.CENTER)); velo = new View(c); velo.setBackgroundColor(0xFF000000); addView(velo, new LayoutParams(-1, -1)); sv.getHolder().addCallback(this); }
        public void surfaceCreated(SurfaceHolder h) {
            try {
                mp = new MediaPlayer(); mp.setDataSource(getContext(), Uri.parse("android.resource://" + getContext().getPackageName() + "/" + R.raw.viaje));
                mp.setDisplay(h); mp.setLooping(true); float v = sonido && Orion.flag("efectos", true) ? Orion.night() ? .5f : .95f : 0f; mp.setVolume(v, v);
                mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { public void onPrepared(MediaPlayer p) { p.start(); velo.animate().alpha(0f).setDuration(700).start(); } });
                mp.setOnErrorListener(new MediaPlayer.OnErrorListener() { public boolean onError(MediaPlayer p, int a, int b) { Orion.log("viaje: error " + a + "/" + b); return true; } });
                mp.prepareAsync();
            } catch (Exception e) { Orion.log("viaje: " + e.getMessage()); }
        }
        public void surfaceChanged(SurfaceHolder h, int f, int w, int a) { }
        public void surfaceDestroyed(SurfaceHolder h) { soltar(); }
        void soltar() { try { if (mp != null) { mp.setDisplay(null); mp.release(); } } catch (Exception ignored) { } mp = null; }
    }

    public static final class Protector extends DreamService {
        private Vista v;
        @Override public void onAttachedToWindow() { super.onAttachedToWindow(); Orion.init(getApplicationContext()); setInteractive(false); setFullscreen(true); setScreenBright(true); v = new Vista(this, Orion.flag("viaje_sonido", false)); setContentView(v); protector = this; Orion.log("protector: viaje espacial"); }
        @Override public void onDetachedFromWindow() { if (v != null) v.soltar(); if (protector == this) protector = null; super.onDetachedFromWindow(); }
        void salir() { try { wakeUp(); } catch (Exception e) { finish(); } }
    }

    public static final class Pantalla extends Activity {
        private Vista v; private long desde;
        @Override protected void onCreate(Bundle b) { super.onCreate(b); Orion.init(getApplicationContext()); getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); v = new Vista(this, true); setContentView(v); pantalla = this; desde = System.currentTimeMillis(); }
        @Override public boolean dispatchKeyEvent(KeyEvent e) { int k = e.getKeyCode(); if (k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN || k == KeyEvent.KEYCODE_VOLUME_MUTE) return super.dispatchKeyEvent(e); if (e.getAction() == KeyEvent.ACTION_UP && System.currentTimeMillis() - desde > 700) salir(); return true; }
        @Override protected void onStop() { super.onStop(); salir(); }
        @Override protected void onDestroy() { if (v != null) v.soltar(); if (pantalla == this) pantalla = null; super.onDestroy(); }
        void salir() { if (!isFinishing()) { finish(); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } }
    }
}
