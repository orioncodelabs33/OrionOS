package com.orioncodelabs.boot;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;

import java.util.HashMap;
import java.util.Map;

/** Sonidos cortos al moverse por OrionOS (propios, hechos para esta TV). */
final class Sonidos {
    private static SoundPool sp; private static final Map<String, Integer> ids = new HashMap<>(); private static long ult, fuerte; private static int vuelta;
    private static final String[] N = {"mover1", "mover2", "mover3", "seccion", "abrir", "atras", "panel", "borde", "ok"};
    static void init(Context c) {
        if (sp != null) return;
        sp = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        for (String n : N) { int r = c.getResources().getIdentifier("s_" + n, "raw", c.getPackageName()); if (r != 0) ids.put(n, sp.load(c, r, 1)); }
    }
    static void toca(String n) {
        if (sp == null || !Orion.flag("sonidos", true) || Capa.enNegro()) return; long t = SystemClock.uptimeMillis();
        if ("mover".equals(n)) { if (t - ult < 42 || t - fuerte < 170) return; n = "mover" + (vuelta++ % 3 + 1); } else if ("borde".equals(n)) { if (t - ult < 60 || t - fuerte < 200) return; } else if ("ok".equals(n)) { if (t - fuerte < 200) return; } else { if (t - fuerte < 90 && !"abrir".equals(n)) return; fuerte = t; }
        ult = t; Integer id = ids.get(n); if (id == null) return; float v = (Orion.night() ? .35f : .8f) * Math.max(0f, Math.min(1f, Orion.num("sonidos_nivel", 70) / 100f)); sp.play(id, v, v, 1, 0, 1f);
    }
}
