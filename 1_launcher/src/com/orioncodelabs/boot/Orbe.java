package com.orioncodelabs.boot;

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

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/** La esfera de Orion: miles de particulas de polvo de estrellas dibujadas por la GPU. Mismo shader que la app del celular. */
final class Orbe extends TextureView implements TextureView.SurfaceTextureListener {
    static final float[][] ES = {{.16f, 0, .88f, .10f, .42f, .58f, 1}, {.30f, .22f, .80f, .28f, .30f, .86f, 1}, {1.35f, 1, .76f, .95f, .72f, .52f, 1}, {.34f, .30f, .90f, .40f, 1, .74f, .42f}};
    static float[] datos; static int puntos; static float datosCal;
    volatile int estado; volatile boolean activo = true;
    final float calidad; final int fps;
    private Hilo hilo;

    Orbe(Context c, float calidad, int fps) { super(c); this.calidad = calidad; this.fps = fps; setOpaque(false); setSurfaceTextureListener(this); }

    /** nivel del microfono del celular (0 a 1) y cuando llego */
    static volatile float mic; static volatile long micTs;
    /** cuanto se mueve la esfera: la voz real de Orion o la de quien le habla; si no se conoce, un movimiento parecido */
    static float nivel(int e, float T) {
        if (e == 3) { float v = Voz.nivel(); return v >= 0 ? v : (float) Math.min(1, Math.abs(Math.sin(T * 7.3) * .5 + Math.sin(T * 12.1) * .32 + Math.sin(T * 3.1) * .38)); }
        if (e == 1) return android.os.SystemClock.uptimeMillis() - micTs < 500 ? .08f + .9f * mic : .22f + .16f * (float) Math.sin(T * 5);
        return e == 2 ? .10f + .06f * (float) Math.sin(T * 2.3) : 0;
    }
    void estado(String e) { estado = "escuchando".equals(e) ? 1 : "pensando".equals(e) ? 2 : "hablando".equals(e) ? 3 : 0; }
    private boolean pulso; private volatile boolean toca;
    /** en el inicio la esfera se dibuja al ritmo del resto de la pantalla */
    Orbe conPulso() { pulso = true; return this; }
    void tic() { Hilo t = hilo; if (t != null) synchronized (t) { toca = true; t.notifyAll(); } }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); Pulso.sacar(this); }
    void correr(boolean on) { if (pulso) { if (on) Pulso.poner(this); else Pulso.sacar(this); } activo = on; Hilo t = hilo; if (t != null) synchronized (t) { t.notifyAll(); } }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture s, int w, int h) { hilo = new Hilo(s, w, h); hilo.start(); }
    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) { if (hilo != null) { hilo.w = w; hilo.h = h; } }
    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture s) { Hilo t = hilo; hilo = null; if (t != null) { t.vivo = false; synchronized (t) { t.notifyAll(); } try { t.join(600); } catch (Exception ignored) { } } return true; }
    @Override public void onSurfaceTextureUpdated(SurfaceTexture s) { }

    static synchronized float[] armar(Context c, float k) {
        if (datos != null && datosCal == k) return datos;
        try {
            JSONObject o = new JSONObject(Orion.read(c.getAssets().open("ia/orion_orbe.json"))); JSONArray S = o.getJSONArray("S"), L = o.getJSONArray("L");
            Random r = new Random(33); int nA = Math.round(10500 * k), nB = Math.round(2200 * k), nC = Math.round(2600 * k); float[] v = new float[(14 + nA + nB + nC + S.length()) * 10]; int[] p = {0};
            float[][] pal = {{.62f, .78f, 1}, {.80f, .88f, 1}, {1, .84f, .62f}, {.78f, .62f, 1}, {.55f, .90f, 1}};
            for (int i = 0; i < 14; i++) pon(v, p, g(r) * .32f, g(r) * .32f, g(r) * .32f, 4, r.nextFloat(), 330, r.nextFloat(), i % 3 != 0 ? new float[]{.35f, .45f, 1} : new float[]{.85f, .35f, .75f});
            for (int i = 0; i < nA; i++) {
                float y = 1 - 2 * (i + .5f) / nA, q = (float) Math.sqrt(1 - y * y), rr = 1 - (float) Math.pow(r.nextFloat(), 5) * .35f, b = (float) Math.pow(r.nextFloat(), 9); double an = 2.399963 * i;
                pon(v, p, (float) Math.cos(an) * q * rr, y * rr, (float) Math.sin(an) * q * rr, 0, r.nextFloat(), 2f + 1.6f * r.nextFloat() + 9 * b, r.nextFloat(), pal[r.nextFloat() < .72f ? (r.nextFloat() < .6f ? 0 : 1) : 2 + r.nextInt(3)]);
            }
            for (int i = 0; i < nB; i++) pon(v, p, 1.15f + .035f * g(r) + (i % 3 == 0 ? .15f : 0), g(r) * .010f, 0, 3, r.nextFloat(), 1.7f + 1.8f * r.nextFloat() + 6 * (float) Math.pow(r.nextFloat(), 10), r.nextFloat(), pal[r.nextInt(5)]);
            float E = 1.42f, OX = -.02f, OY = .02f; float[] ac = new float[L.length()]; float tl = 0;
            for (int i = 0; i < ac.length; i++) { JSONArray a = S.getJSONArray(L.getJSONArray(i).getInt(0)), b = S.getJSONArray(L.getJSONArray(i).getInt(1)); tl += (float) Math.hypot(a.getDouble(0) - b.getDouble(0), a.getDouble(1) - b.getDouble(1)) + .03f; ac[i] = tl; }
            float[] cl = {.72f, .84f, 1};
            for (int i = 0; i < nC; i++) {
                float z = r.nextFloat() * tl; int li = 0; while (li < ac.length - 1 && ac[li] < z) li++;
                JSONArray a = S.getJSONArray(L.getJSONArray(li).getInt(0)), b = S.getJSONArray(L.getJSONArray(li).getInt(1)); float u = r.nextFloat(), w = .007f + .010f * r.nextFloat();
                pon(v, p, ((float) (a.getDouble(0) + (b.getDouble(0) - a.getDouble(0)) * u) - OX) * E + g(r) * w, ((float) (a.getDouble(1) + (b.getDouble(1) - a.getDouble(1)) * u) - OY) * E + g(r) * w, g(r) * .045f, 1, u, 1.9f + 1.7f * r.nextFloat(), r.nextFloat(), cl);
            }
            for (int i = 0; i < S.length(); i++) { JSONArray s = S.getJSONArray(i), co = s.getJSONArray(3); double m = s.getDouble(2); pon(v, p, ((float) s.getDouble(0) - OX) * E, ((float) s.getDouble(1) - OY) * E, 0, 2, 0, m < .6 ? 62 : m < 2.3 ? 46 : m < 3.3 ? 30 : 19, r.nextFloat(), new float[]{(float) co.getDouble(0), (float) co.getDouble(1), (float) co.getDouble(2)}); }
            puntos = p[0] / 10; datos = v; datosCal = k;
        } catch (Exception e) { Orion.log("orbe: " + e.getMessage()); }
        return datos;
    }
    private static float g(Random r) { return (float) r.nextGaussian(); }
    private static void pon(float[] v, int[] p, float x, float y, float z, float t, float a, float s, float f, float[] c) { int i = p[0]; v[i] = x; v[i + 1] = y; v[i + 2] = z; v[i + 3] = t; v[i + 4] = a; v[i + 5] = s; v[i + 6] = f; v[i + 7] = c[0]; v[i + 8] = c[1]; v[i + 9] = c[2]; p[0] += 10; }

    private final class Hilo extends Thread {
        final SurfaceTexture st; volatile int w, h; volatile boolean vivo = true;
        EGLDisplay d; EGLContext cx; EGLSurface sf;
        Hilo(SurfaceTexture s, int w, int h) { super("orbe"); st = s; this.w = w; this.h = h; setPriority(NORM_PRIORITY - 1); }
        @Override public void run() {
            try {
                float[] dt = armar(getContext(), calidad); if (dt == null) return; int n = puntos;
                d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY); int[] v = new int[2]; EGL14.eglInitialize(d, v, 0, v, 1);
                int[] at = {EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_NONE};
                EGLConfig[] cf = new EGLConfig[1]; int[] nc = new int[1]; EGL14.eglChooseConfig(d, at, 0, cf, 0, 1, nc, 0);
                cx = EGL14.eglCreateContext(d, cf[0], EGL14.EGL_NO_CONTEXT, new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0);
                sf = EGL14.eglCreateWindowSurface(d, cf[0], st, new int[]{EGL14.EGL_NONE}, 0);
                if (!EGL14.eglMakeCurrent(d, sf, sf, cx)) throw new Exception("EGL");
                int P = GLES20.glCreateProgram(); GLES20.glAttachShader(P, sh(GLES20.GL_VERTEX_SHADER, "ia/orbe.vert")); GLES20.glAttachShader(P, sh(GLES20.GL_FRAGMENT_SHADER, "ia/orbe.frag")); GLES20.glLinkProgram(P); GLES20.glUseProgram(P);
                int[] ok = new int[1]; GLES20.glGetProgramiv(P, GLES20.GL_LINK_STATUS, ok, 0); if (ok[0] == 0) throw new Exception(GLES20.glGetProgramInfoLog(P));
                FloatBuffer fb = ByteBuffer.allocateDirect(n * 40).order(ByteOrder.nativeOrder()).asFloatBuffer(); fb.put(dt, 0, n * 10).position(0);
                int[] bo = new int[1]; GLES20.glGenBuffers(1, bo, 0); GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, bo[0]); GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, n * 40, fb, GLES20.GL_STATIC_DRAW);
                String[] an = {"aP", "aS", "aC"}; int[] as = {3, 4, 3}, ao = {0, 12, 28}; for (int i = 0; i < 3; i++) { int l = GLES20.glGetAttribLocation(P, an[i]); GLES20.glEnableVertexAttribArray(l); GLES20.glVertexAttribPointer(l, as[i], GLES20.GL_FLOAT, false, 40, ao[i]); }
                String[] un = {"uT", "uA", "uPx", "uEsc", "uGiro", "uEner", "uNiv", "uRad", "uFlu", "uTin"}; int[] U = new int[10]; for (int i = 0; i < 10; i++) U[i] = GLES20.glGetUniformLocation(P, un[i]);
                GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE); GLES20.glClearColor(0, 0, 0, 0);
                float T = (float) Math.random() * 20, gi = (float) Math.random() * 6, niv = 0; float[] cu = ES[0].clone(); long ult = System.nanoTime(); long paso = 1000000000L / fps;
                while (vivo) {
                    if (!activo) { synchronized (this) { if (!activo && vivo) wait(); } ult = System.nanoTime(); continue; }
                    long t0 = System.nanoTime(); float s = Math.min(.12f, (t0 - ult) / 1e9f); ult = t0; T += s; if (T > 4000) T -= 3990;
                    int e = Voz.hablando && estado != 1 ? 3 : estado; float[] z = ES[e]; float f = Math.min(1, s * 3.6f); for (int i = 0; i < 7; i++) cu[i] += (z[i] - cu[i]) * f;
                    float o = nivel(e, T); niv += (o - niv) * Math.min(1, s * 14); gi += s * cu[0]; if (gi > 6283) gi -= 6283;
                    GLES20.glViewport(0, 0, w, h); GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT); int mn = Math.min(w, h);
                    float[] u = {T, h / (float) Math.max(1, w), mn / 380f, 1, gi, cu[1], niv, cu[2], cu[3]}; for (int i = 0; i < 9; i++) GLES20.glUniform1f(U[i], u[i]); GLES20.glUniform3f(U[9], cu[4], cu[5], cu[6]);
                    GLES20.glDrawArrays(GLES20.GL_POINTS, 0, n);
                    if (!EGL14.eglSwapBuffers(d, sf)) break;
                    if (pulso) { synchronized (this) { long lim = System.nanoTime() + 200000000L; while (!toca && vivo && activo && (Pulso.pausa || System.nanoTime() < lim)) wait(200); toca = false; } continue; }
                    long q = paso - (System.nanoTime() - t0); if (q > 1000000) Thread.sleep(q / 1000000);
                }
            } catch (Throwable e) { Orion.log("orbe: " + e); }
            finally {
                try { EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT); if (sf != null) EGL14.eglDestroySurface(d, sf); if (cx != null) EGL14.eglDestroyContext(d, cx); EGL14.eglReleaseThread(); } catch (Throwable ignored) { }
            }
        }
        int sh(int t, String a) throws Exception { int s = GLES20.glCreateShader(t); GLES20.glShaderSource(s, Orion.read(getContext().getAssets().open(a))); GLES20.glCompileShader(s); int[] ok = new int[1]; GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0); if (ok[0] == 0) throw new Exception(GLES20.glGetShaderInfoLog(s)); return s; }
    }
}
