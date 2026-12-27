package com.orioncodelabs.boot;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.SystemClock;

import com.orioncodelabs.ia.Dicc;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Continuar viendo. Junta lo que cada app deja en la lista "Seguir viendo" de Android TV (la misma que lee el inicio de fabrica) con lo que OrionOS
 * vio reproducirse en esta TV. Todo queda solo en la TV: se puede pausar, sacar de a uno o borrar entero, y en modo invitado no se anota nada.
 */
final class Historial {
    static final String PERMISO = "android.permission.READ_TV_LISTINGS"; private static final int TOPE = 60;
    static final class Visto {
        String pkg = "", titulo = "", sub = "", enlace = "", img = ""; long dura, pos, cuando; boolean sistema, lista;
        int avance() { return dura > 0 ? (int) Math.max(0, Math.min(100, pos * 100 / dura)) : 0; }
        boolean terminado() { return dura > 0 && (pos >= dura * 95 / 100 || dura > 300000 && dura - pos < 30000); }
        String clave() { return pkg + "|" + Dicc.norm(titulo); }
        JSONObject json() { return Orion.obj("p", pkg, "t", titulo, "s", sub, "e", enlace, "i", img, "d", dura, "m", pos, "c", cuando); }
        static Visto de(JSONObject o) { Visto v = new Visto(); v.pkg = o.optString("p"); v.titulo = o.optString("t"); v.sub = o.optString("s"); v.enlace = o.optString("e"); v.img = o.optString("i"); v.dura = o.optLong("d"); v.pos = o.optLong("m"); v.cuando = o.optLong("c"); return v; }
    }

