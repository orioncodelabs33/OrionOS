package com.orioncodelabs.boot;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.UserManager;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Calendar;

/**
 * Telon: la animacion de entrada por encima de todo. Al prender lo abre la propia pantalla de OrionOS, que es lo primero que Android muestra,
 * y arranca en el instante en que se apaga la animacion de fabrica; desde el reposo lo abre el servicio, tambien completa. Atras se arma OrionOS y,
 * cuando la animacion termina, ya esta listo. Si algo falla dos veces seguidas, OrionOS entra como siempre.
 */
final class Telon implements Cine.Aviso {
    static volatile Telon actual; private static volatile boolean vista;
    private final Context s; /** la pantalla que lo sostiene; null si lo sostiene el servicio */ final LauncherActivity act; private final boolean completo, pin; private final Handler h = new Handler(Looper.getMainLooper()); private final long t0 = SystemClock.uptimeMillis();
    private FrameLayout raiz; private Cine cine; private ImageView marca; private boolean cerrando, fundido; private long t1;

    private Telon(Context s, boolean completo, boolean pin) { this.s = s; act = s instanceof LauncherActivity ? (LauncherActivity) s : null; this.completo = completo; this.pin = pin; }

    // ---------------- lo que hay que saber antes de que la TV abra los ajustes guardados ----------------
    static boolean abierta(Context c) { try { return ((UserManager) c.getSystemService(Context.USER_SERVICE)).isUserUnlocked(); } catch (Exception e) { return true; } }
    private static SharedPreferences de(Context c) { return c.createDeviceProtectedStorageContext().getSharedPreferences("arranque", Context.MODE_PRIVATE); }
    /** cada encendido tiene un numero propio */
    private static String encendido() { try (BufferedReader r = new BufferedReader(new FileReader("/proc/sys/kernel/random/boot_id"))) { return r.readLine().trim(); } catch (Exception e) { return "" + (System.currentTimeMillis() - SystemClock.elapsedRealtime()) / 100000; } }
    /** copia los pocos ajustes que usa la animacion (nada privado) */
    static void espejo(Context c) {
        try {
            org.json.JSONObject n = Orion.cfg.optJSONObject("noche"); SharedPreferences p = de(c); boolean in = Orion.flag("intro", true), ef = Orion.flag("efectos", true); String m = Orion.str("noche", "auto"), d = n != null ? n.optString("desde", "23:30") : "23:30", q = n != null ? n.optString("hasta", "07:00") : "07:00";
            if (p.getBoolean("intro", !in) != in || p.getBoolean("efectos", !ef) != ef || !m.equals(p.getString("noche", null)) || !d.equals(p.getString("desde", null)) || !q.equals(p.getString("hasta", null))) p.edit().putBoolean("intro", in).putBoolean("efectos", ef).putString("noche", m).putString("desde", d).putString("hasta", q).apply();
        } catch (Exception e) { Orion.log("espejo: " + e.getMessage()); }
    }
    private float volumen() {
        if (Orion.app != null) return !Orion.flag("efectos", true) ? 0f : Orion.night() ? .5f : .95f; SharedPreferences p = de(s); if (!p.getBoolean("efectos", true)) return 0f; String m = p.getString("noche", "auto"); if (!"auto".equals(m)) return "on".equals(m) ? .5f : .95f;
        int a = Orion.hm(p.getString("desde", "23:30")), b = Orion.hm(p.getString("hasta", "07:00")); Calendar c = Calendar.getInstance(); int n = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE); return (a <= b ? n >= a && n < b : n >= a || n < b) ? .5f : .95f;
    }

    // ---------------- abrir ----------------
    /** la TV se acaba de prender: abre el telon una sola vez por encendido */
    static boolean alPrender(Context s) {
        try {
            SharedPreferences p = de(s); String id = encendido(); vista = id.equals(p.getString("vista", "")); if (!vista && !mirando(s)) return false; if (vista || SystemClock.elapsedRealtime() > (android.os.Build.HARDWARE.contains("ranchu") ? 99999999L : 240000L) || id.equals(p.getString("boot", ""))) return false;
            int f = p.getInt("fallos", 0); p.edit().putString("boot", id).commit(); if (!p.getBoolean("intro", true) || f >= 2) return false;
            p.edit().putInt("fallos", f + 1).putString("vista", id).commit(); vista = true; return abrir(s, true, true);
        } catch (Throwable e) { Orion.log("telon: " + e); return false; }
    }
    /** la animacion ya se vio en este encendido */
    static boolean vista() { return vista; }
    /** la pantalla esta encendida. Despues de un corte de luz la TV arranca con la pantalla apagada: ahi la animacion espera a que alguien la prenda */
    static boolean mirando(Context c) { try { return ((PowerManager) c.getSystemService(Context.POWER_SERVICE)).isInteractive(); } catch (Exception e) { return true; } }
    /** alguien prendio la pantalla: la animacion completa, igual que en frio. Si la persona pidio no verla al prender, queda solo la bienvenida */
    static boolean alDespertar(Context s) {
        vista = true; try { String id = encendido(); de(s).edit().putString("boot", id).putString("vista", id).apply(); } catch (Throwable e) { Orion.log("telon: " + e); }
        return abrir(s, Orion.flag("intro", true), true, true);
    }
    /** todo salio bien: en el proximo encendido se vuelve a usar */
    static void sano(Context c) { try { if (de(c).getInt("fallos", 0) != 0) de(c).edit().putInt("fallos", 0).apply(); } catch (Exception ignored) { } }

    /** completo: desde el principio (encendido en frio); si no, solo la bienvenida. No abre dos a la vez */
    static boolean abrir(Context s, boolean completo, boolean pin) { return abrir(s, completo, pin, false); }
    private static boolean abrir(Context s, boolean completo, boolean pin, boolean reposo) {
        if (actual != null) return true; if (s == null) return false; Telon t = new Telon(s, completo, pin); t.reposo = reposo && completo;
        try { t.poner(); actual = t; Pulso.pausa(true); LauncherActivity a = LauncherActivity.viva; if (a != null) a.quieta(); t.mira.run(); return true; } catch (Throwable e) { Orion.log("telon: " + e); t.sacar(); actual = null; Pulso.pausa(false); return false; }
    }
    private void poner() {
        raiz = new FrameLayout(s); raiz.setBackgroundColor(0xFF04050A);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, act != null ? WindowManager.LayoutParams.TYPE_APPLICATION : WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.setTitle("OrionOS"); p.windowAnimations = 0; wm().addView(raiz, p);
    }
    private WindowManager wm() { return act != null ? act.getWindowManager() : (WindowManager) s.getSystemService(Context.WINDOW_SERVICE); }

    private static String prop(String k) { try { return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, k); } catch (Throwable e) { return ""; } }
    /** la animacion de fabrica (Google TV) ya termino. No se puede sacar sin tocar el sistema, pero si empezar justo despues */
    static volatile boolean aviso; // Android ya muestra ventanas
    private boolean libre() { String e = prop("init.svc.bootanim"), x = prop("service.bootanim.exit"), l = prop("sys.boot_completed"); return "stopped".equals(e) || "1".equals(l) || e.isEmpty() && ("1".equals(x) || aviso); }
    private boolean suelto, reposo; private long foco, luz;
    /** el panel ya recibe imagen */
    private boolean encendida() { try { return ((android.hardware.display.DisplayManager) s.getSystemService(Context.DISPLAY_SERVICE)).getDisplay(android.view.Display.DEFAULT_DISPLAY).getState() == android.view.Display.STATE_ON; } catch (Exception e) { return true; } }
    /** arma el video con tiempo y lo suelta cuando de verdad se ve en la pantalla */
    private final Runnable mira = new Runnable() { public void run() {
        if (cerrando) return; long n = SystemClock.uptimeMillis();
        if (cine == null) {
            if (act == null && completo && !libre() && n - t0 < 25000) { h.postDelayed(this, 50); return; }
            cine = new Cine(s, R.raw.intro, completo ? 0 : 5000, volumen(), Telon.this).con(R.raw.intro_son); cine.setZOrderOnTop(true); // el video va solo en la placa de video: a resolucion completa y sin mezclarse con lo de atras
            if (act != null) cine.espera(); else if (reposo) cine.esperaSola(); cine.cuando(11000, new Runnable() { public void run() { if (Orion.app != null && !cerrando) Orion.say("clasica".equals(Orion.cfg.optString("voz_intro")) ? "saludo_clasico" : Orion.greetingVoice()); } });
            raiz.addView(cine, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER)); if (act == null && !reposo) { Orion.log("telon: " + (completo ? "encendido" : "bienvenida") + " a los " + n / 100 / 10f + " s"); return; }
        }
        if (reposo) { // al salir del reposo el panel tarda un instante en iluminarse: si arrancara ya, se perderia el principio
            if (luz == 0 && encendida()) luz = n; if ((luz == 0 || n - luz < 900) && n - t0 < 4000) { h.postDelayed(this, 16); return; } if (!suelto) { suelto = true; Orion.log("telon: encendido desde el reposo, a los " + (n - t0) + " ms"); cine.suelta(); } return;
        }
        // la animacion de fabrica tapa todo hasta que termina: Android 14 avisa cuando nuestro video queda a la vista; antes de eso, se usa el primer momento en que la pantalla responde
        if (foco == 0 && aviso) foco = n; boolean ya = cine.seVe() || foco > 0 && n - foco > (cine.sabe() ? 4000 : 700) || n - t0 > 45000;
        if (!ya) { h.postDelayed(this, 16); return; } if (!suelto) { suelto = true; Orion.log("telon: encendido a los " + n / 100 / 10f + " s, a la vista " + cine.seVe() + ", " + (foco > 0 ? n - foco : -1) + " ms después de la primera ventana"); cine.suelta(); }
    }};

    // ---------------- cerrar ----------------
    /** OK, Atras o Inicio la saltean; el resto no llega a lo que hay atras */
    boolean tecla(KeyEvent e) {
        int k = e.getKeyCode(); if (k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN || k == KeyEvent.KEYCODE_VOLUME_MUTE || k == KeyEvent.KEYCODE_POWER) return false;
        if (e.getAction() == KeyEvent.ACTION_UP && SystemClock.uptimeMillis() - t0 > 400 && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_HOME)) saltar(); return true;
    }
    void saltar() { if (cine != null) termino(true); }
    @Override public void termino(boolean bien) {
        if (cerrando) return; cerrando = true; t1 = SystemClock.uptimeMillis(); if (cine != null) { cine.cortar(); raiz.removeView(cine); } if (bien) sano(s); espera.run();
    }
    /** si OrionOS todavia se esta armando, queda la marca sobre el fondo hasta que este completo */
    private final Runnable espera = new Runnable() { public void run() {
        LauncherActivity a = LauncherActivity.viva; long q = SystemClock.uptimeMillis() - t1; if ((a == null || !a.lista()) && q < 12000) {
            if (marca == null && q > 350) { marca = new ImageView(s); marca.setImageResource(R.drawable.word_dark); marca.setAlpha(0f); int w = s.getResources().getDisplayMetrics().widthPixels; raiz.addView(marca, new FrameLayout.LayoutParams(Math.round(w * .24f), -2, Gravity.CENTER)); marca.setAdjustViewBounds(true); marca.animate().alpha(.85f).setDuration(420).start(); }
            h.postDelayed(this, 60); return;
        }
        fundir(a);
    }};
    private void fundir(final LauncherActivity a) {
        if (fundido) return; fundido = true; if (a != null) try { a.entra(pin); } catch (Exception e) { Orion.log("entrada: " + e.getMessage()); }
        raiz.animate().alpha(0f).setStartDelay(60).setDuration(520).withEndAction(new Runnable() { public void run() { fin(); } }).start(); h.postDelayed(new Runnable() { public void run() { fin(); } }, 1500);
    }
    private void sacar() { FrameLayout r = raiz; raiz = null; if (r != null) try { wm().removeViewImmediate(r); } catch (Exception ignored) { } }
    private void fin() { if (raiz == null) return; sacar(); if (actual == this) actual = null; Pulso.pausa(false); LauncherActivity a = LauncherActivity.viva; if (a != null) a.despierta(); OrionAccessService q = OrionAccessService.self; if (q != null) q.despues(); }
    /** el servicio se apaga: no puede quedar nada encima */
    static void cortar() { Telon t = actual; if (t == null) return; t.cerrando = true; t.h.removeCallbacksAndMessages(null); if (t.cine != null) t.cine.cortar(); t.sacar(); actual = null; Pulso.pausa(false); }
}
