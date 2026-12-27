package com.orioncodelabs.ia;

/**
 * Timbre de Orion: acerca la voz en vivo a la voz grabada, para que no se note cual es cual. Recibe y devuelve muestras de 24 kHz.
 */
public final class Timbre {
    static final int SR = 24000;
    /** semitonos hacia abajo: mueve tono y cuerpo a la vez, como un pecho mas grande */
    static final double BAJA = 1.15;

    /** la voz en vivo ya se parece mucho a la voz grabada de Orion: solo le faltan presencia y el mismo volumen */
    public static short[] aplicar(short[] e) {
        int n = e.length; if (n < 2400) return e; float[] y = new float[n]; for (int i = 0; i < n; i++) y[i] = e[i] / 32768f; pasa(y, 52, true); eq(y, 82, .7, 2); eq(y, 255, 1.4, -1.7); eq(y, 2080, 1.05, 5); eq(y, 5600, .9, 1.2);
        float p = 1e-6f; for (float v : y) p = Math.max(p, Math.abs(v)); double r = 0; int c = 0; for (float v : y) if (Math.abs(v) > p * .05f) { r += v * v; c++; } float g = (float) Math.min(1.75 / p, .150 / Math.sqrt(r / Math.max(1, c)));
        short[] s = new short[n]; for (int i = 0; i < n; i++) { float v = y[i] * g; float a = Math.abs(v); if (a > .55f) v = Math.signum(v) * (.55f + .38f * (float) Math.tanh((a - .55f) / .38f)); s[i] = (short) Math.max(-32767, Math.min(32767, v * 32767)); } return s;
    }
    /** mas grave y de maquina, por si algun dia se quiere una voz asi */
    public static short[] maquina(short[] e) {
        int n = e.length; if (n < 2400) return e; float[] x = new float[n]; for (int i = 0; i < n; i++) x[i] = e[i] / 32768f;
        x = tono(x, Math.pow(2, -BAJA / 12)); n = x.length;
        float[] sub = grave(x), coro = coro(x), aire = aire(x), y = new float[n + SR * 7 / 20];
        for (int i = 0; i < n; i++) y[i] = x[i] * .84f + sub[i] * .52f + coro[i] * .26f + aire[i] * .55f;
        eq(y, 120, .8, 3.2); eq(y, 330, 1.1, -2.2); eq(y, 2900, .9, 2.6); eq(y, 7600, .8, 1.6); comprimir(y); sala(y);
        float p = 1e-6f; for (float v : y) p = Math.max(p, Math.abs(v)); double r = 0; int c = 0; for (float v : y) if (Math.abs(v) > p * .05f) { r += v * v; c++; } float g = (float) Math.min(1.75 / p, .150 / Math.sqrt(r / Math.max(1, c)));
        int fin = y.length; while (fin > n && Math.abs(y[fin - 1]) * g < .0012f) fin--; short[] s = new short[fin]; for (int i = 0; i < fin; i++) { float v = y[i] * g; float a = Math.abs(v); if (a > .55f) v = Math.signum(v) * (.55f + .38f * (float) Math.tanh((a - .55f) / .38f)); s[i] = (short) Math.max(-32767, Math.min(32767, v * 32767)); } return s;
    }
    /** cambia el tono sin cambiar la duracion: solapado de granos alineados por parecido y remuestreo */
    static float[] tono(float[] x, double r) {
        int N = 960, H = N / 2, B = 260, n = x.length; int m = (int) (n * r) ; float[] o = new float[m + N * 2], w = new float[m + N * 2]; double sal = 1 / r; // se comprime el tiempo y despues se estira al remuestrear
        int ant = 0; for (int k = 0; k * H + N < m + N; k++) {
            int ps = k * H, pe = (int) Math.round(ps * sal), mejor = pe; if (k > 0) { double mx = -1e9; int nat = ant + H; for (int d = -B; d <= B; d += 2) { int q = pe + d; if (q < 0 || q + N >= n || nat + H >= n) continue; double a = 0, b = 1e-6; for (int i = 0; i < H; i += 3) { a += x[q + i] * x[nat + i]; b += x[q + i] * x[q + i]; } a /= Math.sqrt(b); if (a > mx) { mx = a; mejor = q; } } }
            ant = mejor; for (int i = 0; i < N; i++) { int q = mejor + i; if (q < 0 || q >= n || ps + i >= o.length) continue; float v = (float) (.5 - .5 * Math.cos(2 * Math.PI * (i + .5) / N)); o[ps + i] += x[q] * v; w[ps + i] += v; }
        }
        for (int i = 0; i < o.length; i++) if (w[i] > .02f) o[i] /= w[i]; float[] y = new float[n]; for (int i = 0; i < n; i++) { double p = i * r; int a = (int) p; float f = (float) (p - a); float p0 = o[Math.max(0, a - 1)], p1 = o[a], p2 = o[Math.min(o.length - 1, a + 1)], p3 = o[Math.min(o.length - 1, a + 2)]; y[i] = p1 + .5f * f * (p2 - p0 + f * (2 * p0 - 5 * p1 + 4 * p2 - p3 + f * (3 * (p1 - p2) + p3 - p0))); } return y;
    }
    /** una octava abajo que sigue a la voz: el peso */
    static float[] grave(float[] x) {
        int n = x.length; float[] b = x.clone(); pasa(b, 210, false); pasa(b, 210, false); float[] y = new float[n]; float s = 1; float en = 0; boolean pos = false;
        for (int i = 0; i < n; i++) { if (b[i] > .0015f && !pos) { pos = true; s = -s; } else if (b[i] < -.0015f) pos = false; en += (Math.abs(b[i]) - en) * (Math.abs(b[i]) > en ? .02f : .0012f); y[i] = b[i] * s * 1.4f; }
        pasa(y, 170, false); pasa(y, 170, false); pasa(y, 48, true); return y;
    }
    /** dos copias apenas corridas con un peine corto: el brillo metalico, sutil */
    static float[] coro(float[] x) {
        int n = x.length; float[] y = new float[n]; float[] h = x.clone(); pasa(h, 420, true); double f1 = 0, f2 = 0; float[] z = new float[128]; int j = 0;
        for (int i = 0; i < n; i++) { f1 += 2 * Math.PI * .37 / SR; f2 += 2 * Math.PI * .53 / SR; double a = 260 + 62 * Math.sin(f1), b = 372 + 80 * Math.sin(f2 + 1.3); float v = .55f * lee(h, i - a) + .5f * lee(h, i - b); int q = (j + 128 - 91) & 127; float c = v + .42f * z[q]; z[j] = c; j = (j + 1) & 127; y[i] = c; } return y;
    }
    /** armonicos altos: presencia y filo digital */
    static float[] aire(float[] x) { int n = x.length; float[] y = x.clone(); pasa(y, 3300, true); pasa(y, 3300, true); for (int i = 0; i < n; i++) y[i] = (float) Math.tanh(y[i] * 7) * .085f; pasa(y, 4200, true); return y; }
    /** rebotes cortos de una sala chica de metal */
    static void sala(float[] y) {
        int[] d = {(int) (.0113 * SR), (int) (.0197 * SR), (int) (.0291 * SR), (int) (.0437 * SR)}; float[] g = {.16f, .13f, .11f, .085f}; int n = y.length; float[] e = new float[n]; float lp = 0;
        for (int i = 0; i < n; i++) { float v = 0; for (int k = 0; k < 4; k++) if (i >= d[k]) v += (y[i - d[k]] + e[i - d[k]] * .55f) * g[k]; lp += (v - lp) * .52f; e[i] = lp; } for (int i = 0; i < n; i++) y[i] += e[i] * .80f;
    }
    static void comprimir(float[] y) { float en = 0; for (int i = 0; i < y.length; i++) { float a = Math.abs(y[i]); en += (a - en) * (a > en ? .012f : .0007f); float u = .11f; if (en > u) y[i] *= (float) Math.pow(u / en, .52); y[i] *= 1.9f; } }
    private static float lee(float[] x, double p) { int a = (int) Math.floor(p); float f = (float) (p - a); return a < 0 || a + 1 >= x.length ? 0 : x[a] * (1 - f) + x[a + 1] * f; }
    static void pasa(float[] x, double f, boolean alto) { double w = 2 * Math.PI * f / SR, c = Math.cos(w), al = Math.sin(w) / (2 * .7071), a0 = 1 + al, b1 = alto ? -(1 + c) : 1 - c, b0 = Math.abs(b1) / 2; bi(x, b0 / a0, b1 / a0, b0 / a0, -2 * c / a0, (1 - al) / a0); }
    static void eq(float[] x, double f, double q, double db) { double A = Math.pow(10, db / 40), w = 2 * Math.PI * f / SR, c = Math.cos(w), al = Math.sin(w) / (2 * q), a0 = 1 + al / A; bi(x, (1 + al * A) / a0, -2 * c / a0, (1 - al * A) / a0, -2 * c / a0, (1 - al / A) / a0); }
    static void bi(float[] x, double b0, double b1, double b2, double a1, double a2) { double z1 = 0, z2 = 0; for (int i = 0; i < x.length; i++) { double v = x[i], y = b0 * v + z1; z1 = b1 * v - a1 * y + z2; z2 = b2 * v - a2 * y; x[i] = (float) y; } }

