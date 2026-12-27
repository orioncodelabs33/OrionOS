package com.orioncodelabs.boot;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.hardware.HardwareBuffer;
import android.view.Display;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

import com.orioncodelabs.ia.Dicc;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Los ojos y las manos de Orion: lee los botones y textos que la app muestra (solo cuando se le pide una orden que lo necesita)
 * y puede elegir uno. Si la app no expone sus textos, saca una captura y se la muestra a Gemini.
 */
final class Ojos {
    static final class Cosa { AccessibilityNodeInfo n; String txt; boolean boton, campo, foco, marcado; Rect r = new Rect(); }
    static List<Cosa> vista = new ArrayList<>();

    static List<Cosa> leer() {
        List<Cosa> l = new ArrayList<>(); OrionAccessService s = OrionAccessService.self; if (s == null) return l;
        try {
            List<AccessibilityWindowInfo> ws = s.getWindows(); boolean algo = false;
            if (ws != null) for (AccessibilityWindowInfo w : ws) { if (w.getType() == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue; AccessibilityNodeInfo r = w.getRoot(); if (r != null) { algo = true; bajar(r, l, 0); } }
            if (!algo) bajar(s.getRootInActiveWindow(), l, 0);
        } catch (Exception e) { Orion.log("ojos: " + e.getMessage()); }
        vista = l; return l;
    }
    private static void bajar(AccessibilityNodeInfo n, List<Cosa> l, int prof) {
        if (n == null || prof > 40 || l.size() >= 90 || !n.isVisibleToUser()) return;
        boolean toca = n.isEnabled() && (n.isClickable() || n.isFocusable() && n.isEditable() || n.isFocusable() && n.getChildCount() == 0 || n.isFocusable() && !n.isScrollable() && prof > 2);
        String t = n.isEditable() ? "campo de texto" + (n.getText() != null && n.getText().length() > 0 ? " con \"" + corto(n.getText().toString(), 40) + "\"" : Comp.V >= 26 && n.getHintText() != null ? " (" + n.getHintText() + ")" : "") : propio(n);
        if (toca && t.isEmpty()) { StringBuilder b = new StringBuilder(); juntar(n, b, 0); t = b.toString().trim(); }
        Rect r = new Rect(); n.getBoundsInScreen(r); boolean gigante = (long) r.width() * r.height() > 1280L * 720 * 6 / 10 && !n.isEditable();
        if (toca && !t.isEmpty() && !gigante) { Cosa c = new Cosa(); c.n = n; c.txt = corto(t, 70); c.boton = !n.isEditable(); c.campo = n.isEditable(); c.foco = n.isFocused(); c.marcado = n.isSelected() || n.isChecked(); c.r = r; if (nueva(l, c)) l.add(c); return; }
        if (!toca && !propio(n).isEmpty() && n.getChildCount() == 0) { Cosa c = new Cosa(); c.n = n; c.txt = corto(propio(n), 90); c.r = r; if (nueva(l, c)) l.add(c); }
        for (int i = 0; i < n.getChildCount(); i++) bajar(n.getChild(i), l, prof + 1);
    }
    private static boolean nueva(List<Cosa> l, Cosa c) { for (Cosa x : l) if (x.txt.equals(c.txt) && x.boton == c.boton && (x.r.equals(c.r) || !c.boton && !c.campo)) return false; return true; }
    private static String propio(AccessibilityNodeInfo n) { CharSequence t = n.getText(); if (t == null || t.toString().trim().isEmpty()) t = n.getContentDescription(); return t == null ? "" : t.toString().replaceAll("\\s+", " ").trim(); }
    private static void juntar(AccessibilityNodeInfo n, StringBuilder b, int p) { if (n == null || p > 6 || b.length() > 70) return; for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo c = n.getChild(i); if (c == null || !c.isVisibleToUser()) continue; String t = propio(c); if (!t.isEmpty() && b.indexOf(t) < 0) b.append(b.length() > 0 ? " · " : "").append(t); juntar(c, b, p + 1); } }
    static String corto(String s, int n) { return s.length() > n ? s.substring(0, n) + "…" : s; }

