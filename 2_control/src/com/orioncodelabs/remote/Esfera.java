package com.orioncodelabs.remote;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.view.TextureView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/** La esfera de Orion en chiquito: el mismo polvo de estrellas de la app, dibujado por la GPU sobre cualquier pantalla. */
final class Esfera extends TextureView implements TextureView.SurfaceTextureListener {
    static final int REPOSO = 0, ESCUCHA = 1, PIENSA = 2, HABLA = 3; static final String[] FORMAS = {"orion", "galaxia", "planeta", "atomo", "visto"};
    private static final float[][] ES = {{.16f, 0, .88f, .10f}, {.30f, .22f, .80f, .28f}, {1.35f, 1, .76f, .95f}, {.34f, .30f, .90f, .40f}}, PA = {{1, 1, 0, 0, 1}, {0, 0, -.98f, .32f, 0}, {0, 0, -.40f, -.30f, 0}, {0, 0, 0, 0, 0}, {0, .35f, 0, 0, 0}};
    private static final float[][] PAL = {{.62f, .78f, 1}, {.80f, .88f, 1}, {1, .84f, .62f}, {.78f, .62f, 1}, {.55f, .90f, 1}}; private static final int L = 13;
    private volatile int estado, forma, pedida; private volatile float nivel = -1; private volatile float[][] tintes = {{.42f, .58f, 1}, {.30f, .86f, 1}, {.72f, .52f, 1}, {1, .74f, .42f}}; private volatile boolean quieta; private volatile int fps = 30; private Hilo hilo; private final int granos; private final float esc, tam;

