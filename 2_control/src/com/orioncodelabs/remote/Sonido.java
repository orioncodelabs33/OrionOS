package com.orioncodelabs.remote;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import java.util.HashMap;
import java.util.Map;

/**
 * Los mismos sonidos de siempre, cargados una sola vez. Antes la pagina creaba un reproductor nuevo por cada toque: manteniendo una flecha se
 * juntaban decenas y el celular se quedaba sin aire.
 */
final class Sonido {
    private static final String[] CORTOS = {"tap", "ok", "swoosh", "connect", "error"};
    private final Context c; private SoundPool pileta; private final Map<String, Integer> id = new HashMap<>(); private MediaPlayer voz;

    Sonido(Context c0) {
        c = c0.getApplicationContext(); pileta = new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        for (String n : CORTOS) try (AssetFileDescriptor a = c.getAssets().openFd("web/sfx/" + n + ".mp3")) { id.put(n, pileta.load(a, 1)); } catch (Exception e) { android.util.Log.w("Orion", "sonido " + n + ": " + e); }
    }
    synchronized void toca(String n, float v) {
        v = Math.max(0, Math.min(1, v)); Integer i = id.get(n); if (i != null) { if (pileta != null) pileta.play(i, v, v, 1, 0, 1); return; } if (n == null || !n.matches("v_[a-z0-9]{2,20}")) return;
        callar(); try (AssetFileDescriptor a = c.getAssets().openFd("web/sfx/" + n + ".mp3")) {
            final MediaPlayer p = new MediaPlayer(); voz = p; p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()); p.setDataSource(a.getFileDescriptor(), a.getStartOffset(), a.getLength()); p.setVolume(v, v);
            p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { suelta(x); } }); p.setOnErrorListener(new MediaPlayer.OnErrorListener() { public boolean onError(MediaPlayer x, int w, int e) { suelta(x); return true; } }); p.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { public void onPrepared(MediaPlayer x) { synchronized (Sonido.this) { if (voz == x) x.start(); } } }); p.prepareAsync();
        } catch (Exception e) { voz = null; }
    }
    private synchronized void suelta(MediaPlayer x) { if (voz == x) voz = null; try { x.release(); } catch (Exception ignored) { } }
    synchronized void callar() { MediaPlayer p = voz; voz = null; if (p != null) try { p.release(); } catch (Exception ignored) { } }
    synchronized void fin() { callar(); if (pileta != null) pileta.release(); pileta = null; id.clear(); }
}
