package com.orioncodelabs.boot;

import android.content.Context;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/**
 * La esfera de Orion en Full HD y a pantalla completa: 50 mil particulas, plasma por dentro, anillos 3D, resplandor y color de cine.
 * Si la TV no llega a dibujarla fluida baja sola la resolucion o la cantidad de polvo, y si sobra vuelve a subir.
 */
final class OrbeHD extends SurfaceView implements SurfaceHolder.Callback {
    /** giro, energia, radio, flujo, galaxia, onda, color 1, color 2 */
    static final float[][] ES = {{.16f, 0, .94f, .10f, 0, 0, .30f, .52f, 1, .62f, .80f, 1}, {.32f, .22f, .88f, .28f, 0, -1, .10f, .80f, 1, .55f, 1, .92f}, {.9f, 1, .92f, .9f, 1, 0, .52f, .36f, 1, 1, .52f, .86f}, {.34f, .30f, .96f, .40f, 0, 1, 1, .56f, .24f, 1, .86f, .55f}};
    static final int[][] RES = {{1920, 1080}, {1600, 900}, {1280, 720}, {960, 540}};
    static volatile int nivelRes = -1; static volatile String info = ""; static volatile boolean medir;
    volatile int estado; private Hilo hilo; private volatile boolean activo;
    volatile float cy = .535f;

