package com.orioncodelabs.boot;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaPlayer;
import android.media.MediaTimestamp;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.nio.ByteBuffer;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Reproduce una animacion propia pareja aunque la TV este ocupada prendiendose. El reproductor de Android comparte turno con todo lo demas y
 * perdia uno de cada tres cuadros; aca el video se lee con seis segundos de ventaja, se decodifica en un hilo con prioridad de pantalla y cada
 * cuadro sale con su hora exacta, siguiendo al sonido.
 */
final class Cine extends SurfaceView implements SurfaceHolder.Callback {
    interface Aviso { void termino(boolean bien); }
    private static final class Trozo { final byte[] d; final long t; Trozo(byte[] d, long t) { this.d = d; this.t = t; } }
    private final int res; private final long desde; private final float vol; private final Aviso av; private final Handler h = new Handler(Looper.getMainLooper());
    private volatile boolean vivo, listo; private Thread hv; private volatile MediaPlayer au; private final CountDownLatch oye = new CountDownLatch(1);
    volatile int vistos, perdidos, puestos; private volatile long puesto, hueco; private long marca = -1; private Runnable enMarca;

    /** desde: en que milisegundo empieza. vol: 0 = sin sonido */
    Cine(Context c, int res, long desde, float vol, Aviso av) { super(c); this.res = res; this.desde = desde; this.vol = vol; this.av = av; getHolder().addCallback(this); setFocusable(false); }
    /** hace algo cuando el video llega a ese milisegundo */
    Cine cuando(long ms, Runnable r) { marca = ms; enMarca = r; return this; }

