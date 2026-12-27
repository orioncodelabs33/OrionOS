package com.orioncodelabs.boot;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;

import com.orioncodelabs.ia.Ia;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Voz de Orion: masculina y siempre la misma. Frases listas (o_*.mp3), y para lo demas la genera Gemini en el momento y la guarda,
 * asi la segunda vez suena al instante. Si no hay internet o cupo habla la voz masculina de Google de la TV.
 * La voz del launcher (Myrna) es otra y no pasa por aca.
 */
final class Voz {
    static JSONObject frases = new JSONObject(), niveles = new JSONObject();
    static volatile boolean hablando;
    private static final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private static volatile int turno;
   
    private static MediaPlayer mp; private static byte[] nv; // nivel de la voz 25 veces por segundo (0..100)

    static void init(Context c) {
        try { frases = new JSONObject(Orion.read(c.getAssets().open("ia/frases.json"))); } catch (Exception ignored) { }
        try { niveles = new JSONObject(Orion.read(c.getAssets().open("ia/niveles.json"))); } catch (Exception ignored) { }
        if (Orion.num("voz_v", 0) < 8) { Orion.prefs.edit().putInt("voz_v", 8).apply(); for (File d : new File[]{new File(Orion.app.getFilesDir(), "frases"), carpeta()}) { File[] l = d.listFiles(); if (l != null) for (File f : l) f.delete(); } } // lo que habia grabado con la voz anterior
    }
    static String texto(String id) { return id == null ? "" : frases.optString(id, ""); }
    static int raw(String id) { return id == null || id.isEmpty() ? 0 : Orion.app.getResources().getIdentifier("o_" + id, "raw", Orion.app.getPackageName()); }
    static String voz() { return Orion.str("ia_voz", Ia.VOZ_ORION); }

    /** nombres de antes que ahora son variantes de otra frase */
    private static final java.util.Map<String, String> OTRO = new java.util.HashMap<>();
    static { String[] a = {"hecho listo", "ya_esta listo", "perfecto listo", "como_ordene listo", "cumplido listo", "entendido enseguida", "si_senor enseguida", "con_gusto enseguida", "trabajando enseguida", "de_inmediato enseguida", "procesando un_momento", "buscando un_momento", "leyendo un_momento", "a_la_orden escucho", "escuchando escucho", "en_linea encendido", "video cancion", "aca_tiene pantalla_lee", "almacen un_momento", "v_hdmi2 hdmi2", "tarda tarda", "notas_si notas_abre", "seccion_orion escucho", "chiste_a chiste", "creador quien_soy", "esfera_si listo", "widget_si listo", "widget_no listo", "reloj_no listo", "fabrica listo", "protector_si listo", "protector_no listo", "app_clave clave_ok", "app_clave_mal clave_no", "brillo_max brillo_sube", "ajuste_wifi v_ajustes", "ajuste_bt v_ajustes", "ajuste_pantalla v_ajustes", "ajuste_sonido v_ajustes", "ajuste_apps v_ajustes", "temp_templada temp_fria", "respaldo nodo_dos", "olvido listo", "lista nota", "alarma recordatorio", "alarma_suena timer_fin", "mas_grande listo", "mas_chico listo", "otro_color tema", "mover listo", "mascota creado", "limpio borrado", "tema_oscuro tema", "wiki pantalla_lee", "hora pantalla_lee", "fecha pantalla_lee", "sin_respuesta tarda", "play_store instalar", "no_oi no_entendi", "que_suena que_suena", "cancion enseguida", "otro_tema enseguida", "pregunta pantalla_lee", "reproduciendo listo", "pausado listo", "siguiente listo", "anterior listo", "repetir enseguida", "adelantar listo", "retroceder listo", "ir_minuto listo", "ir_final listo", "ir_mitad listo", "yt_perfil un_momento", "yt_fallo un_momento"}; for (String x : a) { String[] p = x.split(" "); if (!p[0].equals(p[1])) OTRO.put(p[0], p[1]); } }
    private static final java.util.Map<String, java.util.List<String>> grupos = new java.util.HashMap<>(); private static final java.util.Map<String, String> usada = new java.util.HashMap<>();
    /** como trata a la persona: "senor" o neutro (sin tratamiento) */
    static boolean neutro() { return !"senor".equals(Orion.str("trato", "senor")); }
    /** cada frase puede tener variantes grabadas (id, id_2, id_3…): elige una distinta de la ultima y acorde al trato */
    static synchronized String variante(String id0) {
        if (id0 == null || id0.isEmpty() || id0.matches(".*_\\d+$")) return id0; String id = raw(id0) == 0 && OTRO.containsKey(id0) ? OTRO.get(id0) : id0; java.util.List<String> g = grupos.get(id);
        if (g == null) { g = new java.util.ArrayList<>(); for (int n = 1; n < 30; n++) { String q = n == 1 ? id : id + "_" + n; if (raw(q) != 0) g.add(q); else if (n > 1) break; } grupos.put(id, g); }
        java.util.List<String> l = new java.util.ArrayList<>(g); if (neutro()) { java.util.List<String> s = new java.util.ArrayList<>(); for (String q : l) if (!texto(q).toLowerCase(Locale.ROOT).contains("señor")) s.add(q); if (!s.isEmpty()) l = s; }
        if (l.isEmpty()) return id; if (l.size() > 1) l.remove(usada.get(id)); String q = l.get((int) (Math.random() * l.size())); usada.put(id, q); return q;
    }
    private static String variar(String id) { return variante(id); }

