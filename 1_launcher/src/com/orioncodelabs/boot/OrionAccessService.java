package com.orioncodelabs.boot;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.Bundle;
import android.accessibilityservice.GestureDescription;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.DisplayMetrics;
import android.media.AudioManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/**
 * Servicio siempre activo de OrionOS (liviano):
 *  - Home del control -> OrionOS; si aparece el inicio de Google TV -> OrionOS
 *  - Al prender desde reposo -> intro
 *  - Modo cine automatico, filtro nocturno, temporizador de apagado, bloqueo por PIN, modo invitado
 *  - Avisos flotantes (codigo de vinculacion, notas nuevas) y servidor OrionLink
 */
public class OrionAccessService extends AccessibilityService implements Orion.Listener {
    static final String GTV = "com.google.android.apps.tv.launcherx";
    static OrionAccessService self;
    private final Handler h = new Handler(Looper.getMainLooper());
    private long last, screenOffAt;
    private WindowManager wm;
    private View nightView, banner, sleepView;
    private Set<String> launchable;
    private boolean warned;
    private long lastSkip;
    static final Set<String> AD_APPS = new HashSet<String>(java.util.Arrays.asList("com.google.android.youtube.tv", "com.google.android.youtube.tvunplugged", "com.cine.reel"));

    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) { screenOffAt = SystemClock.elapsedRealtime(); Orion.setSleepSilently(); }
            else if (Intent.ACTION_DREAMING_STARTED.equals(i.getAction())) { Viaje.durmiendo = true; Lienzo.corre(false); }
            else if (Intent.ACTION_DREAMING_STOPPED.equals(i.getAction())) { Viaje.durmiendo = false; Lienzo.corre(true); }
            else if (Intent.ACTION_SCREEN_ON.equals(i.getAction()) && screenOffAt > 0 && SystemClock.elapsedRealtime() - screenOffAt > 4000) {
                screenOffAt = 0;
                Orion.unlocked.clear(); Telon.alDespertar(OrionAccessService.this); // primero la animacion completa, encima de todo; atras vuelve OrionOS
                Orion.home(OrionAccessService.this, null, null);
            }
        }
    };

    private final Runnable tick = new Runnable() { public void run() {
        sleepCheck();
        applyNight();
        try { if (!Media.available) Media.start(OrionAccessService.this); Cerebro.revisar(); Anuncio.automatico(); Grabador.revisar(); Historial.mirar(); Limpieza.sola(); Estilo.mirar(); } catch (Exception ignored) { }
        h.postDelayed(this, 5000);
    }};

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        self = this; wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        Guardia.init(getApplicationContext()); final boolean telon = Telon.actual != null || !Guardia.pausada(this) && Telon.alPrender(this); // puede que ya lo haya abierto la pantalla de inicio
        if (Telon.abierta(this)) { arrancar(telon); return; }
        // la TV recien prende: OrionOS queda delante desde ya, asi el inicio de Google no llega a cargarse
        abre = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) { arrancar(telon); } }; registerReceiver(abre, new IntentFilter(Intent.ACTION_USER_UNLOCKED));
        if (Telon.abierta(this)) arrancar(telon); else Orion.home(this, null, null);
    }
    private BroadcastReceiver abre; private boolean arrancado, resto;

    private int intentos;
    private void arrancar(final boolean telon) {
        if (arrancado) return; Telon.aviso = true; if (!Orion.disco(this) && intentos++ < 90) { h.postDelayed(new Runnable() { public void run() { arrancar(telon); } }, 100); return; }
        arrancado = true; if (abre != null) { try { unregisterReceiver(abre); } catch (Exception ignored) { } abre = null; }
        Orion.init(this); Telon.espejo(this);
        Ui.init(this); open(true);
        IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF); f.addAction(Intent.ACTION_DREAMING_STARTED); f.addAction(Intent.ACTION_DREAMING_STOPPED);
        registerReceiver(screen, f); if (!Telon.mirando(this)) screenOffAt = 1; // la TV arranco con la pantalla apagada, o el servicio volvio durante el reposo: al prenderla tambien va la animacion
        sistema = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) { if ("homekey".equals(i.getStringExtra("reason"))) volver("tecla Inicio"); } }; try { if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(sistema, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS), Context.RECEIVER_NOT_EXPORTED); else registerReceiver(sistema, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)); } catch (Exception e) { sistema = null; }
        Orion.listeners.add(this); applyEvents();
        h.postDelayed(new Runnable() { public void run() { servicios(); } }, telon ? 1200 : 200);
        if (!telon || Telon.actual == null) h.postDelayed(new Runnable() { public void run() { despues(); } }, 1800);
    }
    private void servicios() {
        LinkServer.ensure(this);
        Media.start(this);
        Sys.initBt(this);
        h.post(tick); Sonidos.init(this);
    }
    /** lo pesado que no hace falta para mostrar el inicio: recien cuando ya se ve */
    void despues() { if (resto || !arrancado) return; resto = true; h.postDelayed(new Runnable() { public void run() { dibujos(); Viaje.alArrancar(); } }, 700); }
    private void dibujos() {
        if (!"7".equals(Orion.str("dibujos_v", ""))) Orion.prefs.edit().putString("dibujos_v", "7").putString("ia_dibujos_viejos", Orion.str("ia_dibujos", "[]")).putString("ia_dibujos", "[]").apply(); // los dibujos del motor anterior salian recortados
        Capa.restaurar(); Lienzo.restaurar();
    }

    @Override public void onDestroy() {
        if (cortina != null) { try { wm.removeViewImmediate(cortina); } catch (Exception ignored) { } cortina = null; } if (sistema != null) try { unregisterReceiver(sistema); } catch (Exception ignored) { }
        Telon.cortar(); try { unregisterReceiver(screen); } catch (Exception ignored) { } if (abre != null) try { unregisterReceiver(abre); } catch (Exception ignored) { }
        Orion.listeners.remove(this);
        h.removeCallbacksAndMessages(null);
        self = null;
        super.onDestroy();
    }

    // ---------------- el inicio de fabrica no se asoma ----------------
    private View cortina; private int insiste; private BroadcastReceiver sistema;
    /** algo abrio el inicio de fabrica (un control virtual, otra app): se tapa en el acto y vuelve OrionOS, aunque haya que pedirlo dos veces */
    private void volver(String por) {
        if (Guardia.pausada(this) || Telon.actual != null) return; if (por != null && LauncherActivity.viva != null && LauncherActivity.viva.hasWindowFocus()) { open(true); return; }
        cortina(); insiste = 0; open(true); h.removeCallbacks(otra); h.postDelayed(otra, 900); Orion.log("inicio de fábrica: lo tapo" + (por == null ? "" : " (" + por + ")"));
    }
    private final Runnable otra = new Runnable() { public void run() { if (LauncherActivity.viva != null && LauncherActivity.viva.hasWindowFocus() || insiste++ >= 3) { insiste = 0; return; } open(true); h.postDelayed(this, 900); } };
    /** OrionOS ya esta adelante: no hay que insistir mas. Si no, un segundo despues tapaba la app que se acababa de abrir */
    static void llego() { OrionAccessService s = self; if (s != null) { s.h.removeCallbacks(s.otra); s.insiste = 0; } }
    /** tapa la pantalla un instante: al abrir una app nueva desde el celular no se ve el inicio por el medio */
    static void tapar() { OrionAccessService s = self; if (s != null && !Orion.launcherVisible && Telon.actual == null) s.cortina(); }
    private final Runnable corre = new Runnable() { public void run() { descorrer(); } };
    private void cortina() {
        if (cortina != null || wm == null) return; View v = new View(this); v.setBackgroundColor(0xFF04050A); WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, android.graphics.PixelFormat.TRANSLUCENT); p.setTitle("Orion: cortina"); p.windowAnimations = 0;
        try { wm.addView(v, p); cortina = v; h.removeCallbacks(corre); h.postDelayed(corre, 3000); } catch (Exception e) { Orion.log("cortina: " + e.getMessage()); }
    }
    /** OrionOS ya esta dibujado: la cortina se abre */
    static void descorrer() {
        final OrionAccessService s = self; if (s == null || s.cortina == null) return; s.h.removeCallbacks(s.corre); final View v = s.cortina; s.cortina = null; final Runnable saca = new Runnable() { public void run() { if (v.isAttachedToWindow()) try { s.wm.removeViewImmediate(v); } catch (Exception ignored) { } } };
        v.animate().alpha(0f).setDuration(170).withEndAction(saca).start(); s.h.postDelayed(saca, 600);
    }

    private void open(boolean force) {
        long now = SystemClock.uptimeMillis();
        if (!force && now - last < 600) return;
        last = now;
        Orion.home(this, null, null);
    }

    /** en las Xiaomi, la casita del control manda otra tecla (KEYCODE_ALL_APPS) */
    private static final boolean XIAOMI = "xiaomi".equalsIgnoreCase(android.os.Build.MANUFACTURER);
    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        Telon t = Telon.actual; if (t != null) return t.tecla(e); if (Orion.app == null) return false;
        if (sleepView != null && e.getAction() == KeyEvent.ACTION_DOWN) { Orion.setSleep(0); hideSleep(); banner("timer", "Temporizador cancelado", "La TV sigue encendida", 3000); return true; }
        if (Capa.enNegro() && e.getKeyCode() != KeyEvent.KEYCODE_VOLUME_UP && e.getKeyCode() != KeyEvent.KEYCODE_VOLUME_DOWN) { if (e.getAction() == KeyEvent.ACTION_DOWN) Capa.negro(false); return true; }
        int q = e.getKeyCode(); if (q == KeyEvent.KEYCODE_SEARCH || q == KeyEvent.KEYCODE_ASSIST || q == KeyEvent.KEYCODE_VOICE_ASSIST) asistente = SystemClock.elapsedRealtime(); if (e.getAction() == KeyEvent.ACTION_DOWN && (q == KeyEvent.KEYCODE_HOME || q == KeyEvent.KEYCODE_BACK || q >= KeyEvent.KEYCODE_DPAD_UP && q <= KeyEvent.KEYCODE_DPAD_CENTER || q == KeyEvent.KEYCODE_ENTER || q == KeyEvent.KEYCODE_TV_INPUT)) Yt.soltar(); // con el control en la mano manda la persona
        if (q != KeyEvent.KEYCODE_HOME && !(q == 284 && XIAOMI) || Guardia.pausada(this)) return false;
        if (e.getAction() == KeyEvent.ACTION_UP) open(false);
        return true;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent ev) {
        if (Orion.app == null) { if (ev.getPackageName() != null && !getPackageName().contentEquals(ev.getPackageName())) Telon.aviso = true; return; }
        if (ev.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastSkip > 1500 && Orion.flag("autoskip", false) && AD_APPS.contains(Orion.fgPkg)) { lastSkip = now; if (skipAd(true)) Orion.log("anuncio omitido en " + Orion.fgPkg); }
            return;
        }
        if (ev.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || ev.getPackageName() == null) return;
        String pkg = ev.getPackageName().toString();
        CharSequence cls = ev.getClassName();
        if (pkg.equals("android") || pkg.equals("com.android.systemui") || pkg.startsWith("com.google.android.inputmethod") || pkg.equals("com.google.android.tvrecommendations")) return;
        if (Tele.inicios().containsKey(pkg)) { // el inicio de fabrica (Google TV, Android TV o el de la marca)
            if (Tele.esInicio(pkg, cls)) volver(null);
            return;
        }
        if (pkg.equals("com.google.android.katniss")) { ajeno(); return; }
        boolean mine = pkg.equals(getPackageName());
        if (mine && (cls == null || !cls.toString().startsWith("com.orioncodelabs.boot."))) return; // es un globo o dibujo de Orion encima de otra app, no el launcher
        if (!mine) {
            // bloqueo por PIN de apps
            if (Orion.isLocked(pkg) && !Orion.isUnlocked(pkg)) {
                Intent i = new Intent(this, PinActivity.class).putExtra("pkg", pkg);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(i);
                return;
            }
            // modo invitado: solo apps permitidas
            if (Orion.guest() && isLaunchable(pkg) && !Orion.guestApps().contains(pkg) && !Orion.isCinePkg(pkg)) {
                banner("user-round", "Modo invitado", "Esa app no está disponible", 3000);
                open(true);
                return;
            }
        }
        if (!pkg.equals(Orion.fgPkg)) {
            Orion.fgPkg = pkg; Orion.emit("fg", pkg);
            if (pkg.startsWith("com.google.android.youtube.tv")) Anuncio.automatico();
            boolean cine = !mine && Orion.flag("cine_auto", true) && Orion.isCinePkg(pkg);
            if (cine != Orion.cine) { Orion.cine = cine; Orion.log(cine ? "modo cine: " + pkg : "modo cine apagado"); Orion.emit("cine", cine); }
        }
    }

    private long asistente, sacado;
    /** el asistente de Google aparecio mientras Orion hacia algo y nadie toco el boton del microfono del control: se cierra solo */
    private void ajeno() {
        long n = SystemClock.elapsedRealtime(); if (n - asistente < 6000 || !Yt.trabaja() && n - Cerebro.ultima > 25000 || n - sacado < 1500) return; sacado = n; Orion.log("asistente de Google: se abrió solo y lo cierro");
        h.postDelayed(new Runnable() { public void run() { performGlobalAction(GLOBAL_ACTION_BACK); } }, 60);
    }

    private boolean isLaunchable(String pkg) {
        if (launchable == null) {
            launchable = new HashSet<>();
            for (ResolveInfo ri : getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) launchable.add(ri.activityInfo.packageName);
            launchable.remove("com.google.android.tv.inputplayer"); launchable.remove("com.mediatek.wwtv.tvcenter"); launchable.removeAll(Tele.inicios().keySet());
        }
        return launchable.contains(pkg);
    }


    // ---------------- control remoto desde el celular (OrionLink) ----------------
    /** tecla del control: flechas, OK, atras, inicio, play/pausa, notificaciones, menu de energia */
    static boolean key(String k) {
        final OrionAccessService sv = self;
        if (Viaje.despertar() && !"home".equals(k) && !"mute".equals(k) && !"sleep".equals(k)) return true; // con el protector puesto, la primera tecla solo lo saca
        if ("playpause".equals(k)) {
            AudioManager am = (AudioManager) Orion.app.getSystemService(Context.AUDIO_SERVICE);
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            return true;
        }
        if ("rew".equals(k)) { media(KeyEvent.KEYCODE_MEDIA_REWIND); return true; }
        if ("ff".equals(k)) { media(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD); return true; }
        if ("mute".equals(k)) { Orion.volume(0); return true; }
        if ("home".equals(k)) { Orion.home(Orion.app, null, null); return true; }
        if (sv == null) return false;
        int a;
        switch (k) {
            case "up": a = 16; break;      // GLOBAL_ACTION_DPAD_UP (API 33)
            case "down": a = 17; break;
            case "left": a = 18; break;
            case "right": a = 19; break;
            case "ok": a = 20; break;      // GLOBAL_ACTION_DPAD_CENTER
            case "back": a = GLOBAL_ACTION_BACK; break;
            case "notifications": a = GLOBAL_ACTION_NOTIFICATIONS; break;
            case "power_menu": a = GLOBAL_ACTION_POWER_DIALOG; break;
            case "sleep": a = GLOBAL_ACTION_LOCK_SCREEN; break;
            default: return false;
        }
        if (a >= 16 && a <= 20 && Comp.V < 33) return Flechas.mueve(sv, k); if (a == GLOBAL_ACTION_LOCK_SCREEN && Comp.V < 28) { Capa.negro(true); return true; } // sin apagado propio: pantalla en negro
        return sv.performGlobalAction(a);
    }

    /** busca el campo de texto de la app: primero el que tiene el foco de entrada, si no el primero editable y visible (ventana de arriba primero) */
    private AccessibilityNodeInfo findEditable(AccessibilityNodeInfo n, int depth) {
        if (n == null || depth > 40) return null;
        if (n.isEditable() && n.isVisibleToUser()) return n;
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo r = findEditable(n.getChild(i), depth + 1);
            if (r != null) return r;
        }
        return null;
    }
    private AccessibilityNodeInfo inputField() {
        java.util.List<AccessibilityNodeInfo> roots = new java.util.ArrayList<AccessibilityNodeInfo>();
        try {
            java.util.List<android.view.accessibility.AccessibilityWindowInfo> ws = getWindows();
            if (ws != null) for (android.view.accessibility.AccessibilityWindowInfo w : ws) {
                if (w.getType() == android.view.accessibility.AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue;
                AccessibilityNodeInfo r = w.getRoot(); if (r != null) roots.add(r);
            }
        } catch (Exception ignored) { }
        AccessibilityNodeInfo act = getRootInActiveWindow();
        if (act != null) roots.add(0, act);
        for (AccessibilityNodeInfo r : roots) { AccessibilityNodeInfo f = r.findFocus(AccessibilityNodeInfo.FOCUS_INPUT); if (f != null && f.isEditable()) return f; }
        for (AccessibilityNodeInfo r : roots) { AccessibilityNodeInfo f = findEditable(r, 0); if (f != null) return f; }
        return null;
    }

    private static int espera;
    /** cuando la persona entra al buscador de la app, escribe solo lo que pidio (hasta 45 segundos) */
    static void esperarCampo(final String q) {
        final int yo = ++espera; final long fin = SystemClock.uptimeMillis() + 45000; if (self == null) return;
        self.h.postDelayed(new Runnable() { public void run() {
            if (yo != espera || self == null || SystemClock.uptimeMillis() > fin) return;
            AccessibilityNodeInfo n = null; try { n = self.inputField(); } catch (Exception ignored) { }
            if (n != null && typeText(q, true)) { espera++; return; }
            self.h.postDelayed(this, 900);
        }}, 2500);
    }

    /** escribe en el campo de texto de la app que esta abierta en la TV (busqueda de YouTube, CineReel, etc.) */
    static boolean typeText(String text, boolean enter) {
        OrionAccessService sv = self;
        if (sv == null) return false;
        String t = text == null ? "" : text;
        AccessibilityNodeInfo n = sv.inputField();
        if (n == null) { Orion.log("texto: no hay campo editable"); return false; }
        if (!n.isFocused()) { n.performAction(AccessibilityNodeInfo.ACTION_FOCUS); }
        Bundle b = new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, t);
        boolean ok = n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b);
        if (!ok) { // la app no acepta SET_TEXT: se pega desde el portapapeles
            try {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) sv.getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(android.content.ClipData.newPlainText("orion", t));
                n.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
                Bundle sel = new Bundle(); sel.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, 0); sel.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, n.getText() == null ? 0 : n.getText().length());
                n.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, sel);
                ok = n.performAction(AccessibilityNodeInfo.ACTION_PASTE);
            } catch (Exception e) { Orion.log("texto pegar: " + e.getMessage()); }
        }
        Orion.log("texto: escrito=" + ok + " enter=" + enter);
        if (ok && enter && android.os.Build.VERSION.SDK_INT >= 30) n.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId());
        return ok;
    }



    // ---------------- cursor (se mueve desde el celular): reconoce lo que hay debajo y hace clic real ----------------
    private CursorView cursorView;
    private float cx = -1, cy = -1;
    private int sw = 1280, sh = 720;
    private final Runnable hideCursor = new Runnable() { public void run() { removeCursor(); } };
    private final Runnable hoverRun = new Runnable() { public void run() { updateHover(); } };
    private final Runnable unflash = new Runnable() { public void run() { if (cursorView != null) { cursorView.flash = false; cursorView.invalidate(); } } };

    private final class CursorView extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), edge = new Paint(Paint.ANTI_ALIAS_FLAG), box = new Paint(Paint.ANTI_ALIAS_FLAG), boxFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path arrow = new Path();
        android.graphics.Rect hover; boolean flash;
        CursorView(Context c) {
            super(c);
            edge.setColor(0xFF0B1020); edge.setStyle(Paint.Style.STROKE); edge.setStrokeWidth(Ui.dp(2)); edge.setStrokeJoin(Paint.Join.ROUND);
            box.setStyle(Paint.Style.STROKE); box.setStrokeWidth(Ui.dp(3));
            boxFill.setStyle(Paint.Style.FILL);
            float u = Ui.dp(1);
            arrow.moveTo(0, 0); arrow.lineTo(0, 24 * u); arrow.lineTo(6 * u, 18 * u); arrow.lineTo(11 * u, 29 * u); arrow.lineTo(16 * u, 27 * u); arrow.lineTo(11 * u, 16 * u); arrow.lineTo(19 * u, 16 * u); arrow.close();
        }
        @Override protected void onDraw(Canvas c) {
            if (hover != null) {
                int col = flash ? 0xFF3DDC84 : 0xFF38BDF8;
                box.setColor(col); boxFill.setColor((col & 0x00FFFFFF) | (flash ? 0x55000000 : 0x2A000000));
                android.graphics.RectF r = new android.graphics.RectF(hover);
                r.inset(-Ui.dp(2), -Ui.dp(2));
                c.drawRoundRect(r, Ui.dp(10), Ui.dp(10), boxFill); c.drawRoundRect(r, Ui.dp(10), Ui.dp(10), box);
            }
            fill.setColor(hover != null ? (flash ? 0xFF3DDC84 : 0xFF38BDF8) : 0xFFFFFFFF);
            c.save(); c.translate(cx, cy); c.drawPath(arrow, edge); c.drawPath(arrow, fill); c.restore();
        }
    }

    private void ensureCursor() {
        if (cursorView != null) return;
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm);
        sw = dm.widthPixels; sh = dm.heightPixels;
        if (cx < 0) { cx = sw / 2f; cy = sh / 2f; }
        cursorView = new CursorView(this);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        try { wm.addView(cursorView, lp); } catch (Exception e) { cursorView = null; }
    }
    private void removeCursor() { h.removeCallbacks(hideCursor); h.removeCallbacks(hoverRun); if (cursorView != null) { try { wm.removeView(cursorView); } catch (Exception ignored) { } cursorView = null; } }
    private void placeCursor() {
        ensureCursor();
        if (cursorView == null) return;
        cursorView.invalidate();
        h.removeCallbacks(hideCursor); h.postDelayed(hideCursor, 8000);
        h.removeCallbacks(hoverRun); h.postDelayed(hoverRun, 70);
    }

    /** el elemento clicable mas profundo bajo (x,y) de la ventana activa; null si no hay */
    private AccessibilityNodeInfo hitTest(AccessibilityNodeInfo n, int x, int y, int depth) {
        if (n == null || depth > 40 || !n.isVisibleToUser()) return null;
        android.graphics.Rect r = new android.graphics.Rect();
        n.getBoundsInScreen(r);
        if (!r.contains(x, y)) return null;
        for (int i = n.getChildCount() - 1; i >= 0; i--) {
            AccessibilityNodeInfo hit = hitTest(n.getChild(i), x, y, depth + 1);
            if (hit != null) return hit;
        }
        boolean actionable = n.isClickable() || n.isLongClickable() || (n.isFocusable() && n.isEnabled() && n.getChildCount() == 0);
        if (!actionable) return null;
        if ((long) r.width() * r.height() > (long) sw * sh * 0.7) return null; // un fondo gigante no cuenta
        return n;
    }
    private AccessibilityNodeInfo nodeUnderCursor() {
        try {
            java.util.List<android.view.accessibility.AccessibilityWindowInfo> ws = getWindows();
            if (ws != null) for (android.view.accessibility.AccessibilityWindowInfo w : ws) {
                if (w.getType() == android.view.accessibility.AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue;
                AccessibilityNodeInfo r = w.getRoot();
                if (r == null) continue;
                AccessibilityNodeInfo hit = hitTest(r, (int) cx, (int) cy, 0);
                if (hit != null) return hit;
            }
        } catch (Exception e) { Orion.log("cursor ventanas: " + e.getMessage()); }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return null;
        return hitTest(root, (int) cx, (int) cy, 0);
    }
    private AccessibilityNodeInfo scrollableAt(AccessibilityNodeInfo n, int x, int y, int depth) {
        if (n == null || depth > 40) return null;
        android.graphics.Rect r = new android.graphics.Rect();
        n.getBoundsInScreen(r);
        if (!r.contains(x, y)) return null;
        for (int i = n.getChildCount() - 1; i >= 0; i--) {
            AccessibilityNodeInfo s = scrollableAt(n.getChild(i), x, y, depth + 1);
            if (s != null) return s;
        }
        return n.isScrollable() ? n : null;
    }
    private void updateHover() {
        if (cursorView == null) return;
        android.graphics.Rect r = null;
        try {
            AccessibilityNodeInfo n = nodeUnderCursor();
            if (n != null) { r = new android.graphics.Rect(); n.getBoundsInScreen(r); }
        } catch (Exception ignored) { }
        cursorView.hover = r; cursorView.invalidate();
    }
    private void flashHit() {
        if (cursorView == null) return;
        cursorView.flash = true; cursorView.invalidate();
        h.removeCallbacks(unflash); h.postDelayed(unflash, 260);
    }
    /** toque real en el punto del cursor (como un mouse); si Android lo cancela, se usa el modo TV: enfocar el elemento y pulsar OK */
    private void tapGesture(final long dur, final boolean lng) {
        Path p = new Path(); p.moveTo(cx, cy);
        boolean sent = false;
        try {
            sent = dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, dur)).build(), new GestureResultCallback() {
                @Override public void onCompleted(GestureDescription g) { Orion.log("cursor: toque OK"); }
                @Override public void onCancelled(GestureDescription g) { Orion.log("cursor: toque cancelado, uso modo TV"); nodeClick(lng); }
            }, null);
        } catch (Exception e) { Orion.log("cursor: " + e.getMessage()); }
        Orion.log("cursor: toque enviado=" + sent + " en " + (int) cx + "," + (int) cy);
        if (!sent) nodeClick(lng);
    }
    private final Runnable dpadCenter = new Runnable() { public void run() { performGlobalAction(20); } };
    private String describe(AccessibilityNodeInfo n) {
        if (n == null) return "null";
        CharSequence t = n.getText(), d = n.getContentDescription();
        return n.getPackageName() + " " + n.getClassName() + " click=" + n.isClickable() + " foc=" + n.isFocusable() + " focused=" + n.isFocused() + " enab=" + n.isEnabled() + " txt=" + (t == null ? "" : t) + " desc=" + (d == null ? "" : d);
    }
    private boolean nodeClick(boolean lng) {
        try {
            AccessibilityNodeInfo n = nodeUnderCursor();
            Orion.log("cursor: debajo -> " + describe(n));
            if (n == null) return false;
            if (!lng) {
                AccessibilityNodeInfo f = n; int g = 0;
                while (f != null && !f.isFocusable() && g++ < 8) f = f.getParent();
                if (f != null && f.isFocusable()) {
                    boolean fo = f.isFocused() || f.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
                    Orion.log("cursor: foco=" + fo + " en " + describe(f));
                    if (fo) { h.removeCallbacks(dpadCenter); h.postDelayed(dpadCenter, 90); return true; }
                }
            }
            boolean ok = false; AccessibilityNodeInfo c = n; int g = 0;
            while (c != null && g++ < 6) {
                if (lng ? c.isLongClickable() : c.isClickable()) { ok = c.performAction(lng ? AccessibilityNodeInfo.ACTION_LONG_CLICK : AccessibilityNodeInfo.ACTION_CLICK); Orion.log("cursor: clic en ancestro " + g + " = " + ok + " " + describe(c)); if (ok) break; }
                c = c.getParent();
            }
            return ok;
        } catch (Exception e) { Orion.log("cursor: " + e.getMessage()); return false; }
    }

    /** acciones del cursor: move, click, long, scroll, show, hide. Devuelve false si el servicio no esta activo. */
    static boolean cursor(final String act, final float dx, final float dy) {
        final OrionAccessService sv = self;
        if (sv == null) return false;
        sv.h.post(new Runnable() { public void run() { sv.doCursor(act, dx, dy); } });
        return true;
    }
    private void doCursor(String act, float dx, float dy) {
        if ("hide".equals(act)) { removeCursor(); return; }
        ensureCursor();
        if ("move".equals(act) || "show".equals(act)) {
            cx = Math.max(0, Math.min(sw - 2, cx + dx)); cy = Math.max(0, Math.min(sh - 2, cy + dy));
            placeCursor(); return;
        }
        placeCursor();
        if ("scroll".equals(act)) {
            // primero por la accion nativa de la lista bajo el cursor; si no, deslizamiento
            try {
                AccessibilityNodeInfo root = getRootInActiveWindow();
                AccessibilityNodeInfo sc = root == null ? null : scrollableAt(root, (int) cx, (int) cy, 0);
                if (sc != null) {
                    boolean fwd = Math.abs(dy) >= Math.abs(dx) ? dy > 0 : dx > 0;
                    if (sc.performAction(fwd ? AccessibilityNodeInfo.ACTION_SCROLL_FORWARD : AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) return;
                }
            } catch (Exception ignored) { }
            Path p = new Path(); p.moveTo(cx, cy);
            p.lineTo(Math.max(1, Math.min(sw - 2, cx - dx)), Math.max(1, Math.min(sh - 2, cy - dy)));
            try { dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, 280)).build(), null, null); } catch (Exception e) { Orion.log("cursor: " + e.getMessage()); }
            return;
        }
        boolean lng = "long".equals(act);
        flashHit();
        tapGesture(lng ? 700 : 70, lng);
        h.removeCallbacks(hoverRun); h.postDelayed(hoverRun, 400);
    }


    private static final String[] SKIP = {"omitir anuncios", "omitir anuncio", "omitir", "saltar anuncio", "saltar anuncios", "saltar", "skip ads", "skip ad", "skip"};
    /** pulsa el boton "Omitir anuncio" que ofrece la propia app; no se salta anuncios que la app no deja omitir */
    static boolean skipAd(boolean strict) {
        OrionAccessService sv = self;
        if (sv == null) return false;
        AccessibilityNodeInfo root = sv.getRootInActiveWindow();
        if (root == null) return false;
        try { return sv.findSkip(root, 0, strict); } finally { root.recycle(); }
    }
    private boolean findSkip(AccessibilityNodeInfo n, int depth, boolean strict) {
        if (n == null || depth > 25) return false;
        CharSequence t = n.getText(), d = n.getContentDescription();
        String x = ((t == null ? "" : t.toString()) + " " + (d == null ? "" : d.toString())).trim().toLowerCase();
        if (!x.isEmpty() && x.length() <= 24 && n.isVisibleToUser()) {
            for (String k : SKIP) if (x.equals(k) || (!strict && x.startsWith(k))) {
                AccessibilityNodeInfo c = n;
                while (c != null && !c.isClickable()) c = c.getParent();
                if (c != null && c.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
            }
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo ch = n.getChild(i);
            if (ch != null) { boolean r = findSkip(ch, depth + 1, strict); ch.recycle(); if (r) return true; }
        }
        return false;
    }

    private static void media(int code) {
        AudioManager am = (AudioManager) Orion.app.getSystemService(Context.AUDIO_SERVICE);
        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
    }

    @Override public void onInterrupt() { }

    // ---------------- eventos ----------------
    /** escucha cambios de contenido solo si el omitir automatico esta prendido (ahorra CPU en una TV de 1 GB) */
    private void applyEvents() {
        try {
            android.accessibilityservice.AccessibilityServiceInfo si = getServiceInfo();
            if (si == null) return;
            int t = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED | (Orion.flag("autoskip", false) ? AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED : 0);
            if (si.eventTypes != t || si.notificationTimeout != 0) { si.eventTypes = t; si.notificationTimeout = 0; setServiceInfo(si); } // sin espera: el inicio de fabrica se tapa apenas aparece
        } catch (Exception ignored) { }
    }

    @Override public void onOrion(String what, Object data) {
        if ("modes".equals(what)) { Telon.espejo(this); h.post(new Runnable() { public void run() { applyEvents(); } }); }
        switch (what) {
            case "pair_code": banner("smartphone", "Vincular celular", "Código: " + data + "   ·   vence en 2 min", 120000); break;
            case "pair_done": banner("circle-check", "Celular vinculado", String.valueOf(data), 4000); break;
            case "notes": if (!Orion.launcherVisible && !Orion.cine) banner("sticky-note", "Nota nueva", "Llegó desde el celular", 4000); break;
            case "modes": case "sleep": applyNight(); if ("sleep".equals(what)) { warned = false; hideSleep(); } break;
        }
    }

    // ---------------- temporizador ----------------
    private void sleepCheck() {
        if (Orion.sleepAt == 0) return;
        long left = Orion.sleepAt - SystemClock.elapsedRealtime();
        if (left <= 0) {
            Orion.sleepAt = 0;
            hideSleep();
            Orion.say("v_chau");
            Orion.log("temporizador: apagando");
            h.postDelayed(new Runnable() { public void run() {
                boolean ok = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
                if (!ok) banner("power", "No pude apagar la TV", "Apagala con el control", 6000);
            }}, 2300);
        } else if (left < 60000) showSleep(left);
    }

    private void showSleep(long left) {
        if (sleepView == null) {
            LinearLayout l = Ui.row(this);
            l.setBackground(Ui.round(0xF0101322, 22, 0x26FFFFFF));
            l.setPadding(Ui.dp(18), Ui.dp(14), Ui.dp(22), Ui.dp(14));
            l.addView(Ui.iconView(this, "moon", Ui.accentText), Ui.lp(Ui.dp(22), Ui.dp(22)));
            l.addView(Ui.space(this, Ui.dp(12), 1));
            LinearLayout c = Ui.col(this);
            TextView t = Ui.line(this, Ui.medium, 15, Ui.TXT, "");
            c.addView(t);
            c.addView(Ui.line(this, Ui.body, 12, Ui.TXT2, "Tocá cualquier botón del control para cancelar"));
            l.addView(c);
            l.setTag(t);
            sleepView = l;
            add(l, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, Ui.dp(40), false);
        }
        ((TextView) sleepView.getTag()).setText("La TV se apaga en " + Math.max(1, left / 1000) + " s");
        h.postDelayed(new Runnable() { public void run() { if (sleepView != null && Orion.sleepAt > 0) showSleep(Orion.sleepAt - SystemClock.elapsedRealtime()); } }, 1000);
    }
    private void hideSleep() { if (sleepView != null) { try { wm.removeView(sleepView); } catch (Exception ignored) { } sleepView = null; } }

    // ---------------- filtro nocturno ----------------
    private void applyNight() {
        int pct = Orion.num("filtro", 0);
        boolean on = Orion.night() && pct > 0;
        if (on && nightView == null) {
            nightView = new View(this);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
            try { wm.addView(nightView, p); } catch (Exception e) { nightView = null; return; }
        }
        if (nightView != null) {
            if (!on) { try { wm.removeView(nightView); } catch (Exception ignored) { } nightView = null; }
            else nightView.setBackgroundColor(Color.argb(Math.round(255 * Math.min(0.6f, pct / 100f)), 26, 12, 0));
        }
    }

    // ---------------- avisos flotantes ----------------
    void banner(String icon, String title, String text, long ms) {
        if (banner != null) { try { wm.removeView(banner); } catch (Exception ignored) { } banner = null; }
        LinearLayout l = Ui.row(this);
        l.setBackground(Ui.round(0xF2101322, 20, 0x26FFFFFF));
        l.setPadding(Ui.dp(16), Ui.dp(12), Ui.dp(20), Ui.dp(12));
        l.addView(Ui.iconView(this, icon, Ui.accentText), Ui.lp(Ui.dp(20), Ui.dp(20)));
        l.addView(Ui.space(this, Ui.dp(12), 1));
        LinearLayout c = Ui.col(this);
        c.addView(Ui.line(this, Ui.medium, 14, Ui.TXT, title));
        c.addView(Ui.line(this, Ui.body, 12, Ui.TXT2, text));
        l.addView(c);
        banner = l;
        add(l, Gravity.TOP | Gravity.END, Ui.dp(28), true);
        l.setAlpha(0f); l.setTranslationY(-Ui.dp(12));
        l.animate().alpha(1f).translationY(0).setDuration(300).start();
        final View me = l;
        h.postDelayed(new Runnable() { public void run() { if (banner == me) { try { wm.removeView(me); } catch (Exception ignored) { } banner = null; } } }, ms);
    }
    static void aviso(final String icon, final String title) { Orion.main.post(new Runnable() { public void run() { if (self != null) self.banner(icon, "Orión", title, 2600); } }); }
    static void notify(String icon, String title, String text) { if (self != null) self.banner(icon, title, text, 4000); }

    private void add(View v, int gravity, int margin, boolean side) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
        p.gravity = gravity;
        p.y = margin;
        if (side) p.x = margin;
        try { wm.addView(v, p); } catch (Exception ignored) { }
    }
}
