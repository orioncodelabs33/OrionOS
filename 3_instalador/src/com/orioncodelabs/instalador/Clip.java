package com.orioncodelabs.instalador;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.SurfaceTexture;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.view.Surface;
import android.view.TextureView;
import android.widget.FrameLayout;

/** Las animaciones de la guia, con la voz de Orion. Van debajo de la pantalla web, que pone los botones encima. */
final class Clip implements TextureView.SurfaceTextureListener {
    interface Oyente { void clip(String nombre, int ms, int dura, String que); void voz(String nombre, String que, int ms); }
    final TextureView v; private final Context c; private final Oyente o; private final Handler h = new Handler(Looper.getMainLooper()); private final AudioManager am; private AudioFocusRequest foco; private MediaPlayer mp, vz; private Surface s; private String pide = "", tiene = "", habla = ""; private boolean listo, quiere, suena = true, fuera = true; private int pend = -1;
    Clip(Context c, Oyente o) { this.c = c; this.o = o; am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); v = new TextureView(c); v.setOpaque(false); v.setAlpha(0); v.setSurfaceTextureListener(this); }

    void lugar(int x, int y, int w, int a) { FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) v.getLayoutParams(); if (p.leftMargin == x && p.topMargin == y && p.width == w && p.height == a) return; p.leftMargin = x; p.topMargin = y; p.width = w; p.height = a; v.setLayoutParams(p); }
    void pone(String n) { calla(); fuera = false; quiere = true; pide = n; pend = -1; if (n.equals(tiene) && listo && mp != null) { mp.seekTo(0); arranca(); v.animate().alpha(1).setDuration(200); return; } arma(); }
    private void arma() {
        if (s == null || pide.isEmpty()) return; suelta(); final String n = pide; tiene = n; v.setAlpha(0); final MediaPlayer m = new MediaPlayer(); mp = m;
        try { AssetFileDescriptor a = c.getAssets().openFd("guia/" + n + ".mp4"); m.setDataSource(a.getFileDescriptor(), a.getStartOffset(), a.getLength()); a.close(); m.setAudioAttributes(atr()); m.setSurface(s); m.setVolume(suena ? 1 : 0, suena ? 1 : 0);
            m.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { public void onPrepared(MediaPlayer x) { if (mp != m) return; listo = true; if (pend >= 0) { int q = pend; pend = -1; try { m.seekTo(q, MediaPlayer.SEEK_CLOSEST); } catch (Exception e) {} } if (quiere) arranca(); } });
            m.setOnInfoListener(new MediaPlayer.OnInfoListener() { public boolean onInfo(MediaPlayer x, int q, int e) { if (q == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START && mp == m && !fuera) v.animate().alpha(1).setDuration(260); return false; } });
            m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { if (mp != m) return; h.removeCallbacks(late); o.clip(n, m.getDuration(), m.getDuration(), "fin"); suelta1(); } });
            m.setOnErrorListener(new MediaPlayer.OnErrorListener() { public boolean onError(MediaPlayer x, int q, int e) { if (mp == m) { o.clip(n, 0, 0, "falla"); suelta(); } return true; } }); m.prepareAsync();
        } catch (Exception e) { o.clip(n, 0, 0, "falla"); suelta(); }
    }
    private static AudioAttributes atr() { return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build(); }
    private void pideFoco() { if (!suena || foco != null) return; foco = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(atr()).build(); am.requestAudioFocus(foco); }
    private void suelta1() { if (foco != null) { am.abandonAudioFocusRequest(foco); foco = null; } }
    private void arranca() { pideFoco(); mp.start(); h.removeCallbacks(late); h.post(late); }
    private final Runnable late = new Runnable() { public void run() { if (mp != null && listo) try { if (mp.isPlaying()) { o.clip(tiene, mp.getCurrentPosition(), mp.getDuration(), "va"); h.postDelayed(this, 200); } } catch (Exception e) {} } };
    void pausa() { quiere = false; if (mp != null && listo) try { if (mp.isPlaying()) { mp.pause(); o.clip(tiene, mp.getCurrentPosition(), mp.getDuration(), "pausa"); } } catch (Exception e) {} if (vz != null) try { vz.pause(); } catch (Exception e) {} suelta1(); }
    void sigue() { quiere = true; if (mp != null && listo && !fuera) try { arranca(); } catch (Exception e) {} else if (vz != null) try { pideFoco(); vz.start(); } catch (Exception e) {} }
    /** salta a un momento; si el video todavia se esta abriendo, salta apenas pueda */
    void ve(int ms) { if (mp != null && listo) try { mp.seekTo(ms, MediaPlayer.SEEK_CLOSEST); if (quiere && !mp.isPlaying()) arranca(); } catch (Exception e) {} else pend = ms; }
    boolean anda() { try { return mp != null && listo && mp.isPlaying() || vz != null && vz.isPlaying(); } catch (Exception e) { return false; } }
    void saca() { fuera = true; quiere = false; pide = ""; h.removeCallbacks(late); suelta1(); v.animate().alpha(0).setDuration(220).withEndAction(new Runnable() { public void run() { if (fuera) suelta(); } }); if (mp != null && listo) try { mp.pause(); } catch (Exception e) {} }
    void sonido(boolean si) { suena = si; float q = si ? 1 : 0; if (mp != null) try { mp.setVolume(q, q); } catch (Exception e) {} if (vz != null) try { vz.setVolume(q, q); } catch (Exception e) {} if (!si) suelta1(); }
    private void suelta() { h.removeCallbacks(late); listo = false; tiene = ""; if (mp != null) try { mp.release(); } catch (Exception e) {} mp = null; }

    /** solo voz, para las pantallas que se dibujan solas */
    void di(final String n) {
        calla(); final MediaPlayer m = new MediaPlayer(); vz = m; habla = n; try { AssetFileDescriptor a = c.getAssets().openFd("voz/" + n + ".mp3"); m.setDataSource(a.getFileDescriptor(), a.getStartOffset(), a.getLength()); a.close(); m.setAudioAttributes(atr()); m.setVolume(suena ? 1 : 0, suena ? 1 : 0);
            m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { if (vz == m) { h.removeCallbacks(lv); suelta1(); o.voz(n, "fin", m.getDuration()); } } });
            m.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { public void onPrepared(MediaPlayer x) { if (vz == m) { pideFoco(); m.start(); h.post(lv); } } }); m.prepareAsync(); } catch (Exception e) { vz = null; o.voz(n, "falla", 0); }
    }
    private final Runnable lv = new Runnable() { public void run() { if (vz != null) try { if (vz.isPlaying()) o.voz(habla, "va", vz.getCurrentPosition()); h.postDelayed(this, 100); } catch (Exception e) {} } };
    void calla() { h.removeCallbacks(lv); if (vz != null) try { vz.release(); } catch (Exception e) {} vz = null; if (mp == null) suelta1(); }
    void cierra() { calla(); suelta(); suelta1(); }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture t, int w, int a) { s = new Surface(t); arma(); }
    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture t, int w, int a) {}
    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture t) { suelta(); if (s != null) s.release(); s = null; return true; }
    @Override public void onSurfaceTextureUpdated(SurfaceTexture t) {}
}