    static void frase(String id0) {
        final String id = variar(id0 == null ? "" : id0);
        if (id.isEmpty() || !Orion.flag("voz", true)) return;
        final int r = raw(id); if (r == 0) { File g = Grabador.archivo(id); if (g.exists()) { piezas(java.util.Collections.singletonList(id)); return; } decir(texto(id)); return; }
        final int yo = ++turno; final byte[] n = niveles.optString(id, "").getBytes(); for (int i = 0; i < n.length; i++) n[i] = (byte) ((n[i] - 48) * 100 / 74);
        Orion.main.post(new Runnable() { public void run() { if (yo != turno) return; parar(); tocar(MediaPlayer.create(Orion.app, r), n); } });
    }

    static String limpio(String t) { return t.replaceAll("[*_#`]", "").replaceAll("\\s*\\n\\s*", " ").trim(); }
    /** grabacion disponible de una frase o pieza: en la app o grabada en la TV; null si todavia no existe */
    static android.net.Uri clip(String id) { int r = raw(id); if (r != 0) return Orion.res(r); File f = Grabador.archivo(id); return f.exists() ? android.net.Uri.fromFile(f) : null; }
    /** toca varias piezas seguidas, sin huecos */
    static void piezas(final java.util.List<String> l) {
        final int yo = ++turno; new Thread(new Runnable() { public void run() { // se preparan aparte, asi la pantalla no se frena
            final java.util.List<MediaPlayer> m = new java.util.ArrayList<>(); Exception mal = null; try { for (String x : l) { if (yo != turno) break; MediaPlayer p = new MediaPlayer(); m.add(p); p.setDataSource(Orion.app, clip(x)); p.prepare(); } } catch (Exception e) { mal = e; } final Exception error = mal;
            Orion.main.post(new Runnable() { public void run() {
                if (yo != turno || error != null) { for (MediaPlayer p : m) p.release(); if (yo == turno) { Orion.log("voz piezas: " + error.getMessage()); fin(); } return; }
                parar(); try { float v = (float) Orion.cfg.optDouble("voz_volumen", 0.9); if (Orion.night()) v *= .6f;
                    for (int i = 0; i < m.size(); i++) { final MediaPlayer p = m.get(i), s = i + 1 < m.size() ? m.get(i + 1) : null; p.setVolume(v, v); if (s != null) p.setNextMediaPlayer(s); p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer q) { q.release(); if (mp == q) { mp = s; if (s == null) fin(); } } }); }
                    mp = m.get(0); nv = null; inicio(); mp.start(); } catch (Exception e) { Orion.log("voz piezas: " + e.getMessage()); fin(); }
            } });
        } }, "voz-piezas").start();
    }
    static void decir(String t) { decir(t, "pantalla_lee"); }
    /** suplente: frase grabada que suena cuando no hay voz en vivo; el texto completo queda en pantalla */
    static void decir(final String t0, final String suplente) {
        if (t0 == null || t0.trim().isEmpty() || !Orion.flag("voz", true)) return;
        final String t = limpio(t0); if (com.orioncodelabs.ia.Ia.VOZ_ORION.equals(voz())) { java.util.List<String> pz = Numeros.armar(t); if (pz != null) { piezas(pz); return; } } final int yo = ++turno;
        hilo.execute(new Runnable() { public void run() {
            if (yo != turno) return; File f = archivo(t);
            if (!f.exists() && Cerebro.ia != null && Cerebro.ia.habla() && t.length() < 900) try {
                long a = System.currentTimeMillis(); byte[] w = Cerebro.ia.hablar(t, voz(), null); if (!"elevenlabs".equals(Cerebro.ia.hablo)) w = com.orioncodelabs.ia.Timbre.escribir(com.orioncodelabs.ia.Timbre.aplicar(com.orioncodelabs.ia.Timbre.leer(w))); File p = new File(f.getPath() + ".tmp"); try (FileOutputStream o = new FileOutputStream(p)) { o.write(w); } p.renameTo(f); limpiar(); Orion.log("voz: generada en " + (System.currentTimeMillis() - a) + " ms");
            } catch (Exception e) { Orion.log("voz en vivo: " + com.orioncodelabs.ia.Ia.sinMarcas(e.getMessage())); }
            if (yo != turno) return; final File g = f;
            if (f.exists()) { final byte[] n = niveles(f); f.setLastModified(System.currentTimeMillis()); Orion.main.post(new Runnable() { public void run() { if (yo != turno) return; parar(); try { MediaPlayer p = new MediaPlayer(); p.setDataSource(g.getPath()); p.prepare(); tocar(p, n); } catch (Exception e) { g.delete(); Capa.alargar(t); frase("pantalla_lee"); } } }); }
            else if (raw(suplente) != 0) { Capa.alargar(t); Orion.log("voz: sin cupo en vivo, uso una frase grabada"); frase(suplente); }
            else { Capa.alargar(t); if (raw("pantalla_lee") != 0) frase("pantalla_lee"); } // queda escrito: nunca habla la voz de otro asistente
        } });
    }
    static File carpeta() { File d = new File(Orion.app.getFilesDir(), "voz"); d.mkdirs(); return d; }
    private static File archivo(String t) { return new File(carpeta(), Orion.hex(sha("t8|" + (Cerebro.ia != null && Cerebro.ia.tiene("elevenlabs") ? "propia" : voz()) + "|" + t)).substring(0, 24) + ".wav"); }
    private static byte[] sha(String s) { try { return java.security.MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8")); } catch (Exception e) { return new byte[16]; } }
    private static void limpiar() { File[] l = carpeta().listFiles(); if (l == null) return; long tot = 0; for (File f : l) tot += f.length(); if (tot < 60L << 20) return; Arrays.sort(l, new Comparator<File>() { public int compare(File a, File b) { return Long.compare(a.lastModified(), b.lastModified()); } }); for (File f : l) { if (tot < 40L << 20) break; tot -= f.length(); f.delete(); } }
    /** energia de la voz del WAV para que la esfera se mueva con lo que dice */
    private static byte[] niveles(File f) {
        try (FileInputStream i = new FileInputStream(f)) {
            byte[] b = new byte[(int) f.length()]; int n = 0, k; while (n < b.length && (k = i.read(b, n, b.length - n)) > 0) n += k; int paso = 24000 / 25, q = (n - 44) / 2 / paso; byte[] r = new byte[Math.max(1, q)];
            for (int s = 0; s < q; s++) { double e = 0; for (int j = 0; j < paso; j++) { int o = 44 + (s * paso + j) * 2; int v = (short) ((b[o] & 255) | b[o + 1] << 8); e += (double) v * v; } r[s] = (byte) Math.min(100, Math.pow(Math.sqrt(e / paso) / 7000, .7) * 100); } return r;
        } catch (Exception e) { return null; }
    }
    private static void tocar(MediaPlayer p, byte[] n) {
        if (p == null) return;
        try {
            float v = (float) Orion.cfg.optDouble("voz_volumen", 0.9); if (Orion.night()) v *= 0.6f; p.setVolume(v, v);
            p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { x.release(); if (mp == x) { mp = null; fin(); } } });
            mp = p; nv = n; inicio(); p.start();
        } catch (Exception e) { fin(); }
    }
    /** nivel de la voz en este instante, 0 a 1; -1 si no se conoce */
    static float nivel() { try { MediaPlayer p = mp; byte[] n = nv; if (p == null || n == null || n.length < 2) return -1; int i = p.getCurrentPosition() / 40; return i < n.length ? n[i] / 100f : 0; } catch (Exception e) { return -1; } }

    static void callar() { turno++; Orion.main.post(new Runnable() { public void run() { parar(); } }); }
    private static void parar() {
        try { if (mp != null) { mp.release(); mp = null; } } catch (Exception ignored) { }
        if (hablando) fin();
    }
    /** mientras habla, baja lo que este sonando */
    private static void inicio() {
        hablando = true; Orion.emit("ia_habla", true);
        try {
            AudioManager am = (AudioManager) Orion.app.getSystemService(Context.AUDIO_SERVICE);
            Comp.pideFoco(am);
        } catch (Exception ignored) { }
    }
    private static void fin() {
        hablando = false; Orion.emit("ia_habla", false);
        try { Comp.sueltaFoco((AudioManager) Orion.app.getSystemService(Context.AUDIO_SERVICE)); } catch (Exception ignored) { }
    }
}
