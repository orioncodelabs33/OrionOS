package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Base64;

import com.orioncodelabs.ia.Dicc;
import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Personalizar: como se ve OrionOS. Se maneja desde el celular o hablandole a Orion, y se aplica al instante. Vive en su propio archivo. Las fotos y los
 * iconos se guardan achicados a la medida de una TV, y el fondo se arma una sola vez: uno propio cuesta lo mismo, o menos, que el original.
 */
final class Estilo {
    /** lo que cambia un tema; lo demas (orden, iconos propios, widgets, nombre) es de cada persona y un tema no lo toca */
    static final Set<String> DE_TEMA = new HashSet<>(Arrays.asList("tema", "acento", "acento2", "fondo", "foto", "pintura", "brillo", "desenfoque", "vineta", "paneo", "c1", "c2", "angulo", "estrellas", "constelacion", "efecto", "forma", "tinte", "barra_fondo", "reloj", "reloj_color", "tarjetas", "radio"));
    private static final Set<String> FONDO = new HashSet<>(Arrays.asList("fondo", "foto", "pintura", "brillo", "desenfoque", "vineta", "paneo", "c1", "c2", "angulo", "estrellas", "constelacion", "efecto", "marca", "marca_texto")), BARRA = new HashSet<>(Arrays.asList("forma", "tinte", "apps", "ocultas", "barra", "barra_fondo", "barra_lugar", "barra_nombres")), SOLO = new HashSet<>(Arrays.asList("auto_dia", "auto_noche", "rotar")); // estos no cambian nada en el momento
    private static final Map<String, String> OPC = new HashMap<>();
    static { OPC.put("fondo", "orion|foto|degrade|liso"); OPC.put("efecto", "|nieve|lluvia|luciernagas|burbujas|polvo"); OPC.put("forma", "redondo|circulo|cuadrado|suave|hexagono|gota"); OPC.put("tinte", "|mono|acento"); OPC.put("barra", "chico|normal|grande"); OPC.put("barra_lugar", "centro|izquierda|derecha"); OPC.put("reloj", "fino|grueso|digital|bloque|pincel"); OPC.put("reloj_color", "blanco|acento|degrade"); }
    private static final Object[][] NUM = {{"brillo", 20, 100}, {"desenfoque", 0, 24}, {"vineta", 0, 100}, {"angulo", 0, 360}, {"barra_fondo", 0, 100}, {"tarjetas", 0, 100}, {"radio", 2, 30}, {"reloj_tam", 60, 115}, {"rotar", 0, 1440}};
    static final String[] WID = {"sistema", "musica", "notas", "red", "clima", "frase", "foto"};

    private static JSONObject e = new JSONObject(); private static boolean leido;
    static File dir() { File d = new File(Orion.app.getFilesDir(), "estilo"); d.mkdirs(); return d; }
    private static File archivo() { return new File(Orion.app.getFilesDir(), "estilo.json"); }
    static synchronized JSONObject todo() { if (!leido && Orion.app != null) { leido = true; try { if (archivo().exists()) e = new JSONObject(Orion.read(new FileInputStream(archivo()))); } catch (Exception x) { Orion.log("estilo: " + x.getMessage()); e = new JSONObject(); } } return e; }
    static String s(String k, String d) { return todo().optString(k, d); }
    static int n(String k, int d) { return todo().optInt(k, d); }
    static boolean b(String k, boolean d) { return todo().optBoolean(k, d); }
    private static synchronized void guardar() { try { File p = new File(archivo().getPath() + ".tmp"); try (FileOutputStream o = new FileOutputStream(p)) { o.write(e.toString().getBytes("UTF-8")); } p.renameTo(archivo()); } catch (Exception x) { Orion.log("estilo: " + x.getMessage()); } }

