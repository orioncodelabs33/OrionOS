package com.orioncodelabs.remote;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** La pastilla que aparece sobre cualquier app: dice que Orion esta escuchando, que entendio y que hizo. */
@SuppressLint("ViewConstructor")
final class Isla extends FrameLayout {
    interface Toque { void toca(); void cancela(); void responde(boolean si); }
    final Esfera orbe; private final LinearLayout pas, col, fila; private final TextView t1, t2; private final Onda onda; private final ImageView x; private final TextView si, no; private final float dp; private final int maxAncho; private final boolean abajo; private ValueAnimator tam; private final Paint halo = new Paint(1); int acento, claro, tinta, fondo; private boolean fuera;

    static Typeface letra(Context c, int peso) { try { return new Typeface.Builder(c.getAssets(), "gl/orion.ttf").setFontVariationSettings("'wght' " + peso).build(); } catch (Exception e) { return Typeface.DEFAULT; } }
    /** resorte: llega, se pasa apenas y vuelve */
    static TimeInterpolator resorte(final float z, final float w) { return new TimeInterpolator() { final double d = w * Math.sqrt(1 - z * z); public float getInterpolation(float t) { return t >= 1 ? 1 : (float) (1 - Math.exp(-z * w * t) * (Math.cos(d * t) + z * w / d * Math.sin(d * t))); } }; }

