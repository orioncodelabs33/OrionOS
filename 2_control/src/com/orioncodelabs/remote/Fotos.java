package com.orioncodelabs.remote;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.webkit.WebResourceResponse;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Las fotos de las apps en alta calidad. La TV las manda de 96 puntos de ancho y en el celular se ven borrosas, asi que cada una se busca en la
 * ficha publica de Google Play, se arma la tarjeta en 16:9 y queda guardada: con las veces siguientes no se usa internet.
 */
final class Fotos {
    /** direccion interna: la contesta la propia app con el archivo guardado, nunca sale a la red */
    static final String CASA = "https://fotos.orion/";
    interface Listo { void llegaron(JSONArray l); }
    private static final ExecutorService cola = Executors.newFixedThreadPool(3);
    private static final Set<String> yendo = Collections.synchronizedSet(new HashSet<String>());
    private static final long DIA = 24 * 3600000L;
    private static final Pattern FOTO = Pattern.compile("property=\"og:image\" content=\"(https://[a-z0-9-]+\\.googleusercontent\\.com/[A-Za-z0-9_-]+)");
    static final int W = 768, H = 432, L = 512;

    private static File dir(Context c) { File d = new File(c.getFilesDir(), "fotos"); d.mkdirs(); return d; }
    private static JSONObject dato(String p, File b) { return Enlace.o("p", p, "b", CASA + "b/" + p + "?" + b.lastModified() / 1000, "i", CASA + "i/" + p + "?" + b.lastModified() / 1000); }

    /** contesta enseguida con las guardadas y despues avisa por cada una que llega */
    static void pedir(final Context c, String lista, final Listo l) {
        final JSONArray ya = new JSONArray(); final File d = dir(c); long t = System.currentTimeMillis();
        try {
            JSONArray a = new JSONArray(lista);
            for (int i = 0; i < a.length() && i < 200; i++) {
                final String p = a.getString(i); if (!p.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+") || p.length() > 120) continue;
                final File b = new File(d, p + ".b"), no = new File(d, p + ".no"); if (b.length() > 0) ya.put(dato(p, b));
                if (b.length() > 0 && t - b.lastModified() < 45 * DIA || no.exists() && t - no.lastModified() < 4 * DIA || !yendo.add(p)) continue;
                cola.execute(new Runnable() { public void run() { try { if (trae(d, p)) { no.delete(); l.llegaron(new JSONArray().put(dato(p, b))); } else no.createNewFile(); } catch (Throwable e) { android.util.Log.w("Orion", "foto " + p + ": " + e); } finally { yendo.remove(p); } } });
            }
        } catch (Exception e) { android.util.Log.w("Orion", "fotos: " + e); }
        if (ya.length() > 0) l.llegaron(ya);
    }

    static WebResourceResponse dar(Context c, Uri u) {
        String s = u.getPath(); Map<String, String> h = new HashMap<>(); h.put("Access-Control-Allow-Origin", "*"); h.put("Cache-Control", "max-age=31536000");
        try { if (s != null && s.matches("/[bi]/[A-Za-z0-9_.]+") && !s.contains("..")) return new WebResourceResponse("image/webp", null, 200, "OK", h, new FileInputStream(new File(dir(c), s.substring(3) + "." + s.charAt(1)))); } catch (Exception ignored) { }
        return new WebResourceResponse("text/plain", "utf-8", 404, "No", h, new ByteArrayInputStream(new byte[0]));
    }

    private static byte[] baja(String u, int max) throws Exception {
        HttpURLConnection k = (HttpURLConnection) new URL(u).openConnection(); k.setConnectTimeout(9000); k.setReadTimeout(15000); k.setRequestProperty("Accept-Language", "es"); k.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android " + Build.VERSION.RELEASE + ") AppleWebKit/537.36 Chrome Mobile");
        try { int c = k.getResponseCode(); if (c == 404) return null; if (c != 200) throw new java.io.IOException("respuesta " + c); InputStream e = k.getInputStream(); ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[16384]; for (int n; (n = e.read(b)) > 0; ) { o.write(b, 0, n); if (o.size() > max) return null; } return o.toByteArray(); } finally { k.disconnect(); }
    }
    private static boolean trae(File d, String p) throws Exception {
        String id = p.equals("com.google.android.youtube.tvkids") ? "com.google.android.apps.youtube.kids" : p;
        byte[] f = baja("https://play.google.com/store/apps/datasafety?hl=es&id=" + id, 4 << 20); if (f == null) return false;
        Matcher m = FOTO.matcher(new String(f, "ISO-8859-1")); if (!m.find()) return false;
        byte[] g = baja(m.group(1) + "=s" + L + "-rw", 3 << 20); Bitmap ic = g == null ? null : BitmapFactory.decodeByteArray(g, 0, g.length); if (ic == null || ic.getWidth() < 96) return false;
        Bitmap[] r = arma(ic); guarda(r[1], new File(d, p + ".i")); guarda(r[0], new File(d, p + ".b")); return true;
    }
    private static void guarda(Bitmap b, File f) throws Exception { File t = new File(f.getPath() + ".tmp"); try (FileOutputStream o = new FileOutputStream(t)) { b.compress(Build.VERSION.SDK_INT >= 30 ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP, 93, o); } if (!t.renameTo(f)) throw new Exception("no se pudo guardar"); }

