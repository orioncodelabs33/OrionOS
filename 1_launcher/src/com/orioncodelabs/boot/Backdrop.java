package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import java.util.Random;

/**
 * Fondo de OrionOS: cielo profundo HD, la constelacion real de Orion con los colores verdaderos de cada estrella, pulsos de datos
 * por las lineas, estrellas que titilan, estrellas fugaces y la marca. Coincide con el ultimo cuadro de la intro.
 * Todo lo que brilla sale de una sola hoja de figuras y se manda junto a la placa de video: tres pasos por cuadro en vez de doscientos.
 */
public class Backdrop extends View {
    static final float[] SX = {-0.2024f,0.048f,-0.0354f,-0.0823f,-0.0444f,-0.0093f,-0.1406f,0.1363f,-0.0379f,-0.0367f,-0.0375f,0.3422f,0.3309f,0.3054f,0.3358f,0.3001f,0.2696f,-0.2626f,-0.3422f,-0.3058f,-0.1959f};
    static final float[] SY = {-0.0703f,-0.035f,-0.1546f,0.242f,0.2172f,0.1871f,0.5f,0.451f,0.3744f,0.3571f,0.3386f,-0.0554f,-0.0101f,0.0956f,-0.1201f,-0.1619f,0.1198f,-0.1451f,-0.2974f,-0.3161f,-0.5f};
    static final float[] SM = {0.45f,1.64f,3.39f,1.77f,1.69f,2.23f,2.09f,0.13f,2.77f,4.0f,4.59f,3.19f,3.69f,3.72f,4.35f,4.65f,4.47f,4.12f,4.45f,4.42f,4.39f};
    static final int[] SC = {0xFFFFB36B,0xFFC9DAFF,0xFFD4E1FF,0xFFCFDDFF,0xFFD2DFFF,0xFFD6E2FF,0xFFC8D8FF,0xFFBFD3FF,0xFFD9E4FF,0xFFFF9FC2,0xFFDCE6FF,0xFFFFF4E0,0xFFDCE6FF,0xFFDCE6FF,0xFFF0F4FF,0xFFF4F6FF,0xFFFFE2C0,0xFFF4F6FF,0xFFDCE6FF,0xFFDCE6FF,0xFFFFF1D6};
    static final int[][] SL = {{2,0},{2,1},{0,1},{0,3},{1,5},{3,4},{4,5},{3,6},{5,7},{10,9},{9,8},{1,11},{15,14},{14,11},{11,12},{12,13},{13,16},{0,17},{17,19},{19,20},{17,18}};
    static final int MAIN = 8, M42 = 9; // las primeras 8 son la figura principal

