package com.orioncodelabs.boot;

import android.app.Activity;
import android.content.ComponentCallbacks2;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * OrionOS 4 - OrionCodeLabs33.
 * Barra lateral (escritorios 1-4 + Centro de control), escritorios con tarjetas de vidrio, fondo vivo,
 * aperturas con voz, intro al encender y paneles laterales. Al perder el foco frena todo; en modo cine libera memoria.
 */
public class LauncherActivity extends Activity implements Orion.Listener {
    static final String[] DESK_NAMES = {"Inicio", "Red", "Sistema", "Apps", "App móvil", "Orión"};
    static final String[] DESK_ICONS = {"house", "wifi", "cpu", "layout-grid", "smartphone", "sparkles"};
    static final int CTRL = 6;
    Escena escBg; ImageView marca;
    final Handler h = new Handler(Looper.getMainLooper());
    final ExecutorService bg = Executors.newSingleThreadExecutor();
    FrameLayout root, stage, deskHost, overlay;
    Backdrop backdrop; OrbeHD orbe; private boolean conEsfera;
    ImageView customBg;
    android.graphics.drawable.Drawable customAnim;
    LinearLayout rail, railLabels, railStatus;
    final View[] navs = new View[7];
    Desk[] desks = new Desk[6];
    int current = -1, pendingDesk = -1;
    boolean visible, hibernated, introShowing, railOpen;
    View sheet, scrim, pinBox, fx, toastV;
    View beforeSheetFocus;
    Runnable introEnd;
    long stoppedAt;

