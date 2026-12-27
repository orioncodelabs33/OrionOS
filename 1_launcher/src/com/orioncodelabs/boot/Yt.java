package com.orioncodelabs.boot;

import android.content.Intent;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.SystemClock;

import com.orioncodelabs.ia.Dicc;

/**
 * YouTube: pone lo que se pidio y comprueba que sea eso. Si la app se queda en el medio (pregunta quien mira, muestra los resultados sin
 * reproducir o no contesta), la ayuda a seguir. Un pedido nuevo siempre le gana al anterior, aunque ya haya un tema sonando.
 */
final class Yt {
    static final String PKG = "com.google.android.youtube.tv";
    private static volatile int turno;

    // ---------------- que esta sonando ----------------
    /** lo que sonaba en un momento: sirve para saber si despues empezo otra cosa */
    private static final class Foto {
        String titulo = "", artista = ""; long dura, pos, cuando; boolean suena;
        static Foto ya() {
            Foto f = new Foto(); f.cuando = SystemClock.elapsedRealtime(); try { MediaController m = Media.current; if (m == null || !m.getPackageName().startsWith(PKG)) return f; PlaybackState s = m.getPlaybackState(); MediaMetadata d = m.getMetadata();
                f.suena = s != null && s.getState() == PlaybackState.STATE_PLAYING; f.pos = Media.posicion(); if (d != null) { f.titulo = Media.nz(d.getString(MediaMetadata.METADATA_KEY_TITLE)); f.artista = Media.nz(d.getString(MediaMetadata.METADATA_KEY_ARTIST)); f.dura = d.getLong(MediaMetadata.METADATA_KEY_DURATION); } } catch (Exception ignored) { } return f;
        }
        /** empezo algo despues del pedido: otro titulo, otra duracion, o el mismo video desde el principio */
        boolean nueva(Foto a, long desde) { if (!suena || titulo.isEmpty()) return false; if (!titulo.equals(a.titulo) || Math.abs(dura - a.dura) > 1500 && a.dura > 0 && dura > 0) return true; return !a.suena && a.titulo.isEmpty() || pos < cuando - desde + 2500 && a.pos > pos + 6000; }
        String texto() { return titulo + (artista.isEmpty() ? "" : " · " + artista); }
        /** YouTube ya esta cargando algo nuevo: hay sesion pero todavia no tiene nombre, o esta juntando video. En ese momento no hay que tocarlo */
        static boolean carga() { try { MediaController m = Media.current; if (m == null || !m.getPackageName().startsWith(PKG)) return false; PlaybackState s = m.getPlaybackState(); if (s == null) return false; int e = s.getState(); if (e == PlaybackState.STATE_BUFFERING || e == PlaybackState.STATE_CONNECTING || e == PlaybackState.STATE_SKIPPING_TO_NEXT) return true; MediaMetadata d = m.getMetadata(); return e == PlaybackState.STATE_PLAYING && (d == null || Media.nz(d.getString(MediaMetadata.METADATA_KEY_TITLE)).isEmpty()); } catch (Exception e) { return false; } }
    }