    // ---------------- WAV de 16 bits mono ----------------
    public static short[] leer(byte[] w) { int o = 44; for (int i = 12; i + 8 < w.length && i < 4096; ) { int l = i32(w, i + 4); if (w[i] == 'd' && w[i + 1] == 'a' && w[i + 2] == 't' && w[i + 3] == 'a') { o = i + 8; break; } i += 8 + Math.max(0, l); } int n = (w.length - o) / 2; short[] s = new short[Math.max(0, n)]; for (int i = 0; i < n; i++) s[i] = (short) ((w[o + i * 2] & 255) | w[o + i * 2 + 1] << 8); return s; }
    private static int i32(byte[] b, int i) { return (b[i] & 255) | (b[i + 1] & 255) << 8 | (b[i + 2] & 255) << 16 | b[i + 3] << 24; }
    public static byte[] escribir(short[] s) { byte[] b = new byte[44 + s.length * 2]; byte[] h = "RIFF____WAVEfmt ".getBytes(); System.arraycopy(h, 0, b, 0, 16); p32(b, 4, 36 + s.length * 2); p32(b, 16, 16); b[20] = 1; b[22] = 1; p32(b, 24, SR); p32(b, 28, SR * 2); b[32] = 2; b[34] = 16; b[36] = 'd'; b[37] = 'a'; b[38] = 't'; b[39] = 'a'; p32(b, 40, s.length * 2); for (int i = 0; i < s.length; i++) { b[44 + i * 2] = (byte) s[i]; b[45 + i * 2] = (byte) (s[i] >> 8); } return b; }
    private static void p32(byte[] b, int i, int v) { b[i] = (byte) v; b[i + 1] = (byte) (v >> 8); b[i + 2] = (byte) (v >> 16); b[i + 3] = (byte) (v >> 24); }

