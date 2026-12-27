package com.orioncodelabs.boot;

import android.graphics.Bitmap;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

/** Generador de códigos QR a puro código (modo byte, corrección M, versiones 1–10). Suficiente para una URL local. */
final class Qr {
    // por version (1..10), nivel M: {ecPorBloque, bloquesG1, datosG1, bloquesG2, datosG2}
    static final int[][] M = {{}, {10,1,16,0,0},{16,1,28,0,0},{26,1,44,0,0},{18,2,32,0,0},{24,2,43,0,0},
            {16,4,27,0,0},{18,4,31,0,0},{22,2,38,2,39},{22,3,36,2,37},{26,4,43,1,44}};
    static final int[][] ALIGN = {{},{},{6,18},{6,22},{6,26},{6,30},{6,34},{6,22,38},{6,24,42},{6,26,46},{6,28,50}};
    static final int[] EXP = new int[512], LOG = new int[256];
    static { int x = 1; for (int i = 0; i < 255; i++) { EXP[i] = x; LOG[x] = i; x <<= 1; if ((x & 0x100) != 0) x ^= 0x11d; } for (int i = 255; i < 512; i++) EXP[i] = EXP[i - 255]; }
    static int mul(int a, int b) { return a == 0 || b == 0 ? 0 : EXP[LOG[a] + LOG[b]]; }

    static int[] polymul(int[] a, int[] b) {
        int[] r = new int[a.length + b.length - 1];
        for (int i = 0; i < a.length; i++) for (int j = 0; j < b.length; j++) r[i + j] ^= mul(a[i], b[j]);
        return r;
    }
    static int[] ecc(int[] data, int ecLen) {
        int[] gen = {1};
        for (int i = 0; i < ecLen; i++) gen = polymul(gen, new int[]{1, EXP[i]});
        int[] msg = new int[data.length + ecLen];
        System.arraycopy(data, 0, msg, 0, data.length);
        for (int i = 0; i < data.length; i++) { int c = msg[i]; if (c != 0) for (int j = 0; j < gen.length; j++) msg[i + j] ^= mul(gen[j], c); }
        int[] out = new int[ecLen];
        System.arraycopy(msg, data.length, out, 0, ecLen);
        return out;
    }

    static int totalData(int v) { int[] s = M[v]; return s[1] * s[2] + s[3] * s[4]; }

    /** Devuelve la matriz de módulos (true = negro). mask fijo = 0 (el escáner lo lee del format info). */
    static boolean[][] encode(String text) {
        byte[] bytes;
        try { bytes = text.getBytes("UTF-8"); } catch (Exception e) { bytes = text.getBytes(); }
        int v = 1;
        while (v < 10) { int cc = v < 10 ? 8 : 16; int need = (4 + cc + bytes.length * 8 + 7) / 8; if (totalData(v) >= need) break; v++; }
        int cc = v < 10 ? 8 : 16;
        // bitstream de datos
        List<Integer> bits = new ArrayList<>();
        putBits(bits, 0b0100, 4);
        putBits(bits, bytes.length, cc);
        for (byte b : bytes) putBits(bits, b & 0xff, 8);
        int cap = totalData(v) * 8;
        for (int i = 0; i < 4 && bits.size() < cap; i++) bits.add(0);
        while (bits.size() % 8 != 0) bits.add(0);
        int[] dataCw = new int[bits.size() / 8];
        for (int i = 0; i < dataCw.length; i++) { int b = 0; for (int j = 0; j < 8; j++) b = (b << 1) | bits.get(i * 8 + j); dataCw[i] = b; }
        int[] pad = {0xEC, 0x11}; int pi = 0;
        int[] full = new int[totalData(v)];
        System.arraycopy(dataCw, 0, full, 0, dataCw.length);
        for (int i = dataCw.length; i < full.length; i++) full[i] = pad[pi++ % 2];
        // bloques
        int[] s = M[v]; int ecLen = s[0];
        int[][] db = new int[s[1] + s[3]][]; int[][] eb = new int[db.length][]; int p = 0;
        for (int g = 0; g < 2; g++) { int nb = g == 0 ? s[1] : s[3], dl = g == 0 ? s[2] : s[4]; for (int k = 0; k < nb; k++) { int[] blk = new int[dl]; System.arraycopy(full, p, blk, 0, dl); p += dl; db[(g == 0 ? 0 : s[1]) + k] = blk; eb[(g == 0 ? 0 : s[1]) + k] = ecc(blk, ecLen); } }
        List<Integer> seq = new ArrayList<>();
        int maxd = Math.max(s[2], s[4]);
        for (int i = 0; i < maxd; i++) for (int[] blk : db) if (i < blk.length) seq.add(blk[i]);
        for (int i = 0; i < ecLen; i++) for (int[] blk : eb) seq.add(blk[i]);
        // bits finales
        boolean[] flow = new boolean[seq.size() * 8];
        for (int i = 0; i < seq.size(); i++) for (int j = 0; j < 8; j++) flow[i * 8 + j] = ((seq.get(i) >> (7 - j)) & 1) == 1;
        return place(v, flow);
    }

    static void putBits(List<Integer> l, int val, int len) { for (int i = len - 1; i >= 0; i--) l.add((val >> i) & 1); }

