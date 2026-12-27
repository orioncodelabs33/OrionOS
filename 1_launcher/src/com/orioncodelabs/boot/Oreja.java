package com.orioncodelabs.boot;

import android.content.Context;
import android.media.AudioManager;
import android.os.SystemClock;

/** Mientras la persona le habla al celular, la TV baja el volumen: asi se la escucha bien aunque haya musica. Despues vuelve a donde estaba. */
final class Oreja {
    private static int antes = -1, puse = -1; private static long desde;
    private static AudioManager am() { return (AudioManager) Orion.app.getSystemService(Context.AUDIO_SERVICE); }
    private static final Runnable fin = new Runnable() { public void run() { suelta(); } };
    static synchronized void escucha() {
        if (!Orion.flag("oreja", true)) return; Orion.main.removeCallbacks(fin); Orion.main.postDelayed(fin, 20000); if (antes >= 0) return;
        try { AudioManager a = am(); if (!Media.playing && !a.isMusicActive()) return; int v = a.getStreamVolume(AudioManager.STREAM_MUSIC), min = Math.max(1, Math.round(v * .28f)); if (v <= 2 || min >= v) return; a.setStreamVolume(AudioManager.STREAM_MUSIC, min, 0); antes = v; puse = min; desde = SystemClock.uptimeMillis(); } catch (Exception e) { antes = -1; }
    }
    /** vuelve al volumen de antes, salvo que alguien lo haya cambiado mientras tanto */
    static synchronized void suelta() { Orion.main.removeCallbacks(fin); if (antes < 0) return; int v = antes, p = puse; antes = -1; try { AudioManager a = am(); if (Math.abs(a.getStreamVolume(AudioManager.STREAM_MUSIC) - p) <= 0) a.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0); } catch (Exception ignored) { } }
}