    // ---------------- la hoja de figuras ----------------
    /** cada figura va casi al tamano en que se ve: asi queda nitida y sin escalones */
    private static final int HW = 128, HH = 64; private static final float[] BRILLO = {1, 1, 63, 63}, D1 = {66, 1, 72, 7}, D2 = {75, 1, 85, 11}, RAYO = {66, 14, 126, 17}, ESTELA = {66, 20, 126, 23}, L1 = {68, 26, 124, 33}, L2 = {68, 40, 124, 47};
    private static Bitmap hoja, cielo; private static int cieloDe; private static float hojaDe, alto1 = 3.5f, alto2 = 3.5f;
    private static float cubre(float o, float medio) { return Math.max(0, Math.min(medio, o + .5f) - Math.max(-medio, o - .5f)); }
    private static synchronized Bitmap hoja() {
        if (hoja != null && hojaDe == Ui.dens) return hoja; int[] px = new int[HW * HH]; hojaDe = Ui.dens;
        for (int y = 0; y < 62; y++) for (int x = 0; x < 62; x++) { float d = (float) Math.hypot(x - 30.5f, y - 30.5f) / 31f; px[(y + 1) * HW + x + 1] = blanco(d >= 1 ? 0 : (float) Math.pow(1 - d, 2.2)); }
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) px[(y + 1) * HW + x + 66] = blanco(2f - (float) Math.hypot(x - 2.5f, y - 2.5f));
        for (int y = 0; y < 10; y++) for (int x = 0; x < 10; x++) px[(y + 1) * HW + x + 75] = blanco(3.5f - (float) Math.hypot(x - 4.5f, y - 4.5f));
        for (int x = 0; x < 60; x++) { px[15 * HW + x + 66] = blanco(1 - Math.abs(x - 29.5f) / 30f); px[21 * HW + x + 66] = blanco(x / 59f); }
        // lineas de la constelacion: un halo azul ancho y el trazo claro en el medio, fila por fila
        for (int k = 0; k < 2; k++) { float an = (k == 0 ? 3.2f : 2.4f) * Ui.dens / 2, fi = (k == 0 ? .9f : .7f) * Ui.dens / 2, es = Math.max(1, (an + 1) / 3.5f); if (k == 0) alto1 = 3.5f * es; else alto2 = 3.5f * es; an /= es; fi /= es;
            for (int y = 0; y < 7; y++) { float o = y - 3, al = (k == 0 ? 34 : 20) / 255f * cubre(o, an), af = (k == 0 ? 120 : 70) / 255f * Math.max(cubre(o, fi), 0), t = af + al * (1 - af); int c = Ui.mix(0xFF8FB0FF, 0xFFDCE6FF, t <= 0 ? 0 : af / t); for (int x = 66; x < 126; x++) px[((k == 0 ? 26 : 40) + y) * HW + x] = Math.round(255 * t) << 24 | c & 0xFFFFFF; } }
        hoja = Bitmap.createBitmap(px, HW, HH, Bitmap.Config.ARGB_8888); return hoja;
    }
    private static int blanco(float a) { return Math.round(255 * Math.max(0, Math.min(1, a))) << 24 | 0xFFFFFF; }
    /** el cielo ya a la medida de la pantalla y guardado en la memoria de video */
    private static synchronized Bitmap cielo(Context c, int w, int h) {
        if (cielo != null && cieloDe == w) return cielo;
        try {
            int cw = Math.round(w * 1.035f), ch = Math.round(h * 1.035f); Bitmap b = BitmapFactory.decodeStream(c.getAssets().open(w <= 1366 ? "space_720.jpg" : "space.jpg"));
            if (b.getWidth() != cw || b.getHeight() != ch) { Bitmap q = Bitmap.createScaledBitmap(b, cw, ch, true); if (q != b) b.recycle(); b = q; }
            Bitmap q = Comp.enGpu(b); if (q != null) { b.recycle(); b = q; } cielo = b; cieloDe = w;
        } catch (Throwable e) { Orion.log("cielo: " + e.getMessage()); }
        return cielo;
    }
    /** la TV pide memoria con urgencia */
    static synchronized void soltar() { cielo = null; }

    private final Paint pb = new Paint(Paint.FILTER_BITMAP_FLAG), pv = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final int MAX = 420;
    private final float[] xy = new float[MAX * 8], uv = new float[MAX * 8]; private final int[] co = new int[MAX * 4]; private final short[] ix = new short[MAX * 6]; private int n;
    private final float[] tx = new float[46], ty = new float[46], ts = new float[46], tph = new float[46], tsp = new float[46]; private final int[] tc = new int[46];
    private Bitmap marcaB; private int marcaDe;
    private float dim = 1f, vis = 1f, meta = 1f; private boolean running, brand = true; private float vm = 1f, metaM = 1f;
    private final long t0 = SystemClock.uptimeMillis(); private long nextShoot = 7000; private float shX, shY, shDX, shDY;

    // ---------------- a gusto de cada uno ----------------
    private Bitmap propio, sale; private float mez = 1; private int pide; private boolean conEst, conFig, conPan, conMarca, arma, otra; private String efe = ""; private int ac1 = 0xFFFFFFFF, ac2 = 0xFFFFFFFF; private static float[] azar;
    /** lee como quiere el fondo la persona. La imagen se arma aparte y entra con un fundido */
    void estilo() {
        conEst = Estilo.estrellas(); conFig = Estilo.constelacion(); conPan = Estilo.paneo(); conMarca = Estilo.marca(); efe = Estilo.s("efecto", ""); ac1 = Ui.mix(Ui.violet, 0xFFFFFFFF, .45f); ac2 = Ui.mix(Ui.blue, 0xFFFFFFFF, .30f); marcaDe = 0;
        final int yo = ++pide, w = Math.max(getWidth(), getResources().getDisplayMetrics().widthPixels), h = Math.max(getHeight(), getResources().getDisplayMetrics().heightPixels); final boolean suya = !Estilo.fondo().equals("orion") || Estilo.n("brillo", 100) < 100 || Estilo.n("desenfoque", 0) > 0;
        if (!suya) { if (propio != null) { sale = propio; propio = null; mez = 0; } arranca(); return; }
        if (arma) { otra = true; arranca(); return; } arma = true;
        new Thread(new Runnable() { public void run() { final Bitmap b = Estilo.lienzo(w, h); post(new Runnable() { public void run() { arma = false; if (otra) { otra = false; estilo(); return; } if (yo != pide || b == null) return; sale = propio != null ? propio : cielo; propio = b; mez = sale == null ? 1 : 0; if (!Estilo.fondo().equals("orion")) soltar(); arranca(); } }); } }, "fondo").start(); arranca();
    }
    private void arranca() { if (!running && quiere) { running = true; Pulso.poner(this); } invalidate(); }
    /** nada se mueve: se dibuja una vez y la TV descansa */
    boolean quieto() { return !conEst && !conFig && !conPan && efe.isEmpty() && mez >= 1 && vm == metaM && vis == meta; }
    private static float az(int i) { if (azar == null) { azar = new float[1024]; Random r = new Random(33); for (int k = 0; k < azar.length; k++) azar[k] = r.nextFloat(); } return azar[i & 1023]; }
    private static float vuelta(float v) { return v - (float) Math.floor(v); }
    private void efecto(int w, int h, float t) {
        float de = Ui.dens; switch (efe) {
            case "nieve": for (int i = 0; i < 74; i++) { float s = .6f + 1.7f * az(i), x = (vuelta(az(i + 100) + t * .003f * s + (float) Math.sin(t * .4f + i) * .012f) * 1.04f - .02f) * w, y = (vuelta(az(i + 200) + t * (.018f + .034f * s)) * 1.08f - .04f) * h; fig(BRILLO, x, y, Ui.dp(3.3f * s), 0xFFFFFF, .34f * dim); punto(x, y, de * .85f * s, 0xFFFFFF, (.45f + .22f * s) * dim); } break;
            case "lluvia": for (int i = 0; i < 70; i++) { float v = .8f + .8f * az(i), l = h * (.045f + .06f * az(i + 60)), y = (vuelta(az(i + 200) + t * v) * 1.3f - .15f) * h, x = az(i + 100) * w * 1.15f - y * .12f; tira(ESTELA, x + l * .12f, y - l, x, y, 1.15f * de, i % 3 == 0 ? ac1 : ac2, (.26f + .36f * az(i + 300)) * dim); } break;
            case "luciernagas": for (int i = 0; i < 30; i++) { float x = w * (.03f + .94f * az(i)) + (float) Math.sin(t * .23f * (.6f + az(i + 40)) + i) * w * .04f, y = h * (.14f + .80f * az(i + 80)) + (float) Math.cos(t * .19f * (.6f + az(i + 120)) + i * 2) * h * .05f, p = Math.max(0, (float) Math.sin(t * (.45f + .6f * az(i + 160)) + i * 1.9f)); p *= p; fig(BRILLO, x, y, Ui.dp(8 + 8 * az(i + 200)), i % 2 == 0 ? ac1 : ac2, .62f * p * dim); punto(x, y, de * 1.35f, 0xFFFFFF, .85f * p * dim); } break;
            case "burbujas": for (int i = 0; i < 40; i++) { float r = Ui.dp(3 + 10 * az(i + 30)), y = (1.06f - vuelta(az(i) + t * (.012f + .03f * az(i + 90))) * 1.14f) * h, x = w * az(i + 130) + (float) Math.sin(t * .7f + i) * w * .007f; fig(BRILLO, x, y, r * 1.7f, ac2, .20f * dim); fig(BRILLO, x - r * .25f, y - r * .25f, r * .8f, ac1, .22f * dim); punto(x - r * .4f, y - r * .4f, de * 1.05f, 0xFFFFFF, .5f * dim); } break;
            case "polvo": for (int i = 0; i < 70; i++) { float s = .5f + az(i), x = (vuelta(az(i + 80) + t * .0055f * s) * 1.06f - .03f) * w, y = (vuelta(az(i + 160) - t * .0038f * s) * 1.06f - .03f) * h + (float) Math.sin(t * .3f + i) * h * .008f, p = .25f + .75f * Math.abs((float) Math.sin(t * (.25f + .35f * az(i + 240)) + i)); fig(BRILLO, x, y, Ui.dp(2.4f + 4.2f * az(i + 320)), i % 3 == 0 ? ac1 : ac2, .42f * p * dim); punto(x, y, de * (.6f + .5f * s), 0xFFFFFF, .62f * p * dim); } break;
            default:
        }
    }

    public Backdrop(Context c) {
        super(c); setWillNotCacheDrawing(true); estilo(); pv.setShader(new BitmapShader(hoja(), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        Random rnd = new Random(7); int[] pal = {0xFFFFFFFF, 0xFFDCE6FF, 0xFFC9D8FF, 0xFFFFE9CF, 0xFFFFF4E6};
        for (int i = 0; i < tx.length; i++) { tx[i] = rnd.nextFloat(); ty[i] = rnd.nextFloat(); ts[i] = 0.7f + rnd.nextFloat() * 1.1f; tph[i] = rnd.nextFloat() * 6.28f; tsp[i] = 0.5f + rnd.nextFloat() * 1.6f; tc[i] = pal[rnd.nextInt(pal.length)]; }
        for (int i = 0; i < MAX; i++) { int v = i * 4, k = i * 6; ix[k] = (short) v; ix[k + 1] = (short) (v + 1); ix[k + 2] = (short) (v + 2); ix[k + 3] = (short) v; ix[k + 4] = (short) (v + 2); ix[k + 5] = (short) (v + 3); }
    }

    private boolean quiere;
    public void setRunning(boolean on) { quiere = on; if (on && quieto()) { invalidate(); on = false; } if (running == on) return; running = on; if (on) Pulso.poner(this); else Pulso.sacar(this); }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if (running) Pulso.poner(this); }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); Pulso.sacar(this); }
    @Override public boolean hasOverlappingRendering() { return false; }

    /** la marca se ve solo en el inicio: en las otras secciones quedaria detras de las tarjetas */
    void setMarca(boolean on) { metaM = on ? 1f : 0f; if (!running) { vm = metaM; invalidate(); } }
    public void setNight(boolean night) { float d = night ? 0.6f : 1f; if (d == dim) return; dim = d; invalidate(); }
    public void setBrand(boolean on) { if (brand == on) return; brand = on; invalidate(); }
    /** con un dibujo en pantalla la constelacion y la marca se desvanecen */
    public void setDibujo(boolean on) { meta = on ? 0f : 1f; if (!running) vis = meta; invalidate(); }

    // ---------------- armado ----------------
    private void cuad(float[] f, int c, float a, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3) {
        if (n >= MAX || a <= .004f) return; int i = n * 8, k = n * 4; n++; xy[i] = x0; xy[i + 1] = y0; xy[i + 2] = x1; xy[i + 3] = y1; xy[i + 4] = x2; xy[i + 5] = y2; xy[i + 6] = x3; xy[i + 7] = y3;
        uv[i] = f[0]; uv[i + 1] = f[1]; uv[i + 2] = f[2]; uv[i + 3] = f[1]; uv[i + 4] = f[2]; uv[i + 5] = f[3]; uv[i + 6] = f[0]; uv[i + 7] = f[3]; c = c & 0xFFFFFF | Math.round(255 * Math.min(1, a)) << 24; co[k] = c; co[k + 1] = c; co[k + 2] = c; co[k + 3] = c;
    }
    private void fig(float[] f, float x, float y, float r, int c, float a) { cuad(f, c, a, x - r, y - r, x + r, y - r, x + r, y + r, x - r, y + r); }
    /** punto redondo de borde suave */
    private void punto(float x, float y, float r, int c, float a) { if (r < 1.6f) fig(D1, x, y, r * 2, c, a); else fig(D2, x, y, r * 5 / 3f, c, a); }
    /** figura estirada de un punto a otro */
    private void tira(float[] f, float x1, float y1, float x2, float y2, float r, int c, float a) { float dx = x2 - x1, dy = y2 - y1, l = (float) Math.hypot(dx, dy); if (l < .01f) return; float nx = -dy / l * r, ny = dx / l * r; cuad(f, c, a, x1 - nx, y1 - ny, x2 - nx, y2 - ny, x2 + nx, y2 + ny, x1 + nx, y1 + ny); }

    /** el nombre que eligio la persona, con los colores de su tema */
    private static Bitmap propia(String s, int w, int h) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setTypeface(Ui.bold); p.setTextSize(h * .066f); p.setLetterSpacing(-.02f); float a = p.measureText(s), top = w * .40f; if (a > top) { p.setTextSize(p.getTextSize() * top / a); a = p.measureText(s); } int ww = Math.round(a + h * .02f), wh = Math.round(p.getTextSize() * 1.45f); p.setShader(new android.graphics.LinearGradient(0, 0, ww, 0, 0xFFFFFFFF, Ui.mix(Ui.violet, 0xFFFFFFFF, .30f), Shader.TileMode.CLAMP)); Bitmap r = Bitmap.createBitmap(ww, wh, Bitmap.Config.ARGB_8888); new Canvas(r).drawText(s, h * .01f, p.getTextSize() * 1.05f, p); Bitmap q = Comp.enGpu(r); return q == null ? r : q;
    }
    /** el nombre y "ORIONOS" ya dibujados a su tamano */
    private void marca(int w, int h) {
        if (marcaDe == w) return; marcaDe = w; try {
            String mio = Estilo.s("marca_texto", ""); if (!mio.isEmpty()) { marcaB = propia(mio, w, h); return; } Bitmap o = BitmapFactory.decodeResource(getResources(), R.drawable.word_dark); int ww = Math.round(w * .245f), wh = Math.round(ww * (float) o.getHeight() / o.getWidth()), m = Math.round(h * .034f), b = Math.round(h * .012f);
            Bitmap r = Bitmap.createBitmap(ww, wh + m + b, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(r); Bitmap q = o; while (q.getWidth() > ww * 2) q = Bitmap.createScaledBitmap(q, q.getWidth() / 2, q.getHeight() / 2, true);
            c.drawBitmap(q, null, new Rect(0, 0, ww, wh), new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG)); Paint t = new Paint(Paint.ANTI_ALIAS_FLAG); t.setTypeface(Ui.medium); t.setColor(0xBFD6E0FF); t.setTextAlign(Paint.Align.CENTER); t.setTextSize(h * .0148f); t.setLetterSpacing(.6f); t.setAlpha(206); c.drawText("ORIONOS", ww / 2f + h * .0148f * .3f, wh + m, t);
            Bitmap hw = Comp.enGpu(r); marcaB = hw == null ? r : hw;
        } catch (Throwable e) { Orion.log("marca: " + e.getMessage()); }
    }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight(); if (w == 0 || h == 0) return; long ms = SystemClock.uptimeMillis() - t0; float t = ms / 1000f, de = Ui.dens; Bitmap b = propio != null ? propio : Estilo.fondo().equals("orion") ? cielo(getContext(), w, h) : null;
        if (b == null || dim < 1f || mez < 1) cv.drawColor(0xFF03050B); float px0 = conPan ? (float) Math.sin(t / 47f) * w * 0.008f : 0, py0 = conPan ? (float) Math.cos(t / 61f) * h * 0.006f : 0, luz = 0.55f + 0.45f * dim;
        if (mez < 1 && sale != null && !sale.isRecycled()) { pb.setAlpha(Math.round(255 * luz)); cv.drawBitmap(sale, (w - sale.getWidth()) / 2f + px0, (h - sale.getHeight()) / 2f + py0, pb); }
        if (b != null) { float mm = mez * mez * (3 - 2 * mez); pb.setAlpha(Math.round(255 * luz * mm)); cv.drawBitmap(b, (w - b.getWidth()) / 2f + px0, (h - b.getHeight()) / 2f + py0, pb); } if (mez < 1) { mez = Math.min(1, mez + .045f); if (mez >= 1) sale = null; if (!running) postInvalidateOnAnimation(); }
        n = 0;
        if (conEst) for (int i = 0; i < tx.length; i++) { float tw = (0.25f + 0.75f * (0.5f + 0.5f * (float) Math.sin(t * tsp[i] + tph[i]))) * dim, x = tx[i] * w, y = ty[i] * h; fig(BRILLO, x, y, Ui.dp(4.5f * ts[i]), tc[i], .35f * tw); punto(x, y, de * .75f * ts[i], tc[i], .90f * tw); }
        if (!efe.isEmpty()) efecto(w, h, t); vis += (meta - vis) * .07f; if (Math.abs(meta - vis) < .02f) vis = meta; float cx = w * 0.745f, cy = h * 0.38f, ch = h * 0.56f, q = brand && conFig ? vis * dim : 0, qm = brand && conMarca ? vis * dim : 0;
        if (q > 0) {
            for (int k = 0; k < SL.length; k++) {
                int a = SL[k][0], z = SL[k][1]; boolean main = a < MAIN && z < MAIN; float x1 = cx + SX[a] * ch, y1 = cy + SY[a] * ch, x2 = cx + SX[z] * ch, y2 = cy + SY[z] * ch;
                tira(main ? L1 : L2, x1, y1, x2, y2, main ? alto1 : alto2, 0xFFFFFF, q * (0.88f + 0.12f * (float) Math.sin(t * 0.7f + k)));
                if (main) { float u = ((t / 4.5f) + k * 0.37f) % 1f, px = x1 + (x2 - x1) * u, py = y1 + (y2 - y1) * u, pa = (float) Math.sin(u * Math.PI); fig(BRILLO, px, py, 5 * de, 0xBFD3FF, .5f * pa * q); punto(px, py, 1.1f * de, 0xFFFFFF, .78f * pa * q); }
            }
            for (int i = 0; i < SX.length; i++) {
                if (i == M42) continue; float x = cx + SX[i] * ch, y = cy + SY[i] * ch, rr = Math.max(1.1f, 3.4f - SM[i] * 0.62f) * de, tw = 0.88f + 0.12f * (float) Math.sin(t * 1.3f + i * 1.7f);
                fig(BRILLO, x, y, rr * 7, SC[i], .55f * tw * q);
                if (SM[i] < 1.8f) { float l = rr * 9 * tw, g = Math.max(1, de * .6f) * 1.5f; tira(RAYO, x - l, y, x + l, y, g, SC[i], .75f * q); tira(RAYO, x, y - l, x, y + l, g, SC[i], .75f * q); }
                punto(x, y, rr * .55f, 0xFFFFFF, q);
            }
        }
        if (conEst && ms > nextShoot) { // estrella fugaz
            float k = (ms - nextShoot) / 1100f; if (shDX == 0) { Random r = new Random(ms); shX = w * (0.15f + 0.5f * r.nextFloat()); shY = h * (0.04f + 0.18f * r.nextFloat()); shDX = w * 0.22f; shDY = h * 0.13f; }
            if (k >= 1) { nextShoot = ms + 14000 + (long) (Math.random() * 12000); shDX = 0; } else { float hx = shX + shDX * k, hy = shY + shDY * k; tira(ESTELA, hx - shDX * .35f, hy - shDY * .35f, hx, hy, 1.2f * de * 1.5f, 0xFFFFFF, .86f * (float) Math.sin(k * Math.PI) * dim); }
        }
        if (n > 0) { if (Build.VERSION.SDK_INT >= 29 || !cv.isHardwareAccelerated()) cv.drawVertices(Canvas.VertexMode.TRIANGLES, n * 8, xy, 0, uv, 0, co, 0, ix, 0, n * 6, pv); else sueltas(cv); }
        vm += (metaM - vm) * .16f; if (Math.abs(metaM - vm) < .02f) vm = metaM; if (running && quieto()) post(new Runnable() { public void run() { if (running && quieto()) { running = false; Pulso.sacar(Backdrop.this); invalidate(); } } }); if (qm * vm > 0) { marca(w, h); if (marcaB != null) { pb.setAlpha(Math.round(235 * qm * vm)); cv.drawBitmap(marcaB, cx - marcaB.getWidth() / 2f, h * 0.70f, pb); } }
    }
    /** Android 9 no acepta el envio junto: las mismas figuras, una por una */
    private final Rect rs = new Rect(); private final RectF rd = new RectF(); private Paint ps;
    private void sueltas(Canvas cv) {
        if (ps == null) ps = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < n; i++) { int k = i * 8; float x0 = xy[k], y0 = xy[k + 1], x1 = xy[k + 2], y1 = xy[k + 3], x3 = xy[k + 6], y3 = xy[k + 7], l = (float) Math.hypot(x1 - x0, y1 - y0), g = (float) Math.hypot(x3 - x0, y3 - y0); rs.set((int) uv[k], (int) uv[k + 1], (int) uv[k + 4], (int) uv[k + 5]); int c = co[i * 4]; ps.setAlpha(c >>> 24); ps.setColorFilter((c & 0xFFFFFF) == 0xFFFFFF ? null : new LightingColorFilter(c & 0xFFFFFF, 0));
            cv.save(); cv.translate(x0, y0); float a = (float) Math.toDegrees(Math.atan2(y1 - y0, x1 - x0)); if (a != 0) cv.rotate(a); rd.set(0, 0, l, g); cv.drawBitmap(hoja, rs, rd, ps); cv.restore(); }
    }
}