    /** corta una grabacion de muchas frases separadas por silencios; null si la cantidad de tramos no coincide con lo pedido */
    public static short[][] cortar(short[] s, int esperadas) {
        int h = SR / 100, n = s.length / h; double[] e = new double[n]; double mx = 0; for (int i = 0; i < n; i++) { double a = 0; for (int k = 0; k < h; k++) { double v = s[i * h + k]; a += v * v; } e[i] = Math.sqrt(a / h); mx = Math.max(mx, e[i]); }
        for (int corte : new int[]{30, 24, 36, 20, 44, 16, 55}) { double u = mx * .022; java.util.List<int[]> l = new java.util.ArrayList<>(); int ini = -1, ult = -1; for (int i = 0; i < n; i++) if (e[i] > u) { if (ini < 0) ini = i; else if (i - ult > corte) { if (ult - ini > 6) l.add(new int[]{ini, ult}); ini = i; } ult = i; } if (ini >= 0 && ult - ini > 6) l.add(new int[]{ini, ult});
            if (l.size() == esperadas) { short[][] r = new short[esperadas][]; for (int i = 0; i < esperadas; i++) { int a = Math.max(0, (l.get(i)[0] - 4) * h), b = Math.min(s.length, (l.get(i)[1] + 9) * h); r[i] = java.util.Arrays.copyOfRange(s, a, b); int f = SR / 60; for (int k = 0; k < f && k < r[i].length; k++) { r[i][k] = (short) (r[i][k] * k / f); r[i][r[i].length - 1 - k] = (short) (r[i][r[i].length - 1 - k] * k / f); } } return r; } }
        return null;
    }
    /** uso en la PC: Timbre entrada.wav salida.wav */
    public static void main(String[] a) throws Exception { for (int i = 0; i + 1 < a.length; i += 2) java.nio.file.Files.write(java.nio.file.Paths.get(a[i + 1]), escribir(aplicar(leer(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(a[i])))))); }
}