    Esfera(Context c, int granos, float esc, float tam) { super(c); this.granos = granos; this.esc = esc; this.tam = tam; setOpaque(false); setSurfaceTextureListener(this); }
    void estado(int e) { estado = e; despierta(); } void nivel(float v) { nivel = v; } void tintes(float[][] t) { tintes = t; despierta(); } void fps(int f) { fps = f; despierta(); }
    void forma(String f) { for (int i = 0; i < 4; i++) if (FORMAS[i].equals(f)) { pedida = i; forma = i; } despierta(); }
    /** el polvo se junta y dibuja un tilde; despues vuelve a su forma */
    void visto() { forma = 4; despierta(); postDelayed(new Runnable() { public void run() { forma = pedida; despierta(); } }, 1300); }
    /** quieta: deja el ultimo cuadro en pantalla y no gasta nada */
    void quieta(boolean q) { quieta = q; despierta(); }
    private volatile boolean toco; private void despierta() { toco = true; Hilo h = hilo; if (h != null) synchronized (h) { h.notifyAll(); } }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture s, int w, int h) { hilo = new Hilo(s, w, h); hilo.start(); }
    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) { if (hilo != null) { hilo.w = w; hilo.h = h; despierta(); } }
    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture s) { Hilo x = hilo; hilo = null; if (x != null) { x.vivo = false; synchronized (x) { x.notifyAll(); } try { x.join(1500); } catch (InterruptedException ignored) { } if (x.isAlive()) { x.suelta = true; return false; } } return true; }
    @Override public void onSurfaceTextureUpdated(SurfaceTexture s) { }

    private static String lee(Context c, String f) throws Exception { try (InputStream in = c.getAssets().open("gl/" + f)) { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n); return o.toString("UTF-8"); } }

    private final class Hilo extends Thread {
        final SurfaceTexture st; volatile int w, h; volatile boolean vivo = true, suelta; EGLDisplay d; EGLContext cx; EGLSurface su; int p, n, buf; final int[] u = new int[18]; float[] v; float[][] g; final Random az = new Random();
        Hilo(SurfaceTexture s, int w, int h) { super("esfera"); st = s; this.w = w; this.h = h; }
        float g1() { return (float) az.nextGaussian(); } float r() { return az.nextFloat(); }
        void punto(int f, int i, int N, float[] o, int k) {
            float x, y, z; double a; switch (f) {
                case 1: if (i % 6 == 0) { x = g1() * .13f; y = g1() * .09f; z = g1() * .13f; } else { double q = .10 + 1.22 * Math.pow(r(), .62); a = (i % 2) * Math.PI + 3.9 * Math.log(q + .22) + g1() * .20 / (q + .32); x = (float) (Math.cos(a) * q); y = (float) (g1() * .030 * (1.5 - q * .7)); z = (float) (Math.sin(a) * q); } break;
                case 2: a = 2 * Math.PI * r(); if (i % 8 < 5) { double c = 1 - 2 * r(), b = Math.round(c * 9) / 9.0; if (r() < .55) c = Math.max(-1, Math.min(1, b + g1() * .016)); double q = Math.sqrt(1 - c * c) * .60; x = (float) (Math.cos(a) * q); y = (float) (c * .60); z = (float) (Math.sin(a) * q); } else { double q; do q = .84 + .50 * r(); while (q > 1.07 && q < 1.12 || r() > .55 + .45 * Math.sin(q * 58)); x = (float) (Math.cos(a) * q); y = g1() * .005f; z = (float) (Math.sin(a) * q); } break;
                case 3: if (i % 5 == 0) { x = g1() * .115f; y = g1() * .115f; z = g1() * .115f; } else { int t = i % 3; a = 2 * Math.PI * r(); double q = 1.04 + g1() * .010; if (r() < .10) a = t * 2.1 + g1() * .045; double X = Math.cos(a) * q, Z = Math.sin(a) * q, Y = g1() * .010, c = 1.12, e = t * 2.0944, Y2 = Y * Math.cos(c) - Z * Math.sin(c), Z2 = Y * Math.sin(c) + Z * Math.cos(c); x = (float) (X * Math.cos(e) - Y2 * Math.sin(e)); y = (float) (X * Math.sin(e) + Y2 * Math.cos(e)); z = (float) Z2; } break;
                case 4: { float s = r() * 1.80f; boolean b = s >= .594f; float t = b ? (s - .594f) / 1.206f : s / .594f, x0 = b ? -.17f : -.60f, y0 = b ? .47f : .06f, x1 = b ? .64f : -.17f, y1 = b ? -.42f : .47f; x = x0 + (x1 - x0) * t + g1() * .045f; y = y0 + (y1 - y0) * t + g1() * .045f; z = g1() * .06f; break; }
                default: { double c = 1 - 2 * (i + .5) / N, q = Math.sqrt(1 - c * c), s = 1 - Math.pow(r(), 5) * .35; a = 2.399963 * i; x = (float) (Math.cos(a) * q * s); y = (float) (c * s); z = (float) (Math.sin(a) * q * s); }
            } o[k] = x; o[k + 1] = y; o[k + 2] = z;
        }
        int N; void grano(java.util.List<float[]> l, float x, float y, float z, float tipo, float azar, float t, float fase, float[] c) { l.add(new float[]{x, y, z, x, y, z, tipo, azar, t, fase, c[0], c[1], c[2]}); }
        void arma() throws Exception {
            JSONObject j = new JSONObject(lee(getContext(), "orion.json")); JSONArray S = j.getJSONArray("S"), E = j.getJSONArray("L"); java.util.List<float[]> l = new java.util.ArrayList<>(); N = granos;
            for (int i = 0; i < N; i++) grano(l, 0, 0, 0, 0, r(), 2 + 1.6f * r() + 9 * (float) Math.pow(r(), 9), r(), PAL[r() < .72f ? r() < .6f ? 0 : 1 : 2 + az.nextInt(3)]);
            for (int i = 0; i < 14; i++) grano(l, g1() * .32f, g1() * .32f, g1() * .32f, 4, r(), 330 / esc, r(), i % 3 != 0 ? new float[]{.35f, .45f, 1} : new float[]{.85f, .35f, .75f});
            for (int i = 0; i < N / 5; i++) grano(l, 1.15f + .035f * g1() + (i % 3 == 0 ? .15f : 0), g1() * .010f, 0, 3, r(), 1.7f + 1.8f * r() + 6 * (float) Math.pow(r(), 10), r(), PAL[az.nextInt(5)]);
            float K = 1.42f, OX = -.02f, OY = .02f, tl = 0; float[] ac = new float[E.length()]; for (int i = 0; i < ac.length; i++) { JSONArray a = S.getJSONArray(E.getJSONArray(i).getInt(0)), b = S.getJSONArray(E.getJSONArray(i).getInt(1)); tl += Math.hypot(a.getDouble(0) - b.getDouble(0), a.getDouble(1) - b.getDouble(1)) + .03; ac[i] = tl; }
            for (int i = 0; i < N / 4; i++) { float z0 = r() * tl; int k = 0; while (ac[k] < z0) k++; JSONArray a = S.getJSONArray(E.getJSONArray(k).getInt(0)), b = S.getJSONArray(E.getJSONArray(k).getInt(1)); float t = r(), an = .007f + .010f * r(); grano(l, (float) (a.getDouble(0) + (b.getDouble(0) - a.getDouble(0)) * t - OX) * K + g1() * an, (float) (a.getDouble(1) + (b.getDouble(1) - a.getDouble(1)) * t - OY) * K + g1() * an, g1() * .045f, 1, t, 1.9f + 1.7f * r(), r(), new float[]{.72f, .84f, 1}); }
            for (int i = 0; i < S.length(); i++) { JSONArray s = S.getJSONArray(i); double m = s.getDouble(2); if (m > 3.6) continue; JSONArray c = s.getJSONArray(3); grano(l, (float) (s.getDouble(0) - OX) * K, (float) (s.getDouble(1) - OY) * K, 0, 2, 0, (m < .6 ? 62 : m < 2.3 ? 46 : m < 3.3 ? 30 : 19) / 1.15f, r(), new float[]{(float) c.getDouble(0), (float) c.getDouble(1), (float) c.getDouble(2)}); }
            n = l.size(); v = new float[n * L]; for (int i = 0; i < n; i++) System.arraycopy(l.get(i), 0, v, i * L, L); hecha = forma; for (int i = 0; i < N; i++) { punto(hecha, i, N, v, i * L); punto(hecha, i, N, v, i * L + 3); }
        }
        int hecha; void sube() { FloatBuffer b = ByteBuffer.allocateDirect(v.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer(); b.put(v).position(0); GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buf); GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, v.length * 4, b, GLES20.GL_DYNAMIC_DRAW); }
        int sombra(int t, String src) throws Exception { int s = GLES20.glCreateShader(t); GLES20.glShaderSource(s, src); GLES20.glCompileShader(s); int[] ok = new int[1]; GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0); if (ok[0] == 0) throw new Exception(GLES20.glGetShaderInfoLog(s)); return s; }
        void abre() throws Exception {
            d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY); int[] x = new int[2]; EGL14.eglInitialize(d, x, 0, x, 1); EGLConfig[] c = new EGLConfig[1]; int[] k = new int[1]; EGL14.eglChooseConfig(d, new int[]{EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_NONE}, 0, c, 0, 1, k, 0); if (k[0] == 0) throw new Exception("sin GPU");
            cx = EGL14.eglCreateContext(d, c[0], EGL14.EGL_NO_CONTEXT, new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0); su = EGL14.eglCreateWindowSurface(d, c[0], st, new int[]{EGL14.EGL_NONE}, 0); if (!EGL14.eglMakeCurrent(d, su, su, cx)) throw new Exception("sin superficie");
            p = GLES20.glCreateProgram(); GLES20.glAttachShader(p, sombra(GLES20.GL_VERTEX_SHADER, lee(getContext(), "orbe.vert"))); GLES20.glAttachShader(p, sombra(GLES20.GL_FRAGMENT_SHADER, lee(getContext(), "orbe.frag"))); GLES20.glLinkProgram(p); GLES20.glUseProgram(p); int[] b = new int[1]; GLES20.glGenBuffers(1, b, 0); buf = b[0]; arma(); sube();
            String[] at = {"aP", "aQ", "aS", "aC"}; int[] q = {3, 3, 4, 3}, o = {0, 12, 24, 40}; for (int i = 0; i < 4; i++) { int a = GLES20.glGetAttribLocation(p, at[i]); GLES20.glEnableVertexAttribArray(a); GLES20.glVertexAttribPointer(a, q[i], GLES20.GL_FLOAT, false, L * 4, o[i]); }
            String[] un = {"uT", "uA", "uPx", "uEsc", "uGiro", "uDif", "uEner", "uNiv", "uRad", "uFlu", "uMo", "uFig", "uAni", "uInc", "uRol", "uQui", "uTam", "uTin"}; for (int i = 0; i < 18; i++) u[i] = GLES20.glGetUniformLocation(p, un[i]); GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE); GLES20.glClearColor(0, 0, 0, 0);
        }
        @Override public void run() {
            try {
                abre(); float[] cur = {.16f, 0, .88f, .10f, tintes[0][0], tintes[0][1], tintes[0][2]}, pa = PA[forma].clone(); float T = r() * 20, gi = r() * 6, di = 0, mo = 0, niv = 0, pq = 0; boolean va = false; long ant = System.nanoTime();
                while (vivo) {
                    long t0 = System.nanoTime(); float dt = Math.min(.07f, (t0 - ant) / 1e9f); ant = t0; T += dt; int f = forma, e = estado; float[] o = ES[e], ti = tintes[e]; float k = Math.min(1, dt * 3.6f);
                    if (f != hecha) { if (va) for (int i = 0; i < n; i++) System.arraycopy(v, i * L + 3, v, i * L, 3); for (int i = 0; i < N; i++) punto(f, i, N, v, i * L + 3); sube(); hecha = f; va = true; mo = 0; if (gi > Math.PI) gi -= 2 * Math.PI * Math.round(gi / (2 * Math.PI)); }
                    for (int i = 0; i < 7; i++) cur[i] += ((i < 4 ? o[i] : ti[i - 4]) - cur[i]) * k; float ex = nivel, no = ex >= 0 ? ex : e == HABLA ? (float) Math.min(1, Math.abs(Math.sin(T * 7.3) * .5 + Math.sin(T * 12.1) * .32 + Math.sin(T * 3.1) * .38)) : e == ESCUCHA ? (float) (.22 + .16 * Math.sin(T * 5)) : 0; niv += (no - niv) * Math.min(1, dt * 14);
                    gi += dt * cur[0]; for (int i = 0; i < 4; i++) pa[i] += (PA[f][i] - pa[i]) * Math.min(1, dt * 4.5f); if (PA[f][4] > 0) di += dt * cur[0] * .6f; else di *= Math.exp(-dt * 3.2); pq += ((f == 4 ? 1 : 0) - pq) * Math.min(1, dt * 7); if (va) { mo += dt / (f == 4 ? .5f : 1.1f); if (mo >= 1) { for (int i = 0; i < n; i++) System.arraycopy(v, i * L + 3, v, i * L, 3); sube(); mo = 0; va = false; } }
                    int mn = Math.min(w, h); GLES20.glViewport((w - mn) / 2, (h - mn) / 2, mn, mn); GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT); float[] z = {T, 1, mn / 380f, esc, gi, di, cur[1], niv, cur[2], cur[3], mo, pa[0], pa[1], pa[2], pa[3], pq, tam}; for (int i = 0; i < 17; i++) GLES20.glUniform1f(u[i], z[i]); GLES20.glUniform3f(u[17], cur[4], cur[5], cur[6]); GLES20.glDrawArrays(GLES20.GL_POINTS, 0, n);
                    if (!vivo || !EGL14.eglSwapBuffers(d, su)) break; if (quieta && !va && niv < .02f && f == pedida) { synchronized (this) { while (vivo && quieta && !toco) wait(); toco = false; } ant = System.nanoTime(); continue; }
                    long falta = 1000 / Math.max(5, fps) - (System.nanoTime() - t0) / 1000000; if (falta > 1) synchronized (this) { wait(falta); }
                }
            } catch (Exception e) { android.util.Log.w("Orion", "esfera: " + e); }
            finally { if (d != null) { EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT); if (su != null) EGL14.eglDestroySurface(d, su); if (cx != null) EGL14.eglDestroyContext(d, cx); EGL14.eglReleaseThread(); } if (suelta) st.release(); }
        }
    }
}