    // ---------------- sonido entero en memoria ----------------
    private int wav; private volatile Son son;
    /** usa este sonido, que ya viene sin comprimir, en vez del que trae el video */
    Cine con(int wav) { this.wav = wav; return this; }
    /**
     * El sonido entero en la memoria y con dos segundos ya entregados a la placa: aunque la TV este cargando todo a la vez, como pasa al
     * prender, no se corta, y el video, que lo sigue, tampoco. 48 kHz, estereo, 16 bits.
     */
    private static final class Son {
        private static final int MS = 192; private final android.media.AudioTrack t; private final byte[] d; private int p; private final int fin; private final long desde; private volatile boolean vivo = true; private final android.media.AudioTimestamp ts = new android.media.AudioTimestamp();
        Son(Context c, int res, long desde, float vol) throws Exception {
            this.desde = desde; try (java.io.InputStream i = c.getResources().openRawResource(res)) { byte[] b = new byte[Math.max(4096, i.available())]; int n = 0, k; while ((k = i.read(b, n, b.length - n)) > 0) { n += k; if (n == b.length) { int q = i.read(); if (q < 0) break; b = java.util.Arrays.copyOf(b, b.length * 2); b[n++] = (byte) q; } } d = b; fin = n - n % 4; }
            int o = 44; for (int i = 12; i + 8 < 4096; ) { int l = (d[i + 4] & 255) | (d[i + 5] & 255) << 8 | (d[i + 6] & 255) << 16 | d[i + 7] << 24; if (d[i] == 'd' && d[i + 1] == 'a' && d[i + 2] == 't' && d[i + 3] == 'a') { o = i + 8; break; } i += 8 + Math.max(0, l); }
            p = (int) Math.min(fin, o + desde * MS); android.media.AudioTrack a = null; for (int ms : new int[]{2200, 1100, 500}) try { a = new android.media.AudioTrack.Builder().setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_MOVIE).build()).setAudioFormat(new android.media.AudioFormat.Builder().setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT).setSampleRate(48000).setChannelMask(android.media.AudioFormat.CHANNEL_OUT_STEREO).build()).setBufferSizeInBytes(ms * MS).setTransferMode(android.media.AudioTrack.MODE_STREAM).build(); if (a.getState() == android.media.AudioTrack.STATE_INITIALIZED) break; a.release(); a = null; } catch (Exception e) { a = null; }
            if (a == null) throw new Exception("sin salida de sonido"); t = a; t.setVolume(vol); llena(android.media.AudioTrack.WRITE_NON_BLOCKING, 2300 * MS);
        }
        private boolean llena(int modo, int max) { int n = t.write(d, p, Math.min(max, fin - p), modo); if (n <= 0) return false; p += n; return true; }
        void arranca() { t.play(); new Thread(new Runnable() { public void run() { try { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO); while (vivo && p < fin && llena(android.media.AudioTrack.WRITE_BLOCKING, 100 * MS)) { } } catch (Exception ignored) { } } }, "cine-son").start(); }
        /** hora del reloj en la que habria sonado el principio del video; 0 si todavia no se sabe */
        long cero() { try { return t.getTimestamp(ts) && ts.framePosition > 0 ? ts.nanoTime - ts.framePosition * 1000000000L / 48000 - desde * 1000000L : 0; } catch (Exception e) { return 0; } }
        int cortes() { try { return t.getUnderrunCount(); } catch (Exception e) { return -1; } }
        void corta() { vivo = false; try { t.pause(); t.flush(); } catch (Exception ignored) { } try { t.release(); } catch (Exception ignored) { } }
    }

    // ---------------- arrancar justo cuando se ve ----------------
    private volatile boolean espera, aLaVista, sabe, ciega;
    /** deja el primer cuadro y el sonido listos, y no arranca hasta que lo sueltan */
    Cine espera() { espera = true; return this; }
    /** lo mismo, sin preguntarle a Android si ya se ve: quien la abre decide cuando soltarla */
    Cine esperaSola() { ciega = true; return espera(); }
    void suelta() { espera = false; }
    /** Android avisa cuando el video queda a la vista (nada lo tapa) */
    boolean sabe() { return sabe; }
    boolean seVe() { return aLaVista; }
    @android.annotation.TargetApi(34) private static final class Vista {
        /** un cuadradito del color del primer cuadro, pegado al video: el sistema avisa cuando aparece de verdad en la pantalla */
        static boolean mirar(final Cine c) {
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(16, 16, android.graphics.Bitmap.Config.ARGB_8888); b.eraseColor(0xFF04050A); android.hardware.HardwareBuffer q = b.copy(android.graphics.Bitmap.Config.HARDWARE, false).getHardwareBuffer();
            final android.view.SurfaceControl s = new android.view.SurfaceControl.Builder().setName("orion-vista").setBufferSize(16, 16).setOpaque(true).build(); android.view.SurfaceControl.Transaction t = new android.view.SurfaceControl.Transaction(); t.reparent(s, c.getSurfaceControl()).setLayer(s, 1000).setBuffer(s, q).setVisibility(s, true);
            t.setTrustedPresentationCallback(s, new android.view.SurfaceControl.TrustedPresentationThresholds(.9f, .85f, 30), c.getContext().getMainExecutor(), new java.util.function.Consumer<Boolean>() { public void accept(Boolean si) { if (!si || c.aLaVista) return; c.aLaVista = true; new android.view.SurfaceControl.Transaction().reparent(s, null).apply(); s.release(); } });
            t.apply(); return true;
        }
    }

    @Override public void surfaceCreated(SurfaceHolder s) { if (hv != null || listo) return; vivo = true; if (espera && !ciega && android.os.Build.VERSION.SDK_INT >= 34) try { sabe = Vista.mirar(this); } catch (Throwable e) { Orion.log("vista: " + e); } if (vol > 0) new Thread(new Runnable() { public void run() { prepara(); } }, "cine-voz").start(); else oye.countDown(); hv = new Thread(new Runnable() { public void run() { corre(getHolder().getSurface()); } }, "cine"); hv.start(); }
    @Override public void surfaceChanged(SurfaceHolder s, int f, int w, int hh) { }
    @Override public void surfaceDestroyed(SurfaceHolder s) { cortar(); Thread t = hv; if (t != null && t != Thread.currentThread()) try { t.join(900); } catch (Exception ignored) { } }
    /** termina ya; no avisa */
    void cortar() { listo = true; vivo = false; soltar(); }
    private void soltar() { final MediaPlayer m = au; au = null; if (m != null) try { m.release(); } catch (Exception ignored) { } final Son q = son; son = null; if (q != null) q.corta(); }
    private void fin(final boolean bien) { if (listo) return; listo = true; vivo = false; final Son so = son; Orion.log("cine: " + vistos + " cuadros en " + (System.nanoTime() - t0) / 100000000 / 10f + " s, " + perdidos + " perdidos" + (puestos > 0 ? "; en pantalla " + puestos + ", pausa mayor " + hueco / 1000000 + " ms" : "") + (so != null ? "; cortes de sonido " + so.cortes() : "")); h.post(new Runnable() { public void run() { soltar(); av.termino(bien); } }); }

    private void prepara() {
        if (wav != 0) try { Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY); Son q = new Son(getContext(), wav, desde, vol); if (vivo) son = q; else q.corta(); oye.countDown(); return; } catch (Throwable e) { Orion.log("cine: " + e.getMessage()); if (oye.getCount() == 0) return; }
        try (AssetFileDescriptor f = getResources().openRawResourceFd(res)) {
            Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY); MediaPlayer m = new MediaPlayer(); m.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_MOVIE).build());
            m.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength()); m.setVolume(vol, vol); m.prepare(); if (desde > 0) Comp.salta(m, desde); if (vivo) au = m; else m.release();
        } catch (Throwable e) { Orion.log("cine sin sonido: " + e.getMessage()); } finally { oye.countDown(); }
    }

    private long base, mira, t0; // base: hora del reloj en que el video estaria en cero
    private long hora(long us) {
        long n = System.nanoTime(); MediaPlayer m = au; Son q = son;
        if (q != null) { if (n > mira) { mira = n + 400000000L; long z = q.cero(); if (z != 0) { long d = z - base; base += Math.abs(d) > 120000000L ? d : d / 6; } } return base + us * 1000; }
        if (m != null && android.os.Build.VERSION.SDK_INT >= 29 && n > mira) { mira = n + 400000000L; try { MediaTimestamp t = m.getTimestamp(); if (t != null && t.getMediaClockRate() > .5f && t.getAnchorMediaTimeUs() > desde * 1000) { long b = t.getAnchorSystemNanoTime() - t.getAnchorMediaTimeUs() * 1000, d = b - base; base += Math.abs(d) > 120000000L ? d : d / 6; } } catch (Exception ignored) { } }
        return base + us * 1000;
    }

    private void corre(Surface s) {
        final MediaExtractor ex = new MediaExtractor(); MediaCodec mc = null; final ArrayBlockingQueue<Trozo> cola = new ArrayBlockingQueue<>(200); Thread lector = null; boolean bien = false;
        try (AssetFileDescriptor fd = getResources().openRawResourceFd(res)) {
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY); ex.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength()); MediaFormat f = null;
            for (int i = 0; i < ex.getTrackCount(); i++) { MediaFormat q = ex.getTrackFormat(i); if (q.getString(MediaFormat.KEY_MIME).startsWith("video/")) { f = q; ex.selectTrack(i); break; } } if (f == null) throw new Exception("sin video");
            if (desde > 0) ex.seekTo(desde * 1000, MediaExtractor.SEEK_TO_PREVIOUS_SYNC); f.setInteger(MediaFormat.KEY_PRIORITY, 0); final int tope = f.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE) ? Math.max(1 << 20, f.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)) : 2 << 20;
            lector = new Thread(new Runnable() { public void run() { try { Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY); ByteBuffer b = ByteBuffer.allocateDirect(tope); while (vivo) { b.clear(); int n = ex.readSampleData(b, 0); if (n < 0) { cola.put(new Trozo(null, 0)); return; } byte[] d = new byte[n]; b.position(0); b.get(d, 0, n); cola.put(new Trozo(d, ex.getSampleTime())); ex.advance(); } } catch (InterruptedException ignored) { } catch (Throwable e) { Orion.log("cine lector: " + e.getMessage()); try { cola.put(new Trozo(null, 0)); } catch (Exception ignored) { } } } }, "cine-lee"); lector.start();
            mc = MediaCodec.createDecoderByType(f.getString(MediaFormat.KEY_MIME)); f.setInteger(MediaFormat.KEY_OPERATING_RATE, 60); try { mc.configure(f, s, null, 0); } catch (Exception e) { if (android.os.Build.VERSION.SDK_INT >= 29) f.removeKey(MediaFormat.KEY_OPERATING_RATE); mc.reset(); mc.configure(f, s, null, 0); } try { mc.setOnFrameRenderedListener(new MediaCodec.OnFrameRenderedListener() { public void onFrameRendered(MediaCodec c, long us, long ns) { if (puesto > 0) hueco = Math.max(hueco, ns - puesto); puesto = ns; puestos++; } }, h); } catch (Exception ignored) { } mc.start(); MediaCodec.BufferInfo in = new MediaCodec.BufferInfo(); Trozo t = null; boolean cerro = false; long quieto = System.nanoTime(), ultimo = 0;
            while (vivo) {
                for (int k = 0; k < 6 && !cerro; k++) { if (t == null) t = cola.poll(); if (t == null) break; int i = mc.dequeueInputBuffer(0); if (i < 0) break; if (t.d == null) { mc.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); cerro = true; } else { ByteBuffer b = mc.getInputBuffer(i); b.clear(); b.put(t.d); mc.queueInputBuffer(i, 0, t.d.length, t.t, 0); } t = null; }
                int o = mc.dequeueOutputBuffer(in, 4000); if (o < 0) { if (System.nanoTime() - quieto > 8000000000L) throw new Exception("el decodificador no contesta"); continue; } quieto = System.nanoTime(); boolean ult = (in.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0; long us = in.presentationTimeUs;
                if (in.size > 0 && us < desde * 1000 - 2000) { mc.releaseOutputBuffer(o, false); continue; }
                if (in.size > 0 && base == 0) { // primer cuadro: ya esta en pantalla mientras el sonido termina de prepararse
                    mc.releaseOutputBuffer(o, true); vistos++; oye.await(3500, TimeUnit.MILLISECONDS); while (espera && vivo) Thread.sleep(6); if (!vivo) break; MediaPlayer m = au; Son so = son; if (so != null) so.arranca(); else if (m != null) try { m.start(); } catch (Exception e) { au = null; } base = System.nanoTime() + (m == null && so == null ? 0 : 45000000L) - us * 1000; t0 = System.nanoTime(); mira = System.nanoTime() + 250000000L; ultimo = us;
                } else if (in.size > 0) {
                    long q, z; while (vivo && (z = (q = hora(us)) - System.nanoTime()) > 112000000L) { if (!cerro && t == null) t = cola.poll(); if (t != null && !cerro) { int i = mc.dequeueInputBuffer(0); if (i >= 0) { if (t.d == null) { mc.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); cerro = true; } else { ByteBuffer b = mc.getInputBuffer(i); b.clear(); b.put(t.d); mc.queueInputBuffer(i, 0, t.d.length, t.t, 0); } t = null; continue; } } Thread.sleep(Math.max(1, Math.min(7, (z - 108000000L) / 1000000))); }
                    q = hora(us); long n = System.nanoTime(); if (n - q > 48000000L) { mc.releaseOutputBuffer(o, false); perdidos++; } else { mc.releaseOutputBuffer(o, Math.max(q, n + 1000000)); vistos++; } ultimo = us;
                    if (enMarca != null && us >= marca * 1000) { final Runnable r = enMarca; enMarca = null; h.post(r); }
                } else mc.releaseOutputBuffer(o, false);
                if (ult) { long z = hora(ultimo) - System.nanoTime() + 34000000L; if (z > 0 && vivo) Thread.sleep(Math.min(400, z / 1000000)); bien = true; break; }
            }
        } catch (InterruptedException ignored) { bien = true; } catch (Throwable e) { Orion.log("cine: " + e); }
        finally { boolean era = vivo; vivo = false; if (lector != null) { lector.interrupt(); cola.clear(); try { lector.join(400); } catch (Exception ignored) { } } if (era) fin(bien); try { if (mc != null) { mc.stop(); mc.release(); } } catch (Throwable ignored) { } try { ex.release(); } catch (Throwable ignored) { } }
    }
}