    // ---------------- cambiar ----------------
    /** deja pasar solo lo conocido y dentro de lo razonable */
    private static Object sano(String k, Object v) {
        if (v == null || v == JSONObject.NULL) return null; if (OPC.containsKey(k)) { String t = String.valueOf(v); return Arrays.asList(OPC.get(k).split("\\|", -1)).contains(t) ? t : null; }
        for (Object[] q : NUM) if (q[0].equals(k)) try { return Math.max((Integer) q[1], Math.min((Integer) q[2], (int) Math.round(Double.parseDouble(String.valueOf(v))))); } catch (Exception x) { return null; }
        switch (k) {
            case "acento": case "acento2": case "c1": case "c2": { String t = String.valueOf(v).trim(); if (!t.matches("#[0-9A-Fa-f]{6}")) return null; return k.startsWith("c") ? oscuro(t) : t.toUpperCase(); }
            case "paneo": case "estrellas": case "constelacion": case "marca": case "barra_nombres": case "h24": case "segundos": return v instanceof Boolean ? v : "true".equals(String.valueOf(v));
            case "pintura": { String t = String.valueOf(v); return t.matches("[a-z]{3,14}\\|\\d{1,7}(\\|#[0-9A-Fa-f]{6}){4}") ? t : null; } // la receta de un fondo pintado: con ella otro celular lo repite igual
            case "marca_texto": return corto(v, 26); case "frase": return corto(v, 90); case "tema": case "auto_dia": case "auto_noche": { String t = corto(v, 30); return t.isEmpty() ? null : t; } case "foto": case "marco": { String t = new File(String.valueOf(v)).getName(); return new File(dir(), t).exists() ? t : null; }
            case "menu": case "menu_no": case "widgets": case "apps": case "ocultas": return v instanceof JSONArray || v instanceof JSONObject ? v : null;
        }
        return null;
    }
    private static String corto(Object v, int n) { String t = String.valueOf(v).replaceAll("\\s+", " ").trim(); return t.length() > n ? t.substring(0, n) : t; }
    /** el texto es blanco: un fondo muy claro se oscurece hasta que se lea */
    private static String oscuro(String h) { int c = Color.parseColor(h); float[] q = new float[3]; Color.colorToHSV(c, q); for (int i = 0; i < 40 && Color.luminance(c) > .17f; i++) { q[2] *= .95f; c = Color.HSVToColor(q); } return String.format("#%06X", c & 0xFFFFFF); }
    /** aplica cambios sueltos. Una clave en null vuelve al valor de fabrica */
    static void poner(JSONObject c) {
        boolean fondo = false, barra = false, resto = false; synchronized (Estilo.class) { todo(); for (Iterator<String> it = c.keys(); it.hasNext(); ) { String k = it.next(); Object v = sano(k, c.opt(k)); try { if (v == null) e.remove(k); else e.put(k, v); } catch (Exception ignored) { } if (FONDO.contains(k)) fondo = true; else if (BARRA.contains(k)) barra = true; else if (!SOLO.contains(k)) resto = true; } }
        if (c.has("auto_dia") || c.has("auto_noche")) Orion.prefs.edit().remove("estilo_turno").apply(); if (c.has("rotar")) Orion.prefs.edit().putLong("estilo_rota", System.currentTimeMillis()).apply(); if (!fondo && !barra && !resto) { guardar(); return; }
        if (fondo && (c.has("fondo") || c.has("foto")) && !Orion.str("ia_fondo", "").isEmpty()) Orion.prefs.edit().putString("ia_fondo_antes", Orion.str("ia_fondo", "")).putString("ia_fondo", "").apply(); // el que habia creado Orion deja su lugar
        piezas.clear(); guardar(); Orion.emit("estilo", resto ? "todo" : fondo && barra ? "todo" : fondo ? "fondo" : "barra");
    }
    /** cada tanto: el tema de dia o el de noche, y la foto que sigue. Solo hace algo cuando toca */
    static void mirar() {
        String d = s("auto_dia", ""), n = s("auto_noche", ""); if (!d.isEmpty() && !n.isEmpty()) { int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY), t = h >= 7 && h < 20 ? 1 : 0; if (t != Orion.prefs.getInt("estilo_turno", -1)) { Orion.prefs.edit().putInt("estilo_turno", t).apply(); Orion.log("tema de " + (t == 1 ? "día: " + d : "noche: " + n)); porNombre(t == 1 ? d : n); } }
        int r = n("rotar", 0); if (r == 0 || !fondo().equals("foto") || System.currentTimeMillis() - Orion.prefs.getLong("estilo_rota", 0) < r * 60000L) return; Orion.prefs.edit().putLong("estilo_rota", System.currentTimeMillis()).apply(); JSONArray f = fotos(); if (f.length() < 2) return; int i = 0; for (int k = 0; k < f.length(); k++) if (f.optString(k).equals(s("foto", ""))) i = k; poner(Orion.obj("foto", f.optString((i + 1) % f.length()), "pintura", JSONObject.NULL));
    }
    static boolean oculta(String p) { JSONArray a = todo().optJSONArray("ocultas"); if (a != null) for (int i = 0; i < a.length(); i++) if (a.optString(i).equals(p)) return true; return false; }
    static JSONObject deTema() { JSONObject o = new JSONObject(); for (String k : DE_TEMA) if (todo().has(k)) try { o.put(k, todo().get(k)); } catch (Exception ignored) { } return o; }
    /** pone un tema entero: primero vuelve todo lo suyo a fabrica */
    static void tema(String nombre, JSONObject t) { JSONObject c = new JSONObject(); try { for (String k : DE_TEMA) c.put(k, JSONObject.NULL); for (Iterator<String> it = t.keys(); it.hasNext(); ) { String k = it.next(); if (DE_TEMA.contains(k)) c.put(k, t.get(k)); } c.put("tema", nombre); } catch (Exception ignored) { } poner(c); }
    static JSONArray temas() { try { return new JSONArray(Orion.read(Orion.app.getAssets().open("ia/temas.json"))); } catch (Exception x) { return new JSONArray(); } }
    static JSONArray mios() { JSONArray a = todo().optJSONArray("mios"); return a == null ? new JSONArray() : a; }
    static synchronized void guardarTema(String nombre) throws Exception { nombre = corto(nombre, 30); if (nombre.isEmpty()) throw new Exception("Ponele un nombre"); JSONArray v = mios(), a = new JSONArray(); JSONObject t = deTema(); t.put("tema", nombre); a.put(Orion.obj("n", nombre, "e", t)); for (int i = 0; i < v.length() && a.length() < 12; i++) if (!v.getJSONObject(i).optString("n").equalsIgnoreCase(nombre)) a.put(v.get(i)); e.put("mios", a); e.put("tema", nombre); guardar(); }
    static synchronized void borrarTema(String nombre) throws Exception { JSONArray v = mios(), a = new JSONArray(); for (int i = 0; i < v.length(); i++) if (!v.getJSONObject(i).optString("n").equalsIgnoreCase(nombre)) a.put(v.get(i)); e.put("mios", a); guardar(); }
    /** busca un tema por nombre entre los propios y los que vienen */
    static boolean porNombre(String q) { String n = Dicc.norm(q); for (JSONArray l : new JSONArray[]{mios(), temas()}) for (int i = 0; i < l.length(); i++) { JSONObject t = l.optJSONObject(i); if (t != null && Dicc.norm(t.optString("n")).equals(n)) { tema(t.optString("n"), t.optJSONObject("e")); return true; } } return false; }
    static void fabrica() { synchronized (Estilo.class) { JSONArray m = mios(), f = todo().optJSONArray("fotos"); e = new JSONObject(); try { if (m.length() > 0) e.put("mios", m); if (f != null) e.put("fotos", f); } catch (Exception ignored) { } } piezas.clear(); guardar(); Orion.prefs.edit().putString("ia_fondo", "").apply(); Orion.emit("estilo", "todo"); }

    // ---------------- fotos e iconos que llegan del celular ----------------
    /** guarda una imagen ya recortada a su uso y devuelve su nombre. uso: fondo, marco o icono */
    static String imagen(byte[] d, String uso) throws Exception {
        BitmapFactory.Options z = new BitmapFactory.Options(); z.inJustDecodeBounds = true; BitmapFactory.decodeByteArray(d, 0, d.length, z); if (z.outWidth < 16 || z.outHeight < 16) throw new Exception("Eso no es una imagen que pueda usar"); boolean ico = uso.equals("icono"); int W = ico ? 192 : uso.equals("marco") ? 640 : 1920, H = ico ? 192 : uso.equals("marco") ? 314 : 1080;
        int s = 1; while (z.outWidth / (s * 2) >= W && z.outHeight / (s * 2) >= H) s *= 2; z.inJustDecodeBounds = false; z.inSampleSize = s; Bitmap b = BitmapFactory.decodeByteArray(d, 0, d.length, z); if (b == null) throw new Exception("No pude abrir esa imagen"); if (!ico) { float k = Math.min(1f, Math.max(b.getWidth() / (float) W, b.getHeight() / (float) H)); W = Math.round(W * k); H = Math.round(H * k); }
        Bitmap r = Bitmap.createBitmap(Math.max(1, W), Math.max(1, H), Bitmap.Config.ARGB_8888); cubrir(new Canvas(r), b, W, H, null); String n = (ico ? "i" : uso.equals("marco") ? "m" : "f") + System.currentTimeMillis() + (ico ? ".png" : ".jpg"); try (FileOutputStream o = new FileOutputStream(new File(dir(), n))) { r.compress(ico ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, 90, o); }
        if (uso.equals("fondo")) synchronized (Estilo.class) { JSONArray v = fotos(), a = new JSONArray(); a.put(n); for (int i = 0; i < v.length(); i++) if (a.length() < 8 || v.optString(i).equals(s("foto", ""))) a.put(v.get(i)); e.put("fotos", a); } barrer(); guardar(); return n;
    }
    static JSONArray fotos() { JSONArray a = todo().optJSONArray("fotos"), r = new JSONArray(); if (a != null) for (int i = 0; i < a.length(); i++) if (new File(dir(), a.optString(i)).exists()) r.put(a.optString(i)); return r; }
    static void borrarFoto(String f) { synchronized (Estilo.class) { JSONArray v = fotos(), a = new JSONArray(); for (int i = 0; i < v.length(); i++) if (!v.optString(i).equals(f)) a.put(v.optString(i)); try { e.put("fotos", a); } catch (Exception ignored) { } } new File(dir(), new File(f).getName()).delete(); if (f.equals(s("foto", ""))) poner(Orion.obj("fondo", JSONObject.NULL, "foto", JSONObject.NULL)); else guardar(); }
    /** tira las imagenes que ya nadie usa */
    private static void barrer() { String t = todo().toString(); File[] l = dir().listFiles(); if (l != null) for (File f : l) if (!t.contains(f.getName()) && System.currentTimeMillis() - f.lastModified() > 120000) f.delete(); }
    static void app(String pkg, JSONObject c) throws Exception { JSONObject a; synchronized (Estilo.class) { a = todo().optJSONObject("apps"); a = a == null ? new JSONObject() : new JSONObject(a.toString()); } JSONObject o = a.optJSONObject(pkg); if (o == null) o = new JSONObject(); for (String k : new String[]{"i", "n"}) if (c.has(k)) { String v = corto(c.isNull(k) ? "" : c.optString(k), k.equals("n") ? 24 : 40); if (v.isEmpty()) o.remove(k); else o.put(k, v); } if (o.length() == 0) a.remove(pkg); else a.put(pkg, o); poner(Orion.obj("apps", a)); }
    private static JSONObject deApp(String pkg) { JSONObject a = todo().optJSONObject("apps"); return a == null || pkg == null ? null : a.optJSONObject(pkg); }
    static String nombre(String pkg, String def) { JSONObject o = deApp(pkg); return o == null ? def : o.optString("n", def); }
    static Drawable icono(Context c, String pkg) { JSONObject o = deApp(pkg); if (o == null || !o.has("i")) return null; Bitmap b = BitmapFactory.decodeFile(new File(dir(), o.optString("i")).getPath()); return b == null ? null : new BitmapDrawable(c.getResources(), b); }
    static String chica(String f, int w, int h) { try { BitmapFactory.Options z = new BitmapFactory.Options(); z.inSampleSize = f.startsWith("i") ? 2 : 8; Bitmap b = BitmapFactory.decodeFile(new File(dir(), f).getPath(), z), r = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); if (b == null) return null; cubrir(new Canvas(r), b, w, h, null); ByteArrayOutputStream o = new ByteArrayOutputStream(); r.compress(f.startsWith("i") ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, 78, o); return Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP); } catch (Throwable x) { return null; } }
    private static void cubrir(Canvas cv, Bitmap b, float w, float h, Paint p) { float k = Math.max(w / b.getWidth(), h / b.getHeight()); Matrix m = new Matrix(); m.setScale(k, k); m.postTranslate((w - b.getWidth() * k) / 2, (h - b.getHeight() * k) / 2); if (p == null) p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG); cv.drawBitmap(b, m, p); }

    // ---------------- fondo ----------------
    static String fondo() { String f = s("fondo", "orion"); return f.equals("foto") && !new File(dir(), s("foto", "?")).exists() ? "orion" : f; }
    static boolean estrellas() { return b("estrellas", fondo().equals("orion")); }
    static boolean constelacion() { return b("constelacion", fondo().equals("orion")); }
    static boolean marca() { return b("marca", fondo().equals("orion")); }
    static boolean paneo() { return b("paneo", !fondo().equals("liso")); }
    /** el fondo completo, con brillo, desenfoque y sombra ya puestos: despues se dibuja de una. null = el cielo de Orion tal cual. Fuera del hilo principal */
    static Bitmap lienzo(int w, int h) {
        String f = fondo(); boolean cielo = f.equals("orion"); if (cielo && n("brillo", 100) >= 100 && n("desenfoque", 0) == 0) return null; int cw = Math.round(w * 1.035f), ch = Math.round(h * 1.035f);
        try {
            Bitmap r = Bitmap.createBitmap(cw, ch, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(r); Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
            if (cielo || f.equals("foto")) { Bitmap b; if (cielo) b = BitmapFactory.decodeStream(Orion.app.getAssets().open(w <= 1366 ? "space_720.jpg" : "space.jpg")); else { BitmapFactory.Options z = new BitmapFactory.Options(); z.inJustDecodeBounds = true; String a = new File(dir(), s("foto", "")).getPath(); BitmapFactory.decodeFile(a, z); int q = 1; while (z.outWidth / (q * 2) >= cw) q *= 2; z.inJustDecodeBounds = false; z.inSampleSize = q; b = BitmapFactory.decodeFile(a, z); }
                int de = n("desenfoque", 0); if (de > 0) { float k = 1f / (1 + de * .9f); Bitmap m = Bitmap.createScaledBitmap(b, Math.max(8, Math.round(b.getWidth() * Math.max(.5f, k * 2))), Math.max(8, Math.round(b.getHeight() * Math.max(.5f, k * 2))), true); while (m.getWidth() * .5f > b.getWidth() * k) m = Bitmap.createScaledBitmap(m, Math.max(8, m.getWidth() / 2), Math.max(8, m.getHeight() / 2), true); while (m.getWidth() < cw / 2) m = Bitmap.createScaledBitmap(m, m.getWidth() * 2, m.getHeight() * 2, true); b = m; } cubrir(cv, b, cw, ch, p);
            } else { int a = Color.parseColor(s("c1", "#0B1020")), z = f.equals("liso") ? a : Color.parseColor(s("c2", "#2A1748")); double g = Math.toRadians(n("angulo", 135)); float dx = (float) Math.sin(g), dy = (float) -Math.cos(g), l = (Math.abs(dx) * cw + Math.abs(dy) * ch) / 2; p.setShader(new LinearGradient(cw / 2f - dx * l, ch / 2f - dy * l, cw / 2f + dx * l, ch / 2f + dy * l, a, z, Shader.TileMode.CLAMP)); cv.drawRect(0, 0, cw, ch, p); p.setShader(null); grano(cv, cw, ch); }
            int osc = cielo ? Math.round((100 - n("brillo", 100)) * 2.2f) : f.equals("foto") ? Math.round((100 - n("brillo", 82)) * 2.2f) : 0; if (osc > 0) cv.drawColor(Math.min(225, osc) << 24);
            int v = n("vineta", f.equals("foto") ? 62 : 0); if (v > 0) { int k = Math.round(v * 2.1f) << 24; p.setShader(new LinearGradient(0, 0, cw * .62f, 0, k, 0, Shader.TileMode.CLAMP)); cv.drawRect(0, 0, cw, ch, p); p.setShader(new LinearGradient(0, ch, 0, ch * .66f, Math.round(v * 1.5f) << 24, 0, Shader.TileMode.CLAMP)); cv.drawRect(0, 0, cw, ch, p); }
            Bitmap q = Comp.enGpu(r); if (q != null) { r.recycle(); return q; } return r;
        } catch (Throwable x) { Orion.log("fondo propio: " + x.getMessage()); return null; }
    }
    /** un ruido apenas visible: sin el, un degrade oscuro se ve en franjas */
    private static void grano(Canvas cv, int w, int h) { int[] px = new int[128 * 128]; java.util.Random r = new java.util.Random(5); for (int i = 0; i < px.length; i++) { int a = r.nextInt(9); px[i] = r.nextBoolean() ? a << 24 | 0xFFFFFF : a << 24; } Paint p = new Paint(); p.setShader(new BitmapShader(Bitmap.createBitmap(px, 128, 128, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)); cv.drawRect(0, 0, w, h, p); }

    // ---------------- iconos de la barra ----------------
    private static final Map<String, Bitmap> piezas = new HashMap<>();
    private static Path forma(String f, float l) {
        Path p = new Path(); float m = l / 2; switch (f) {
            case "circulo": p.addCircle(m, m, m, Path.Direction.CW); break; case "cuadrado": p.addRoundRect(0, 0, l, l, l * .08f, l * .08f, Path.Direction.CW); break;
            case "suave": for (int i = 0; i <= 90; i++) { double t = i * Math.PI / 45, c = Math.cos(t), s = Math.sin(t); float x = m + (float) (Math.signum(c) * Math.pow(Math.abs(c), .42) * m), y = m + (float) (Math.signum(s) * Math.pow(Math.abs(s), .42) * m); if (i == 0) p.moveTo(x, y); else p.lineTo(x, y); } p.close(); break;
            case "hexagono": { float r = l * .11f; float[][] v = new float[6][]; for (int i = 0; i < 6; i++) { double t = Math.PI / 6 + i * Math.PI / 3; v[i] = new float[]{m + (float) Math.cos(t) * m * 1.02f, m + (float) Math.sin(t) * m * 1.02f}; } for (int i = 0; i < 6; i++) { float[] a = v[(i + 5) % 6], b = v[i], c = v[(i + 1) % 6]; float d1 = r / (float) Math.hypot(a[0] - b[0], a[1] - b[1]), d2 = r / (float) Math.hypot(c[0] - b[0], c[1] - b[1]); float x1 = b[0] + (a[0] - b[0]) * d1, y1 = b[1] + (a[1] - b[1]) * d1, x2 = b[0] + (c[0] - b[0]) * d2, y2 = b[1] + (c[1] - b[1]) * d2; if (i == 0) p.moveTo(x1, y1); else p.lineTo(x1, y1); p.quadTo(b[0], b[1], x2, y2); } p.close(); break; }
            case "gota": p.addRoundRect(0, 0, l, l, new float[]{m, m, m, m, l * .10f, l * .10f, m, m}, Path.Direction.CW); break;
            default: p.addRoundRect(0, 0, l, l, l * .29f, l * .29f, Path.Direction.CW);
        } return p;
    }
    /** hace falta dibujarlo aparte: tiene otra forma, otro color o una imagen propia */
    static boolean especial(Item it) { return !s("forma", "redondo").equals("redondo") || !s("tinte", "").isEmpty() || deApp(it.pkg) != null && deApp(it.pkg).has("i"); }
    static Bitmap pieza(Context c, Item it, int lado) {
        String f = s("forma", "redondo"), ti = s("tinte", ""), k = it.type + it.pkg + it.iconName + it.action + "|" + f + ti + lado + Ui.violet; Bitmap ya = piezas.get(k); if (ya != null) return ya; JSONObject mia = deApp(it.pkg); boolean propia = mia != null && mia.has("i");
        Bitmap b = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888), r = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(b); int base = 0xFF151A2C; if (ti.equals("acento")) { Paint p = new Paint(); p.setShader(new LinearGradient(0, 0, lado, lado, Ui.mix(Ui.violet, 0xFF0A0C18, .35f), Ui.mix(Ui.blue, 0xFF0A0C18, .62f), Shader.TileMode.CLAMP)); cv.drawRect(0, 0, lado, lado, p); } else cv.drawColor(ti.equals("mono") ? 0xFF2A2D36 : it.icon == null && it.banner == null && !"pc".equals(it.type) ? 0xFF2B3042 : base);
        ColorMatrixColorFilter gris = null; if (!ti.isEmpty()) { ColorMatrix m = new ColorMatrix(); m.setSaturation(0); if (ti.equals("acento")) { int q = Ui.mix(Ui.violet, 0xFFFFFFFF, .62f); ColorMatrix z = new ColorMatrix(); z.setScale(Color.red(q) / 255f * 1.12f, Color.green(q) / 255f * 1.12f, Color.blue(q) / 255f * 1.12f, 1); m.postConcat(z); } gris = new ColorMatrixColorFilter(m); }
        Drawable d = "pc".equals(it.type) && it.icon == null ? c.getDrawable(R.drawable.orion_pc) : it.icon != null && it.icon.getIntrinsicWidth() > 1 ? it.icon : it.banner; boolean estandarte = d != null && d == it.banner && it.icon != d, lleno = propia || "pc".equals(it.type) || estandarte; int bor = lleno || d == null ? 0 : borde(d); if (bor != 0) { lleno = true; if (ti.isEmpty()) cv.drawColor(bor); }
        if (d != null) { d = d.getConstantState() == null ? d : d.getConstantState().newDrawable().mutate(); float iw = Math.max(1, d.getIntrinsicWidth()), ih = Math.max(1, d.getIntrinsicHeight()), z = lleno ? Math.max(lado / iw, lado / ih) : Math.min(lado / iw, lado / ih); if (!lleno && (f.equals("hexagono") || f.equals("circulo") || f.equals("gota"))) z *= .80f; int w = Math.round(iw * z), h = Math.round(ih * z); d.setBounds((lado - w) / 2, (lado - h) / 2, (lado - w) / 2 + w, (lado - h) / 2 + h); if (gris != null) d.setColorFilter(gris); d.draw(cv); }
        else { Bitmap g = Ui.icon(c, it.iconName == null ? "app-window" : it.iconName); if (g != null) { int t = Math.round(lado * .47f); Paint p = new Paint(Paint.FILTER_BITMAP_FLAG); p.setColorFilter(new android.graphics.PorterDuffColorFilter(Ui.TXT, android.graphics.PorterDuff.Mode.SRC_IN)); cv.drawBitmap(g, null, new android.graphics.Rect((lado - t) / 2, (lado - t) / 2, (lado + t) / 2, (lado + t) / 2), p); } }
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG); p.setShader(new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)); new Canvas(r).drawPath(forma(f, lado), p); piezas.put(k, r); return r;
    }
    /** si el dibujo llega hasta los cuatro bordes, el color que tiene ahi: asi el icono llena la forma entera sin que se note el recorte. 0 = tiene aire alrededor */
    private static int borde(Drawable o) {
        try {
            Drawable d = o.getConstantState() == null ? o : o.getConstantState().newDrawable().mutate(); Bitmap b = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888); d.setBounds(0, 0, 32, 32); d.draw(new Canvas(b)); int r = 0, g = 0, a = 0, n = 0, m = 0;
            for (int k = 10; k <= 21; k++) for (int[] q : new int[][]{{2, k}, {29, k}, {k, 2}, {k, 29}}) { int c = b.getPixel(q[0], q[1]); n++; if (Color.alpha(c) < 230) continue; m++; r += Color.red(c); g += Color.green(c); a += Color.blue(c); }
            b.recycle(); return m < n * .93f ? 0 : Color.rgb(r / m, g / m, a / m);
        } catch (Throwable x) { return 0; }
    }
    /** el aro del foco sigue la forma del icono */
    static Drawable aro(final float grueso) { final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(grueso); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(0xFFFFFFFF); return new Drawable() { @Override public void draw(Canvas c) { android.graphics.Rect b = getBounds(); c.save(); c.translate(b.left + grueso / 2, b.top + grueso / 2); c.drawPath(forma(s("forma", "redondo"), b.width() - grueso), p); c.restore(); } @Override public void setAlpha(int a) { p.setAlpha(a); } @Override public void setColorFilter(android.graphics.ColorFilter f) { p.setColorFilter(f); } @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; } }; }

    // ---------------- orden ----------------
    /** las secciones del menu, en el orden elegido. Inicio y Orion estan siempre */
    static int[] menu() {
        List<Integer> l = new ArrayList<>(); JSONArray o = todo().optJSONArray("menu"), no = todo().optJSONArray("menu_no"); Set<Integer> fuera = new HashSet<>(); if (no != null) for (int i = 0; i < no.length(); i++) fuera.add(no.optInt(i, -1)); fuera.remove(0); fuera.remove(5);
        if (o != null) for (int i = 0; i < o.length(); i++) { int k = o.optInt(i, -1); if (k >= 0 && k < 6 && !l.contains(k)) l.add(k); } for (int k = 0; k < 6; k++) if (!l.contains(k)) l.add(k); l.removeAll(fuera); int[] r = new int[l.size()]; for (int i = 0; i < r.length; i++) r[i] = l.get(i); return r;
    }
    /** los widgets del inicio, hasta cuatro */
    static List<String> widgets() { List<String> l = new ArrayList<>(), todos = Arrays.asList(WID); JSONArray o = todo().optJSONArray("widgets"); if (o != null) { for (int i = 0; i < o.length() && l.size() < 4; i++) if (todos.contains(o.optString(i)) && !l.contains(o.optString(i))) l.add(o.optString(i)); return l; } for (int i = 0; i < 4; i++) if (Cerebro.ve("widget_" + WID[i])) l.add(WID[i]); return l; }
    /** Orion saca o agrega uno sin tocar el orden */
    static void widget(String w, boolean si) { if (todo().optJSONArray("widgets") == null) return; List<String> l = widgets(); l.remove(w); if (si) { if (l.size() >= 4) l.remove(3); l.add(w); } poner(Orion.obj("widgets", new JSONArray(l))); }

    // ---------------- letras ----------------
    private static final Map<String, Typeface> LETRAS = new HashMap<>();
    static Typeface reloj(Context c) { String r = s("reloj", "fino"); if (r.equals("fino")) return Ui.light; if (r.equals("grueso")) return Ui.bold; Typeface t = LETRAS.get(r); if (t == null) { try { t = Typeface.createFromAsset(c.getAssets(), "ia/fuente_" + (r.equals("digital") ? "tecno" : r) + ".ttf"); } catch (Exception x) { t = Ui.light; } LETRAS.put(r, t); } return t; }
    static float relojTam() { String r = s("reloj", "fino"); return 70f * n("reloj_tam", 100) / 100f * (r.equals("digital") ? .86f : r.equals("bloque") ? .92f : r.equals("grueso") ? .94f : r.equals("pincel") ? 1.02f : 1f); }

    // ---------------- lo que ve el celular ----------------
    private static final Map<String, JSONArray> crudos = new java.util.concurrent.ConcurrentHashMap<>();
    /** el icono tal cual, para que la vista previa del celular sea igual a la barra: [imagen, tiene aire alrededor] */
    private static JSONArray crudo(String k, Drawable icono, Drawable estandarte) {
        JSONArray ya = crudos.get(k); if (ya != null) return ya; Drawable d = icono != null && icono.getIntrinsicWidth() > 1 ? icono : estandarte; if (d == null) return null;
        try { boolean es = d == estandarte; int bor = es ? 0 : borde(d), l = 96; Bitmap b = Bitmap.createBitmap(l, l, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(b); cv.drawColor(bor != 0 ? bor : 0xFF151A2C); float iw = Math.max(1, d.getIntrinsicWidth()), ih = Math.max(1, d.getIntrinsicHeight()), z = es ? Math.max(l / iw, l / ih) : Math.min(l / iw, l / ih); int w = Math.round(iw * z), h = Math.round(ih * z); d.setBounds((l - w) / 2, (l - h) / 2, (l - w) / 2 + w, (l - h) / 2 + h); d.draw(cv);
            ByteArrayOutputStream o = new ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.JPEG, 84, o); JSONArray r = new JSONArray().put(Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP)).put(!es && bor == 0); crudos.put(k, r); return r; } catch (Throwable x) { return null; }
    }
    static JSONObject paraCelular() throws Exception {
        JSONObject o = new JSONObject(); JSONObject x = new JSONObject(todo().toString()); x.remove("mios"); x.remove("fotos"); o.put("e", x); o.put("temas", temas()); o.put("mios", mios()); JSONArray f = new JSONArray(), v = fotos(); for (int i = 0; i < v.length(); i++) { String m = chica(v.optString(i), 240, 135); if (m != null) f.put(Orion.obj("f", v.optString(i), "m", m)); } o.put("fotos", f); if (!s("marco", "").isEmpty()) o.put("marco", chica(s("marco", ""), 240, 118));
        JSONObject ap = todo().optJSONObject("apps"), ic = new JSONObject(); if (ap != null) for (Iterator<String> it = ap.keys(); it.hasNext(); ) { String p = it.next(), i = ap.getJSONObject(p).optString("i"); if (!i.isEmpty()) ic.put(p, chica(i, 96, 96)); } o.put("iconos", ic);
        JSONArray fav = Orion.cfg().optJSONArray("favoritos"), ba = new JSONArray(); for (int i = 0; fav != null && i < fav.length(); i++) { JSONObject q = fav.getJSONObject(i); Item it = Item.from(Orion.app, q); if (it == null) continue; JSONObject w = Orion.obj("q", q, "n", it.title, "p", it.pkg == null ? "" : it.pkg, "t", it.type, "g", it.iconName == null ? "" : it.iconName); if (it.pkg == null && it.icon != null) w.put("m", crudo("a:" + it.action, it.icon, null)); ba.put(w); } o.put("barra", ba);
        JSONObject cr = new JSONObject(); android.content.pm.PackageManager pm = Orion.app.getPackageManager(); Set<String> ps = new HashSet<>(); for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(new android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) ps.add(ri.activityInfo.packageName); for (int i = 0; i < ba.length(); i++) if (!ba.getJSONObject(i).optString("p").isEmpty()) ps.add(ba.getJSONObject(i).optString("p"));
        for (String p : ps) { Drawable a = null, b = null; try { a = pm.getApplicationIcon(p); } catch (Exception ignored) { } try { b = pm.getApplicationBanner(p); } catch (Exception ignored) { } JSONArray m = crudo(p, a, b); if (m != null) cr.put(p, m); } o.put("crudos", cr);
        JSONArray m = new JSONArray(); for (int k : menu()) m.put(k); o.put("menu", m); o.put("widgets", new JSONArray(widgets())); JSONObject ini = Orion.cfg.optJSONObject("inicio"); o.put("inicio", ini == null ? new JSONObject() : ini); o.put("operador", Orion.cfg.optString("operador")); o.put("saludo", Orion.greeting()); o.put("clima", DeskHome.wTemp); o.put("acento", s("acento", Orion.cfg.optString("acento", "#5B8CFF"))); o.put("acento2", s("acento2", Orion.cfg.optString("acento2", "#9DB8FF"))); o.put("creado", !Orion.str("ia_fondo", "").isEmpty()); o.put("reloj", Orion.flag("ia_reloj_grande", true)); return o;
    }

    // ---------------- lo disena Orion ----------------
    private static final String GUIA = "Sos el diseñador visual de OrionOS, la pantalla de inicio de una TV. La persona describe un estilo y vos devolvés UN SOLO JSON que lo logra, coherente y elegante. Claves y valores permitidos:\n"
            + "nombre: 1 a 3 palabras en español. fondo: \"degrade\", \"liso\" u \"orion\" (cielo real con la constelación). c1 y c2: hex oscuros, el texto encima es blanco. angulo: 0 a 360. efecto: \"\", \"nieve\", \"lluvia\", \"luciernagas\", \"burbujas\" o \"polvo\". estrellas y constelacion: true o false. acento y acento2: hex vivos que se destaquen sobre el fondo y combinen entre sí. reloj: \"fino\", \"grueso\", \"digital\", \"bloque\" o \"pincel\". reloj_color: \"blanco\", \"acento\" o \"degrade\". forma (de los íconos): \"redondo\", \"circulo\", \"cuadrado\", \"suave\", \"hexagono\" o \"gota\". tinte (de los íconos): \"\", \"mono\" o \"acento\"; usalo solo si el estilo lo pide. radio (esquinas): 2 a 30. tarjetas y barra_fondo (opacidad): 30 a 90.\n"
            + "Elegí colores con intención, no los obvios. Usá efecto solo si suma al clima del pedido. Sin comentarios ni texto fuera del JSON.";
    static Cerebro.R crear(String pedido) throws Exception {
        if (pedido.trim().isEmpty()) return Cerebro.R.di("Dígame qué estilo le gustaría, por ejemplo: cyberpunk rojo, bosque de noche o elegante en negro y dorado."); if (porNombre(pedido)) return Cerebro.R.di2("listo", "Tema " + s("tema", pedido) + " aplicado.");
        if (Cerebro.ia == null || !Cerebro.ia.lista()) return Cerebro.R.mal("clave_mal", "Para diseñar un estilo nuevo necesito mis nodos. Sin ellos puedo poner los temas que ya vienen: Aurora, Neón, Carbón, Atardecer, Océano, Invierno, Bosque, Dorado o Cereza.");
        List<String[]> m = new ArrayList<>(); m.add(new String[]{"user", "Estilo pedido: " + pedido}); JSONObject t = null; for (int i = 0; i < 2 && t == null; i++) try { Ia.Respuesta r = Cerebro.ia.pedir(Ia.FONDO, GUIA, m, true, 900); t = Ia.json(r.texto); Orion.log("estilo de " + r.modelo + " en " + r.ms + " ms"); } catch (Ia.Falla x) { return x.codigo == 429 ? Cerebro.R.mal("limite", Voz.texto("limite")) : Cerebro.R.mal("fallo", null); } catch (Exception x) { Orion.log("estilo: " + x.getMessage()); }
        if (t == null || !t.has("acento") && !t.has("c1")) return Cerebro.R.mal("fallo", "No me salió ese estilo. Probá describirlo de otra manera."); String n = corto(t.optString("nombre", pedido), 30); if (n.isEmpty()) n = "A tu gusto"; t.remove("nombre"); tema(n, t); return Cerebro.R.di2("listo", "Listo, así queda " + n + ".");
    }
}
