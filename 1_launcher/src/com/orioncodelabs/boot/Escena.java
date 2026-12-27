package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Dibuja lo que la IA describe: una lista de formas, colores y movimientos (JSON). No ejecuta codigo: solo datos con limites,
 * asi una respuesta rara de la IA nunca puede romper la TV. Sirve para dibujos, mascotas, paneles y fondos.
 */
final class Escena extends View {
    static final int MAX = 90;
    final JSONObject esc; final boolean fondo; final JSONArray capas;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), g = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF(); private final Path path = new Path();
    private final long t0 = SystemClock.uptimeMillis(); private boolean corre; private final float alto;
    private final float[] az = new float[600];
    float dim = 1f;
    private android.graphics.Bitmap au; private int[] apx; private float[] af;

    Escena(Context c, JSONObject e, boolean fondo) {
        super(c); esc = e; this.fondo = fondo; JSONArray a = e.optJSONArray("capas"); capas = a == null ? new JSONArray() : a;
        corre = !fondo;
        alto = fondo ? 720 : lim(e.optDouble("alto", 240), 60, 600);
        Random rr = new Random(e.optString("nombre", "x").hashCode()); for (int i = 0; i < az.length; i++) az[i] = rr.nextFloat();
        g.setStyle(Paint.Style.STROKE); g.setStrokeCap(Paint.Cap.ROUND); g.setStrokeJoin(Paint.Join.ROUND);
    }
    static float lim(double v, double a, double b) { return Double.isNaN(v) ? (float) a : (float) Math.max(a, Math.min(b, v)); }
    static int col(String s, int def) { try { if (s == null || s.isEmpty()) return def; if (s.length() == 4 && s.charAt(0) == '#') s = "#" + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2) + s.charAt(3) + s.charAt(3); return Color.parseColor(s); } catch (Exception e) { return def; } }
    void correr(boolean on) { if (corre == on) return; corre = on; if (fondo) { if (on) Pulso.poner(this); else Pulso.sacar(this); } else if (on) invalidate(); }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if (fondo && corre) Pulso.poner(this); }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); Pulso.sacar(this); }


    /** valida lo que mando la IA; null si no sirve */
    static JSONObject sana(JSONObject e) {
        if (e == null) return null; JSONArray a = e.optJSONArray("capas"); if (a == null || a.length() == 0) return null;
        JSONArray b = new JSONArray(); for (int i = 0; i < a.length() && b.length() < MAX; i++) { JSONObject o = a.optJSONObject(i); if (o != null && !o.optString("t").isEmpty()) b.put(o); }
        if (b.length() == 0) return null; try { e.put("capas", b); } catch (Exception ignored) { } return e;
    }

    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight(), t = (SystemClock.uptimeMillis() - t0) / 1000f; if (w < 2) return;
        cv.save();
        float s = h / alto; cv.translate(w / 2, h / 2); cv.scale(s, s);
        if (!fondo) { JSONObject m = esc.optJSONObject("mueve"); if (m != null && !"quieto".equals(m.optString("tipo"))) { float sg = lim(m.optDouble("seg", 4), .5, 60); cv.translate((float) Math.sin(t * 6.283 / (sg * 1.7)) * lim(m.optDouble("x", 6), 0, 60), (float) Math.sin(t * 6.283 / sg) * lim(m.optDouble("y", 8), 0, 60)); } cv.scale(.9f, .9f); }
        float W2 = w / s / 2, H2 = alto / 2;
        for (int i = 0; i < capas.length(); i++) { JSONObject k = capas.optJSONObject(i); if (k != null) try { capa(cv, k, t, W2, H2, i); } catch (Exception ignored) { } }
        cv.restore();
        if (dim < 1) cv.drawColor(Color.argb(Math.round(255 * (1 - dim)), 0, 0, 0));
        if (!fondo && corre && isShown()) postInvalidateDelayed(45);
    }
    @Override protected void onVisibilityChanged(View v, int vis) { super.onVisibilityChanged(v, vis); if (vis == VISIBLE && corre) invalidate(); }

    private float n(JSONObject k, String a, double d) { return lim(k.optDouble(a, d), -2000, 2000); }
    private void capa(Canvas cv, JSONObject k, float t, float W2, float H2, int ix) {
        String tipo = k.optString("t"); float x = n(k, "x", 0), y = n(k, "y", 0), seg = lim(k.optDouble("seg", 3), .2, 120), fase = n(k, "fase", 0); double w = 6.283 * t / seg + fase;
        float al = lim(k.optDouble("a", 1), 0, 1); int c = col(k.optString("c"), 0xFFFFFFFF);
        cv.save();
        cv.translate(x + n(k, "ox", 0) * (float) Math.sin(w), y + n(k, "oy", 0) * (float) Math.sin(w + 1.1));
        float gi = n(k, "gira", 0); if (gi != 0) cv.rotate((gi * t) % 360); float ang = n(k, "ang", 0) + n(k, "balancea", 0) * (float) Math.sin(w); if (ang != 0) cv.rotate(ang);
        float la = lim(k.optDouble("late", 0), 0, 1); if (la > 0) { float q = 1 + la * (float) Math.sin(w); cv.scale(q, q); }
        double pa = k.optDouble("parpadea", 0); if (pa > .3) { double u = t % pa; if (u < .16) cv.scale(1, Math.max(.06f, (float) (Math.abs(u - .08) / .08))); }
        p.setShader(null); p.setColor(c); p.setAlpha(Math.round(Color.alpha(c) * al)); g.setShader(null); g.setColor(c); g.setAlpha(p.getAlpha()); g.setStrokeWidth(lim(k.optDouble("g", 4), .3, 200));
        boolean linea = k.optBoolean("borde");
        String c2 = k.optString("c2");
        switch (tipo) {
            case "circulo": case "elipse": {
                float rx = lim(k.optDouble("rx", k.optDouble("r", 20)), 0, 2000), ry = lim(k.optDouble("ry", k.optDouble("r", rx)), 0, 2000);
                if (!c2.isEmpty()) p.setShader(new RadialGradient(-rx * .3f, -ry * .35f, Math.max(1, Math.max(rx, ry) * 1.5f), c, col(c2, c), Shader.TileMode.CLAMP));
                r.set(-rx, -ry, rx, ry); cv.drawOval(r, linea ? g : p); break; }
            case "rect": { float rw = n(k, "w", 40) / 2, rh = n(k, "h", 40) / 2, rr = lim(k.optDouble("r", 0), 0, 400); if (!c2.isEmpty()) p.setShader(new LinearGradient(0, -rh, 0, rh, c, col(c2, c), Shader.TileMode.CLAMP)); r.set(-rw, -rh, rw, rh); cv.drawRoundRect(r, rr, rr, linea ? g : p); break; }
            case "linea": cv.drawLine(0, 0, n(k, "x2", 0) - x, n(k, "y2", 0) - y, g); break;
            case "arco": { float ra = lim(k.optDouble("r", 20), 0, 2000), a = (float) Math.toDegrees(n(k, "desde", 0)), b = (float) Math.toDegrees(n(k, "hasta", 3.14)); r.set(-ra, -ra, ra, ra); cv.drawArc(r, a, b - a, false, g); break; }
            case "poli": case "curva": {
                JSONArray q = k.optJSONArray("p"); if (q == null || q.length() < 2) break; path.reset(); int m = Math.min(80, q.length()); float px = 0, py = 0; boolean cu = "curva".equals(tipo);
                for (int i = 0; i < m; i++) { JSONArray e = q.optJSONArray(i); if (e == null) continue; float a = lim(e.optDouble(0), -2000, 2000), b = lim(e.optDouble(1), -2000, 2000); if (i == 0) path.moveTo(a, b); else if (cu) path.quadTo(px, py, (px + a) / 2, (py + b) / 2); else path.lineTo(a, b); px = a; py = b; }
                if (cu) path.lineTo(px, py); boolean lleno = k.optBoolean("lleno", !cu); if (lleno) path.close(); cv.drawPath(path, lleno && !linea ? p : g); break; }
            case "brazo": {
                float a0 = n(k, "giro", 0), l = lim(k.optDouble("largo", 60), 2, 800), on = n(k, "onda", 12), gr = lim(k.optDouble("g", 12), 1, 120), X = 0, Y = 0;
                for (int i = 0; i < 12; i++) { float u = i / 12f; double a = a0 * (1 + u) + Math.sin(w - u * 3.4) * on / 28 * u; float X2 = X + (float) Math.sin(a) * l / 12, Y2 = Y + (float) Math.cos(a) * l / 12; g.setStrokeWidth(gr * (1 - u * .62f)); cv.drawLine(X, Y, X2, Y2, g); X = X2; Y = Y2; } break; }
            case "texto": { p.setTypeface("fino".equals(k.optString("peso")) ? Ui.light : "fuerte".equals(k.optString("peso")) ? Ui.bold : Ui.medium); p.setTextSize(lim(k.optDouble("tam", 24), 4, 400)); p.setTextAlign(Paint.Align.CENTER); String s = llenar(k.optString("s")); cv.drawText(s.length() > 120 ? s.substring(0, 120) : s, 0, p.getTextSize() * .35f, p); break; }
            // ---- piezas para fondos ----
            case "degrade": { JSONArray q = k.optJSONArray("cs"); int m = q == null ? 0 : Math.min(8, q.length()); if (m < 2) { cv.drawRect(-W2, -H2, W2, H2, p); break; } int[] cs = new int[m]; for (int i = 0; i < m; i++) cs[i] = col(q.optString(i), 0xFF05070F); p.setShader(new LinearGradient(0, -H2, 0, H2, cs, null, Shader.TileMode.CLAMP)); cv.drawRect(-W2, -H2, W2, H2, p); break; }
            case "nebulosa": { float ra = lim(k.optDouble("r", 300), 10, 1500); p.setShader(new RadialGradient(0, 0, ra, new int[]{Ui.alpha(c, .55f * al), Ui.alpha(c, .20f * al), Ui.alpha(c, 0)}, new float[]{0, .45f, 1}, Shader.TileMode.CLAMP)); cv.drawCircle(0, 0, ra, p); break; }
            case "estrellas": { int m = Math.min(260, Math.max(1, k.optInt("n", 120))); for (int i = 0; i < m; i++) { float a = az[(i * 3 + ix) % 600], b = az[(i * 3 + 1 + ix) % 600], d = az[(i * 3 + 2) % 600]; p.setAlpha(Math.round(255 * al * (.25f + .75f * (float) Math.abs(Math.sin(t * (.4 + d) + i))))); cv.drawCircle((a * 2 - 1) * W2, (b * 2 - 1) * H2, .6f + 1.5f * d * d, p); } break; }
            case "aurora": { // cortina de luz calculada en chico (160x90) y ampliada con suavizado
                JSONArray q = k.optJSONArray("cs"); int m = q == null || q.length() == 0 ? 1 : Math.min(4, q.length()); float am = lim(k.optDouble("alto", 170), 20, 500) / (2 * H2) * 90;
                if (au == null) { au = android.graphics.Bitmap.createBitmap(160, 90, android.graphics.Bitmap.Config.ARGB_8888); apx = new int[14400]; af = new float[14400 * 3]; }
                java.util.Arrays.fill(af, 0);
                for (int j = 0; j < m; j++) { int cc = q == null || q.length() == 0 ? c : col(q.optString(j), c); float R = Color.red(cc), G = Color.green(cc), B = Color.blue(cc);
                    for (int i = 0; i < 160; i++) { double u = i * 8 - 640; float yy = 45 + (float) (Math.sin(u * .0052 + t * (.32 + j * .1) + j * 1.7) * 6 + Math.sin(u * .013 - t * .25) * 2.4) + j * 4.4f, hh = am * (.62f + .24f * (float) Math.sin(u * .017 + t * .9 + j * 2) + .14f * (float) Math.sin(u * .046 - t * 1.4 + j)), br = al * .52f * (.72f + .28f * (float) Math.sin(u * .031 + t * .7 + j * 3));
                        int y0 = Math.max(0, (int) (yy - hh)), y1 = Math.min(89, (int) yy + 5);
                        for (int v = y0; v <= y1; v++) { float d = (yy - v) / hh, e = d < 0 ? Math.max(0, 1 + d * hh / 5) : (1 - d) * (1 - d); if (d > 1) continue; e *= br; int z = (v * 160 + i) * 3; af[z] += R * e; af[z + 1] += G * e; af[z + 2] += B * e; } } }
                for (int i = 0; i < 14400; i++) { int R = Math.min(255, (int) af[i * 3]), G = Math.min(255, (int) af[i * 3 + 1]), B = Math.min(255, (int) af[i * 3 + 2]), A = Math.max(R, Math.max(G, B)); apx[i] = A == 0 ? 0 : A << 24 | R * 255 / A << 16 | G * 255 / A << 8 | B * 255 / A; }
                au.setPixels(apx, 0, 160, 0, 0, 160, 90); p.setColor(0xFFFFFFFF); p.setFilterBitmap(true); r.set(-W2, -H2, W2, H2); cv.drawBitmap(au, null, r, p); break; }
            case "lluvia": case "nieve": case "burbujas": case "meteoros": {
                boolean me = "meteoros".equals(tipo), nv = "nieve".equals(tipo), bu = "burbujas".equals(tipo); int m = Math.min(me ? 14 : 150, Math.max(1, k.optInt("n", me ? 5 : 70))); float ve = lim(k.optDouble("vel", 1), .1, 6);
                for (int i = 0; i < m; i++) { float a = az[(i * 4 + ix) % 600], b = az[(i * 4 + 1) % 600], d = az[(i * 4 + 2) % 600];
                    if (me) { float u = ((t * ve * (.10f + .10f * d) + b * 7) % 1.6f); if (u > 1) continue; float X = (a * 2.4f - 1.2f) * W2 + u * W2 * .9f, Y = -H2 * 1.1f + u * H2 * 1.7f, L = 90 + 120 * d; float in = (float) Math.sin(u * Math.PI); g.setStrokeWidth(1.4f + 1.4f * d); g.setShader(new LinearGradient(X - L, Y - L * .72f, X, Y, Ui.alpha(c, 0), Ui.alpha(c, .9f * in * al), Shader.TileMode.CLAMP)); cv.drawLine(X - L, Y - L * .72f, X, Y, g); p.setAlpha(Math.round(255 * in * al)); cv.drawCircle(X, Y, 1.4f + d, p); }
                    else { float u = ((t * ve * (nv ? .05f : bu ? .06f : .55f) * (.6f + d) + b) % 1f); float X = (a * 2 - 1) * W2 + (nv || bu ? (float) Math.sin(t * .8 + i) * 16 : 0), Y = bu ? H2 - u * 2 * H2 : -H2 + u * 2 * H2; p.setAlpha(Math.round(255 * al * (.35f + .5f * d))); if (nv) cv.drawCircle(X, Y, 1.2f + 2.4f * d, p); else if (bu) { g.setStrokeWidth(1.4f); g.setAlpha(p.getAlpha()); cv.drawCircle(X, Y, 4 + 14 * d, g); } else { g.setStrokeWidth(1.2f); g.setAlpha(p.getAlpha()); cv.drawLine(X, Y, X - 3, Y + 18 + 14 * d, g); } } } break; }
            case "olas": { float am = lim(k.optDouble("alto", 22), 2, 200); path.reset(); path.moveTo(-W2, H2 * 3); for (float i = -W2; i <= W2 + 12; i += 12) path.lineTo(i, (float) (Math.sin(i * .009 + w) * am + Math.sin(i * .021 - w * 1.3) * am * .35)); path.lineTo(W2 + 12, H2 * 3); path.close(); cv.drawPath(path, p); break; }
            case "planeta": { float ra = lim(k.optDouble("r", 80), 4, 900); String an0 = k.optString("anillo"); if (!an0.isEmpty()) { cv.save(); cv.rotate(-18); anillo(cv, ra, col(an0, c), al * .62f, 180, 180); cv.restore(); } p.setShader(new RadialGradient(-ra * .4f, -ra * .45f, ra * 1.7f, new int[]{Ui.mix(c, 0xFFFFFFFF, .35f), c, Ui.mix(c, 0xFF000000, .86f)}, new float[]{0, .38f, 1}, Shader.TileMode.CLAMP)); cv.drawCircle(0, 0, ra, p); String an = k.optString("anillo"); if (!an.isEmpty()) { cv.save(); cv.rotate(-18); anillo(cv, ra, col(an, c), al, 0, 180); cv.restore(); } break; }
        }
        cv.restore();
    }
    /** anillos finos de Saturno: la mitad de atras se dibuja antes que el planeta */
    private void anillo(Canvas cv, float ra, int c, float al, float desde, float cuanto) {
        g.setStrokeCap(Paint.Cap.BUTT); float[] q = {1.42f, .07f, .45f, 1.56f, .13f, .85f, 1.74f, .15f, .70f, 1.94f, .09f, .50f, 2.08f, .03f, .30f};
        for (int i = 0; i < q.length; i += 3) { g.setColor(Ui.mix(c, 0xFF6B4A2A, i % 2 == 0 ? .12f : .30f)); g.setAlpha(Math.round(235 * q[i + 2] * al)); g.setStrokeWidth(ra * q[i + 1]); r.set(-ra * q[i], -ra * q[i] * .24f, ra * q[i], ra * q[i] * .24f); cv.drawArc(r, desde, cuanto, false, g); }
        g.setStrokeCap(Paint.Cap.ROUND);
    }
    static String llenar(String s) {
        if (s.indexOf('{') < 0) return s; Locale es = new Locale("es", "AR"); Date d = new Date();
        return s.replace("{hora}", new SimpleDateFormat("HH:mm", es).format(d)).replace("{segundos}", new SimpleDateFormat("ss", es).format(d)).replace("{fecha}", new SimpleDateFormat("EEEE d 'de' MMMM", es).format(d)).replace("{clima}", DeskHome.wTemp).replace("{ram}", ram()).replace("{saludo}", Orion.greeting()).replace("{operador}", Orion.cfg.optString("operador", "Operador 33"));
    }
    private static long ramAt; private static String ramT = "";
    static String ram() { long n = SystemClock.elapsedRealtime(); if (n - ramAt > 4000) { ramAt = n; JSONObject m = Sys.mem(Orion.app); ramT = m.optLong("libre") / 1048576 + " MB"; } return ramT; }

    /** lo que se le explica a la IA para que dibuje */
    static String guia(boolean fondo) {
        return "Sos un ilustrador vectorial muy bueno. Respondé SOLO un objeto JSON, sin texto alrededor.\n" + (fondo
                ? "Es un FONDO animado de pantalla: lienzo de 1280x720, origen en el centro (x de -640 a 640, y de -360 a 360, y crece hacia abajo). Tiene que ser oscuro y tranquilo para que se lea el texto blanco de encima. Empezá siempre con una capa degrade.\nFormato: {\"nombre\":\"corto\",\"capas\":[...]} con 3 a 14 capas."
                : "Es un DIBUJO con vida que flota sobre la pantalla, fondo transparente: lienzo de 240x240, origen en el centro (x e y de -110 a 110, y crece hacia abajo). Estilo simpático, moderno y redondeado, con sombras y brillos. Las capas se pintan en orden: primero lo de atrás. Los ojos llevan parpadea. Usá entre 12 y 45 capas y que se reconozca enseguida.\nFormato: {\"nombre\":\"corto\",\"alto\":240,\"mueve\":{\"tipo\":\"flotar\",\"x\":8,\"y\":10,\"seg\":4},\"capas\":[...]}.")
                + "\nCada capa tiene t (tipo), x, y, c (color #RRGGBB) y según el tipo:\n"
                + "elipse{rx,ry,c2 opcional para degradé} circulo{r,c2} rect{w,h,r esquinas,c2} linea{x2,y2,g grosor} arco{r,desde,hasta en radianes,g} poli{p:[[x,y],...]} curva{p:[[x,y],...],g,lleno} brazo{largo,giro en radianes desde abajo,onda,g} (tentáculo, cola o pata que ondula) texto{s,tam,peso:fino|medio|fuerte} con variables {hora} {fecha} {clima} {ram} {saludo}\n"
                + (fondo ? "Para fondos: degrade{cs:[colores de arriba a abajo]} nebulosa{r} estrellas{n} aurora{cs,alto} meteoros{n,vel} lluvia{n,vel} nieve{n} burbujas{n} olas{alto,seg} planeta{r,anillo:color opcional}\n" : "")
                + "Animación opcional en cualquier capa: ox, oy (vaivén en unidades), late (0 a 0.2), gira (grados por segundo), balancea (grados), parpadea (segundos entre parpadeos), seg (duración del ciclo), fase, a (opacidad 0 a 1), ang (grados fijos), borde:true (solo contorno).\nNo dibujes personajes ni logos con derechos de autor: hacé uno original.";
    }
}
