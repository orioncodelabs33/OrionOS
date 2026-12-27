package com.orioncodelabs.boot;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Environment;
import android.os.StatFs;
import android.view.accessibility.AccessibilityNodeInfo;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Limpia los archivos temporales de la TV y la memoria que usa OrionOS. Usa la opcion propia de Android ("Datos almacenados en cache" en
 * Ajustes > Almacenamiento), que borra solo temporales: nunca toca cuentas, sesiones ni datos de las apps.
 */
final class Limpieza {
    private static volatile boolean corre;

    // ---------------- limpieza automatica ----------------
    static final long VIDA = 5 * 60000; private static long pasada = android.os.SystemClock.elapsedRealtime();
    /** cada cinco minutos se va solo lo que dejan los pedidos a Orion: dibujos, charla y voz generada. Lo que se pidio guardar, queda. Hilo principal */
    static void sola() {
        if (!Orion.flag("autolimpia", true)) return; long n = android.os.SystemClock.elapsedRealtime(); Lienzo.vencer(n); Capa.vencer(n); if (n - pasada < VIDA) return; pasada = n; Cerebro.descansar(VIDA);
        new Thread(new Runnable() { public void run() { try { android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND); long t = System.currentTimeMillis() - VIDA; int k = viejos(Voz.carpeta(), t) + viejos(IaReceiver.carpeta(), t); if (Orion.prefs.contains("ia_dibujos_viejos")) Orion.prefs.edit().remove("ia_dibujos_viejos").apply(); if (k > 0) Orion.log("limpieza automática: " + k + (k == 1 ? " archivo temporal" : " archivos temporales")); } catch (Exception ignored) { } } }, "limpieza-sola").start();
    }
    private static int viejos(File d, long t) { int k = 0; File[] l = d == null ? null : d.listFiles(); if (l != null) for (File f : l) if (f.isFile() && f.lastModified() < t && f.delete()) k++; return k; }
    /** no llamar desde el hilo principal. sistema: tambien la cache de las demas apps. Devuelve {disco, ram (MB), sistema, texto} */
    static JSONObject limpiar(boolean sistema) {
        if (corre) return Orion.obj("disco", 0, "ram", 0, "texto", "Ya estoy limpiando."); corre = true;
        try {
            long d0 = libre(), m0 = Sys.mem(Orion.app).optLong("libre"); borrar(Orion.app.getCacheDir()); borrar(Orion.app.getExternalCacheDir()); borrar(IaReceiver.carpeta());
            Orion.main.post(new Runnable() { public void run() { if (!Orion.launcherVisible) Ui.icons.clear(); } });
            boolean ok = sistema && apps(); System.gc(); System.runFinalization(); Cerebro.esperar(900);
            long disco = Math.max(0, libre() - d0) / 1048576, ram = Math.max(0, Sys.mem(Orion.app).optLong("libre") - m0) / 1048576; Orion.log("limpieza: " + disco + " MB de disco, " + ram + " MB de memoria" + (sistema && !ok ? ", la TV no dejó limpiar las otras apps" : ""));
            JSONObject r = Orion.obj("disco", disco, "ram", ram, "sistema", ok, "libre", libre() / 1048576); r.put("texto", frase(r)); return r;
        } catch (Exception e) { Orion.log("limpieza: " + e.getMessage()); return Orion.obj("disco", 0, "ram", 0, "texto", "No pude terminar la limpieza."); } finally { corre = false; }
    }
    static String frase(JSONObject r) {
        long d = r.optLong("disco"), m = r.optLong("ram"); if (r.has("texto") && !r.has("sistema")) return r.optString("texto");
        String s = d > 0 && m > 4 ? "Liberé " + d + " MB de temporales y " + m + " MB de memoria." : d > 0 ? "Liberé " + d + " MB de archivos temporales." : m > 4 ? "Liberé " + m + " MB de memoria. Temporales no había." : "La TV ya estaba limpia."; return r.optBoolean("sistema") ? s : s + " La caché de las otras apps no la pude tocar.";
    }
    private static long libre() { return new StatFs(Environment.getDataDirectory().getPath()).getAvailableBytes(); }
    private static void borrar(File d) { File[] l = d == null ? null : d.listFiles(); if (l != null) for (File f : l) { if (f.isDirectory()) borrar(f); f.delete(); } }

    /** abre Almacenamiento, elige los temporales y confirma. Solo toca esa opcion: si no la encuentra, sale sin hacer nada */
    private static boolean apps() {
        OrionAccessService s = OrionAccessService.self; if (s == null || !Orion.start(s, new Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS))) return false; boolean ok = false;
        try {
            AccessibilityNodeInfo n = null; for (int i = 0; i < 14 && n == null; i++) { Cerebro.esperar(450); n = buscar(s, "(?i).*(?:cach[eé]|cached data).*"); } if (n == null) return false; Cerebro.esperar(700); n = buscar(s, "(?i).*(?:cach[eé]|cached data).*"); if (n == null || !tocar(n)) return false;
            AccessibilityNodeInfo b = null; for (int i = 0; i < 9 && b == null; i++) { Cerebro.esperar(400); if (buscar(s, "(?i).*(?:cach[eé]|cached data).*") != null) b = buscar(s, "(?i)^(?:aceptar|ok|s[ií]|borrar|eliminar|continuar)$"); } ok = b == null || tocar(b); Cerebro.esperar(2600); // en esta TV borra con el primer toque; en otras pide confirmar
        } catch (Exception e) { Orion.log("limpieza de apps: " + e.getMessage()); } finally { for (int i = 0; i < 4 && enAjustes(s); i++) { s.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK); Cerebro.esperar(650); } }
        return ok;
    }
    private static boolean enAjustes(OrionAccessService s) { AccessibilityNodeInfo r = s.getRootInActiveWindow(); return r != null && "com.android.tv.settings".contentEquals(String.valueOf(r.getPackageName())); }
    private static AccessibilityNodeInfo buscar(OrionAccessService s, String patron) {
        AccessibilityNodeInfo r = s.getRootInActiveWindow(); if (r == null || !"com.android.tv.settings".contentEquals(String.valueOf(r.getPackageName()))) return null; List<AccessibilityNodeInfo> l = new ArrayList<>(); l.add(r); Rect q = new Rect();
        for (int i = 0; i < l.size() && i < 500; i++) { AccessibilityNodeInfo n = l.get(i); CharSequence t = n.getText(); if (t != null && t.toString().trim().matches(patron)) { n.getBoundsInScreen(q); if (q.width() > 0 && q.height() > 0) return n; } for (int k = 0; k < n.getChildCount(); k++) { AccessibilityNodeInfo c = n.getChild(k); if (c != null) l.add(c); } } return null;
    }
    private static boolean tocar(AccessibilityNodeInfo n) { for (int i = 0; n != null && i < 7; i++, n = n.getParent()) if (n.isClickable() && n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true; return false; }
}