    // ---------- dibujo: de un icono cuadrado a una tarjeta 16:9 y a un cuadrado sin transparencias ----------
    static Bitmap[] arma(Bitmap ic) {
        int n = 48; Bitmap ch = Bitmap.createScaledBitmap(ic, n, n, true); int[] x = new int[n * n]; ch.getPixels(x, 0, n, 0, 0, n, n);
        int hueco = 0; for (int i = 0; i < n; i++) { for (int q : new int[]{x[i], x[(n - 1) * n + i], x[i * n], x[i * n + n - 1]}) if ((q >>> 24) < 200) hueco++; }
        Bitmap b = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888), s = Bitmap.createBitmap(L, L, Bitmap.Config.ARGB_8888); Canvas k = new Canvas(b), z = new Canvas(s); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        if (hueco < n * 4 * .08f) { // el icono llena el cuadrado
            z.drawBitmap(ic, null, new Rect(0, 0, L, L), p); double as = 0; for (int i = 1; i < n; i++) for (int c : new int[]{1, n - 2}) as += dif(x[i * n + c], x[(i - 1) * n + c]); as /= (n - 1) * 2;
            int m = (W - H) / 2, w = ic.getWidth(), h = ic.getHeight(), a = Math.max(1, w / 90);
            if (as < 9) { // bordes parejos: el color sigue hasta el borde de la tarjeta y el logo queda en el medio
                k.drawBitmap(ic, new Rect(a, 0, a * 2, h), new Rect(0, 0, m + 1, H), p); k.drawBitmap(ic, new Rect(w - a * 2, 0, w - a, h), new Rect(W - m - 1, 0, W, H), p); k.drawBitmap(ic, new Rect(a, 0, w - a, h), new Rect(m, 0, W - m, H), p);
            } else { // una ilustracion: de fondo ella misma desenfocada
                Bitmap f = Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(ic, 10, 10, true), 80, 80, true); k.drawBitmap(f, new Rect(8, 22, 72, 58), new Rect(0, 0, W, H), p); k.drawColor(0x55060A18); int t = H * 66 / 100; redondo(k, ic, (W - t) / 2f, (H - t) / 2f, t, t * .22f);
            }
        } else { // una figura suelta: se le pone un fondo de su mismo color
            double r = 0, g = 0, v = 0, q = 0, lu = 0, no = 0; int x0 = n, y0 = n, x1 = 0, y1 = 0;
            for (int i = 0; i < n * n; i++) { int c = x[i], al = c >>> 24; if (al < 90) continue; int R = c >> 16 & 255, G = c >> 8 & 255, B = c & 255; double sa = Math.max(R, Math.max(G, B)) - Math.min(R, Math.min(G, B)), o = 3 + sa; r += R * o; g += G * o; v += B * o; q += o; lu += .299 * R + .587 * G + .114 * B; no++; x0 = Math.min(x0, i % n); x1 = Math.max(x1, i % n + 1); y0 = Math.min(y0, i / n); y1 = Math.max(y1, i / n + 1); }
            if (no == 0) { x0 = y0 = 0; x1 = y1 = n; q = no = 1; } r /= q; g /= q; v /= q; lu /= no; double sat = Math.max(r, Math.max(g, v)) - Math.min(r, Math.min(g, v)); boolean claro = sat < 55 && lu < 125; int c1 = claro ? 0xFFF1F4FB : mez(r, g, v, .30, 20, 24, 44), c2 = claro ? 0xFFD5DCEB : mez(r, g, v, .10, 9, 11, 21);
            float f = ic.getWidth() / (float) n; Rect o = new Rect(Math.round(x0 * f), Math.round(y0 * f), Math.round(x1 * f), Math.round(y1 * f)); float an = o.width(), al = o.height();
            fondo(k, W, H, c1, c2); float e = Math.min(H * .60f / al, W * .56f / an); k.drawBitmap(ic, o, new RectF((W - an * e) / 2, (H - al * e) / 2, (W + an * e) / 2, (H + al * e) / 2), p);
            fondo(z, L, L, c1, c2); e = Math.min(L * .68f / al, L * .74f / an); z.drawBitmap(ic, o, new RectF((L - an * e) / 2, (L - al * e) / 2, (L + an * e) / 2, (L + al * e) / 2), p);
        }
        return new Bitmap[]{b, s};
    }
    private static double dif(int a, int b) { return (Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255))) / 3.0; }
    private static int mez(double r, double g, double b, double k, int R, int G, int B) { return 0xFF000000 | (int) (r * k + R * (1 - k)) << 16 | (int) (g * k + G * (1 - k)) << 8 | (int) (b * k + B * (1 - k)); }
    private static void fondo(Canvas k, int w, int h, int a, int b) { Paint p = new Paint(Paint.DITHER_FLAG); p.setShader(new LinearGradient(0, 0, w * .7f, h, a, b, Shader.TileMode.CLAMP)); k.drawRect(0, 0, w, h, p); }
    private static void redondo(Canvas k, Bitmap ic, float x, float y, float t, float r) { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG); BitmapShader s = new BitmapShader(ic, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP); Matrix m = new Matrix(); m.setScale(t / ic.getWidth(), t / ic.getHeight()); m.postTranslate(x, y); s.setLocalMatrix(m); p.setShader(s); k.drawRoundRect(new RectF(x, y, x + t, y + t), r, r, p); }
    private Fotos() { }
}