    private static int botones(List<Cosa> l) { int b = 0; for (Cosa c : l) if (c.boton || c.campo) b++; return b; }
    /** anuncio a pantalla completa al abrir: la barra con el nombre de la app es su propio boton de "continuar a la app" */
    private static Cosa continuar(List<Cosa> l) { boolean ad = false; Cosa b = null; int n = 0; String app = Dicc.norm(Cerebro.nombreApp(Orion.fgPkg)); for (Cosa c : l) { String t = Dicc.norm(c.txt); if (t.matches("advertisement|anuncio|publicidad|ad")) ad = true; if (c.boton) { n++; if (t.equals(app) || t.matches("continuar a (?:la )?app.*|continue to app.*")) b = c; } } return ad && n <= 4 ? b : null; }
    /** entra al buscador de la app abierta (tocando la lupa si hace falta) y escribe; espera a que la app cargue. null = no encontro el buscador */
    static boolean buscar(String q, long max) {
        long fin = android.os.SystemClock.uptimeMillis() + max; int toques = 0;
        while (android.os.SystemClock.uptimeMillis() < fin && !Cerebro.cortada()) {
            List<Cosa> l = leer(); Cosa sigue = continuar(l); if (sigue != null) { Orion.log("buscador: cierro el anuncio de entrada"); clic(OrionAccessService.self, sigue.n); Cerebro.esperar(1800); continue; }
            Cosa campo = null, lupa = null; for (Cosa c : l) { if (c.campo && campo == null) campo = c; String t = Dicc.norm(c.txt); if (c.boton && lupa == null && t.matches("(?:icono (?:de )?)?(?:buscar|busqueda|buscador|search|lupa)(?: .{0,12})?")) lupa = c; }
            if (campo != null) { Cerebro.esperar(300); if (OrionAccessService.typeText(q, true)) return true; }
            else if (lupa != null && toques < 4) { toques++; Orion.log("buscador: toco \"" + lupa.txt + "\""); clic(OrionAccessService.self, lupa.n); Cerebro.esperar(1600); continue; }
            Cerebro.esperar(900);
        }
        return false;
    }

    /** lista numerada para la IA */
    static String describir() {
        List<Cosa> l = leer(); int b = botones(l); for (int i = 0; i < 9 && b < 2; i++) { Cerebro.esperar(900); l = leer(); b = botones(l); } // si la app todavia esta cargando, la espera
        StringBuilder s = new StringBuilder("App: " + Cerebro.nombreApp(Orion.fgPkg) + ". "); if (l.isEmpty() || b == 0 && l.size() < 3) return s + "Esta app no deja leer sus botones: usá pantalla.mirar para verla y tecla para moverte.";
        s.append("Elementos (número, tipo, texto):\n"); int k = 0; for (int i = 0; i < l.size() && s.length() < 2600; i++) { Cosa c = l.get(i); if (!c.boton && !c.campo && k++ > 24) continue; s.append(i + 1).append(c.campo ? " [campo] " : c.boton ? " [botón] " : " [texto] ").append(c.txt).append(c.foco ? " (con foco)" : "").append(c.marcado ? " (elegido)" : "").append('\n'); }
        if (continuar(l) != null) s.append("Es un anuncio de entrada: tocá el botón con el nombre de la app para pasar.\n");
        return s.toString();
    }