    OrbeHD(Context c) { super(c); if (nivelRes < 0) nivelRes = Orion.num("orbe_res", 0); getHolder().setFixedSize(RES[nivelRes][0], RES[nivelRes][1]); getHolder().addCallback(this); setFocusable(false); }
    void estado(String e) { estado = "escuchando".equals(e) ? 1 : "pensando".equals(e) ? 2 : "hablando".equals(e) ? 3 : 0; }
    void correr(boolean on) { activo = on; setVisibility(on ? VISIBLE : GONE); }
    @Override public void surfaceCreated(SurfaceHolder h) { }
    @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int hh) { parar(); hilo = new Hilo(h, w, hh); hilo.start(); }
    @Override public void surfaceDestroyed(SurfaceHolder h) { parar(); }
    private void parar() { Hilo t = hilo; hilo = null; if (t != null) { t.vivo = false; t.interrupt(); try { t.join(1500); } catch (Exception ignored) { } } }

    // ---------------- geometria (igual que en la prueba de escritorio) ----------------
    private static float[] V; private static int fijas, sueltas, est;
    private static float g(Random r) { return (float) r.nextGaussian(); }
    private static void pon(float[] v, int i, float x, float y, float z, float t, float a, float s, float f, float[] c) { i *= 10; v[i] = x; v[i + 1] = y; v[i + 2] = z; v[i + 3] = t; v[i + 4] = a; v[i + 5] = s; v[i + 6] = f; v[i + 7] = c[0]; v[i + 8] = c[1]; v[i + 9] = c[2]; }
    private static synchronized void armar(Context c) throws Exception {
        if (V != null) return; JSONObject o = new JSONObject(Orion.read(c.getAssets().open("ia/orion_orbe.json"))); JSONArray S = o.getJSONArray("S"), L = o.getJSONArray("L"); Random r = new Random(33);
        float[][] pal = {{.62f, .78f, 1}, {.80f, .88f, 1}, {1, .84f, .62f}, {.78f, .62f, 1}, {.55f, .90f, 1}}; int nE = 1400, nL = 6500, nA = 30000, nD = 12000, nC = 1600, n = S.length(); est = n; fijas = nE + nL + n; sueltas = nA + nD + nC; float[] v = new float[(fijas + sueltas) * 10];
        for (int i = 0; i < nE; i++) { float u = 2 * r.nextFloat() - 1, q = (float) Math.sqrt(1 - u * u), D = 5 + 5 * r.nextFloat(); double a = 6.28318 * r.nextFloat(); pon(v, n++, (float) Math.cos(a) * q * D, u * D, -(float) Math.abs(Math.sin(a) * q * D) - 2, 4, r.nextFloat(), 3 + 18 * (float) Math.pow(r.nextFloat(), 9), r.nextFloat(), pal[r.nextInt(5)]); }
        float E = 1.42f, OX = -.02f, OY = .02f, tl = 0; float[] ac = new float[L.length()], cl = {.72f, .84f, 1};
        for (int i = 0; i < ac.length; i++) { JSONArray a = S.getJSONArray(L.getJSONArray(i).getInt(0)), b = S.getJSONArray(L.getJSONArray(i).getInt(1)); tl += (float) Math.hypot(a.getDouble(0) - b.getDouble(0), a.getDouble(1) - b.getDouble(1)) + .03f; ac[i] = tl; }
        float[][] sg = new float[ac.length][]; for (int i = 0; i < ac.length; i++) { JSONArray a = S.getJSONArray(L.getJSONArray(i).getInt(0)), b = S.getJSONArray(L.getJSONArray(i).getInt(1)); sg[i] = new float[]{(float) a.getDouble(0), (float) a.getDouble(1), (float) b.getDouble(0), (float) b.getDouble(1)}; }
        for (int i = 0; i < nL; i++) { float z = r.nextFloat() * tl; int li = 0; while (li < ac.length - 1 && ac[li] < z) li++; float[] s = sg[li]; float u = r.nextFloat(), w = .003f + .005f * r.nextFloat(); pon(v, n++, (s[0] + (s[2] - s[0]) * u - OX) * E + g(r) * w, (s[1] + (s[3] - s[1]) * u - OY) * E + g(r) * w, g(r) * .03f, 1, u, 1.7f + 1.4f * r.nextFloat(), r.nextFloat(), cl); }
        for (int i = 0; i < S.length(); i++) { JSONArray s = S.getJSONArray(i), co = s.getJSONArray(3); double m = s.getDouble(2); pon(v, i, ((float) s.getDouble(0) - OX) * E, ((float) s.getDouble(1) - OY) * E, 0, 2, 0, m < .6 ? 88 : m < 2.3 ? 64 : m < 3.3 ? 42 : 26, r.nextFloat(), new float[]{(float) co.getDouble(0), (float) co.getDouble(1), (float) co.getDouble(2)}); }
        int[] or = new int[sueltas]; for (int i = 0; i < sueltas; i++) or[i] = i; for (int i = sueltas - 1; i > 0; i--) { int j = r.nextInt(i + 1), k = or[i]; or[i] = or[j]; or[j] = k; } // mezcladas: se puede dibujar solo una parte
        for (int i = 0; i < nA; i++) { float y = 1 - 2 * (i + .5f) / nA, q = (float) Math.sqrt(1 - y * y), rr = 1 - (float) Math.pow(r.nextFloat(), 6) * .30f, b = (float) Math.pow(r.nextFloat(), 12); double an = 2.399963 * i; pon(v, n + or[i], (float) Math.cos(an) * q * rr, y * rr, (float) Math.sin(an) * q * rr, 0, r.nextFloat(), 2.1f + 1.5f * r.nextFloat() + 11 * b, r.nextFloat(), pal[r.nextFloat() < .72f ? (r.nextFloat() < .6f ? 0 : 1) : 2 + r.nextInt(3)]); }
        for (int i = 0; i < nD; i++) { float t = r.nextFloat(), rr = t < .45f ? 1.13f + .10f * r.nextFloat() : t < .9f ? 1.30f + .26f * (float) Math.pow(r.nextFloat(), 1.4) : 1.6f + .25f * r.nextFloat(); pon(v, n + or[nA + i], rr, g(r) * .008f, 0, 3, r.nextFloat(), 1.8f + 1.6f * r.nextFloat() + 9 * (float) Math.pow(r.nextFloat(), 16), r.nextFloat(), pal[r.nextInt(5)]); }
        for (int i = 0; i < nC; i++) { float u = 2 * r.nextFloat() - 1, q = (float) Math.sqrt(1 - u * u); double a = 6.28318 * r.nextFloat(); pon(v, n + or[nA + nD + i], (float) Math.cos(a) * q, u, (float) Math.sin(a) * q, 5, r.nextFloat(), 2 + 3 * r.nextFloat(), r.nextFloat(), pal[r.nextInt(5)]); }
        V = v;
    }

    private final class Hilo extends Thread {
        final SurfaceHolder sh; final int W, H; volatile boolean vivo = true; EGLDisplay d; EGLContext cx; EGLSurface sf;
        final float[] cu = ES[0].clone(), M = new float[9]; int vuelta; float T = (float) Math.random() * 40, gi = 1, niv, zoom = .60f, entra = 0; int bP, bQ, bA, nR;
        Hilo(SurfaceHolder h, int w, int hh) { super("orbe-hd"); sh = h; W = w; H = hh; }

        int sh(int t, String a) throws Exception { int s = GLES20.glCreateShader(t); GLES20.glShaderSource(s, Orion.read(getContext().getAssets().open("hd/" + a))); GLES20.glCompileShader(s); int[] ok = new int[1]; GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0); if (ok[0] == 0) throw new Exception(a + ": " + GLES20.glGetShaderInfoLog(s)); return s; }
        final class Prog {
            final int p; final int[] u = new int[UN.length];
            Prog(String v, String f) throws Exception { p = GLES20.glCreateProgram(); GLES20.glAttachShader(p, sh(GLES20.GL_VERTEX_SHADER, v + ".vert")); GLES20.glAttachShader(p, sh(GLES20.GL_FRAGMENT_SHADER, f + ".frag")); String[] at = v.equals("polvo") ? new String[]{"aP", "aS", "aC"} : v.equals("anillo") ? new String[]{"aR"} : new String[]{"aQ"}; for (int i = 0; i < at.length; i++) GLES20.glBindAttribLocation(p, i, at[i]); GLES20.glLinkProgram(p); int[] ok = new int[1]; GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0); if (ok[0] == 0) throw new Exception(f + ": " + GLES20.glGetProgramInfoLog(p)); for (int i = 0; i < u.length; i++) u[i] = GLES20.glGetUniformLocation(p, UN[i]); }
            int l(String n) { return GLES20.glGetUniformLocation(p, n); }
        }
        final String[] UN = {"uT", "uA", "uAsp", "uPx", "uGiro", "uEner", "uNiv", "uRad", "uFlu", "uGal", "uOnda", "uZoom", "uEntra", "uFuerza", "uTin", "uTin2", "uCam", "uCen"};
        final class Fbo { final int t, f, w, h; Fbo(int w, int h) throws Exception { this.w = w; this.h = h; t = tex(w, h, null, false); int[] x = new int[1]; GLES20.glGenFramebuffers(1, x, 0); f = x[0]; GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, f); GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, t, 0); if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) != GLES20.GL_FRAMEBUFFER_COMPLETE) throw new Exception("FBO " + w + "x" + h); } }
        int tex(int w, int h, ByteBuffer b, boolean rep) { int[] x = new int[1]; GLES20.glGenTextures(1, x, 0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, x[0]); GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, w, h, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, b); GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR); GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR); int m = rep ? GLES20.GL_REPEAT : GLES20.GL_CLAMP_TO_EDGE; GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, m); GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, m); return x[0]; }
        int buf(float[] a, int n) { FloatBuffer f = ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder()).asFloatBuffer(); f.put(a, 0, n).position(0); int[] x = new int[1]; GLES20.glGenBuffers(1, x, 0); GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, x[0]); GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, n * 4, f, GLES20.GL_STATIC_DRAW); return x[0]; }
        void at(int b, int[] tam) { GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, b); int st = 0, o = 0; for (int t : tam) st += t * 4; for (int i = 0; i < 3; i++) if (i < tam.length) { GLES20.glEnableVertexAttribArray(i); GLES20.glVertexAttribPointer(i, tam[i], GLES20.GL_FLOAT, false, st, o); o += tam[i] * 4; } else GLES20.glDisableVertexAttribArray(i); }
        void lig(Prog p, int t, String u, int k) { GLES20.glActiveTexture(GLES20.GL_TEXTURE0 + k); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, t); GLES20.glUniform1i(p.l(u), k); }
        void pleno(Fbo f) { GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, f == null ? 0 : f.f); GLES20.glViewport(0, 0, f == null ? W : f.w, f == null ? H : f.h); GLES20.glDisable(GLES20.GL_BLEND); at(bQ, new int[]{2}); GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4); }
        void paso(Prog p, int lt, int lp, Fbo o, Fbo de, float x, float y) { GLES20.glUseProgram(p.p); GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, o.t); GLES20.glUniform1i(lt, 0); GLES20.glUniform2f(lp, x, y); pleno(de); }
        void un(Prog p) {
            GLES20.glUseProgram(p.p); float as = H / (float) W; float[] z = {T, as, as, H / 380f, gi, cu[1], niv, cu[2], cu[3], cu[4], cu[5], zoom, entra, 1};
            for (int i = 0; i < z.length; i++) if (p.u[i] >= 0) GLES20.glUniform1f(p.u[i], z[i]);
            if (p.u[14] >= 0) GLES20.glUniform3f(p.u[14], cu[6], cu[7], cu[8]); if (p.u[15] >= 0) GLES20.glUniform3f(p.u[15], cu[9], cu[10], cu[11]); if (p.u[16] >= 0) GLES20.glUniformMatrix3fv(p.u[16], 1, false, M, 0); if (p.u[17] >= 0) GLES20.glUniform2f(p.u[17], .5f, cy);
        }

        void puntos(Prog p, int alto, float fuerza, int desde, int cuantos) { un(p); GLES20.glUniform1f(p.u[3], alto / 380f); GLES20.glUniform1f(p.u[13], fuerza); at(bP, new int[]{3, 4, 3}); GLES20.glDrawArrays(GLES20.GL_POINTS, desde, cuantos); }
        void anillos(Prog p, int et) { un(p); lig(p, et, "uEsp", 0); at(bA, new int[]{3}); GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, nR); }
        /** medicion de cada etapa (solo en las pruebas) */
        final long[] tm = new long[7]; long tu; void marca(int i) { GLES20.glFinish(); long n = System.nanoTime(); if (tu > 0) tm[i] += n - tu; tu = n; }

        @Override public void run() {
            try {
                armar(getContext()); d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY); int[] ve = new int[2]; EGL14.eglInitialize(d, ve, 0, ve, 1);
                int[] at = {EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_NONE}; EGLConfig[] cf = new EGLConfig[1]; int[] nc = new int[1]; EGL14.eglChooseConfig(d, at, 0, cf, 0, 1, nc, 0);
                cx = EGL14.eglCreateContext(d, cf[0], EGL14.EGL_NO_CONTEXT, new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0); sf = EGL14.eglCreateWindowSurface(d, cf[0], sh.getSurface(), new int[]{EGL14.EGL_NONE}, 0); if (!EGL14.eglMakeCurrent(d, sf, sf, cx)) throw new Exception("EGL");
                Prog pP = new Prog("polvo", "polvo"), pA = new Prog("anillo", "anillo"), pN = new Prog("pleno", "nucleo"), pC = new Prog("pleno", "cielo"), pB = new Prog("pleno", "claro"), pD = new Prog("pleno", "borro"), pM = new Prog("pleno", "mezcla"), pV = new Prog("pleno", "pantalla"), pE = new Prog("polvo", "estrella");
                bP = buf(V, V.length); bQ = buf(new float[]{-1, -1, 1, -1, -1, 1, 1, 1}, 8); int SEG = 240; float[] an = new float[(4 * (SEG + 1) * 2 + 12) * 3]; int k = 0;
                for (int a = 0; a < 4; a++) { if (a > 0) for (int i = 0; i < 2; i++) { an[k++] = 0; an[k++] = 0; an[k++] = a; } for (int i = 0; i <= SEG; i++) { float x = 6.2831853f * i / SEG; an[k++] = x; an[k++] = 0; an[k++] = a; an[k++] = x; an[k++] = 1; an[k++] = a; } an[k++] = 6.2831853f; an[k++] = 1; an[k++] = a; } bA = buf(an, k); nR = k / 3;
                Random r = new Random(7); byte[] rd = new byte[65536]; r.nextBytes(rd); ByteBuffer rb = ByteBuffer.allocateDirect(262144); for (int i = 0; i < 65536; i++) { rb.put(rd[i]); rb.put(rd[((i >> 8) + 17 & 255) << 8 | ((i & 255) + 37 & 255)]); rb.put((byte) 0); rb.put((byte) 255); } rb.position(0); int ru = tex(256, 256, rb, true);
                Fbo es = new Fbo(W / 4, H / 4), lo = new Fbo(640, 360), nu = new Fbo(W / 4, H / 4), a1 = new Fbo(W / 4, H / 4), a2 = new Fbo(W / 4, H / 4), c1 = new Fbo(W / 16, H / 16), c2 = new Fbo(W / 16, H / 16), ci = new Fbo(640, 360); ByteBuffer eb = ByteBuffer.allocateDirect(256); int et = tex(64, 1, eb, false);
                GLES20.glUseProgram(pC.p); GLES20.glUniform1f(pC.l("uAsp"), H / (float) W); lig(pC, ru, "uRui", 0); pleno(ci);
                int bt = pB.l("uTx"), bp = pB.l("uPaso"), dt = pD.l("uTx"), dp = pD.l("uPaso"); float parte = 1; long ult = System.nanoTime(), med = 0; int cuad = 0; long desde = System.nanoTime(); float suma = 0;
                while (vivo) {
                    long t0 = System.nanoTime(); float s = Math.min(.1f, (t0 - ult) / 1e9f); ult = t0; T += s; if (T > 3000) T -= 2900;
                    int e = Voz.hablando && estado != 1 ? 3 : estado; float[] z = ES[e]; float f = Math.min(1, s * 2.6f); for (int i = 0; i < 12; i++) cu[i] += (z[i] - cu[i]) * f; gi += s * cu[0]; if (gi > 6283) gi -= 6283;
                    float o = Orbe.nivel(e, T); niv += (o - niv) * Math.min(1, s * (o > niv ? 20 : 9)); entra += (1 - entra) * Math.min(1, s * 1.9f); zoom += (.74f - zoom) * Math.min(1, s * 1.7f);
                    double ya = .20 * Math.sin(T * .13), xa = .10 * Math.sin(T * .17); float c = (float) Math.cos(ya), si = (float) Math.sin(ya), ce = (float) Math.cos(xa), se = (float) Math.sin(xa); M[0] = c; M[1] = si * se; M[2] = -si * ce; M[3] = 0; M[4] = ce; M[5] = se; M[6] = si; M[7] = -c * se; M[8] = c * ce;
                    eb.position(0); for (int i = 0; i < 64; i++) { eb.put((byte) Math.max(0, Math.min(255, 255 * niv * (.35 + .65 * Math.abs(Math.sin(i * .9 + T * 9) * Math.sin(i * .37 - T * 5))) * (1 - i / 90f) + 10))); eb.put((byte) 0); eb.put((byte) 0); eb.put((byte) 255); } eb.position(0); GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, et); GLES20.glTexSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, 64, 1, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, eb);
                    boolean par = medir || (++vuelta & 1) == 0 || vuelta < 4; // lo difuso (plasma y resplandor) se renueva cuadro por medio: no se nota y deja aire para el polvo en Full HD
                    if (par) { un(pN); lig(pN, ru, "uRui", 0); pleno(nu); }
                    if (medir) marca(0);
                    // el resplandor sale de una version chica y con menos polvo
                    int nS = fijas, nD = Math.round(sueltas * parte), nB = Math.round(sueltas * Math.min(parte, .4f));
                    if (medir || !par || vuelta < 4) {
                    GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, es.f); GLES20.glViewport(0, Math.round((cy - .5f) * es.h), es.w, es.h); GLES20.glClearColor(0, 0, 0, 1); GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT); GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
                    anillos(pA, et); puntos(pP, es.h, .85f, est + 1400, nS - est - 1400 + nB); puntos(pE, es.h, .55f, 0, est); if (medir) marca(1);
                    paso(pD, dt, dp, es, a1, 1f / a1.w, 0); paso(pB, bt, bp, a1, a2, 0, .5f / a1.h); paso(pB, bt, bp, a2, c1, 1f / a1.w, 1f / a1.h); paso(pD, dt, dp, c1, c2, 1f / c1.w, 0); paso(pD, dt, dp, c2, c1, 0, 1f / c1.h); paso(pD, dt, dp, c1, c2, 2f / c1.w, 0); paso(pD, dt, dp, c2, c1, 0, 2f / c1.h);
                    }
                    un(pM); lig(pM, nu.t, "uNu", 0); lig(pM, a2.t, "uB1", 1); lig(pM, c1.t, "uB2", 2); lig(pM, ci.t, "uCi", 3); pleno(lo); if (medir) marca(2);
                    GLES20.glUseProgram(pV.p); lig(pV, lo.t, "uTx", 0); lig(pV, ru, "uRui", 1); GLES20.glUniform2f(pV.l("uPaso"), W / 256f, H / 256f); GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0); GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT); pleno(null); if (medir) marca(3);
                    GLES20.glViewport(0, Math.round((cy - .5f) * H), W, H); GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_COLOR); // suma con tope suave: no se quema
                    anillos(pA, et); if (medir) marca(4); puntos(pP, H, 1, est, nS - est + nD); puntos(pE, H, 1, 0, est); if (medir) marca(5);
                    if (!EGL14.eglSwapBuffers(d, sf)) break;
                    if (medir) marca(6);
                    if (++cuad == 45) { // cada 45 cuadros mira si llega fluido
                        float fps = cuad * 1e9f / (System.nanoTime() - desde); info = W + "x" + H + " " + Math.round(fps) + " cuadros/s, polvo " + Math.round(parte * 100) + "%"; if (++med <= 4 || med % 20 == 0) Orion.log("orbe HD: " + info); cuad = 0; desde = System.nanoTime();
                        if (medir) { StringBuilder x = new StringBuilder("orbe HD ms: "); String[] q = {"nucleo", "chico", "brillo", "fondo", "anillos", "polvo", "mostrar"}; for (int i = 0; i < 7; i++) { x.append(q[i]).append(' ').append(String.format(java.util.Locale.ROOT, "%.1f", tm[i] / 45e6)).append("  "); tm[i] = 0; } Orion.log(x.toString()); }
                        else if (med > 1 && fps < 20) { if (parte > .75f) parte = .7f; else if (nivelRes < RES.length - 1) { final int n = ++nivelRes; Orion.prefs.edit().putInt("orbe_res", n).apply(); Orion.main.post(new Runnable() { public void run() { getHolder().setFixedSize(RES[n][0], RES[n][1]); } }); } else if (parte > .4f) parte = .35f; }
                    }
                    long q = 33333333L - (System.nanoTime() - t0); if (q > 1500000) Thread.sleep(q / 1000000); // 30 por segundo: parejo y sin calentar la TV
                }
            } catch (InterruptedException ignored) { } catch (Throwable e) { Orion.log("orbe HD: " + e); }
            finally { try { EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT); if (sf != null) EGL14.eglDestroySurface(d, sf); if (cx != null) EGL14.eglDestroyContext(d, cx); EGL14.eglReleaseThread(); } catch (Throwable ignored) { } }
        }
    }
}
