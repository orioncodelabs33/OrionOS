package com.orioncodelabs.boot;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;

/**
 * Red de seguridad: si OrionOS se cierra tres veces en tres minutos, deja de ponerse delante por diez minutos y la TV vuelve a su inicio
 * original. Asi un error nunca deja a nadie sin poder usar su televisor.
 */
final class Guardia {
    private static boolean puesta;
    private static SharedPreferences de(Context c) { return c.createDeviceProtectedStorageContext().getSharedPreferences("guardia", Context.MODE_PRIVATE); }
    static void init(final Context c) {
        if (puesta) return; puesta = true; final Thread.UncaughtExceptionHandler antes = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { public void uncaughtException(Thread t, Throwable e) {
            try { long n = System.currentTimeMillis(); StringBuilder b = new StringBuilder(); int k = 1; for (String x : de(c).getString("caidas", "").split(",")) if (!x.isEmpty() && n - Long.parseLong(x) < 180000 && n >= Long.parseLong(x)) { b.append(x).append(','); k++; } SharedPreferences.Editor ed = de(c).edit().putString("caidas", b.append(n).toString()); if (k >= 3) ed.putLong("hasta", n + 600000).putString("caidas", ""); ed.commit();
                try (PrintWriter w = new PrintWriter(new FileWriter(new File(c.getExternalFilesDir(null), "ultimo_error.txt")))) { w.println("OrionOS " + Orion.VERSION + " · " + new java.util.Date() + " · " + t.getName()); e.printStackTrace(w); } } catch (Throwable ignored) { }
            if (antes != null) antes.uncaughtException(t, e);
        } });
    }
    /** OrionOS esta en pausa por seguridad */
    static boolean pausada(Context c) { try { long h = de(c).getLong("hasta", 0), n = System.currentTimeMillis(); return h > n && h - n < 700000; } catch (Exception e) { return false; } }
    static void seguir(Context c) { try { de(c).edit().remove("hasta").remove("caidas").apply(); } catch (Exception ignored) { } }
}