    // ================= ciclo de vida =================
    /** la que se esta usando */
    static LauncherActivity viva;
    /** la TV recien prende y todavia no abrio los ajustes guardados: queda en negro, detras del telon, hasta que se pueda armar */
    private boolean esperando; private android.content.BroadcastReceiver abre;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); viva = this; Guardia.init(getApplicationContext()); Intent yo = getIntent(); boolean aMano = yo != null && !yo.hasCategory(Intent.CATEGORY_HOME) && yo.getExtras() != null && yo.getBooleanExtra("seguir", false); if (aMano) Guardia.seguir(this); if (Guardia.pausada(this)) { Orion.init(this); android.widget.Toast.makeText(this, "OrionOS se tomó una pausa para cuidar la TV. Vuelve solo en unos minutos.", android.widget.Toast.LENGTH_LONG).show(); Tele.original(this); finish(); esperando = true; return; }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN); getWindow().setBackgroundDrawable(null); // el fondo propio ya cubre toda la pantalla
        boolean lista = Telon.abierta(this) && (Orion.app != null || Orion.disco(this)); if (!lista) { esperando = true; View n = new View(this); n.setBackgroundColor(0xFF04050A); setContentView(n); }
        if (yo != null && yo.hasCategory(Intent.CATEGORY_HOME) && !Telon.vista()) Telon.alPrender(this); // la TV recien prende y esta es la primera pantalla: la animacion sale de aca, sin esperar al servicio
        if (lista) { nacer(); return; }
        abre = new android.content.BroadcastReceiver() { @Override public void onReceive(android.content.Context c, Intent i) { abrir(); } }; registerReceiver(abre, new android.content.IntentFilter(Intent.ACTION_USER_UNLOCKED)); if (Telon.abierta(this)) abrir();
    }
    private int intentos;
    private void abrir() { if (!esperando) return; if (Orion.app == null && !Orion.disco(this) && intentos++ < 90) { h.postDelayed(new Runnable() { public void run() { abrir(); } }, 100); return; } esperando = false; if (abre != null) { try { unregisterReceiver(abre); } catch (Exception ignored) { } abre = null; } nacer(); if (visible) alFrente(); }
    private void nacer() {
        Orion.init(this);
        Orion.cfg();
        Ui.init(this); DeskHome.repararBarra(this);
        Orion.listeners.add(this);
        build();
        handle(getIntent());
    }

    @Override protected void onDestroy() { if (Telon.actual != null && Telon.actual.act == this) Telon.cortar(); if (viva == this) viva = null; if (abre != null) try { unregisterReceiver(abre); } catch (Exception ignored) { } Orion.listeners.remove(this); bg.shutdownNow(); h.removeCallbacksAndMessages(null); super.onDestroy(); }

    @Override protected void onStart() {
        super.onStart();
        visible = true; if (!esperando) alFrente();
    }
    private void alFrente() {
        Orion.launcherVisible = true;
        h.removeCallbacks(hibernate);
        if (hibernated) { hibernated = false; Orion.cfg(); Ui.init(this); build(); showDesk(Math.max(0, current), false); if (!lanza) entrance(); }
        else if (!lanza && stoppedAt > 0 && SystemClock.uptimeMillis() - stoppedAt > 1500) entrance();
        clearFx();
        if (pendRehacer) rehacer();
        resumeAll(); Lienzo.enCasa(this);
        maybeBootIntro(); dibujada = false;
        root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { public boolean onPreDraw() { root.getViewTreeObserver().removeOnPreDrawListener(this); h.post(new Runnable() { public void run() { dibujada = true; h.postDelayed(new Runnable() { public void run() { if (!lanza) OrionAccessService.descorrer(); } }, 60); } }); return true; } }); root.invalidate();
        if (!tapada()) preparar(5000);
    }
    private boolean dibujada, lanza;
    // ---------------- con el telon de entrada ----------------
    /** la animacion de entrada esta encima: nada se mueve hasta que termine */
    boolean tapada() { return introShowing || Telon.actual != null; }
    /** armada y dibujada: ya se puede mostrar */
    boolean lista() { return !esperando && !hibernated && visible && dibujada && current >= 0; }
    void quieta() { if (!esperando && !hibernated && backdrop != null) { fondoCorre(false); if (customAnim != null) Comp.mueve(customAnim, false); } }
    /** el telon empieza a abrirse */
    void entra(boolean pin) { if (esperando) return; if (sheet != null) closeSheet(); if (pin && Orion.hasPin() && Orion.flag("pin_encender", false)) requirePin(); else if (!hibernated) entrance(); }
    /** ya no hay nada encima */
    void despierta() { if (esperando || hibernated || !visible) return; resumeAll(); Lienzo.enCasa(this); preparar(6000); Primeros.ofrecer(this); }
    /** con la TV tranquila arma las otras secciones de a una, para que cambiar de seccion sea inmediato */
    void preparar(long ms) { h.removeCallbacks(arma); h.postDelayed(arma, ms); }
    private final Runnable arma = new Runnable() { public void run() {
        if (!visible || hibernated || tapada() || fx != null || Orion.guest()) return; long q = SystemClock.uptimeMillis() - ultimaTecla; if (q < 1500) { h.postDelayed(this, 1600 - q); return; }
        for (int i : new int[]{3, 2, 1, 4}) if (desks[i] == null) { try { Desk d = make(i); d.root = d.build(); desks[i] = d; d.root.setVisibility(View.INVISIBLE); deskHost.addView(d.root, 0, Ui.flp(-1, -1, Gravity.CENTER)); final View v = d.root; v.post(new Runnable() { public void run() { if (current >= 0 && desks[current] != null && desks[current].root != v) v.setVisibility(View.GONE); } }); } catch (Exception e) { Orion.log("preparar: " + e.getMessage()); return; } h.postDelayed(this, 900); return; }
    }};
    private long ultimaTecla;

    @Override protected void onStop() {
        super.onStop();
        visible = false; if (Telon.actual != null && Telon.actual.act == this) { Telon.cortar(); OrionAccessService q = OrionAccessService.self; if (q != null) q.despues(); } if (esperando) return;
        Orion.launcherVisible = false;
        stoppedAt = SystemClock.uptimeMillis(); Lienzo.fueraDeCasa(this);
        pauseAll();
        h.postDelayed(hibernate, Orion.cine ? 3000 : 90000);
    }

    @Override public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has); if (has) { Telon.aviso = true; OrionAccessService.llego(); } if (has && !esperando && !hibernated && dibujada) h.postDelayed(new Runnable() { public void run() { if (!lanza) OrionAccessService.descorrer(); } }, 90);
        if (!visible || esperando) return;
        if (has) resumeAll(); else if (fx == null) fondoCorre(false);
    }

    @Override public void onTrimMemory(int level) {
        super.onTrimMemory(level); if (esperando) return;
        if (!visible && level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) h.post(hibernate);
    }

    void resumeAll() {
        Orion.cfg();
        backdrop.setNight(Orion.night());
        if (!tapada() && fx == null) { fondoCorre(true); if (customAnim != null) Comp.mueve(customAnim, true); }
        if (current >= 0 && desks[current] != null && !desks[current].running) desks[current].start();
        refreshRail();
    }

    void pauseAll() {
        fondoCorre(false);
        if (customAnim != null) Comp.mueve(customAnim, false);
        for (Desk d : desks) if (d != null && d.running) d.stop();
    }

    /** libera vistas, iconos y bitmaps cuando OrionOS no se ve (cuida la memoria de la TV) */
    final Runnable hibernate = new Runnable() { public void run() {
        if (visible || hibernated) return;
        pauseAll();
        keyHook = null; Lienzo.dormir();
        root.removeAllViews();
        desks = new Desk[6];
        Ui.icons.clear();
        hibernated = true;
        Orion.log("OrionOS en reposo: memoria liberada");
        System.gc();
    }};

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); if (!esperando) handle(i); }

    void handle(Intent i) {
        if (i == null) return;
        if (i.getStringExtra("intro") != null) { i.removeExtra("intro"); h.postDelayed(new Runnable() { public void run() { playIntro(false, true); } }, 120); return; }
        final String an = i.getStringExtra("anim");
        if (an != null) {
            i.removeExtra("anim");
            h.postDelayed(new Runnable() { public void run() {
                closeSheet();
                if ("boot".equals(an)) playIntro(true, false);
                else if ("arrancar".equals(an)) playArrancar(null);
                else playIntro(false, false);
            }}, 250);
            return;
        }
        if (i.getStringExtra("control") != null) { i.removeExtra("control"); h.postDelayed(new Runnable() { public void run() { if (sheet == null) openControl(); } }, 200); return; }
        if (i.getStringExtra("notas") != null) { i.removeExtra("notas"); h.postDelayed(new Runnable() { public void run() { if (sheet == null) openNotes(); } }, 200); return; }
        if (i.getStringExtra("vistos") != null) { i.removeExtra("vistos"); h.postDelayed(new Runnable() { public void run() { closeSheet(); openVistos(); } }, 200); return; }
        String d = i.getStringExtra("desk");
        if (d != null) { i.removeExtra("desk"); try { final int n = Integer.parseInt(d) - 1; h.post(new Runnable() { public void run() { closeSheet(); showDesk(Math.max(0, Math.min(5, n)), true); } }); } catch (Exception ignored) { } return; }
        final String l = i.getStringExtra("launch");
        if (l != null) {
            i.removeExtra("launch"); final boolean venia = !visible; lanza = venia; // viene de otra app: se tapa el paso por el inicio y se ve solo la animacion de apertura
            h.postDelayed(new Runnable() { public void run() {
                Item it = "pc".equals(l) ? Item.pc() : Item.app(LauncherActivity.this, l); if (sheet != null) closeSheet();
                if (it != null) launch(it); if (lanza) h.postDelayed(new Runnable() { public void run() { lanza = false; OrionAccessService.descorrer(); } }, 90);
            }}, venia ? 60 : 200);
            return;
        }
        if (sheet != null) closeSheet();
        else if (current > 0 && !introShowing) showDesk(0, true);
    }

    // ================= construccion =================
    void build() {
        if (root == null) { root = new FrameLayout(this); setContentView(root); }
        root.removeAllViews(); orbe = null;
        backdrop = new Backdrop(this);
        root.addView(backdrop, Ui.flp(-1, -1, Gravity.CENTER));
        customBg = null; customAnim = null;
        String fondo = Orion.cfg.optString("fondo", "orion");
        java.io.File ff = new java.io.File(Orion.dir(), fondo);
        if (!Estilo.todo().has("fondo") && !"orion".equals(fondo) && ff.isFile() && !fondo.toLowerCase().endsWith(".mp4")) {
            try {
                final int maxW = getResources().getDisplayMetrics().widthPixels;
                android.graphics.drawable.Drawable d = Comp.imagen(ff, maxW, getResources());
                customBg = new ImageView(this);
                customBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                customBg.setImageDrawable(d);
                root.addView(customBg, Ui.flp(-1, -1, Gravity.CENTER));
                View shade = new View(this); shade.setBackgroundColor(0x66000000);
                root.addView(shade, Ui.flp(-1, -1, Gravity.CENTER));
                if (Comp.V >= 28) customAnim = d;
            } catch (Exception e) { Orion.log("fondo propio no válido: " + fondo); }
        }
        escBg = null; marca = null;
        if (customBg == null && !Orion.str("ia_fondo", "").isEmpty()) try { // fondo creado por Orion
            escBg = new Escena(this, new org.json.JSONObject(Orion.str("ia_fondo", "")), true); escBg.dim = Orion.night() ? 0.6f : 0.92f;
            root.addView(escBg, Ui.flp(-1, -1, Gravity.CENTER));
            ImageView w = marca = new ImageView(this); w.setImageResource(R.drawable.word_dark); w.setAlpha(0.8f); w.setAdjustViewBounds(true);
            int sw = getResources().getDisplayMetrics().widthPixels, sh = getResources().getDisplayMetrics().heightPixels; FrameLayout.LayoutParams wl = Ui.flp(Math.round(sw * 0.2f), -2, Gravity.TOP | Gravity.START); wl.leftMargin = Math.round(sw * 0.645f); wl.topMargin = Math.round(sh * 0.72f); root.addView(w, wl);
        } catch (Exception e) { escBg = null; Orion.log("fondo de Orión no válido"); }
        backdrop.setVisibility(escBg != null ? View.GONE : View.VISIBLE);
        stage = new Ui.Grupo(this);
        stage.setClipChildren(false);
        root.addView(stage, Ui.flp(-1, -1, Gravity.CENTER));
        deskHost = new Ui.Grupo(this);
        deskHost.setClipChildren(false);
        deskHost.setClipToPadding(false);
        deskHost.setPadding(Ui.dp(100), Ui.dp(30), Ui.dp(30), Ui.dp(22));
        stage.addView(deskHost, Ui.flp(-1, -1, Gravity.CENTER));
        buildRail();
        overlay = new FrameLayout(this);
        root.addView(overlay, Ui.flp(-1, -1, Gravity.CENTER));
        deskHost.getViewTreeObserver().addOnGlobalFocusChangeListener(new ViewTreeObserver.OnGlobalFocusChangeListener() {
            public void onGlobalFocusChanged(View old, View now) {
                // al entrar a la barra desde un escritorio, el foco va al escritorio actual (no al mas cercano)
                if (old != null && now != null && current >= 0 && isIn(old, deskHost) && isIn(now, rail) && now != navs[current] && navs[current] != null) { navs[current].requestFocus(); return; }
                if (old != null && now != null && old != now) Sonidos.toca("mover");
                focusChanged(now);
            }
        });
    }

    /** seccion Orion: la esfera en HD reemplaza al fondo (los dos juntos seria trabajo de mas para la TV) */
    void esfera(boolean on) {
        conEsfera = on;
        if (on && (orbe == null || orbe.getParent() != root)) { orbe = new OrbeHD(this); root.addView(orbe, root.indexOfChild(stage), Ui.flp(-1, -1, Gravity.CENTER)); }
        if (orbe != null) orbe.correr(on); fondoCorre(!on && visible);
    }
    void fondoCorre(boolean on) { on &= !conEsfera; backdrop.setRunning(on && customBg == null && escBg == null); if (escBg != null) escBg.correr(on); }
    /** rehace la pantalla (cambio de fondo, color o inicio pedido a Orion) sin salir del escritorio actual */
    void rehacer() { if (hibernated || !visible || introShowing || fx != null || sheet != null || pinBox != null) { pendRehacer = !hibernated; return; } pendRehacer = false; Orion.cfg(); Ui.init(this); for (Desk d : desks) if (d != null && d.running) d.stop(); desks = new Desk[6]; int c = Math.max(0, current); current = -1; build(); showDesk(c, false); View f = desks[c].focus(); if (f != null) f.requestFocus(); resumeAll(); Lienzo.enCasa(this); root.setAlpha(0.35f); root.animate().alpha(1f).setDuration(420).start(); }
    boolean pendRehacer; private final Runnable rehace = new Runnable() { public void run() { rehacer(); } };
    /** hay un dibujo en el inicio: la constelacion y el nombre le hacen lugar */
    void dibujado(boolean si) { backdrop.setDibujo(si); if (marca != null) marca.animate().alpha(si ? 0f : .8f).setDuration(600).start(); }

    void buildRail() {
        rail = Ui.quieta(Ui.col(this));
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        rail.setPadding(0, Ui.dp(24), 0, Ui.dp(20));
        rail.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xD905060E, 0x8005060E}));
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.mark_white);
        rail.addView(mark, Ui.lpm(Ui.dp(30), Ui.dp(25), 0, 0, 0, Ui.dp(30)));
        railLabels = Ui.col(this);
        railLabels.setPadding(Ui.dp(86), Ui.dp(24 + 25 + 30), Ui.dp(40), Ui.dp(20));
        railLabels.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xF205060E, 0xC005060E, 0x0005060E}));
        for (int i = 0; i < 6; i++) navs[i] = nav(i, DESK_ICONS[i]); int[] orden = Estilo.menu();
        for (int p = 0; p < orden.length; p++) { int i = orden[p]; rail.addView(navs[i], Ui.lpm(Ui.dp(48), Ui.dp(48), 0, Ui.dp(3), 0, Ui.dp(3))); railLabels.addView(navLabel((p + 1) + "  " + DESK_NAMES[i]), Ui.lpm(-2, Ui.dp(48), 0, Ui.dp(3), 0, Ui.dp(3))); }
        rail.addView(Ui.space(this, 1, 0), Ui.lp(1, 0, 1));
        railLabels.addView(Ui.space(this, 1, 0), Ui.lp(1, 0, 1));
        railStatus = Ui.col(this);
        railStatus.setGravity(Gravity.CENTER_HORIZONTAL);
        rail.addView(railStatus, Ui.lpm(-2, -2, 0, 0, 0, Ui.dp(10)));
        navs[CTRL] = nav(CTRL, "sliders-horizontal");
        rail.addView(navs[CTRL], Ui.lp(Ui.dp(48), Ui.dp(48)));
        railLabels.addView(navLabel("Centro de control"), Ui.lp(-2, Ui.dp(48)));
        railLabels.setAlpha(0f);
        railLabels.setTranslationX(-Ui.dp(24));
        stage.addView(railLabels, Ui.flp(Ui.dp(300), -1, Gravity.START));
        stage.addView(rail, Ui.flp(Ui.dp(76), -1, Gravity.START));
        refreshRail();
    }

    View nav(final int i, String icon) {
        FrameLayout f = new FrameLayout(this);
        f.setFocusable(true); Comp.sinRealce(f);
        f.setClickable(true);
        ImageView iv = Ui.iconView(this, icon, Ui.TXT3);
        f.addView(iv, Ui.flp(Ui.dp(22), Ui.dp(22), Gravity.CENTER));
        f.setTag(iv);
        f.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) {
            styleNav(i);
            v.animate().scaleX(has ? 1.08f : 1f).scaleY(has ? 1.08f : 1f).setDuration(160).start();
            h.post(railFocus);
            if (has && i < CTRL && i != current) { pendingDesk = i; h.removeCallbacks(dwell); h.postDelayed(dwell, 170); }
        }});
        f.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            if (i == CTRL) openControl();
            else { showDesk(i, true); View fo = desks[i].focus(); if (fo != null) fo.requestFocus(); }
        }});
        return f;
    }
    TextView navLabel(String s) { TextView t = Ui.line(this, Ui.medium, 15, Ui.TXT, s); t.setGravity(Gravity.CENTER_VERTICAL); return t; }

    final Runnable dwell = new Runnable() { public void run() { if (pendingDesk >= 0 && rail.hasFocus()) showDesk(pendingDesk, true); } };
    final Runnable railFocus = new Runnable() { public void run() {
        boolean open = rail.hasFocus();
        if (open == railOpen) return;
        railOpen = open;
        railLabels.animate().alpha(open ? 1f : 0f).translationX(open ? 0 : -Ui.dp(24)).setDuration(260).setInterpolator(new DecelerateInterpolator(2f)).withLayer().start();
        deskHost.animate().alpha(open ? 0.45f : 1f).translationX(open ? Ui.dp(14) : 0).setDuration(300).setInterpolator(new DecelerateInterpolator(2f)).start();
    }};

    void styleNav(int i) {
        View v = navs[i];
        if (v == null) return;
        boolean sel = i == current, foc = v.hasFocus() || v.isFocused();
        v.setBackground(foc ? Ui.round(0x2EFFFFFF, 15) : sel ? Ui.grad(Ui.alpha(Ui.violet, 0.45f), Ui.alpha(Ui.blue, 0.30f), 15) : null);
        ((ImageView) v.getTag()).setColorFilter(foc || sel ? 0xFFFFFFFF : Ui.TXT3, android.graphics.PorterDuff.Mode.SRC_IN);
    }

    void refreshRail() {
        if (railStatus == null) return;
        railStatus.removeAllViews();
        if (Orion.night()) railStatus.addView(Ui.iconView(this, "moon", Ui.accentText), Ui.lpm(Ui.dp(16), Ui.dp(16), 0, Ui.dp(6), 0, Ui.dp(6)));
        if (Orion.guest()) railStatus.addView(Ui.iconView(this, "user-round", Ui.WARN), Ui.lpm(Ui.dp(16), Ui.dp(16), 0, Ui.dp(6), 0, Ui.dp(6)));
        int m = Orion.sleepMinutesLeft();
        if (m > 0) {
            railStatus.addView(Ui.iconView(this, "timer", Ui.accentText), Ui.lpm(Ui.dp(16), Ui.dp(16), 0, Ui.dp(6), 0, Ui.dp(2)));
            railStatus.addView(Ui.line(this, Ui.semi, 10, Ui.TXT2, m + "m"));
        }
        for (int i = 0; i < 7; i++) styleNav(i);
        boolean g = Orion.guest();
        if (navs[1] != null) for (int k : new int[]{1, 2, 4, 5}) navs[k].setVisibility(g ? View.GONE : View.VISIBLE);
    }

    Desk make(int i) {
        switch (i) {
            case 1: return new DeskNet(this);
            case 2: return new DeskSys(this);
            case 3: return new DeskApps(this);
            case 4: return new DeskApp(this);
            case 5: return new DeskOrion(this);
            default: return new DeskHome(this);
        }
    }

    void showDesk(final int i, boolean animate) {
        if (Orion.guest() && (i == 1 || i == 2 || i == 4 || i == 5)) return;
        if (i == current && desks[i] != null && desks[i].root != null && desks[i].root.getParent() != null) return;
        final int prev = current;
        current = i; if (animate && prev >= 0) Sonidos.toca("seccion");
        if (desks[i] == null || desks[i].root == null) { desks[i] = make(i); desks[i].root = desks[i].build(); }
        final View nv = desks[i].root;
        if (nv.getParent() == null) deskHost.addView(nv, Ui.flp(-1, -1, Gravity.CENTER));
        nv.setVisibility(View.VISIBLE);
        if (prev >= 0 && prev != i && desks[prev] != null && desks[prev].root != null) {
            final View ov = desks[prev].root;
            desks[prev].stop();
            if (animate) anima(ov).alpha(0f).translationY(-Ui.dp(14)).setStartDelay(0).setDuration(160).withEndAction(new Runnable() { public void run() { if (current < 0 || desks[current] == null || desks[current].root != ov) ov.setVisibility(View.GONE); } }).start();
            else ov.setVisibility(View.GONE);
        }
        if (animate) {
            nv.setAlpha(0f);
            nv.setTranslationY(Ui.dp(22));
            anima(nv).alpha(1f).translationY(0).setStartDelay(90).setDuration(360).setInterpolator(new DecelerateInterpolator(2.4f)).withEndAction(null).start();
        } else { nv.animate().cancel(); nv.setAlpha(1f); nv.setTranslationY(0); }
        backdrop.setBrand(i != 5); backdrop.setMarca(i == 0 && Cerebro.ve("marca")); if (marca != null) marca.setVisibility(i != 0 || !Cerebro.ve("marca") ? View.INVISIBLE : View.VISIBLE); // en Orion la esfera ocupa ese lugar
        if (visible) desks[i].start(); Lienzo.escritorio();
        for (int k = 0; k < 7; k++) styleNav(k);
        if (!rail.hasFocus() && sheet == null && pinBox == null) { View f = desks[i].focus(); if (f != null) f.requestFocus(); }
    }

    /** si la seccion es una sola pieza se dibuja una vez y se mueve entera */
    private static android.view.ViewPropertyAnimator anima(View v) { android.view.ViewPropertyAnimator p = v.animate(); return v.hasOverlappingRendering() ? p.withLayer() : p; }

    static boolean isIn(View v, View parent) {
        while (v != null) { if (v == parent) return true; v = v.getParent() instanceof View ? (View) v.getParent() : null; }
        return false;
    }

    void focusChanged(View now) {
        if (now == null || current < 0 || desks[current] == null || desks[current].root == null) return;
        View p = now;
        while (p != null && p != desks[current].root) p = p.getParent() instanceof View ? (View) p.getParent() : null;
        if (p == null) return;
        desks[current].lastFocus = now;
    }

    void entrance() {
        if (rail == null) return;
        rail.setTranslationX(-Ui.dp(30)); rail.setAlpha(0f);
        rail.animate().translationX(0).alpha(1f).setDuration(420).setInterpolator(new DecelerateInterpolator(2f)).start();
        if (current >= 0 && desks[current] != null && desks[current].root instanceof ViewGroup) Ui.stagger((ViewGroup) desks[current].root, 120);
    }

    // ================= intro =================
    void maybeBootIntro() {
        if (introShowing || Telon.actual != null || Telon.vista() || !Orion.flag("intro", true) || !Telon.mirando(this)) { if (Telon.vista()) Orion.prefs.edit().putInt("boot", Settings.Global.getInt(getContentResolver(), Settings.Global.BOOT_COUNT, -1)).apply(); if (current < 0) showDesk(0, false); return; }
        int boot = Settings.Global.getInt(getContentResolver(), Settings.Global.BOOT_COUNT, -1);
        SharedPreferences p = Orion.prefs;
        if (boot != -1 && boot != p.getInt("boot", -2)) { p.edit().putInt("boot", boot).apply(); playIntro(true, true); }
        else if (current < 0) showDesk(0, false);
    }

    /** full = arranque en frio (Industria OrionCodeLabs33 -> cargando OrionOS -> Orion); si no, solo la bienvenida de Orion */
    void playIntro(final boolean full, final boolean askPin) {
        if (tapada()) return;
        if (current < 0) showDesk(0, false);
        if (Telon.abrir(OrionAccessService.self, full, askPin)) return; // con el servicio activo va por encima de todo; si no, adentro de OrionOS
        introShowing = true;
        fondoCorre(false); Pulso.pausa(true);
        final FrameLayout ov = new FrameLayout(this);
        ov.setBackgroundColor(0xFF04050A);
        final Cine v = new Cine(this, R.raw.intro, full ? 0 : 5000, !Orion.flag("efectos", true) ? 0f : Orion.night() ? 0.5f : 0.95f, new Cine.Aviso() { public void termino(boolean bien) { if (bien) Telon.sano(LauncherActivity.this); if (introEnd != null) introEnd.run(); } }).con(R.raw.intro_son);
        v.setZOrderOnTop(true); v.cuando(11000, new Runnable() { public void run() { if (introShowing) Orion.say("clasica".equals(Orion.cfg.optString("voz_intro")) ? "saludo_clasico" : Orion.greetingVoice()); } });
        ov.addView(v, Ui.flp(-1, -1, Gravity.CENTER));
        root.addView(ov, Ui.flp(-1, -1, Gravity.CENTER));
        introEnd = new Runnable() { public void run() {
            if (!introShowing) return;
            introShowing = false; introEnd = null;
            v.cortar(); ov.removeView(v);
            entra(askPin);
            ov.animate().alpha(0f).setDuration(550).withEndAction(new Runnable() { public void run() {
                root.removeView(ov); Pulso.pausa(false);
                despierta();
            }}).start();
        }};
    }

    // ================= aperturas =================
    void launch(final Item it) {
        if (it == null) return; Sonidos.toca("abrir");
        if (it.pkg != null && Orion.isLocked(it.pkg) && !Orion.isUnlocked(it.pkg)) {
            askPin(it.title + " está bloqueada", "Ingresá tu PIN para abrirla", false, new PinPad.Done() { public void onPin(String p) {
                if (Orion.checkPin(p)) { closePin(); Orion.unlock(it.pkg); launch(it); } else pinWrong();
            }});
            return;
        }
        if (Orion.guest() && it.pkg != null && !Orion.guestApps().contains(it.pkg)) { toast("user-round", "No disponible en modo invitado"); return; }
        if ("pc".equals(it.type) && Orion.flag("animaciones", true)) { playArrancar(it); return; }
        if (!Orion.flag("animaciones", true)) { Orion.say(it.voice); it.perform(this); return; }
        clearFx();
        boolean pc = "pc".equals(it.type);
        LaunchFx f = new LaunchFx(this, it.icon, it.iconName, it.color == 0 ? Ui.violet : it.color, it.title, it.sub,
                pc ? new String[]{"Despertando pantalla", "Conectando " + Tele.nombreEntrada(it.input), "Listo"} : "entrada".equals(it.type) ? new String[]{"Cambiando de entrada"} : null);
        fx = f;
        overlay.addView(f, Ui.flp(-1, -1, Gravity.CENTER));
        fondoCorre(false);
        if (Build.VERSION.SDK_INT >= 31) stage.setRenderEffect(RenderEffect.createBlurEffect(Ui.dp(14), Ui.dp(14), Shader.TileMode.CLAMP));
        final View mine = f;
        h.postDelayed(new Runnable() { public void run() { Orion.say(it.voice); } }, 120);
        f.play(new Runnable() { public void run() {
            it.perform(LauncherActivity.this);
            h.postDelayed(new Runnable() { public void run() { if (fx == mine && visible) clearFx(); } }, 4000);
        }}, pc ? 1900 : Orion.night() ? 1000 : 1350);
        Orion.log("abriendo " + it.title);
    }

    /** Arrancar sistema: animacion completa con voz y despues pasa a la PC. OK la saltea, Atras cancela. */
    void playArrancar(final Item it) {
        clearFx();
        final FrameLayout ov = new FrameLayout(this);
        ov.setBackgroundColor(0xFF000000);
        final boolean[] done = {false}; final Cine[] cv = {null};
        final Cine v = cv[0] = new Cine(this, R.raw.arrancar, 0, Orion.flag("voz", true) ? (Orion.night() ? 0.5f : 1f) : 0f, new Cine.Aviso() { public void termino(boolean bien) { if (arrancarGo != null) arrancarGo.run(); } });
        v.setZOrderOnTop(true); ov.addView(v, Ui.flp(-1, -1, Gravity.CENTER));
        fx = ov; quieta(); Pulso.pausa(true);
        overlay.addView(ov, Ui.flp(-1, -1, Gravity.CENTER));
        arrancarGo = new Runnable() { public void run() {
            if (done[0]) return; done[0] = true;
            v.cortar(); ov.removeView(v); Pulso.pausa(false);
            if (it != null) it.perform(LauncherActivity.this);
            h.postDelayed(new Runnable() { public void run() { if (fx == ov) clearFx(); } }, it == null ? 0 : 3000);
        }};
        arrancarCancel = new Runnable() { public void run() { done[0] = true; v.cortar(); Pulso.pausa(false); clearFx(); } };
        Orion.log("arrancando estación de trabajo");
    }
    Runnable arrancarGo, arrancarCancel;
    interface KeyHook { boolean onKey(KeyEvent e); }
    KeyHook keyHook;

    void clearFx() {
        arrancarGo = null; arrancarCancel = null;
        if (fx != null) { overlay.removeView(fx); fx = null; }
        if (Build.VERSION.SDK_INT >= 31 && stage != null) stage.setRenderEffect(null);
        if (visible && !tapada() && backdrop != null) fondoCorre(true);
    }

    // ================= paneles laterales =================
    /** con un panel abierto lo de atras, que queda casi a oscuras, se queda quieto: el panel responde al instante */
    private final Runnable aquieta = new Runnable() { public void run() { if (sheet == null || Telon.actual != null) return; Pulso.pausa(true); Lienzo.corre(false); } };
    private void sigue() { h.removeCallbacks(aquieta); if (Telon.actual == null && !introShowing) { Pulso.pausa(false); if (!Viaje.durmiendo) Lienzo.corre(true); } }

    void openSheet(View content, int widthDp) { Sonidos.toca("panel");
        closeSheet(); h.postDelayed(aquieta, 380);
        beforeSheetFocus = getCurrentFocus();
        scrim = new View(this);
        scrim.setBackgroundColor(0xA6000000);
        scrim.setAlpha(0f);
        overlay.addView(scrim, Ui.flp(-1, -1, Gravity.CENTER));
        scrim.animate().alpha(1f).setDuration(250).start();
        FrameLayout panel = new FrameLayout(this);
        panel.setBackground(new SpacePanel());
        panel.setElevation(Ui.dp(24));
        panel.setClipChildren(false); panel.setClipToPadding(false); if (content instanceof ViewGroup) { ((ViewGroup) content).setClipChildren(false); ((ViewGroup) content).setClipToPadding(false); } // el foco agrandado no se corta en los bordes
        panel.addView(content, Ui.flp(-1, -1, Gravity.TOP));
        panel.setPadding(Ui.dp(24), Ui.dp(26), Ui.dp(24), Ui.dp(20));
        sheet = panel;
        overlay.addView(panel, Ui.flp(Ui.dp(widthDp), -1, Gravity.END));
        panel.setTranslationX(Ui.dp(widthDp));
        panel.animate().withLayer().translationX(0).setDuration(320).setInterpolator(new DecelerateInterpolator(2.4f)).start();
        content.post(new Runnable() { public void run() { View f = content.focusSearch(View.FOCUS_DOWN); if (content instanceof ViewGroup) { View x = firstFocusable((ViewGroup) content); if (x != null) x.requestFocus(); } } });
    }

    static View firstFocusable(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v.getVisibility() != View.VISIBLE) continue;
            if (v.isFocusable()) return v;
            if (v instanceof ViewGroup) { View x = firstFocusable((ViewGroup) v); if (x != null) return x; }
        }
        return null;
    }

    void closeSheet() { if (sheet != null) Sonidos.toca("atras");
        if (sheet == null) return;
        final View s = sheet, sc = scrim;
        sheet = null; scrim = null; sigue();
        s.animate().withLayer().translationX(s.getWidth()).setDuration(220).withEndAction(new Runnable() { public void run() { overlay.removeView(s); } }).start();
        sc.animate().alpha(0f).setDuration(220).withEndAction(new Runnable() { public void run() { overlay.removeView(sc); } }).start();
        if (pendRehacer) h.postDelayed(new Runnable() { public void run() { if (pendRehacer) rehacer(); } }, 280);
        if (beforeSheetFocus != null && beforeSheetFocus.isAttachedToWindow()) beforeSheetFocus.requestFocus();
        else if (current >= 0 && desks[current] != null) { View f = desks[current].focus(); if (f != null) f.requestFocus(); }
    }

    void openControl() { openSheet(new ControlCenter(this).build(), 360); }
    void openVistos() { openSheet(new SeguirSheet(this).build(), SeguirSheet.ANCHO); }
    @Override public void onRequestPermissionsResult(int q, String[] p, int[] r) { super.onRequestPermissionsResult(q, p, r); Orion.emit("vistos", null); }
    void openNotes() { openSheet(new NotesSheet(this).build(), 380); }

    // ================= PIN =================
    PinPad pad;
    boolean pinMandatory;
    void askPin(String title, String sub, boolean mandatory, PinPad.Done done) {
        closePin();
        pinMandatory = mandatory;
        FrameLayout box = new FrameLayout(this);
        box.setBackgroundColor(mandatory ? 0xF204050B : 0xB3000000);
        box.setClickable(true);
        box.setTranslationZ(Ui.dp(90)); box.setOutlineProvider(null); // siempre arriba, tambien del panel de la derecha
        pad = new PinPad(this, title, sub, done);
        box.addView(pad, Ui.flp(-2, -2, Gravity.CENTER));
        pinBox = box;
        overlay.addView(box, Ui.flp(-1, -1, Gravity.CENTER));
        box.setAlpha(0f);
        box.animate().alpha(1f).setDuration(200).start();
        pad.firstKey().requestFocus();
    }
    void closePin() { if (pinBox != null) { overlay.removeView(pinBox); pinBox = null; pad = null; if (current >= 0 && desks[current] != null && sheet == null) { View f = desks[current].focus(); if (f != null) f.requestFocus(); } } }
    void pinWrong() { if (pad != null) { pad.shake(); pad.setTexts("PIN incorrecto", "Probá de nuevo"); } }
    void requirePin() {
        askPin("OrionOS bloqueado", "Ingresá tu PIN", true, new PinPad.Done() { public void onPin(String p) { if (Orion.checkPin(p)) closePin(); else pinWrong(); } });
    }
    void setPinFlow() {
        askPin("Nuevo PIN", "Elegí 4 números", false, new PinPad.Done() { public void onPin(final String p1) {
            pad.setTexts("Repetí el PIN", "Para confirmar");
            final PinPad first = pad;
            closePin();
            askPin("Repetí el PIN", "Para confirmar", false, new PinPad.Done() { public void onPin(String p2) {
                if (p1.equals(p2)) { Orion.setPin(p1); closePin(); toast("lock", "PIN guardado"); }
                else { pinWrong(); pad.setTexts("No coinciden", "Volvé a intentar desde el Centro de control"); }
            }});
        }});
    }
    /** ejecuta la accion si no hay PIN o si se ingresa bien */
    void withPin(final String why, final Runnable r) {
        if (!Orion.hasPin()) { r.run(); return; }
        askPin(why, "Ingresá tu PIN", false, new PinPad.Done() { public void onPin(String p) { if (Orion.checkPin(p)) { closePin(); r.run(); } else pinWrong(); } });
    }

    // ================= avisos =================
    void toast(String icon, String text) {
        if (toastV != null) overlay.removeView(toastV);
        LinearLayout t = Ui.row(this);
        t.setBackground(Ui.round(0xF2121628, 22, 0x24FFFFFF));
        t.setPadding(Ui.dp(14), Ui.dp(10), Ui.dp(18), Ui.dp(10));
        t.addView(Ui.iconView(this, icon, Ui.accentText), Ui.lp(Ui.dp(16), Ui.dp(16)));
        t.addView(Ui.space(this, Ui.dp(10), 1));
        t.addView(Ui.line(this, Ui.medium, 13, Ui.TXT, text));
        toastV = t;
        FrameLayout.LayoutParams p = Ui.flp(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        p.bottomMargin = Ui.dp(28);
        overlay.addView(t, p);
        t.setAlpha(0f); t.setTranslationY(Ui.dp(14));
        t.animate().alpha(1f).translationY(0).setDuration(260).start();
        final View me = t;
        h.postDelayed(new Runnable() { public void run() { if (toastV == me) me.animate().alpha(0f).setDuration(260).withEndAction(new Runnable() { public void run() { overlay.removeView(me); if (toastV == me) toastV = null; } }).start(); } }, 3200);
    }

    // ================= eventos =================
    @Override public void onOrion(String what, Object data) {
        if (hibernated || esperando) return;
        if ("ia_fondo".equals(what) || "ia_tema".equals(what)) { rehacer(); return; }
        if ("estilo".equals(what)) { // lo que se cambia desde el celular se ve en el momento
            Ui.init(this); if ("fondo".equals(data) && customBg == null && escBg == null && Orion.str("ia_fondo", "").isEmpty()) { backdrop.estilo(); return; }
            if ("barra".equals(data)) { if (desks[0] instanceof DeskHome) ((DeskHome) desks[0]).barra(); if (desks[3] instanceof DeskApps && desks[3].root != null) ((DeskApps) desks[3]).fill(); return; }
            h.removeCallbacks(rehace); h.postDelayed(rehace, 90); return;
        }
        switch (what) {
            case "modes": case "sleep":
                refreshRail();
                backdrop.setNight(Orion.night()); if (escBg != null) { escBg.dim = Orion.night() ? 0.6f : 0.92f; }
                if ("invitado".equals(data) && Orion.guest() && (current == 1 || current == 2 || current == 4 || current == 5)) showDesk(0, true);
                break;
            case "cine": if (Orion.cine && !visible) h.postDelayed(hibernate, 3000); break;
            case "lan_new": if (visible) toast("radar", "Nuevo en tu red: " + data); break;
        }
        for (Desk d : desks) if (d != null && d.root != null) d.event(what, data);
        if (sheet != null && sheet instanceof FrameLayout) {
            Object t = ((FrameLayout) sheet).getChildAt(0).getTag();
            if (t instanceof Orion.Listener) ((Orion.Listener) t).onOrion(what, data);
        }
    }

    // ================= teclas =================
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode(); ultimaTecla = SystemClock.uptimeMillis(); if (Telon.actual != null) return Telon.actual.tecla(e) || super.dispatchKeyEvent(e); if (esperando) return true;
        if (keyHook != null && keyHook.onKey(e)) return true;
        if (!introShowing && sheet == null && pinBox == null && current >= 0 && desks[current] != null && desks[current].running && desks[current].toque(e)) return true;
        if (introShowing) {
            if (e.getAction() == KeyEvent.ACTION_UP && (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) && introEnd != null) introEnd.run();
            return true;
        }
        if (fx != null) {
            if (arrancarGo != null && e.getAction() == KeyEvent.ACTION_UP) {
                if (k == KeyEvent.KEYCODE_BACK) arrancarCancel.run();
                else if (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) arrancarGo.run();
            }
            return true;
        }
        if (pinBox != null) {
            if (pad != null && pad.key(e)) return true;
            if (k == KeyEvent.KEYCODE_BACK) { if (e.getAction() == KeyEvent.ACTION_UP && !pinMandatory) closePin(); return true; }
            return super.dispatchKeyEvent(e);
        }
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() != KeyEvent.ACTION_UP) return true;
            if (sheet != null) closeSheet();
            else if (!rail.hasFocus()) navs[Math.max(0, current)].requestFocus();
            else if (current != 0) { showDesk(0, true); navs[0].requestFocus(); }
            return true;
        }
        if (e.getAction() == KeyEvent.ACTION_DOWN && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN || k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)) {
            final View fa = getCurrentFocus(); h.post(new Runnable() { public void run() { if (fa != null && fa == getCurrentFocus() && !(fa instanceof android.widget.EditText)) Sonidos.toca("borde"); } });
            if (moveFocus(k)) return true;
        }
        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0 && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER)) Sonidos.toca("ok");
        if (k == KeyEvent.KEYCODE_MENU && e.getAction() == KeyEvent.ACTION_UP) { if (sheet == null) openControl(); else closeSheet(); return true; }
        if (e.getAction() == KeyEvent.ACTION_DOWN && sheet == null && !(getCurrentFocus() instanceof android.widget.EditText) && k >= KeyEvent.KEYCODE_1 && k <= KeyEvent.KEYCODE_6) { int[] m = Estilo.menu(); if (k - KeyEvent.KEYCODE_1 < m.length) showDesk(m[k - KeyEvent.KEYCODE_1], true); return true; }
        return super.dispatchKeyEvent(e);
    }

    /**
     * Las flechas no se escapan: dentro de un escritorio arriba/abajo/derecha se quedan en el escritorio.
     * Solo la flecha izquierda (cuando no hay nada mas a la izquierda) entra a la barra lateral.
     */
    boolean moveFocus(int k) {
        View cur = getCurrentFocus();
        if (cur == null) return false;
        int dir = k == KeyEvent.KEYCODE_DPAD_UP ? View.FOCUS_UP : k == KeyEvent.KEYCODE_DPAD_DOWN ? View.FOCUS_DOWN : k == KeyEvent.KEYCODE_DPAD_LEFT ? View.FOCUS_LEFT : View.FOCUS_RIGHT;
        ViewGroup scope = null;
        if (sheet != null && isIn(cur, sheet)) scope = (ViewGroup) sheet;
        else if (current >= 0 && desks[current] != null && desks[current].root != null && isIn(cur, desks[current].root)) scope = (ViewGroup) desks[current].root;
        else if (isIn(cur, rail)) {
            if (dir == View.FOCUS_RIGHT) { View f = desks[Math.max(0, current)] == null ? null : desks[current].focus(); if (f != null) f.requestFocus(); return true; }
            View n = android.view.FocusFinder.getInstance().findNextFocus(rail, cur, dir);
            if (n != null) n.requestFocus();
            return true;
        }
        if (scope == null) return false;
        if (Boolean.TRUE.equals(cur.getTag(R.id.ownkeys)) && (dir == View.FOCUS_LEFT || dir == View.FOCUS_RIGHT)) return false; // controles que usan las flechas (volumen)
        View n = android.view.FocusFinder.getInstance().findNextFocus(scope, cur, dir);
        if (n != null) { n.requestFocus(dir); return true; }
        if (dir == View.FOCUS_LEFT && scope != sheet) { navs[Math.max(0, current)].requestFocus(); return true; }
        return true; // sin destino: no se mueve (no salta al menu)
    }

    void bgRun(Runnable r) { try { bg.execute(r); } catch (Exception ignored) { } }
}
