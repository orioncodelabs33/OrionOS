package com.orioncodelabs.remote;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Looper;
import android.webkit.WebView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Si algo falla queda anotado en este celular, para poder arreglarlo. No se manda a ningun lado: se lee en Ajustes, y solo sale de aca si la
 * persona toca «Copiar». Un hilo de fondo que falla (una foto, un sonido) se corta solo y la app sigue abierta.
 */
final class Falla {
    private static boolean puesta; private static final int TOPE = 9000;

    static synchronized void cuida(Context c0) {
        if (puesta) return; puesta = true; final Context c = c0.getApplicationContext(); final Thread.UncaughtExceptionHandler antes = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { @Override public void uncaughtException(Thread t, Throwable e) {
            boolean principal = t == Looper.getMainLooper().getThread(); try { anota(c, (principal ? "Se cerró la app" : "Falló «" + t.getName() + "»") + "\n" + corta(e)); } catch (Throwable ignored) { }
            if (principal && antes != null) antes.uncaughtException(t, e);
        } });
    }
    private static String corta(Throwable e) {
        StringBuilder b = new StringBuilder(); int v = 0; for (Throwable x = e; x != null && v < 3; x = x.getCause(), v++) { b.append(v > 0 ? "por: " : "").append(x.getClass().getSimpleName()).append(": ").append(String.valueOf(x.getMessage())).append('\n'); StackTraceElement[] s = x.getStackTrace(); for (int i = 0; i < s.length && i < (v == 0 ? 9 : 5); i++) b.append("  ").append(s[i].getClassName().replace("com.orioncodelabs.remote.", "")).append('.').append(s[i].getMethodName()).append(':').append(s[i].getLineNumber()).append('\n'); } return b.toString();
    }
    private static File archivo(Context c) { return new File(c.getFilesDir(), "fallas.txt"); }
    static synchronized void anota(Context c, String t) {
        try { String v = lee(c), n = new SimpleDateFormat("d/M HH:mm:ss", Locale.ROOT).format(new Date()) + ", versión " + MainActivity.VERSION + "\n" + t.trim() + "\n\n" + v; if (n.length() > TOPE) n = n.substring(0, TOPE); try (FileOutputStream o = new FileOutputStream(archivo(c))) { o.write(n.getBytes("UTF-8")); } } catch (Exception ignored) { }
    }
    private static String lee(Context c) { try (FileInputStream i = new FileInputStream(archivo(c))) { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[4096]; int n; while ((n = i.read(b)) > 0) o.write(b, 0, n); return o.toString("UTF-8"); } catch (Exception e) { return ""; } }
    static void borra(Context c) { archivo(c).delete(); }

    /** lo que se ve en Ajustes: el equipo, por que se cerro las ultimas veces y lo anotado */
    static String informe(Context c) {
        StringBuilder b = new StringBuilder("OriónOS Remote ").append(MainActivity.VERSION).append("\n").append(MainActivity.equipo()).append(", Android ").append(Build.VERSION.RELEASE).append('\n');
        try { PackageInfo w = WebView.getCurrentWebViewPackage(); if (w != null) b.append("WebView ").append(w.versionName).append('\n'); } catch (Throwable ignored) { }
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE); try { ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo(); am.getMemoryInfo(m); b.append("Memoria libre: ").append(m.availMem >> 20).append(" de ").append(m.totalMem >> 20).append(" MB").append(m.lowMemory ? ", muy justa" : "").append('\n'); } catch (Exception ignored) { }
        if (Build.VERSION.SDK_INT >= 30) try { b.append(Cierres.lee(am)); } catch (Throwable ignored) { }
        String f = lee(c); return b.append(f.isEmpty() ? "\nNo hay fallas anotadas." : "\n" + f).toString().trim();
    }
    /** Android guarda por que termino cada vez; la app solo puede ver lo suyo */
    private static final class Cierres {
        static String lee(ActivityManager am) {
            StringBuilder b = new StringBuilder(); int n = 0; for (ApplicationExitInfo x : am.getHistoricalProcessExitReasons(null, 0, 8)) { String r = motivo(x.getReason()); if (r == null || n++ >= 5) continue; b.append(new SimpleDateFormat("d/M HH:mm", Locale.ROOT).format(new Date(x.getTimestamp()))).append(": ").append(r); String d = x.getDescription(); if (d != null && !d.isEmpty()) b.append(" (").append(d.length() > 90 ? d.substring(0, 90) : d).append(')'); b.append('\n'); } return n == 0 ? "" : "\nÚltimos cierres\n" + b;
        }
        private static String motivo(int r) { switch (r) { case ApplicationExitInfo.REASON_CRASH: return "un error de la app"; case ApplicationExitInfo.REASON_CRASH_NATIVE: return "un error del sistema gráfico"; case ApplicationExitInfo.REASON_ANR: return "la app no respondía"; case ApplicationExitInfo.REASON_LOW_MEMORY: return "falta de memoria"; case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE: return "demasiado consumo"; case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE: return "no pudo arrancar"; case ApplicationExitInfo.REASON_SIGNALED: return "la cerró el sistema"; default: return null; } }
    }
    private Falla() { }
}
