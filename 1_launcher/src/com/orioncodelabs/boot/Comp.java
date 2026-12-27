package com.orioncodelabs.boot;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.view.View;

import java.io.File;

/** Lo que cambia entre versiones de Android, en un solo lugar: el mismo OrionOS anda de Android 7.1 en adelante. */
final class Comp {
    static final int V = Build.VERSION.SDK_INT;
    /** ventana sobre otras apps: antes de Android 8 tenia otro nombre */
    static final int ENCIMA = V >= 26 ? android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : android.view.WindowManager.LayoutParams.TYPE_PHONE;
    static void sinRealce(View v) { if (V >= 26) v.setDefaultFocusHighlightEnabled(false); }
    /** copia en la memoria grafica: se dibuja mas rapido. En Android 7 no existe y se usa la comun */
    static Bitmap enGpu(Bitmap b) { return V >= 26 ? b.copy(Bitmap.Config.HARDWARE, false) : null; }
    static boolean esGpu(Bitmap b) { return V >= 26 && b.getConfig() == Bitmap.Config.HARDWARE; }
    static void sombra(View v, int directa, int ambiente) { if (V >= 28) { v.setOutlineSpotShadowColor(directa); v.setOutlineAmbientShadowColor(ambiente); } }
    static void salta(MediaPlayer m, long ms) { if (V >= 26) m.seekTo(ms, MediaPlayer.SEEK_CLOSEST); else m.seekTo((int) ms); }

    static void pideFoco(AudioManager am) { if (V >= 26) Foco26.pide(am); else am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK); }
    static void sueltaFoco(AudioManager am) { if (V >= 26) Foco26.suelta(am); else am.abandonAudioFocus(null); }
    private static final class Foco26 {
        private static AudioFocusRequest foco;
        static void pide(AudioManager am) { if (foco == null) foco = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).build(); am.requestAudioFocus(foco); }
        static void suelta(AudioManager am) { if (foco != null) am.abandonAudioFocusRequest(foco); }
    }

    /** una imagen propia como fondo, achicada al ancho de la pantalla. Las que se mueven, se mueven desde Android 9 */
    static Drawable imagen(File f, int ancho, android.content.res.Resources r) throws Exception {
        if (V >= 28) return Imagen28.abre(f, ancho); BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true; BitmapFactory.decodeFile(f.getPath(), o); if (o.outWidth <= 0) throw new java.io.IOException("no es una imagen"); int k = 1; while (o.outWidth / (k * 2) >= ancho) k *= 2; o.inJustDecodeBounds = false; o.inSampleSize = k; return new BitmapDrawable(r, BitmapFactory.decodeFile(f.getPath(), o));
    }
    static void mueve(Drawable d, boolean si) { if (V >= 28) Imagen28.mueve(d, si); }
    private static final class Imagen28 {
        static Drawable abre(File f, final int maxW) throws Exception { return ImageDecoder.decodeDrawable(ImageDecoder.createSource(f), new ImageDecoder.OnHeaderDecodedListener() { public void onHeaderDecoded(ImageDecoder dec, ImageDecoder.ImageInfo info, ImageDecoder.Source src) { int w = info.getSize().getWidth(), hh = info.getSize().getHeight(); if (w > maxW) dec.setTargetSize(maxW, Math.max(1, hh * maxW / w)); } }); }
        static void mueve(Drawable d, boolean si) { if (d instanceof AnimatedImageDrawable) { if (si) ((AnimatedImageDrawable) d).start(); else ((AnimatedImageDrawable) d).stop(); } }
    }
}
