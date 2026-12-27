package com.orioncodelabs.remote;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Handler;

import com.orioncodelabs.ia.Ia;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Microfono y voz del celular. Graba solo mientras se toca el boton, corta solo cuando terminas de hablar y lo entienden los nodos de Orion.
 * No usa nada del asistente de Google, ni para escuchar ni para hablar: si un nodo falla prueba con el siguiente, y si no puede ninguno lo dice.
 */
final class Oido {
    static final int HZ = 16000;
    interface Salida { void evento(String tipo, Object v); void termino(); }
    final Context a; final Ia ia; final Handler ui; final Salida sal; int fuente = MediaRecorder.AudioSource.VOICE_RECOGNITION; String pista = "Orión, OrionOS, CineReel, YouTube, Netflix, Spotify, HDMI.";
    private volatile int sesion; private volatile boolean graba, corta;
    Oido(Context a, Ia ia, Handler ui, Salida s) { this.a = a; this.ia = ia; this.ui = ui; sal = s; }

    void js(String tipo, Object v) { sal.evento(tipo, v); }

    /** el microfono esta abierto */
    boolean ocupado() { return graba; }
    void escuchar() {
        callar(); cerrar(); if (ia.oye()) grabar(); else js("error", "Para hablarle cargá una llave en Ajustes, Llaves de Orión");
    }

    // ---------------- microfono ----------------
    private void grabar() {
        final int yo = ++sesion; corta = false; graba = true; ia.calentar();
        new Thread(new Runnable() { public void run() {
            AudioRecord r = null; ByteArrayOutputStream pcm = new ByteArrayOutputStream(HZ * 2 * 6);
            try {
                int m = Math.max(AudioRecord.getMinBufferSize(HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT), HZ / 5 * 2);
                r = new AudioRecord(fuente, HZ, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, m * 2);
                if (r.getState() != AudioRecord.STATE_INITIALIZED) throw new Exception("El micrófono está ocupado por otra app"); r.startRecording(); js("empieza", "");
                short[] b = new short[HZ / 25]; double ruido = 0; int n = 0, voz = 0, silencio = 0, desde = -1; byte[] by = new byte[b.length * 2];
                while (yo == sesion && !corta && n < 25 * 18) { // de a 40 ms, hasta 18 segundos
                    int k = r.read(b, 0, b.length); if (k <= 0) break; double e = 0, me = 0; for (int i = 0; i < k; i++) me += b[i]; me /= k; for (int i = 0; i < k; i++) { double x = b[i] - me; e += x * x; by[i * 2] = (byte) b[i]; by[i * 2 + 1] = (byte) (b[i] >> 8); } e = Math.sqrt(e / k); pcm.write(by, 0, k * 2); n++;
                    if (n <= 5) { ruido = n == 1 ? e : Math.min(ruido, e); continue; } double um = Math.max(260, Math.min(ruido * 2.6, 1400)); boolean habla = e > um; if (!habla) ruido += (e - ruido) * .06;
                    if (habla) { voz++; silencio = 0; if (desde < 0 && voz >= 3) desde = n; } else { silencio++; if (desde < 0 && silencio > 4) voz = 0; }
                    if (n % 2 == 0) js("nivel", Math.round(Math.min(1, Math.pow(Math.max(0, e - ruido) / 5200, .6)) * 100) / 100.0);
                    if (desde > 0 && silencio >= 27) break;          // un segundo callado: termino de hablar
                    if (desde < 0 && n > 25 * 7) break;              // siete segundos sin voz
                }
                r.stop(); graba = false; if (yo != sesion) return; js("nivel", 0);
                if (desde < 0 && !(corta && n > 20)) { js("error", "No escuché nada. Probá de nuevo."); return; }
                js("entendiendo", ""); byte[] w = wav(pcm.toByteArray(), Math.max(0, (desde < 0 ? 0 : desde - 12)) * b.length * 2); String[] t = null; Exception mal = null;
                for (int i = 0; i < 2 && t == null && yo == sesion; i++) try { t = ia.oir(w, pista); } catch (Exception e) { mal = e; if (i == 0) Thread.sleep(800); } // una segunda vuelta por todos los nodos antes de rendirse
                if (yo != sesion) return; if (t == null) js("error", porque(mal)); else if (t[0].trim().isEmpty()) js("error", "No entendí. Probá de nuevo más cerca del micrófono."); else js("final", t[0].trim());
            } catch (Throwable e) { if (yo == sesion) { js("error", e instanceof SecurityException ? "Falta el permiso del micrófono" : e.getMessage() != null && e.getMessage().startsWith("El micrófono") ? e.getMessage() : "No pude usar el micrófono. Probá de nuevo."); } }
            finally { if (yo == sesion) graba = false; if (r != null) try { r.release(); } catch (Exception ignored) { } }
        } }, "microfono").start();
    }
    private String porque(Exception e) { String m = Ia.sinMarcas(ia.ultimo); if (m.toLowerCase().contains("internet")) return "Sin internet: no pude entender el audio."; return "No pude entender el audio" + (m.isEmpty() ? ". Probá de nuevo." : ". " + m); }
    private static byte[] wav(byte[] p, int desde) {
        desde &= ~1; int n = Math.max(0, p.length - desde); byte[] o = new byte[44 + n]; int[] h = {0x46464952, 36 + n, 0x45564157, 0x20746d66, 16, 1 | 1 << 16, HZ, HZ * 2, 2 | 16 << 16, 0x61746164, n};
        for (int i = 0; i < 11; i++) for (int j = 0; j < 4; j++) o[i * 4 + j] = (byte) (h[i] >> 8 * j); System.arraycopy(p, desde, o, 44, n); return o;
    }