    static boolean[][] place(int v, boolean[] flow) {
        int n = v * 4 + 17;
        int[][] m = new int[n][n]; boolean[][] fn = new boolean[n][n];
        // finders + separadores
        int[][] fc = {{0, 0}, {0, n - 7}, {n - 7, 0}};
        for (int[] f : fc) for (int dr = -1; dr <= 7; dr++) for (int dc = -1; dc <= 7; dc++) {
            int r = f[0] + dr, c = f[1] + dc; if (r < 0 || c < 0 || r >= n || c >= n) continue;
            boolean dark = (dr >= 0 && dr <= 6 && (dc == 0 || dc == 6)) || (dc >= 0 && dc <= 6 && (dr == 0 || dr == 6)) || (dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4);
            m[r][c] = dark ? 1 : 0; fn[r][c] = true;
        }
        // timing
        for (int i = 8; i < n - 8; i++) { if (!fn[6][i]) { m[6][i] = (i % 2 == 0) ? 1 : 0; fn[6][i] = true; } if (!fn[i][6]) { m[i][6] = (i % 2 == 0) ? 1 : 0; fn[i][6] = true; } }
        // dark module
        m[4 * v + 9][8] = 1; fn[4 * v + 9][8] = true;
        // alignment
        int[] al = ALIGN[v]; int last = al.length > 0 ? al[al.length - 1] : -1;
        for (int ar : al) for (int ac : al) {
            boolean f1 = ar == 6 && ac == 6, f2 = ar == 6 && ac == last, f3 = ar == last && ac == 6;
            if (f1 || f2 || f3) continue;
            for (int dr = -2; dr <= 2; dr++) for (int dc = -2; dc <= 2; dc++) { int r = ar + dr, c = ac + dc; boolean dark = Math.max(Math.abs(dr), Math.abs(dc)) != 1; m[r][c] = dark ? 1 : 0; fn[r][c] = true; }
        }
        // reservar format info
        for (int i = 0; i <= 8; i++) { if (i != 6) { res(fn, 8, i, n); res(fn, i, 8, n); } }
        res(fn, 8, n - 8, n);
        for (int i = 0; i < 8; i++) { res(fn, 8, n - 1 - i, n); res(fn, n - 1 - i, 8, n); }
        // reservar version info
        if (v >= 7) for (int i = 0; i < 6; i++) for (int j = 0; j < 3; j++) { fn[i][n - 11 + j] = true; fn[n - 11 + j][i] = true; }
        // datos en zigzag, mask 0
        int bi = 0; boolean up = true; int col = n - 1;
        while (col > 0) {
            if (col == 6) col = 5;
            for (int i = 0; i < n; i++) {
                int r = up ? n - 1 - i : i;
                for (int k = 0; k < 2; k++) {
                    int c = col - k;
                    if (!fn[r][c]) { int bit = bi < flow.length && flow[bi] ? 1 : 0; bi++; if (((r + c) % 2) == 0) bit ^= 1; m[r][c] = bit; }
                }
            }
            col -= 2; up = !up;
        }
        // format info (M, mask 0)
        int data = (0b00 << 3) | 0;
        int rem = data; for (int i = 0; i < 10; i++) rem = (rem << 1) ^ (((rem >> 9) & 1) * 0x537);
        int fbits = ((data << 10) | rem) ^ 0x5412;
        for (int i = 0; i <= 5; i++) m[i][8] = bit(fbits, i);
        m[7][8] = bit(fbits, 6); m[8][8] = bit(fbits, 7); m[8][7] = bit(fbits, 8);
        for (int i = 9; i < 15; i++) m[8][14 - i] = bit(fbits, i);
        for (int i = 0; i < 8; i++) m[n - 1 - i][8] = bit(fbits, i);
        for (int i = 8; i < 15; i++) m[8][n - 15 + i] = bit(fbits, i);
        m[n - 8][8] = 1;
        // version info
        if (v >= 7) {
            int vr = v; for (int i = 0; i < 12; i++) vr = (vr << 1) ^ (((vr >> 11) & 1) * 0x1F25);
            int vbits = (v << 12) | vr;
            for (int i = 0; i < 18; i++) { int b = bit(vbits, i); int a = n - 11 + i % 3, bb = i / 3; m[bb][a] = b; m[a][bb] = b; }
        }
        boolean[][] out = new boolean[n][n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) out[r][c] = m[r][c] == 1;
        return out;
    }
    static void res(boolean[][] fn, int r, int c, int n) { if (r >= 0 && c >= 0 && r < n && c < n) fn[r][c] = true; }
    static int bit(int v, int i) { return (v >> i) & 1; }

    static Bitmap bitmap(String text, int px, int dark, int light) {
        boolean[][] m = encode(text);
        int n = m.length, quiet = 4, mods = n + quiet * 2;
        int scale = Math.max(1, px / mods);
        int size = mods * scale;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        int[] row = new int[size];
        for (int y = 0; y < size; y++) {
            int my = y / scale - quiet;
            for (int x = 0; x < size; x++) { int mx = x / scale - quiet; row[x] = (my >= 0 && my < n && mx >= 0 && mx < n && m[my][mx]) ? dark : light; }
            bmp.setPixels(row, 0, size, 0, y, size, 1);
        }
        return bmp;
    }
    @SuppressWarnings("unused") static int c() { return Color.BLACK; }
}