    Isla(Context c, int[] col4, int ancho, boolean abajo, final Toque q) {
        super(c); dp = getResources().getDisplayMetrics().density; acento = col4[0]; claro = col4[1]; tinta = col4[2]; fondo = col4[3]; this.abajo = abajo; maxAncho = Math.min(ancho - d(20), d(410)); setClipToPadding(false); setClipChildren(false); setPadding(d(10), d(8), d(10), d(14));
        pas = new LinearLayout(c); pas.setGravity(Gravity.CENTER_VERTICAL); pas.setPadding(d(7), d(6), d(8), d(6)); GradientDrawable g = new GradientDrawable(); g.setCornerRadius(d(31)); g.setColor(mez(fondo, Color.BLACK, .35f) | 0xF6000000); g.setStroke(Math.round(1.4f * dp), (acento & 0xFFFFFF) | 0x80000000); pas.setBackground(g); pas.setElevation(d(9)); pas.setClipToOutline(true); addView(pas, new LayoutParams(-2, -2, Gravity.CENTER_HORIZONTAL));
        orbe = new Esfera(c, 1150, 3.1f, 1.14f); pas.addView(orbe, new LinearLayout.LayoutParams(d(48), d(48)));
        col = new LinearLayout(c); col.setOrientation(LinearLayout.VERTICAL); LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-2, -2); l.leftMargin = d(10); l.rightMargin = d(10); pas.addView(col, l);
        t1 = new TextView(c); t1.setTextColor(0xFFF6F8FF); t1.setTextSize(15.5f); t1.setTypeface(letra(c, 640)); t1.setMaxLines(4); t1.setEllipsize(TextUtils.TruncateAt.END); t1.setIncludeFontPadding(false); t1.setLineSpacing(0, 1.12f); col.addView(t1, new LinearLayout.LayoutParams(-2, -2));
        t2 = new TextView(c); t2.setTextColor(mez(claro, 0xFF7E88A6, .5f)); t2.setTextSize(12.5f); t2.setTypeface(letra(c, 540)); t2.setSingleLine(); t2.setEllipsize(TextUtils.TruncateAt.END); t2.setIncludeFontPadding(false); LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(-2, -2); l2.topMargin = d(3); col.addView(t2, l2);
        fila = new LinearLayout(c); LinearLayout.LayoutParams lf = new LinearLayout.LayoutParams(-2, -2); lf.topMargin = d(9); lf.bottomMargin = d(3); no = boton("No", false); si = boton("Sí", true); fila.addView(no); LinearLayout.LayoutParams ls = new LinearLayout.LayoutParams(-2, -2); ls.leftMargin = d(8); fila.addView(si, ls); col.addView(fila, lf);
        onda = new Onda(c); pas.addView(onda, new LinearLayout.LayoutParams(d(96), d(34)));
        x = new ImageView(c); x.setImageResource(R.drawable.n_x); x.setColorFilter(0xFFE6EAF6); x.setPadding(d(9), d(9), d(9), d(9)); GradientDrawable gx = new GradientDrawable(); gx.setShape(GradientDrawable.OVAL); gx.setColor(0x24FFFFFF); x.setBackground(gx); x.setContentDescription("Cancelar"); LinearLayout.LayoutParams lx = new LinearLayout.LayoutParams(d(36), d(36)); lx.leftMargin = d(10); pas.addView(x, lx);
        pas.setOnClickListener(new OnClickListener() { public void onClick(View v) { q.toca(); } }); x.setOnClickListener(new OnClickListener() { public void onClick(View v) { q.cancela(); } }); si.setOnClickListener(new OnClickListener() { public void onClick(View v) { q.responde(true); } }); no.setOnClickListener(new OnClickListener() { public void onClick(View v) { q.responde(false); } });
        t2.setVisibility(GONE); fila.setVisibility(GONE);
    }
    private TextView boton(String s, boolean p) { TextView b = new TextView(getContext()); b.setText(s); b.setTextSize(14.5f); b.setTypeface(letra(getContext(), 680)); b.setTextColor(p ? tinta : 0xFFF6F8FF); b.setGravity(Gravity.CENTER); b.setPadding(d(24), d(9), d(24), d(10)); b.setIncludeFontPadding(false); GradientDrawable g = new GradientDrawable(); g.setCornerRadius(d(20)); g.setColor(p ? acento : 0x26FFFFFF); b.setBackground(g); return b; }
    int d(float v) { return Math.round(v * dp); }
    static int mez(int a, int b, float k) { return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * k), Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * k), Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * k)); }

    void entra() { final float y = d(abajo ? 110 : -110); pas.setTranslationY(y); pas.setScaleX(.55f); pas.setScaleY(.55f); pas.setAlpha(0); pas.animate().translationY(0).scaleX(1).scaleY(1).alpha(1).setDuration(620).setInterpolator(resorte(.68f, 11f)).start(); }
    void sale(final Runnable fin) { if (fuera) return; fuera = true; onda.va(false); pas.animate().translationY(d(abajo ? 100 : -100)).scaleX(.6f).scaleY(.6f).alpha(0).setDuration(240).setInterpolator(new android.view.animation.AccelerateInterpolator(1.4f)).withEndAction(fin).start(); }
    void nivel(float v) { onda.niv = v; orbe.nivel(v); }

    /** cambia el contenido y estira la pastilla hasta el tamano nuevo */
    void pone(final String a, final String b, final boolean conOnda, final boolean conX, final boolean pregunta) {
        final int w0 = pas.getWidth(), h0 = pas.getHeight(); t1.setText(a); t2.setText(b == null ? "" : b); t2.setVisibility(b == null || b.isEmpty() ? GONE : VISIBLE); onda.setVisibility(conOnda ? VISIBLE : GONE); onda.va(conOnda); x.setVisibility(conX ? VISIBLE : GONE); fila.setVisibility(pregunta ? VISIBLE : GONE); LinearLayout.LayoutParams l = (LinearLayout.LayoutParams) col.getLayoutParams(); l.rightMargin = d(conX || conOnda ? 10 : 16); col.setLayoutParams(l);
        int resto = pas.getPaddingLeft() + pas.getPaddingRight() + d(48) + l.leftMargin + l.rightMargin + (conOnda ? d(96) : 0) + (conX ? d(46) : 0); t1.setMaxWidth(Math.max(d(90), maxAncho - resto)); t2.setMaxWidth(Math.max(d(90), maxAncho - resto));
        ViewGroup.LayoutParams p = pas.getLayoutParams(); if (tam != null) tam.cancel(); p.width = -2; p.height = -2; pas.setLayoutParams(p); pas.measure(MeasureSpec.makeMeasureSpec(maxAncho, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(d(400), MeasureSpec.AT_MOST)); final int w1 = pas.getMeasuredWidth(), h1 = pas.getMeasuredHeight(); if (w0 == 0 || w0 == w1 && h0 == h1) return;
        col.setAlpha(0); col.animate().alpha(1).setStartDelay(70).setDuration(230).start(); tam = ValueAnimator.ofFloat(0, 1); tam.setDuration(480); tam.setInterpolator(resorte(.80f, 10f)); p.width = w0; p.height = h0; pas.setLayoutParams(p);
        tam.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { public void onAnimationUpdate(ValueAnimator v) { float k = (Float) v.getAnimatedValue(); ViewGroup.LayoutParams q = pas.getLayoutParams(); q.width = Math.round(w0 + (w1 - w0) * k); q.height = Math.round(h0 + (h1 - h0) * k); pas.setLayoutParams(q); } });
        tam.addListener(new AnimatorListenerAdapter() { boolean corto; @Override public void onAnimationCancel(Animator z) { corto = true; } @Override public void onAnimationEnd(Animator z) { if (corto) return; ViewGroup.LayoutParams q = pas.getLayoutParams(); q.width = -2; q.height = -2; pas.setLayoutParams(q); } }); tam.start();
    }

    /** la voz como columnas de polvo, igual que en la app */
    private final class Onda extends View {
        volatile float niv; private final float[] h = new float[40]; private int k; private long t0; private boolean va; private final Paint p = new Paint(1);
        Onda(Context c) { super(c); } void va(boolean v) { va = v; if (v) { java.util.Arrays.fill(h, 0); t0 = 0; niv = 0; postInvalidateOnAnimation(); } }
        @Override protected void onDraw(Canvas c) {
            long t = android.os.SystemClock.uptimeMillis(); if (t0 == 0) t0 = t; while (t - t0 > 36) { t0 += 36; k = (k + 1) % h.length; h[k] = niv * (.62f + .38f * (float) Math.random()); } float fr = (t - t0) / 36f, paso = 5.2f * dp, W = getWidth(), H = getHeight() / 2f; p.setColor(claro);
            for (int i = 0; i < W / paso + 1 && i < h.length; i++) { float l = h[(k - i + h.length) % h.length], x = W - 2 * dp - (i + fr) * paso; if (x < 0) break; float am = 1.4f * dp + l * H * .82f; int n = 1 + Math.round(l * 4); p.setAlpha(Math.round(255 * Math.min(1, x / (26 * dp)) * (.42f + .58f * Math.min(1, l * 2.2f)))); for (int j = 0; j <= n; j++) { float y = am * j / n, r = (1.45f - .15f * j) * dp; c.drawCircle(x, H - y, r, p); if (j > 0) c.drawCircle(x, H + y, r, p); } }
            if (va) postInvalidateOnAnimation();
        }
    }
}