    /** el boton de parar: manda lo que se entendio hasta ahi */
    void parar() { if (graba) corta = true; }
    /** deja de escuchar sin mandar nada */
    void cerrar() { sesion++; graba = false; }

    // ---------------- voz de Orion ----------------
    private volatile int turno; private MediaPlayer mp;
    String voz = Ia.VOZ_ORION;
    private static List<String> partes(String t) { List<String> l = new ArrayList<>(); while (t.length() > 760) { int k = -1; for (String s : new String[]{". ", "? ", "! ", "\n", "; ", ", ", " "}) { k = t.lastIndexOf(s, 760); if (k > 90) break; } if (k < 20) k = 759; l.add(t.substring(0, k + 1).trim()); t = t.substring(k + 1); } if (!t.trim().isEmpty()) l.add(t.trim()); return l; }
    void hablar(final String t) {
        callar(); if (!ia.habla()) { calla(); return; }
        final int yo = turno; final List<String> ps = partes(t.length() > 2600 ? t.substring(0, Math.max(1200, t.lastIndexOf(". ", 2600) + 1)) : t); final LinkedBlockingQueue<Object> cola = new LinkedBlockingQueue<>();
        new Thread(new Runnable() { public void run() { // va generando la parte siguiente mientras suena la anterior
            for (int i = 0; i < ps.size() && yo == turno; i++) try { File f = new File(a.getCacheDir(), "voz" + (i % 6) + "_" + (yo % 2) + ".wav"); byte[] w = ia.hablar(ps.get(i), voz, null); if (!"elevenlabs".equals(ia.hablo)) w = com.orioncodelabs.ia.Timbre.escribir(com.orioncodelabs.ia.Timbre.aplicar(com.orioncodelabs.ia.Timbre.leer(w))); try (FileOutputStream o = new FileOutputStream(f)) { o.write(w); } cola.add(f); }
            catch (Exception e) { StringBuilder r = new StringBuilder(); for (int j = i; j < ps.size(); j++) r.append(ps.get(j)).append(' '); cola.add(r.toString()); return; }
            cola.add(Boolean.TRUE);
        } }, "voz").start();
        new Thread(new Runnable() { public void run() {
            try { while (yo == turno) {
                Object o = cola.take(); if (yo != turno) return; if (o instanceof Boolean) { sal.termino(); return; }
                if (o instanceof String) { calla(); return; }
                final Object fin = new Object(); final boolean[] ya = {false}; MediaPlayer p = new MediaPlayer(); p.setDataSource(((File) o).getPath()); p.prepare(); p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { synchronized (fin) { ya[0] = true; fin.notifyAll(); } } });
                mp = p; p.start(); synchronized (fin) { while (!ya[0] && yo == turno) fin.wait(300); } mp = null; p.release();
            } } catch (Exception e) { if (yo == turno) sal.termino(); }
        } }, "altavoz").start();
    }
    /** sin cupo de voz el texto queda escrito: nunca contesta la voz de otro asistente */
    private void calla() { sal.termino(); sal.evento("mudo", ""); }
    void callar() { turno++; try { MediaPlayer p = mp; if (p != null && p.isPlaying()) p.pause(); } catch (Exception ignored) { } }
    void fin() { cerrar(); callar(); }
}
