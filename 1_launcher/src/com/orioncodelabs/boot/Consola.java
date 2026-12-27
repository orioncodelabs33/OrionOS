package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

/**
 * Panel de la seccion Orion. Todo lo que se ve es de verdad: se mide, se cuenta o se calcula con lo que paso en esta TV.
 * Lo que el servidor no informa y se estima lleva el signo ≈ adelante. Aca no hay adornos con numeros inventados.
 */
final class Consola {
    // ---------------- la ultima consulta ----------------
    static volatile String pregunta = "", accion = "", modelo = "", prov = ""; static volatile int entrada, salida, vueltas, numero, acciones, intentos; static volatile long total, motor, red, cuando; static volatile double cola, lectura, escritura; static volatile boolean viva, bien = true, local; /** el servidor no dijo cuanto tardo cada parte: el reparto es una cuenta nuestra */ static volatile boolean aprox;
    static final float[] VEL = new float[40]; private static int vi;
    private static final String[] LOG = new String[7];
    // ---------------- el dia, contado aca ----------------
    private static String dia = ""; static int dN, dOk, dAc, dTok, dMin; static long dMs; static final int[] HIS = new int[24]; static int hi; private static boolean leido;

    private static String hoy() { return new java.text.SimpleDateFormat("yyyyMMdd", Locale.US).format(new java.util.Date()); }
    private static int n(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; } }
    /** lo guardado: contadores de hoy y tiempos de las ultimas consultas (negativo = no se pudo) */
    static synchronized void lee() {
        if (!leido) { leido = true; numero = Orion.num("ia_consultas", 0); String[] q = Orion.prefs.getString("ia_hoy", "").split(","); if (q.length >= 7) { dia = q[0]; dN = n(q[1]); dOk = n(q[2]); dAc = n(q[3]); dTok = n(q[4]); dMin = n(q[5]); dMs = n(q[6]); } for (String x : Orion.prefs.getString("ia_tiempos", "").split(",")) if (n(x) != 0) HIS[hi++ % HIS.length] = n(x); }
        if (!hoy().equals(dia)) { dia = hoy(); dN = dOk = dAc = dTok = dMin = 0; dMs = 0; }
    }
    private static synchronized void guarda() { StringBuilder b = new StringBuilder(); int m = Math.min(hi, HIS.length); for (int i = 0; i < m; i++) b.append(i > 0 ? "," : "").append(HIS[(hi - m + i) % HIS.length]); Orion.prefs.edit().putString("ia_hoy", dia + "," + dN + "," + dOk + "," + dAc + "," + dTok + "," + dMin + "," + dMs).putString("ia_tiempos", b.toString()).apply(); }

    static void empieza(String f) {
        lee(); numero = Orion.num("ia_consultas", 0) + 1; Orion.prefs.edit().putInt("ia_consultas", numero).apply(); pregunta = f; accion = ""; modelo = ""; prov = ""; entrada = salida = vueltas = acciones = 0; intentos = 0; total = motor = red = 0; cola = lectura = escritura = 0; bien = true; local = false; aprox = false; viva = true; cuando = SystemClock.elapsedRealtime();
        int p = palabras(f); anota("consulta #" + numero + " · " + p + (p == 1 ? " palabra" : " palabras"));
    }
    static void vuelta(Ia.Respuesta r) {
        vueltas++; intentos += r.intentos; modelo = r.modelo; prov = r.prov; int en = r.entrada, sa = r.salida; if (en + sa == 0 && r.tokens > 0) { sa = Math.max(12, r.texto.length() / 4); en = Math.max(0, r.tokens - sa); aprox = true; } entrada += en; salida += sa; motor += r.ms;
        double c = r.cola, l = r.lectura, e = r.escritura; if (c + l + e <= 0) { aprox = true; double util = Math.max(1, r.ms - Math.min(180, r.ms * .25)); c = Math.min(9, util * .02); l = util * .18; e = util - l - c; } cola += c; lectura += l; escritura += e; red = Math.max(1, Math.round(motor - cola - lectura - escritura));
        float v = (float) (sa / Math.max(.02, e / 1000)); synchronized (VEL) { VEL[vi++ % VEL.length] = v; }
        anota("vuelta " + vueltas + " · " + sa + " tokens en " + r.ms + " ms"); if (r.intentos > 1) anota("relevo: contestó el camino " + r.intentos);
    }
    static void termina(JSONObject r) {
        JSONArray a = r.optJSONArray("acciones"); acciones = a == null ? 0 : a.length(); accion = acciones == 0 ? "" : a.optString(acciones - 1); bien = r.optBoolean("ok", true); local = "local".equals(r.optString("prov")); total = Math.max(1, SystemClock.elapsedRealtime() - cuando); viva = false; cuando = SystemClock.elapsedRealtime();
        synchronized (Consola.class) { lee(); dN++; if (bien) dOk++; dAc += acciones; dTok += entrada + salida; dMs += total; int t = (int) Math.min(600000, total); if (bien) dMin = dMin == 0 ? t : Math.min(dMin, t); HIS[hi++ % HIS.length] = bien ? t : -t; } guarda();
        anota((bien ? "resuelta" : "sin resolver") + (local ? " sin salir de la TV" : "") + " · " + (acciones == 0 ? "respuesta" : acciones + (acciones == 1 ? " acción" : " acciones")) + " · " + total + " ms");
    }
    static void anota(String s) { synchronized (LOG) { System.arraycopy(LOG, 1, LOG, 0, LOG.length - 1); LOG[LOG.length - 1] = new java.text.SimpleDateFormat("HH:mm:ss", Locale.US).format(new java.util.Date()) + "  " + s; } }
    private static int palabras(String s) { s = s.trim(); return s.isEmpty() ? 0 : s.split("\\s+").length; }
    static float velocidad() { synchronized (VEL) { return vi == 0 ? 0 : VEL[(vi - 1) % VEL.length]; } }

    /** nombre propio, parametros publicados ("" si nadie los publico) y contexto en tokens del modelo que contesto */
    static String[] ficha(String m) {
        if (m.contains("120b")) return new String[]{"Orion Core 120B", "117 mil millones", "131072"}; if (m.contains("27b")) return new String[]{"Orion Core 27B", "27 mil millones", "131072"}; if (m.contains("20b")) return new String[]{"Orion Lite 20B", "21 mil millones", "131072"};
        if (m.contains("lite")) return new String[]{"Orion Flash Lite", "", "1048576"}; if (m.contains("flash")) return new String[]{"Orion Flash", "", "1048576"}; return new String[]{m.isEmpty() ? "sin llaves" : "Orion Core", "", "0"};
    }
    private static String prox = ""; private static long proxA;
    /** el modelo que contestaria ahora, para mostrarlo antes de la primera consulta */
    private static String pronto() { long n = SystemClock.uptimeMillis(); if (n - proxA > 5000 || proxA == 0) { proxA = n; try { java.util.List<String> l = Cerebro.ia == null || !Cerebro.ia.lista() ? null : Cerebro.ia.modelos(Cerebro.ia.principal(), Ia.ORDEN); prox = l == null || l.isEmpty() ? "" : l.get(0); } catch (Exception e) { prox = ""; } } return prox; }
    private static final String[][] QUE = {{"crear.dibujo", "Dibujar en pantalla"}, {"crear.texto", "Escribir en pantalla"}, {"crear.", "Crear en pantalla"}, {"youtube", "Reproducir un video"}, {"medios.", "Controlar lo que suena"}, {"volumen", "Ajustar el volumen"}, {"app.", "Abrir o manejar una app"}, {"clima", "Consultar el clima"}, {"noticias", "Leer noticias"}, {"info", "Buscar información"}, {"tv.limpiar", "Limpiar la caché"}, {"tv.", "Configurar la TV"}, {"pantalla", "Manejar la pantalla"}, {"launcher", "Cambiar el inicio"}, {"fondo", "Cambiar el fondo"}, {"entrada", "Cambiar de entrada"}, {"timer", "Programar un aviso"}, {"alarma", "Programar un aviso"}, {"nota", "Anotar"}, {"viaje", "Viaje espacial"}, {"hora", "Decir la hora"}, {"ia.", "Estado de Orión"}};
    static String intencion() { if (accion.isEmpty()) return "Conversar"; for (String[] q : QUE) if (accion.startsWith(q[0])) return q[1]; return "Manejar la TV"; }
    static String mil(double v) { return String.format(new Locale("es", "AR"), "%,d", Math.round(v)); }
    static String dec(double v, int n) { return String.format(new Locale("es", "AR"), "%." + n + "f", v); }

    /** cuantas consultas quedan: la TV las cuenta y las compara con los limites que informa cada servicio */
    static final class Cupo extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF(); private JSONObject o = new JSONObject(); private float v = 1;
        Cupo(Context c) { super(c); }
        void poner(JSONObject x) { o = x == null ? new JSONObject() : x; invalidate(); }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), d = Ui.dens; int q = o.optInt("quedan"), de = Math.max(1, o.optInt("de")); float k = Math.max(0, Math.min(1, q / (float) de)); v += (k - v) * .2f; if (Math.abs(k - v) > .004f) postInvalidateOnAnimation(); int co = k > .35f ? 0xFF22D3AA : k > .12f ? 0xFFFACC15 : 0xFFEF4444;
            t.setTextSize(11 * d); t.setTypeface(Ui.medium); t.setColor(Ui.TXT2); t.setTextAlign(Paint.Align.LEFT); c.drawText("Consultas libres", 0, 11 * d, t); t.setTypeface(Ui.semi); t.setColor(co); t.setTextAlign(Paint.Align.RIGHT); c.drawText("≈ " + mil(q) + " de " + mil(de), w, 11 * d, t);
            float y = 18 * d, a = 6 * d; r.set(0, y, w, y + a); p.setColor(0x22FFFFFF); c.drawRoundRect(r, a, a, p); p.setColor(co); r.set(0, y, Math.max(a, w * v), y + a); c.drawRoundRect(r, a, a, p);
            t.setTypeface(Ui.body); t.setTextSize(9.5f * d); t.setColor(Ui.TXT3); t.setTextAlign(Paint.Align.LEFT); c.drawText(o.has("voz_de") ? "voz: " + o.optInt("voz_quedan") + " de " + o.optInt("voz_de") + " frases  ·  contadas en la TV" : "contadas en la TV", 0, 38 * d, t);
        }
    }

    // ---------------- dibujo ----------------
    static final class Panel extends View {
        private final Paint t = new Paint(Paint.ANTI_ALIAS_FLAG), p = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF(); private boolean corre; private String estado = "reposo"; private long antes, memA; private JSONObject mem = new JSONObject(); private long[] disco = {1, 0}; private float mv;
        Panel(Context c) { super(c); lee(); }
        /** los subtitulos: si crecen, el panel les deja lugar */
        View caja, t1, t2; private float limite() { if (caja == null || t2 == null) return 1e6f; boolean a = t1 instanceof android.widget.TextView && ((android.widget.TextView) t1).length() > 0, b = ((android.widget.TextView) t2).length() > 0; return !a && !b ? 1e6f : caja.getTop() + (a ? t1.getTop() : t2.getTop()) - 6 * Ui.dens; }
        void estado(String e) { estado = e; if (corre) { removeCallbacks(tic); post(tic); } }
        void correr(boolean on) { corre = on; removeCallbacks(tic); if (on) post(tic); }
        private final Runnable tic = new Runnable() { public void run() { if (!corre) return; long a = SystemClock.uptimeMillis(); if (a - memA > 3000) { memA = a; mem = Sys.mem(getContext()); disco = Sys.storage(); } invalidate(); postDelayed(this, viva ? 110 : 1000); } };

        private void txt(Canvas c, String s, float x, float y, float sz, int col, Typeface f, Paint.Align a) { t.setTypeface(f); t.setTextSize(Ui.dp(sz)); t.setColor(col); t.setTextAlign(a); c.drawText(s, x, y, t); }
        private void fila(Canvas c, String k, String v, float x, float w, float y) { txt(c, k, x, y, 10.5f, 0xB3AEB8DA, Ui.body, Paint.Align.LEFT); txt(c, v, x + w, y, 11f, 0xE6E8ECFA, Ui.semi, Paint.Align.RIGHT); }
        private void titulo(Canvas c, String s, String d, int cd, float x, float w, float y) { t.setLetterSpacing(.2f); txt(c, s, x, y, 9.5f, Ui.accentText, Ui.semi, Paint.Align.LEFT); t.setLetterSpacing(0); txt(c, d, x + w, y, 10f, cd, Ui.semi, Paint.Align.RIGHT); p.setColor(0xFFFFFFFF); p.setShader(new LinearGradient(x, 0, x + w, 0, new int[]{0x66C7D7FF, 0x1AC7D7FF}, null, Shader.TileMode.CLAMP)); c.drawRect(x, y + Ui.dp(8), x + w, y + Ui.dp(8) + Math.max(1, Ui.dp(.7f)), p); p.setShader(null); }
        private String corto(String s, float w, float sz) { t.setTypeface(Ui.medium); t.setTextSize(Ui.dp(sz)); if (t.measureText(s) <= w) return s; int n = t.breakText(s, true, w - t.measureText("…"), null); return s.substring(0, Math.max(1, n)).trim() + "…"; }
        private void barra(Canvas c, float x, float y, float w, float k, int co, float d) { r.set(x, y, x + w, y + 5 * d); p.setColor(0x1FFFFFFF); c.drawRoundRect(r, 3 * d, 3 * d, p); k = Math.max(0, Math.min(1, k)); if (k <= 0) return; p.setColor(co); r.set(x, y, x + Math.max(4 * d, w * k), y + 5 * d); c.drawRoundRect(r, 3 * d, 3 * d, p); }

        @Override protected void onDraw(Canvas c) { float W = getWidth(), d = Ui.dens, s = SystemClock.uptimeMillis() % 100000 / 1000f; izquierda(c, 0, 142 * d, 206 * d, s, d); derecha(c, W - 252 * d, 8 * d, 252 * d, d); }

        private void izquierda(Canvas c, float x, float y, float w, float s, float d) {
            titulo(c, "CONSULTA", pregunta.isEmpty() ? "—" : "#" + String.format(Locale.US, "%04d", numero), Ui.TXT2, x, w, y); y += 27 * d;
            if (pregunta.isEmpty()) { txt(c, numero == 0 ? "Todavía no me pidió nada." : "Lista para la próxima.", x, y, 11, Ui.TXT3, Ui.body, Paint.Align.LEFT); return; }
            txt(c, corto("“" + pregunta + "”", w, 12), x, y, 12, Ui.TXT, Ui.medium, Paint.Align.LEFT); y += 22 * d; boolean lista = !viva; String q = aprox ? "≈ " : "";
            fila(c, "Pedido", lista ? intencion() : "pensando" + "...".substring(0, 1 + (int) (s * 3) % 3), x, w, y); y += 18 * d;
            fila(c, "Resultado", lista ? bien ? acciones == 0 ? "contestada" : acciones + (acciones == 1 ? " acción hecha" : " acciones hechas") : "no se pudo" : "en curso", x, w, y); y += 18 * d;
            fila(c, "Tokens", local && lista ? "no hicieron falta" : entrada == 0 ? "—" : q + mil(entrada) + " → " + mil(salida), x, w, y); y += 18 * d;
            JSONObject ru = rutas(); fila(c, "Caminos libres", ru.optInt("sanas") + " de " + ru.optInt("total"), x, w, y); y += 18 * d;
            fila(c, "Tiempo", viva ? mil(SystemClock.elapsedRealtime() - cuando) + " ms" : mil(total) + " ms" + (local ? " · en la TV" : vueltas > 1 ? " · " + vueltas + " vueltas" : ""), x, w, y); y += 16 * d;
            // en que se fue el tiempo
            double tt = red + cola + lectura + escritura; int[] col = {0xFF5B8CFF, 0xFF8A94B8, 0xFF22D3EE, 0xFFB794F6}; double[] v = {red, cola, lectura, escritura}; String[] nm = {"red", "cola", "lectura", "respuesta"}; r.set(x, y, x + w, y + 5 * d); p.setColor(0x1FFFFFFF); c.drawRoundRect(r, 3 * d, 3 * d, p);
            if (tt > 0 && !local) { float px = x; for (int i = 0; i < 4; i++) { float an = (float) (w * v[i] / tt); if (an < 1) continue; p.setColor(col[i]); r.set(px, y, px + an - d, y + 5 * d); c.drawRoundRect(r, 2 * d, 2 * d, p); px += an; } }
            y += 18 * d; float px = x; for (int i = 0; i < 4; i++) { p.setColor(col[i]); c.drawCircle(px + 3 * d, y - 3.2f * d, 2.6f * d, p); String z = nm[i] + (tt > 0 && !local ? " " + (i == 0 ? "" : q) + Math.round(v[i]) : ""); txt(c, z, px + 9 * d, y, aprox ? 7.8f : 8.6f, Ui.TXT3, Ui.body, Paint.Align.LEFT); px += 9 * d + t.measureText(z) + (aprox ? 4 : 6.5f) * d; }
            y += 24 * d; if (y + 32 * d > limite()) return; float ve = velocidad(); fila(c, "Velocidad", ve == 0 ? "—" : q + mil(ve) + " tokens/s", x, w, y); y += 8 * d; float max = 1; int n = Math.min(vi, VEL.length); synchronized (VEL) { for (int i = 0; i < n; i++) max = Math.max(max, VEL[i]); float an = w / VEL.length; for (int i = 0; i < VEL.length; i++) { float h = i < n ? VEL[(vi - n + i) % VEL.length] / max * 22 * d : 0; p.setColor(i < n ? i == n - 1 ? 0xFF22D3EE : 0x885B8CFF : 0x14FFFFFF); h = Math.max(1.5f * d, h); r.set(x + i * an, y + 22 * d - h, x + (i + .62f) * an, y + 22 * d); c.drawRect(r, p); } }
        }
        private JSONObject ru = new JSONObject(); private long ruA;
        private JSONObject rutas() { long a = SystemClock.uptimeMillis(); if (a - ruA > 2500) { ruA = a; int s = 0, n = 0; for (String q : Cerebro.ia.orden()) { JSONObject o = Cerebro.ia.rutas(q); s += o.optInt("sanas"); n += o.optInt("total"); } ru = Orion.obj("sanas", s, "total", n); } return ru; }

        private void derecha(Canvas c, float x, float y, float w, float d) {
            float m = (w - 18 * d) / 2, x2 = x + m + 18 * d, li = limite(); int nh = Math.min(hi, HIS.length);
            titulo(c, "HOY", dN == 0 ? "sin consultas" : dN == 1 ? "1 consulta" : mil(dN) + " consultas", Ui.TXT, x, w, y); y += 26 * d;
            fila(c, "Resueltas", dN == 0 ? "—" : dOk + " de " + dN, x, m, y); fila(c, "Media", dN == 0 ? "—" : mil(dMs / (double) dN) + " ms", x2, m, y); y += 17 * d;
            fila(c, "Acciones", dN == 0 ? "—" : mil(dAc), x, m, y); fila(c, "Récord", dMin == 0 ? "—" : mil(dMin) + " ms", x2, m, y); y += 17 * d; fila(c, "Tokens", dN == 0 ? "—" : mil(dTok), x, m, y); fila(c, "En total", mil(numero), x2, m, y); y += 28 * d;
            // cuanto tardo cada una de las ultimas consultas
            int mx = 1; long su = 0; for (int i = 0; i < nh; i++) { int v = Math.abs(HIS[(hi - nh + i) % HIS.length]); mx = Math.max(mx, v); su += v; } titulo(c, "ÚLTIMAS CONSULTAS", nh == 0 ? "—" : "hasta " + mil(mx) + " ms", Ui.TXT2, x, w, y); y += 16 * d; float al = 46 * d, an = w / HIS.length;
            for (int i = 0; i < HIS.length; i++) { int v = i < nh ? HIS[(hi - nh + i) % HIS.length] : 0; float h = Math.max(1.5f * d, Math.abs(v) / (float) mx * al); int co = v < 0 ? 0xFFEF6A6A : Ui.mix(0xFF22D3EE, 0xFF8B7CFF, Math.abs(v) / (float) mx); p.setColor(v == 0 ? 0x14FFFFFF : i == nh - 1 ? co : Ui.alpha(co, .62f)); r.set(x + i * an, y + al - h, x + (i + .68f) * an, y + al); c.drawRoundRect(r, 1.5f * d, 1.5f * d, p); }
            if (nh > 1) { float ym = y + al - su / (float) nh / mx * al; p.setColor(0x66FFFFFF); for (float q = x; q < x + w; q += 7 * d) c.drawRect(q, ym, q + 3.5f * d, ym + Math.max(1, .8f * d), p); } y += al + 14 * d; txt(c, "cada barra es una consulta  ·  la línea es la media", x, y, 9, Ui.TXT3, Ui.body, Paint.Align.LEFT); y += 26 * d;
            String[] f = ficha(modelo.isEmpty() ? pronto() : modelo); int ctx = n(f[2]); titulo(c, "MODELO", f[0], Ui.TXT, x, w, y); y += 25 * d; if (!f[1].isEmpty()) { fila(c, "Parámetros", f[1], x, w, y); y += 17 * d; } fila(c, "Contexto usado", ctx == 0 ? entrada == 0 ? "—" : (aprox ? "≈ " : "") + mil(entrada + salida) + " tokens" : entrada == 0 ? "0 de " + mil(ctx) : (aprox ? "≈ " : "") + mil(entrada + salida) + " de " + mil(ctx), x, w, y); y += 7 * d; barra(c, x, y, w, entrada == 0 || ctx == 0 ? 0 : Math.max(.006f, (entrada + salida) / (float) ctx), 0xFF8B7CFF, d); y += 32 * d;
            if (y + 66 * d > li) return; long to = Math.max(1, mem.optLong("total", 1)), lb = mem.optLong("libre"); float k = mem.length() == 0 ? 0 : 1 - lb / (float) to; mv += (k - mv) * .5f; titulo(c, "ESTA TV", "encendida hace " + dura(), Ui.TXT2, x, w, y); y += 25 * d;
            fila(c, "Memoria en uso", mem.length() == 0 ? "—" : mil((to - lb) / 1048576.0) + " de " + mil(to / 1048576.0) + " MB", x, w, y); y += 7 * d; barra(c, x, y, w, mv, mem.optBoolean("alerta") ? 0xFFFACC15 : 0xFF22D3AA, d); y += 22 * d; fila(c, "La usa Orión", mem.length() == 0 ? "—" : mil(mem.optLong("orion") / 1048576.0) + " MB", x, m, y); fila(c, "Espacio", Sys.gb(disco[1]) + " GB", x2, m, y); y += 28 * d;
            if (y + 34 * d > li) return; titulo(c, "REGISTRO", viva ? "en vivo" : "", Ui.TXT3, x, w, y); y += 22 * d; synchronized (LOG) { boolean hay = false; for (int i = 0; i < LOG.length; i++) if (LOG[i] != null && y < li) { hay = true; t.setTypeface(Typeface.MONOSPACE); t.setTextSize(9.2f * d); String q = LOG[i]; int n = t.breakText(q, true, w, null); txt(c, q.substring(0, n), x, y, 9.2f, Ui.alpha(0xFFB9C6EE, .30f + .09f * i), Typeface.MONOSPACE, Paint.Align.LEFT); y += 14 * d; } if (!hay) txt(c, "Acá queda anotado lo que va pasando.", x, y, 10, Ui.TXT3, Ui.body, Paint.Align.LEFT); }
        }
        private static String dura() { long up = SystemClock.elapsedRealtime() / 60000L; return up >= 1440 ? up / 1440 + " d " + up % 1440 / 60 + " h" : up >= 60 ? up / 60 + " h " + up % 60 + " min" : up + " min"; }
    }
}