    // ---------------- anotar lo que se ve ----------------
    private static final List<Visto> propios = new ArrayList<>(); private static boolean cargado; private static final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private static String clave = ""; private static long empezo, guardado; private static Visto actual;
    private static File archivo() { return new File(Orion.app.getFilesDir(), "vistos.json"); }
    static File carpeta() { File d = new File(Orion.app.getFilesDir(), "vistos"); d.mkdirs(); return d; }
    private static synchronized void cargar() { if (cargado) return; cargado = true; try { File f = archivo(); if (f.exists()) { JSONArray a = new JSONArray(Orion.read(new FileInputStream(f))); for (int i = 0; i < a.length(); i++) propios.add(Visto.de(a.getJSONObject(i))); } } catch (Exception e) { Orion.log("vistos: " + e.getMessage()); } }
    private static void guardar() {
        final JSONArray a = new JSONArray(); final Set<String> usa = new HashSet<>(); synchronized (Historial.class) { for (Visto v : propios) { a.put(v.json()); usa.add(v.img); } } guardado = SystemClock.elapsedRealtime();
        hilo.execute(new Runnable() { public void run() { try { File f = archivo(), p = new File(f.getPath() + ".tmp"); try (FileOutputStream o = new FileOutputStream(p)) { o.write(a.toString().getBytes("UTF-8")); } p.renameTo(f); File[] l = carpeta().listFiles(); if (l != null && l.length > usa.size() + 6) for (File x : l) if (!usa.contains(x.getName()) && System.currentTimeMillis() - x.lastModified() > 60000) x.delete(); } catch (Exception e) { Orion.log("vistos: " + e.getMessage()); } } });
    }
    /** solo video: la musica, el Bluetooth y las entradas HDMI no van */
    private static boolean sirve(String p) {
        if (p == null || p.isEmpty() || p.equals(Orion.app.getPackageName()) || p.startsWith("com.orioncodelabs.") || p.startsWith("com.android.") || p.contains("inputplayer") || p.contains("tvcenter") || p.matches("(?i).*(?:spotify|music|deezer|tidal|radio|podcast|audio|bluetooth).*")) return false;
        if (Comp.V < 26) return true; try { return Orion.app.getPackageManager().getApplicationInfo(p, 0).category != ApplicationInfo.CATEGORY_AUDIO; } catch (Exception e) { return false; }
    }
    /** se llama cuando cambia lo que suena y cada cinco segundos */
    static void mirar() {
        try {
            if (Orion.app == null) return; if (Media.current == null || !Media.playing || Orion.guest() || !Orion.flag("historial", true) || !sirve(Media.pkg)) { cerrar(); return; }
            String t = Media.title; if (t.matches("(?i)(?:anuncio|publicidad|advertisement|ad)\\b.{0,12}")) return; long d = Media.dura, n = SystemClock.elapsedRealtime(); String k = Media.pkg + "|" + t + "|" + d / 2000;
            if (!k.equals(clave)) { cerrar(); clave = k; empezo = n; return; }
            if (n - empezo < (t.isEmpty() ? 60000 : 15000) || d > 0 && d < 45000) return; // los avisos y lo que se pasa de largo no cuentan
            cargar(); boolean nuevo = false; Visto v = actual; if (v == null) { v = new Visto(); v.pkg = Media.pkg; v.titulo = t; String c = v.clave(); synchronized (Historial.class) { for (Visto x : propios) if (x.clave().equals(c)) { v = x; break; } propios.remove(v); propios.add(0, v); while (propios.size() > TOPE) propios.remove(propios.size() - 1); } actual = v; nuevo = true; }
            v.dura = Math.max(0, d); v.pos = d > 0 ? Math.min(d, Media.posicion()) : 0; v.cuando = System.currentTimeMillis(); if (!Media.artist.isEmpty() && !Media.artist.equals(t)) v.sub = Media.artist; if (v.enlace.isEmpty()) v.enlace = Yt.enlace(v.pkg, t);
            if (v.img.isEmpty() || !new File(carpeta(), v.img).exists()) foto(v); if (nuevo || n - guardado > 30000) guardar(); if (nuevo) Orion.emit("vistos", null);
        } catch (Exception e) { Orion.log("vistos: " + e); }
    }
    private static void cerrar() { clave = ""; if (actual != null) { actual = null; guardar(); Orion.emit("vistos", null); } }
    /** la imagen que muestra la app para lo que esta sonando */
    private static void foto(final Visto v) {
        final MediaController m = Media.current; if (m == null) return; hilo.execute(new Runnable() { public void run() { try {
            MediaMetadata d = m.getMetadata(); if (d == null || !Media.nz(d.getString(MediaMetadata.METADATA_KEY_TITLE)).equals(v.titulo) && !v.titulo.isEmpty() && !Media.nz(d.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)).equals(v.titulo)) return; Bitmap b = null; for (String k : new String[]{MediaMetadata.METADATA_KEY_ART, MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_DISPLAY_ICON}) { Bitmap x = d.getBitmap(k); if (x != null && (b == null || x.getWidth() > b.getWidth())) b = x; }
            if (b == null) for (String k : new String[]{MediaMetadata.METADATA_KEY_ART_URI, MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI}) { String u = d.getString(k); if (u != null && u.startsWith("http")) { b = bajar(u); if (b != null) break; } }
            if (b == null || b.getWidth() < 60) return; String n = nombre(v.clave()); if (escribir(b, new File(carpeta(), n))) { v.img = n; guardar(); Orion.emit("vistos", null); }
        } catch (Throwable e) { Orion.log("vistos imagen: " + e.getMessage()); } } });
    }
    private static String nombre(String s) { try { return Orion.hex(java.security.MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"))).substring(0, 20) + ".jpg"; } catch (Exception e) { return Math.abs(s.hashCode()) + ".jpg"; } }
    /** recorta al medio en 16:9 y guarda chico: unos 15 KB cada una */
    private static boolean escribir(Bitmap b, File f) throws Exception {
        if (Comp.esGpu(b)) b = b.copy(Bitmap.Config.ARGB_8888, false); int W = 384, H = 216; float k = Math.max(W / (float) b.getWidth(), H / (float) b.getHeight()); Bitmap r = Bitmap.createBitmap(W, H, Bitmap.Config.RGB_565); Matrix m = new Matrix(); m.setScale(k, k); m.postTranslate((W - b.getWidth() * k) / 2f, (H - b.getHeight() * k) / 2f); new Canvas(r).drawBitmap(b, m, new Paint(Paint.FILTER_BITMAP_FLAG));
        File p = new File(f.getPath() + ".tmp"); try (FileOutputStream o = new FileOutputStream(p)) { r.compress(Bitmap.CompressFormat.JPEG, 84, o); } return p.renameTo(f);
    }
    private static Bitmap bajar(String u) {
        HttpURLConnection c = null; try { c = (HttpURLConnection) new URL(u).openConnection(); c.setConnectTimeout(5000); c.setReadTimeout(7000); c.setRequestProperty("User-Agent", "OrionOS"); if (c.getResponseCode() != 200) return null; ByteArrayOutputStream o = new ByteArrayOutputStream(); try (InputStream i = c.getInputStream()) { byte[] q = new byte[16384]; int n; while ((n = i.read(q)) > 0) { o.write(q, 0, n); if (o.size() > 4 << 20) return null; } }
            byte[] d = o.toByteArray(); BitmapFactory.Options z = new BitmapFactory.Options(); z.inJustDecodeBounds = true; BitmapFactory.decodeByteArray(d, 0, d.length, z); int s = 1; while (z.outWidth / (s * 2) >= 384) s *= 2; z.inJustDecodeBounds = false; z.inSampleSize = s; return BitmapFactory.decodeByteArray(d, 0, d.length, z); } catch (Throwable e) { return null; } finally { if (c != null) c.disconnect(); }
    }

    // ---------------- lo que publica cada app ----------------
    /** esta TV tiene esa lista */
    static boolean existe() { try { Orion.app.getPackageManager().getPermissionInfo(PERMISO, 0); return true; } catch (Exception e) { return false; } }
    static boolean permiso() { try { return Orion.app.checkSelfPermission(PERMISO) == PackageManager.PERMISSION_GRANTED; } catch (Exception e) { return false; } }
    private static List<Visto> sistema() {
        List<Visto> l = new ArrayList<>(); if (!permiso()) return l; int filas = 0;
        try (Cursor c = Orion.app.getContentResolver().query(Uri.parse("content://android.media.tv/watch_next_program"), null, null, null, null)) {
            while (c != null && c.moveToNext()) { filas++;
                if (num(c, "browsable", 1) == 0) continue; Visto v = new Visto(); v.sistema = true; v.pkg = txt(c, "package_name"); v.titulo = txt(c, "title"); if (v.pkg.isEmpty() || v.pkg.equals(Orion.app.getPackageName()) || v.titulo.isEmpty()) continue;
                String tp = txt(c, "season_display_number"), ep = txt(c, "episode_display_number"), et = txt(c, "episode_title"); v.sub = (tp.isEmpty() ? "" : "T" + tp + " ") + (ep.isEmpty() ? "" : "E" + ep) + (et.isEmpty() ? "" : (tp.isEmpty() && ep.isEmpty() ? "" : " · ") + et); v.sub = v.sub.trim();
                v.enlace = txt(c, "intent_uri"); v.img = txt(c, "poster_art_uri"); if (v.img.isEmpty()) v.img = txt(c, "thumbnail_uri"); v.dura = Math.max(0, num(c, "duration_millis", 0)); v.pos = Math.max(0, num(c, "last_playback_position_millis", 0)); v.cuando = num(c, "last_engagement_time_utc_millis", 0); v.lista = num(c, "watch_next_type", 0) == 3; l.add(v);
            }
        } catch (Throwable e) { Orion.log("seguir viendo: " + e.getMessage()); }
        if (filas != ultFilas) { ultFilas = filas; Orion.log("seguir viendo: las apps publican " + filas); } return l;
    }
    private static int ultFilas = -1;
    private static String txt(Cursor c, String k) { int i = c.getColumnIndex(k); String s = i < 0 || c.isNull(i) ? null : c.getString(i); return s == null ? "" : s.trim(); }
    private static long num(Cursor c, String k, long def) { int i = c.getColumnIndex(k); return i < 0 || c.isNull(i) ? def : c.getLong(i); }

    // ---------------- la lista completa ----------------
    /** todo junto, lo mas nuevo primero y sin repetir. Lee del disco y del sistema: fuera del hilo principal */
    static List<Visto> todo() {
        cargar(); List<Visto> l = new ArrayList<>(); synchronized (Historial.class) { l.addAll(propios); } JSONObject no = ocultos();
        for (Visto s : sistema()) { if (no.optLong(s.clave(), -1) >= s.cuando) continue; Visto igual = null; for (Visto x : l) if (!x.sistema && x.clave().equals(s.clave())) { igual = x; break; } if (igual == null) l.add(s); else if (s.cuando >= igual.cuando) { l.remove(igual); if (s.img.isEmpty()) s.img = igual.img; l.add(s); } else { if (igual.enlace.isEmpty()) { l.remove(igual); Visto c = Visto.de(igual.json()); c.enlace = s.enlace; c.sistema = true; if (c.img.isEmpty()) c.img = s.img; l.add(c); } } }
        for (int i = l.size() - 1; i >= 0; i--) if (!instalada(l.get(i).pkg)) l.remove(i);
        Collections.sort(l, new Comparator<Visto>() { public int compare(Visto a, Visto b) { return Long.compare(b.cuando, a.cuando); } }); return l;
    }
    private static boolean instalada(String p) { try { return Orion.app.getPackageManager().getApplicationInfo(p, 0).enabled; } catch (Exception e) { return false; } }
    /** lo ultimo que quedo a medias */
    static Visto ultimo() { for (Visto v : todo()) if (!v.lista && !v.terminado()) return v; return null; }
    static Visto buscar(String q) { String n = Dicc.norm(q); if (n.isEmpty()) return ultimo(); Visto mejor = null; double m = 0; for (Visto v : todo()) { double c = Yt.coincide(q, v.titulo + " " + v.sub + " " + etiqueta(v.pkg)); if (c > m) { m = c; mejor = v; } } return m >= .5 ? mejor : null; }
    static String etiqueta(String p) { try { PackageManager pm = Orion.app.getPackageManager(); return pm.getApplicationLabel(pm.getApplicationInfo(p, 0)).toString(); } catch (Exception e) { return p; } }
    /** la imagen ya achicada; las que publican las apps se bajan una sola vez. Fuera del hilo principal */
    static Bitmap imagen(Visto v) {
        if (v.img.isEmpty()) return null; try { File f; if (v.img.startsWith("http")) { File d = new File(Orion.app.getCacheDir(), "vistos"); d.mkdirs(); f = new File(d, nombre(v.img)); if (!f.exists()) { Bitmap b = bajar(v.img); if (b == null || !escribir(b, f)) return null; } } else if (v.img.startsWith("content://") || v.img.startsWith("android.resource://")) { try (InputStream i = Orion.app.getContentResolver().openInputStream(Uri.parse(v.img))) { return BitmapFactory.decodeStream(i); } } else f = new File(carpeta(), v.img);
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inPreferredConfig = Bitmap.Config.RGB_565; return f.exists() ? BitmapFactory.decodeFile(f.getPath(), o) : null; } catch (Throwable e) { return null; }
    }

    private static JSONObject ocultos() { try { return new JSONObject(Orion.str("vistos_no", "{}")); } catch (Exception e) { return new JSONObject(); } }
    static void quitar(Visto v) {
        cargar(); synchronized (Historial.class) { for (int i = propios.size() - 1; i >= 0; i--) if (propios.get(i).clave().equals(v.clave())) propios.remove(i); if (actual != null && actual.clave().equals(v.clave())) { actual = null; clave = ""; } } guardar();
        try { JSONObject o = ocultos(); if (o.length() > 200) o = new JSONObject(); o.put(v.clave(), System.currentTimeMillis()); Orion.prefs.edit().putString("vistos_no", o.toString()).apply(); } catch (Exception ignored) { } Orion.emit("vistos", null);
    }
    static void borrar() { try { JSONObject o = new JSONObject(); long n = System.currentTimeMillis(); for (Visto v : sistema()) o.put(v.clave(), n); Orion.prefs.edit().putString("vistos_no", o.toString()).apply(); } catch (Exception ignored) { } cargar(); synchronized (Historial.class) { propios.clear(); actual = null; clave = ""; } guardar(); Orion.emit("vistos", null); }

    // ---------------- seguir donde quedo ----------------
    private static volatile int turno;
    /** abre la app en ese video. Con YouTube, ademas, vuelve al minuto exacto */
    static Intent enlace(Visto v) {
        if (!v.enlace.isEmpty()) try { Intent i = Intent.parseUri(v.enlace, v.enlace.startsWith("intent:") ? Intent.URI_INTENT_SCHEME : v.enlace.startsWith("android-app:") ? Intent.URI_ANDROID_APP_SCHEME : 0); if (i.getAction() == null) i.setAction(Intent.ACTION_VIEW); i.setSelector(null); if (i.getComponent() != null && !v.pkg.equals(i.getComponent().getPackageName())) i.setComponent(null); i.setPackage(v.pkg); i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); if (Orion.app.getPackageManager().resolveActivity(i, 0) != null) return i; } catch (Exception e) { Orion.log("seguir viendo: " + e.getMessage()); }
        return null;
    }
    static Item ficha(LauncherActivity a, final Visto v) {
        final Item it = Item.app(a, v.pkg); if (it == null) return null; it.sub = v.titulo.isEmpty() ? "Abriendo" : v.titulo; final Intent i = enlace(v); if (i != null && !v.pkg.equals(Yt.PKG)) { it.intent = i; return it; }
        if (v.pkg.equals(Yt.PKG) && !v.titulo.isEmpty()) it.hace = new Runnable() { public void run() { poner(v); } }; return it;
    }
    /** YouTube: el mismo video y, cuando arranca, el minuto donde quedo */
    static void poner(final Visto v) {
        new Thread(new Runnable() { public void run() { Yt.poner(v.titulo + (v.sub.isEmpty() ? "" : " " + v.sub), v.enlace); alMinuto(v); } }, "seguir").start();
    }
    private static void alMinuto(final Visto v) {
        final int yo = ++turno; if (v.pos < 20000 || v.terminado()) return; final long fin = SystemClock.uptimeMillis() + 60000, meta = Math.max(0, v.pos - 4000);
        while (yo == turno && SystemClock.uptimeMillis() < fin) { Cerebro.esperar(700); MediaController m = Media.current; if (m == null || !Media.playing || !v.pkg.equals(Media.pkg) || !Dicc.norm(Media.title).equals(Dicc.norm(v.titulo)) || v.dura > 0 && Math.abs(Media.dura - v.dura) > 4000) continue; // todavia es el anuncio, o no empezo
            Cerebro.esperar(900); PlaybackState s = m.getPlaybackState(); if (yo != turno || s == null || Media.posicion() > meta - 15000) return; if ((s.getActions() & PlaybackState.ACTION_SEEK_TO) == 0) return; m.getTransportControls().seekTo(meta); Orion.log("seguir viendo: vuelve al minuto " + Reflejo.reloj(meta / 1000)); return; }
    }
}
