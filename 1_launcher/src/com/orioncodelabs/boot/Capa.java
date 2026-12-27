package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Todo lo que Orion muestra encima de cualquier app: su esfera con el texto, dibujos, temporizadores, pantalla en negro y brillo. */
final class Capa {
    static final class Timer { String nombre; long fin, dura; View v; TextView t; boolean sono; }
    static final List<Timer> timers = new ArrayList<>();
    static final Map<String, Escena> dibujos = new LinkedHashMap<>();
    private static LinearLayout globo; private static TextView gt; private static Orbe orbe; private static View negro, brillo; private static long globoHasta; private static boolean globoIni;

    private static WindowManager wm() { Context c = OrionAccessService.self != null ? OrionAccessService.self : Orion.app; return (WindowManager) c.getSystemService(Context.WINDOW_SERVICE); }
    private static Context ctx() { return OrionAccessService.self != null ? OrionAccessService.self : Orion.app; }
    private static WindowManager.LayoutParams lp(int w, int h, int g, int x, int y) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h, OrionAccessService.self != null ? WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY : Comp.ENCIMA,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, PixelFormat.TRANSLUCENT);
        p.gravity = g; p.x = x; p.y = y; return p;
    }
    private static boolean pon(View v, WindowManager.LayoutParams p) { try { wm().addView(v, p); return true; } catch (Exception e) { Orion.log("capa: " + e.getMessage()); return false; } }
    private static void sacar(View v) { try { if (v != null) wm().removeView(v); } catch (Exception ignored) { } }

    // ---------------- globo de Orion ----------------
    /** muestra la esfera chica con el texto; en la seccion Orion no hace falta porque ya esta grande */
    static void hablar(final String estado, final String texto) {
        Orion.main.post(new Runnable() { public void run() {
            if (DeskOrion.visible) { quitarGlobo(); return; }
            if (globo != null && globoIni != Orion.launcherVisible) quitarGlobo(); // cambio de app: se acomoda al lugar que corresponde
            if (globo == null) {
                Context c = ctx(); Ui.init(c); globo = Ui.row(c); globo.setPadding(Ui.dp(6), Ui.dp(4), Ui.dp(22), Ui.dp(4)); globo.setBackground(Ui.round(0xE6080C1A, 40, 0x2AFFFFFF));
                orbe = new Orbe(c, .34f, 30); globo.addView(orbe, Ui.lp(Ui.dp(78), Ui.dp(78)));
                gt = Ui.text(c, Ui.medium, 14, Ui.TXT); gt.setMaxWidth(Ui.dp(380)); gt.setMaxLines(5); gt.setPadding(Ui.dp(10), 0, 0, 0); globo.addView(gt);
                boolean ini = globoIni = Orion.launcherVisible; // en el inicio sale debajo de la esfera; en las apps, abajo al centro
                if (!pon(globo, ini ? lp(-2, -2, Gravity.TOP | Gravity.END, Ui.dp(30), Ui.dp(142)) : lp(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, Ui.dp(34)))) { globo = null; return; }
                globo.setAlpha(0f); globo.setTranslationY(Ui.dp(18)); globo.animate().alpha(1f).translationY(0).setDuration(260).start();
            }
            orbe.estado(estado); gt.setText(texto == null || texto.isEmpty() ? ("escuchando".equals(estado) ? "Te escucho…" : "pensando".equals(estado) ? "Un momento…" : "") : texto);
            globoHasta = SystemClock.uptimeMillis() + ("reposo".equals(estado) || "hablando".equals(estado) ? 2600 + 55L * gt.getText().length() : 45000);
            Orion.main.removeCallbacks(fin); Orion.main.postDelayed(fin, 700);
        }});
    }
    /** el texto se queda lo que se tarda en leerlo */
    static void alargar(final String t) { Orion.main.post(new Runnable() { public void run() { globoHasta = Math.max(globoHasta, SystemClock.uptimeMillis() + 3500 + 62L * t.length()); } }); }
    private static final Runnable fin = new Runnable() { public void run() {
        if (globo == null) return;
        if (Voz.hablando || SystemClock.uptimeMillis() < globoHasta) { Orion.main.postDelayed(this, 500); return; }
        final View g = globo; globo = null; orbe = null; gt = null;
        g.animate().alpha(0f).translationY(Ui.dp(14)).setDuration(240).withEndAction(new Runnable() { public void run() { sacar(g); } }).start();
    }};
    static void quitarGlobo() { if (globo != null) { View g = globo; globo = null; orbe = null; gt = null; sacar(g); } }

    // ---------------- pantalla en negro y brillo ----------------
    static boolean enNegro() { return negro != null; }
    static void negro(final boolean on) { Orion.main.post(new Runnable() { public void run() {
        if (on && negro == null) { negro = new View(ctx()); negro.setBackgroundColor(0xFF000000); WindowManager.LayoutParams p = lp(-1, -1, Gravity.CENTER, 0, 0); p.flags |= WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON; if (!pon(negro, p)) { negro = null; return; } negro.setAlpha(0f); negro.animate().alpha(1f).setDuration(500).start(); }
        else if (!on && negro != null) { final View v = negro; negro = null; v.animate().alpha(0f).setDuration(350).withEndAction(new Runnable() { public void run() { sacar(v); } }).start(); }
    }}); }
    static int nivelBrillo() { return Orion.num("ia_brillo", 100); }
    /** atenua la imagen por encima de todo (100 = normal, minimo 15) */
    static void brillo(final int pct) { final int v = Math.max(15, Math.min(100, pct)); Orion.prefs.edit().putInt("ia_brillo", v).apply(); Orion.main.post(new Runnable() { public void run() {
        if (v >= 100) { sacar(brillo); brillo = null; return; }
        if (brillo == null) { brillo = new View(ctx()); if (!pon(brillo, lp(-1, -1, Gravity.CENTER, 0, 0))) { brillo = null; return; } }
        brillo.setBackgroundColor(Color.argb(Math.round(255 * (1 - v / 100f)), 0, 0, 0));
    }}); }

    // ---------------- temporizadores ----------------
    static void timer(final long seg, final String nombre) { Orion.main.post(new Runnable() { public void run() {
        Timer x = new Timer(); x.nombre = nombre == null ? "" : nombre; x.dura = seg * 1000; x.fin = SystemClock.elapsedRealtime() + x.dura; Context c = ctx(); Ui.init(c);
        LinearLayout l = Ui.row(c); l.setBackground(Ui.round(0xE60A0E1C, 26, 0x26FFFFFF)); l.setPadding(Ui.dp(16), Ui.dp(10), Ui.dp(20), Ui.dp(10)); l.addView(Ui.iconView(c, "timer", Ui.accentText), Ui.lp(Ui.dp(20), Ui.dp(20))); l.addView(Ui.space(c, Ui.dp(12), 1));
        LinearLayout q = Ui.col(c); x.t = Ui.line(c, Ui.light, 30, Ui.TXT, ""); x.t.setMinWidth(Ui.dp(seg >= 3600 ? 118 : 78)); q.addView(x.t); if (!x.nombre.isEmpty()) q.addView(Ui.line(c, Ui.body, 11.5f, Ui.TXT2, x.nombre)); l.addView(q); x.v = l;
        timers.add(x); pon(l, lp(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL, Ui.dp(40), Ui.dp(22) + (timers.size() - 1) * Ui.dp(74))); Orion.main.removeCallbacks(tic); tic.run();
    }}); }
    private static final Runnable tic = new Runnable() { public void run() {
        long n = SystemClock.elapsedRealtime();
        for (final Timer x : new ArrayList<>(timers)) {
            long q = x.fin - n; long s = Math.max(0, (q + 999) / 1000); x.t.setText(s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60));
            if (q <= 0 && !x.sono) { x.sono = true; x.t.setText("Listo"); x.t.setTextColor(Ui.OK); Orion.log("temporizador terminado"); Cerebro.avisar("timer_fin", x.nombre.isEmpty() ? null : "Se cumplió el tiempo: " + x.nombre + "."); negro(false); Orion.main.postDelayed(new Runnable() { public void run() { quitar(x); } }, 12000); }
        }
        if (!timers.isEmpty()) Orion.main.postDelayed(this, 250);
    }};
    private static void quitar(Timer x) { if (timers.remove(x)) sacar(x.v); }
    static boolean cancelarTimers() { final boolean habia = !timers.isEmpty(); Orion.main.post(new Runnable() { public void run() { for (Timer x : new ArrayList<>(timers)) quitar(x); } }); return habia; }

    // ---------------- dibujos ----------------
    static final String[] LUG = {"derecha", "izquierda", "arriba", "abajo", "centro"};
    static JSONArray guardados() { try { return new JSONArray(Orion.str("ia_dibujos", "[]")); } catch (Exception e) { return new JSONArray(); } }
    static void persistir() { JSONArray a = new JSONArray(); for (Escena e : dibujos.values()) if (e.esc.optBoolean("fija")) a.put(e.esc); Orion.prefs.edit().putString("ia_dibujos", a.toString()).apply(); }
    static boolean fijar(String n) { boolean hay = false; for (Map.Entry<String, Escena> e : dibujos.entrySet()) if (n == null || n.isEmpty() || Cerebro.parecido(e.getKey(), n) || n.matches("dibujo|mascota|widget|eso")) try { e.getValue().esc.put("fija", true); hay = true; } catch (Exception ignored) { } if (hay) persistir(); return hay; }
    private static final Map<String, Long> nacio = new java.util.HashMap<>();
    /** igual que los dibujos grandes: a los cinco minutos se van solos, salvo los fijos. Hilo principal */
    static void vencer(long ahora) { for (String k : new ArrayList<>(dibujos.keySet())) { Escena v = dibujos.get(k); Long t = nacio.get(k); if (t == null) nacio.put(k, t = ahora); if (v == null || v.esc.optBoolean("fija") || ahora - t < Limpieza.VIDA) continue; dibujos.remove(k); nacio.remove(k); sacar(v); Orion.log("limpieza automática: se fue \"" + k + "\""); persistir(); Orion.emit("ia_dibujos", null); } }
    static void restaurar() { for (Escena v : dibujos.values()) sacar(v); dibujos.clear(); quitarGlobo(); sacar(negro); negro = null; sacar(brillo); brillo = null; JSONArray a = guardados(); for (int i = 0; i < a.length() && i < 4; i++) { JSONObject e = a.optJSONObject(i); if (e != null) dibujo(e, false); } if (nivelBrillo() < 100) brillo(nivelBrillo()); }
    static String ultimo() { String u = null; for (String k : dibujos.keySet()) u = k; return u; }
    static void dibujo(final JSONObject e, final boolean guardar) { Orion.main.post(new Runnable() { public void run() {
        String nm = e.optString("nombre", "dibujo"); Escena viejo = dibujos.remove(nm); if (viejo != null) sacar(viejo);
        while (dibujos.size() >= 4) { String k = dibujos.keySet().iterator().next(); sacar(dibujos.remove(k)); }
        Ui.init(ctx()); Escena v = new Escena(ctx(), e, false); float esc = Escena.lim(e.optDouble("escala", 1), .4, 3.2); int px = Math.round(Ui.dp(150) * esc); String lu = e.optString("lugar", "abajo derecha");
        int g = (lu.contains("izq") ? Gravity.START : lu.contains("der") ? Gravity.END : Gravity.CENTER_HORIZONTAL) | (lu.contains("arr") ? Gravity.TOP : lu.contains("aba") ? Gravity.BOTTOM : Gravity.CENTER_VERTICAL);
        if (pon(v, lp(px, px, g, Ui.dp(24), Ui.dp(24)))) { dibujos.put(nm, v); nacio.put(nm, SystemClock.elapsedRealtime()); v.setAlpha(0f); v.setScaleX(.5f); v.setScaleY(.5f); v.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(new android.view.animation.OvershootInterpolator(1.4f)).start(); }
        if (guardar) persistir(); Orion.emit("ia_dibujos", null);
    }}); }
    static boolean borrar(final String nombre) {
        boolean lz = Lienzo.quitar(nombre); if (dibujos.isEmpty()) return lz;
        boolean hay = nombre == null && !dibujos.isEmpty(); if (nombre != null) for (String k : dibujos.keySet()) if (Cerebro.parecido(k, nombre) || nombre.matches("dibujo|mascota|widget")) hay = true; if (!hay) return lz;
        Orion.main.post(new Runnable() { public void run() {
            for (String k : new ArrayList<>(dibujos.keySet())) if (nombre == null || Cerebro.parecido(k, nombre) || "dibujo".equals(nombre) || "mascota".equals(nombre) || "widget".equals(nombre)) { final Escena v = dibujos.remove(k); v.animate().alpha(0f).scaleX(.4f).scaleY(.4f).setDuration(260).withEndAction(new Runnable() { public void run() { sacar(v); } }).start(); }
            persistir(); Orion.emit("ia_dibujos", null);
        }});
        return true;
    }
    /** con una app de video en pantalla completa los dibujos se esconden solos si se elige asi */
    static void mostrarDibujos(final boolean on) { Orion.main.post(new Runnable() { public void run() { for (Escena v : dibujos.values()) { v.setVisibility(on ? View.VISIBLE : View.GONE); v.correr(on); } } }); }
}