    /** elige por numero de la ultima lista o por texto parecido */
    static String tocar(int num, String texto) {
        OrionAccessService s = OrionAccessService.self; if (s == null) return null; Cosa m = null;
        if (num > 0 && num <= vista.size() && (texto == null || texto.isEmpty() || Cerebro.parecido(vista.get(num - 1).txt, texto))) m = vista.get(num - 1);
        if (m == null && texto != null && !texto.isEmpty()) { int pt = 0; String q = Dicc.norm(texto); for (Cosa c : leer()) { String t = Dicc.norm(c.txt); int p = t.equals(q) ? 100 : t.startsWith(q) ? 80 : t.contains(q) ? 60 : q.contains(t) && t.length() > 3 ? 40 : comunes(t, q); if (!c.boton && !c.campo) p -= 15; if (p > pt) { pt = p; m = c; } } if (pt < 30) m = null; }
        if (m == null) return null;
        return clic(s, m.n) ? m.txt : null;
    }
    private static int comunes(String a, String b) { int n = 0, t = 0; for (String w : b.split(" ")) if (w.length() > 2) { t++; if ((" " + a + " ").contains(" " + w + " ")) n++; } return t == 0 ? 0 : n * 55 / t; }
    private static boolean clic(final OrionAccessService s, AccessibilityNodeInfo n) {
        try {
            n.refresh(); AccessibilityNodeInfo c = n; int g = 0;
            // en TV lo mas fiel es enfocar y pulsar OK; si no se puede, clic directo
            AccessibilityNodeInfo f = n; while (f != null && !f.isFocusable() && g++ < 8) f = f.getParent();
            if (f != null && f.isFocusable() && (f.isFocused() || f.performAction(AccessibilityNodeInfo.ACTION_FOCUS))) { Cerebro.esperar(160); f.refresh(); if (f.isFocused()) { s.performGlobalAction(20); return true; } }
            g = 0; while (c != null && g++ < 7) { if (c.isClickable() && c.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true; c = c.getParent(); }
        } catch (Exception e) { Orion.log("ojos tocar: " + e.getMessage()); }
        return false;
    }
    static boolean desplazar(String dir) {
        boolean ade = !dir.startsWith("arr") && !dir.startsWith("izq"); AccessibilityNodeInfo m = null; long area = 0; OrionAccessService s = OrionAccessService.self; if (s == null) return false;
        try { List<AccessibilityNodeInfo> cola = new ArrayList<>(); cola.add(s.getRootInActiveWindow()); for (int i = 0; i < cola.size() && i < 600; i++) { AccessibilityNodeInfo n = cola.get(i); if (n == null) continue; if (n.isScrollable() && n.isVisibleToUser()) { Rect r = new Rect(); n.getBoundsInScreen(r); long a = (long) r.width() * r.height(); if (a > area) { area = a; m = n; } } for (int k = 0; k < n.getChildCount(); k++) cola.add(n.getChild(k)); } } catch (Exception ignored) { }
        return m != null && m.performAction(ade ? AccessibilityNodeInfo.ACTION_SCROLL_FORWARD : AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
    }

    private static long ultCaptura;
    /**
     * Captura de la pantalla tal cual; null si Android no la permite. Android rechaza dos capturas muy seguidas (un tercio de segundo; un segundo
     * en versiones viejas): se espera lo justo y se reintenta. Sin eso Orion se quedaba ciego y no veia la lista de YouTube.
     */
    static synchronized Bitmap captura() {
        for (int i = 0; i < 4; i++) { long f = 380 - (android.os.SystemClock.uptimeMillis() - ultCaptura); if (f > 0) Cerebro.esperar(f); int[] mal = {0}; Bitmap b = una(mal); ultCaptura = android.os.SystemClock.uptimeMillis(); if (b != null || mal[0] != AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT) return b; } return null;
    }
    private static Bitmap una(final int[] mal) {
        final OrionAccessService s = OrionAccessService.self; if (s == null || android.os.Build.VERSION.SDK_INT < 30) return null; final Bitmap[] r = {null}; final CountDownLatch l = new CountDownLatch(1);
        try { s.takeScreenshot(Display.DEFAULT_DISPLAY, s.getMainExecutor(), new AccessibilityService.TakeScreenshotCallback() {
            public void onSuccess(AccessibilityService.ScreenshotResult x) { try { HardwareBuffer b = x.getHardwareBuffer(); r[0] = Bitmap.wrapHardwareBuffer(b, x.getColorSpace()).copy(Bitmap.Config.ARGB_8888, false); b.close(); } catch (Exception e) { Orion.log("captura: " + e.getMessage()); } l.countDown(); }
            public void onFailure(int e) { mal[0] = e; l.countDown(); } }); l.await(3, TimeUnit.SECONDS); } catch (Exception e) { Orion.log("captura: " + e.getMessage()); } return r[0];
    }
    /** captura de la pantalla en JPEG chico; null si Android no la permite (contenido protegido) */
    static synchronized byte[] foto() {
        long f = 380 - (android.os.SystemClock.uptimeMillis() - ultCaptura); if (f > 0) Cerebro.esperar(f); ultCaptura = android.os.SystemClock.uptimeMillis();
        final OrionAccessService s = OrionAccessService.self; if (s == null || android.os.Build.VERSION.SDK_INT < 30) return null; final byte[][] r = {null}; final CountDownLatch l = new CountDownLatch(1);
        try {
            s.takeScreenshot(Display.DEFAULT_DISPLAY, s.getMainExecutor(), new AccessibilityService.TakeScreenshotCallback() {
                public void onSuccess(AccessibilityService.ScreenshotResult x) { try { HardwareBuffer b = x.getHardwareBuffer(); Bitmap m = Bitmap.wrapHardwareBuffer(b, x.getColorSpace()).copy(Bitmap.Config.ARGB_8888, false); b.close(); Bitmap c = Bitmap.createScaledBitmap(m, 960, 960 * m.getHeight() / m.getWidth(), true); ByteArrayOutputStream o = new ByteArrayOutputStream(); c.compress(Bitmap.CompressFormat.JPEG, 78, o); r[0] = o.toByteArray(); } catch (Exception e) { Orion.log("foto: " + e.getMessage()); } l.countDown(); }
                public void onFailure(int e) { Orion.log("foto: error " + e); l.countDown(); }
            });
            l.await(4, TimeUnit.SECONDS);
        } catch (Exception e) { Orion.log("foto: " + e.getMessage()); }
        return r[0];
    }
}