    // ---------------- pedido ----------------
    private static volatile String ultId = "", ultTit = "";
    /** la direccion exacta de lo que suena, si Orion la sabe */
    static String enlace(String pkg, String titulo) { return PKG.equals(pkg) && !ultId.isEmpty() && titulo.equals(ultTit) ? "https://www.youtube.com/watch?v=" + ultId : ""; }
    /** el historial completo de la cuenta, en la app de YouTube */
    static Intent historial() { return new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/feed/history")).setPackage(PKG).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); }
    static Cerebro.R poner(String q) { return poner(q, ""); }
    static Cerebro.R poner(String q, String enlace) {
        if (q.trim().isEmpty()) return Cerebro.abrir(PKG) ? new Cerebro.R("v_youtube") : Cerebro.R.mal("app_falta", null);
        final int yo = ++turno; sigue = true; Foto antes = Foto.ya(); boolean habia = antes.suena && PKG.equals(Orion.fgPkg); Orion.prefs.edit().putString("ia_ult_musica", q).apply(); Media.pedido = System.currentTimeMillis();
        java.util.regex.Matcher id = java.util.regex.Pattern.compile("(?:[?&]v=|youtu\\.be/)([A-Za-z0-9_-]{11})").matcher(enlace == null ? "" : enlace); String[] v = id.find() ? new String[]{id.group(1), null} : exacto(q); if (yo != turno) return new Cerebro.R(""); ultId = v != null ? v[0] : ""; ultTit = ""; boolean ok = v != null ? ver("https://www.youtube.com/watch?v=" + v[0]) : porVoz(q); if (!ok) return Cerebro.R.mal("app_falta", "No encontré YouTube en esta TV.");
        vigilar(yo, q, antes, v != null); return Cerebro.R.di2(habia ? "otro_tema" : "cancion", "Pongo \"" + (v != null && v[1] != null ? v[1] : q) + "\" en YouTube.");
    }
    /** si la llave de Google tiene activada la busqueda de YouTube, se sabe el video exacto antes de abrir la app */
    private static String[] exacto(String q) { try { return Cerebro.ia.video(q); } catch (Exception e) { return null; } }
    private static boolean ver(String u) { return Orion.start(OrionAccessService.self != null ? OrionAccessService.self : Orion.app, new Intent(Intent.ACTION_VIEW, Uri.parse(u)).setPackage(PKG)); }
    /** el enlace de voz de YouTube va derecho al video que coincide */
    private static boolean porVoz(String q) { return ver("https://www.youtube.com/tv?launch=voice&vs=5&va=play&vq=" + Uri.encode(q)); }
    private static boolean porLista(String q) { return ver("https://www.youtube.com/results?search_query=" + Uri.encode(q)); }
    private static boolean aca() { return PKG.equals(Orion.fgPkg); }
    private static boolean espera(int yo, long ms) { long f = SystemClock.uptimeMillis() + ms; while (yo == turno && SystemClock.uptimeMillis() < f) try { Thread.sleep(Math.max(1, Math.min(60, f - SystemClock.uptimeMillis()))); } catch (Exception ignored) { } return yo == turno; }
    /** espera hasta ms a que empiece algo nuevo; null si no */
    /** el video de antes, que sigue o que YouTube vuelve a arrancar: no es lo pedido, salvo que se haya pedido justo ese */
    private static boolean viejo(String q, Foto h, Foto a) { return (h.titulo.equals(a.titulo) || h.titulo.equals(previo)) && coincide(q, h.texto()) < .75; }
    private static Foto empieza(int yo, String q, Foto a, long desde, long ms) { long f = SystemClock.uptimeMillis() + ms; do { Foto h = Foto.ya(); if (h.nueva(a, desde) && !viejo(q, h, a)) return h; } while (espera(yo, 180) && SystemClock.uptimeMillis() < f); return null; }

    /** la persona hizo otra cosa (una tecla, otra orden): Orion suelta YouTube y no insiste */
    static void soltar() { if (sigue) { turno++; sigue = false; } }
    /** todavia esta poniendo lo que se pidio */
    static boolean trabaja() { return sigue; }
    private static volatile boolean sigue; private static volatile String previo = "";
    private static void vigilar(final int yo, final String q, final Foto a, final boolean directo) {
        final boolean fria = !aca(); new Thread(new Runnable() { public void run() { sigue = true; try { seguir(yo, q, a, directo, fria); if (yo == turno) sigue = false; } catch (Throwable e) { Orion.log("youtube: " + e); } } }, "youtube").start();
    }
    /**
     * Espera a que YouTube termine. En esta TV tarda entre 4 y 16 segundos y mientras tanto no contesta nada: antes, a los 4 segundos se lo pedia
     * de nuevo y cada pedido lo hacia empezar de cero (parpadeaba y no ponia nada). Ahora lo vuelve a pedir una sola vez, y recien si se quedo quieto.
     */
    private static void seguir(int yo, String q, Foto a, boolean directo, boolean fria) {
        long t0 = SystemClock.elapsedRealtime(), ini = SystemClock.uptimeMillis(), fin = ini + (fria ? 62000 : 46000), link = ini, lista = 0, dentro = 0, fuera = 0; int perfil = 0, reenvios = 0, probe = 0; final long paciencia = fria ? 24000 : 14000;
        while (yo == turno && SystemClock.uptimeMillis() < fin) {
            Foto h = empieza(yo, q, a, t0, 700); if (yo != turno) return; long n = SystemClock.uptimeMillis();
            if (h != null && coincide(q, h.texto()) <= 0 && n - link < 5000) h = null; // un título que no tiene que ver: le doy un momento más
            if (h != null) { previo = h.titulo; if (directo && reenvios < 2) ultTit = h.titulo; Orion.log("youtube: suena \"" + h.texto() + "\" para \"" + q + "\" a los " + (n - ini) / 100 / 10f + " s"); Anuncio.vigilar(45000); return; }
            if (!aca() && dentro > 0 && n - dentro > 1800) { if (fuera == 0) fuera = n; if (n - fuera > 900) { Orion.log("youtube: se fue a otra pantalla, no insisto"); return; } continue; } // ya estaba en YouTube y salió
            if (aca()) { fuera = 0; if (dentro == 0) dentro = n; } else dentro = 0;
            if (!aca()) { if (n - link > (fria ? 14000 : 8000) && reenvios < 1) { reenvios++; Orion.log("youtube: no se abrió, lo pido de nuevo"); mandar(q, directo); link = n; } continue; }
            if (n - link < (fria ? 3200 : 1500)) continue; if (Foto.carga()) { lista = 0; link = Math.max(link, n - paciencia + 7000); continue; }
            Bitmap b = Ojos.captura(); if (yo != turno) return; int k = resultados(b), p = k < 0 ? perfiles(b) : 0;
            if (p > 1 && perfil < 3) { // pregunta quien mira: entra con el perfil que ya esta marcado y repite el pedido si hace falta
                if (perfil++ == 0) { Orion.log("youtube: pregunta quién mira (" + p + " perfiles)"); Voz.frase("yt_perfil"); } OrionAccessService.key("ok"); if (!espera(yo, 1500)) return; if (empieza(yo, q, a, t0, 5200) != null) continue; if (yo == turno && !Foto.carga() && resultados(Ojos.captura()) < 0) { mandar(q, directo); link = SystemClock.uptimeMillis(); fin = Math.max(fin, link + 26000); } continue;
            }
            if (k >= 0) { // se quedo en la lista: elige el primero que no es anuncio, si despues de un momento no arranco solo
                if (lista == 0) { lista = n; continue; } if (n - lista < 700) continue; int z = elegir(yo, q, a, k); if (z > 0 || yo != turno) return; lista = 0; if (z == 0 && ++probe > 1) break; link = Math.max(link, SystemClock.uptimeMillis() - paciencia + 6000); continue;
            } lista = 0;
            if (n - link > paciencia && reenvios < 2) { reenvios++; Orion.log("youtube: no arrancó en " + (n - link) / 1000 + " s, " + (reenvios == 1 ? "lo pido de nuevo" : "abro los resultados")); if (reenvios == 1) mandar(q, directo); else porLista(q); link = SystemClock.uptimeMillis(); fin = Math.max(fin, link + 24000); }
        }
        if (yo != turno) return; if (Foto.ya().nueva(a, t0)) return; Orion.log("youtube: no pude poner \"" + q + "\""); Voz.frase("yt_fallo"); OrionAccessService.aviso("circle-alert", "YouTube no respondió. Probá de nuevo");
    }
    private static void mandar(String q, boolean directo) { String v = ultId; if (directo && !v.isEmpty()) ver("https://www.youtube.com/watch?v=" + v); else porVoz(q); }

    private static boolean pausado(Foto a) { try { MediaController m = Media.current; PlaybackState s = m.getPlaybackState(); String t = Media.nz(m.getMetadata().getString(MediaMetadata.METADATA_KEY_TITLE)); return m.getPackageName().startsWith(PKG) && s.getState() == PlaybackState.STATE_PAUSED && !t.isEmpty() && !t.equals(a.titulo); } catch (Exception e) { return false; } }
    /** en la lista de resultados el foco esta en el primero; k es el primero que no es anuncio. 1: ya suena lo pedido (o lo mejor que hubo). 0: no arranco. -1: no hizo falta tocar nada */
    private static int elegir(int yo, String q, Foto a, int k) {
        for (int i = 0; i < 3 && yo == turno; i++) {
            if (i == 0) { Foto z = Foto.ya(); if (z.nueva(a, SystemClock.elapsedRealtime() - 9000) && !viejo(q, z, a) || Foto.carga() || resultados(Ojos.captura()) < 0) return -1; } // arranco solo, o la lista ya no esta
            for (int j = 0; j < (i == 0 ? k : 1); j++) { OrionAccessService.key("right"); if (!espera(yo, 380)) return 1; } long t1 = SystemClock.elapsedRealtime(); OrionAccessService.key("ok"); Foto h = empieza(yo, q, a, t1, 3000); if (yo != turno) return 1;
            if (h == null && pausado(a)) { try { Media.current.getTransportControls().play(); } catch (Exception ignored) { } } // justo habia arrancado solo y el OK lo pauso
            if (h == null) { h = empieza(yo, q, a, t1, 9000); if (yo != turno) return 1; } if (h == null && !Media.available && resultados(Ojos.captura()) < 0) { Anuncio.vigilar(45000); return 1; } // sin permiso para saber que suena: si la lista se fue, arranco
            Orion.log("youtube: resultado " + (k + i + 1) + (i == 0 && k > 0 ? " (salté " + k + (k == 1 ? " anuncio)" : " anuncios)") : "") + ": " + (h == null ? "no arrancó" : h.texto())); if (h == null) return 0; if (coincide(q, h.texto()) > 0 || i == 2) { previo = h.titulo; Anuncio.vigilar(45000); return 1; } OrionAccessService.key("back"); a = h; if (!espera(yo, 2200)) return 1;
        }
        return 1;
    }

    // ---------------- que muestra la pantalla ----------------
    /** -1 si no se ve la lista de resultados de YouTube; si no, la posicion del primer resultado que no dice "Patrocinado" (esa linea es la unica chica en blanco puro) */
    static int resultados(Bitmap b) {
        if (b == null) return -1; float k = b.getWidth() / 1280f; for (int y = 205; y < 370; y += 11) if (luz(b, 100.5f * k, y * k) < 225) return -1; for (int y = 400; y < 520; y += 30) if (luz(b, 94 * k, y * k) > 40) return -1;
        int[] izq = {104, 480, 856}; for (int i = 0; i < 3; i++) { boolean aviso = false; int alto = 0, blanco = 0; for (int y = 396; y < 520 && !aviso; y++) { int t = 0, w = 0; for (int x = izq[i]; x < izq[i] + 350; x++) { int l = luz(b, x * k, y * k); if (l > 100) t++; if (l > 225) w++; } if (t > 2) { alto++; blanco += w; } if (t <= 2 || y == 519) { if (alto >= 7 && alto <= 15 && blanco > 90) aviso = true; alto = 0; blanco = 0; } } if (!aviso) return i; } return 1;
    }
    /** el microfono de YouTube quedo marcado (pasa mientras carga una busqueda): un OK en ese momento llama al asistente de Google */
    static boolean microfono(Bitmap b) {
        if (b == null) return false; float k = b.getWidth() / 1280f; int den = 0, af = 0; for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6; if (luz(b, (float) (128 + 17 * Math.cos(t)) * k, (float) (69 + 17 * Math.sin(t)) * k) > 205) den++; if (luz(b, (float) (128 + 33 * Math.cos(t)) * k, (float) (69 + 33 * Math.sin(t)) * k) < 150) af++; } return den >= 10 && af >= 9;
    }
    /** OK desde el celular mientras se esta poniendo un video: si justo quedo marcado el microfono, no se aprieta */
    static boolean cuidaOk() { return aca() && android.os.SystemClock.elapsedRealtime() - Cerebro.ultima < 60000 && microfono(Ojos.captura()); }
    /** cuantos circulos hay en fila al medio de la pantalla (la pregunta "¿Quien esta mirando?"); 0 si no es esa pantalla */
    static int perfiles(Bitmap b) {
        if (b == null) return 0; float k = b.getWidth() / 1280f; int[][] borde = {{24, 24}, {1256, 24}, {24, 696}, {1256, 696}, {60, 360}, {1220, 360}, {640, 690}, {200, 660}, {1080, 660}}; int lo = 255, hi = 0; for (int[] p : borde) { int l = luz(b, p[0] * k, p[1] * k); lo = Math.min(lo, l); hi = Math.max(hi, l); } if (hi > 60 || hi - lo > 22) return 0; int fondo = hi + 14;
        int mejor = 0; for (int y = 220; y <= 480; y += 10) { // busca una fila de bloques parecidos, centrada
            int n = 0, ini = -1, izq = 0, der = 0, min = 9999, max = 0, hueco = 0; boolean mal = false; for (int x = 40; x <= 1240; x += 2) { boolean l = luz(b, x * k, y * k) > fondo; if (l) { if (ini < 0) { ini = x; if (n == 0) izq = x; } hueco = 0; der = x; } else if (ini >= 0 && (hueco += 2) > 12) { int w = der - ini; if (w > 40) { n++; min = Math.min(min, w); max = Math.max(max, w); if (!redondo(b, (ini + der) / 2f, y, w, k, fondo)) mal = true; } else if (w > 6) mal = true; ini = -1; } }
            if (!mal && n >= 1 && n <= 8 && min >= 70 && max <= 230 && max < min * 1.7f && Math.abs((izq + der) / 2f - 640) < 90) mejor = Math.max(mejor, n);
        } return mejor;
    }
    /** a mas distancia del centro, mas angosto: es un circulo y no una tarjeta */
    private static boolean redondo(Bitmap b, float cx, int y, int w, float k, int fondo) { float r = w / 2f; int bien = 0; for (int s = -1; s <= 1; s += 2) { int en = 0, fu = 0; for (int q = -1; q <= 1; q += 2) { if (luz(b, (cx + q * r * .42f) * k, (y + s * r * .74f) * k) > fondo) en++; if (luz(b, (cx + q * r * .90f) * k, (y + s * r * .80f) * k) <= fondo) fu++; } if (en >= 1 && fu == 2) bien++; } return bien == 2; }
    private static int luz(Bitmap b, float x, float y) { int c = b.getPixel(Math.max(0, Math.min(b.getWidth() - 1, (int) x)), Math.max(0, Math.min(b.getHeight() - 1, (int) y))); return ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10; }
    /** que parte de las palabras pedidas aparece en el titulo: 0 a 1 */
    static double coincide(String q, String t) {
        String n = " " + Dicc.norm(t).replaceAll("[^a-z0-9ñ ]", " ") + " "; int hay = 0, tot = 0; for (String w : Dicc.norm(q).replaceAll("[^a-z0-9ñ ]", " ").split(" +")) { if (w.length() < 2 || w.matches("de|del|la|el|los|las|un|una|en|con|por|al|video|cancion|tema|oficial|musica|the|feat|ft")) continue; tot++; if (n.contains(" " + w + " ") || w.length() > 4 && n.contains(" " + w.substring(0, w.length() - 1))) hay++; }
        return tot == 0 ? 1 : hay / (double) tot;
    }
}
