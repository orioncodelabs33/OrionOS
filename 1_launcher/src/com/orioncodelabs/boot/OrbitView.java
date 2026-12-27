package com.orioncodelabs.boot;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.util.Calendar;

/** Widget firma de OrionOS: tres orbitas (RAM, almacenamiento, termico) y un satelite que marca los segundos. Los anillos se dibujan solo cuando cambian; por cuadro se mueve el satelite. */
public class OrbitView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG), arc = new Paint(Paint.ANTI_ALIAS_FLAG), dot = new Paint(Paint.ANTI_ALIAS_FLAG), txt = new Paint(Paint.ANTI_ALIAS_FLAG), pb = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final float[] val = new float[3], shown = new float[3];
    private final int[] cols = {Ui.violet, Ui.blue, 0xFF22D3EE};
    private final RectF r = new RectF();
    private String center = "--°", sub = "";
    private boolean running, sucio = true;
    private ValueAnimator anim; private Bitmap fondo;

    public OrbitView(Context c) {
        super(c);
        track.setStyle(Paint.Style.STROKE); track.setColor(0x14FFFFFF);
        arc.setStyle(Paint.Style.STROKE); arc.setStrokeCap(Paint.Cap.ROUND);
        txt.setColor(Ui.TXT); txt.setTextAlign(Paint.Align.CENTER);
    }

    public void setRunning(boolean on) { running = on; if (on) Pulso.poner(this); else Pulso.sacar(this); }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if (running) Pulso.poner(this); }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); Pulso.sacar(this); }
    @Override protected void onSizeChanged(int w, int h, int a, int b) { fondo = null; sucio = true; }

    public void setCenter(String big, String small) { if (big.equals(center) && small.equals(sub)) return; center = big; sub = small; sucio = true; invalidate(); }

    public void setValues(float ram, float disk, float heat) {
        if (Math.abs(ram - val[0]) < .004f && Math.abs(disk - val[1]) < .004f && Math.abs(heat - val[2]) < .004f) return;
        val[0] = ram; val[1] = disk; val[2] = heat; final float[] from = shown.clone(); if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(0, 1); anim.setDuration(900); anim.setInterpolator(new DecelerateInterpolator(2f));
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { public void onAnimationUpdate(ValueAnimator a) { float f = a.getAnimatedFraction(); for (int i = 0; i < 3; i++) shown[i] = from[i] + (val[i] - from[i]) * f; sucio = true; if (!running) invalidate(); } });
        anim.start();
    }

    private void anillos(Canvas cv, float w, float h, float ks, float rad) {
        float cx = w / 2, cy = h / 2, sw = Ui.dp(6) * ks, gap = Ui.dp(13) * ks; track.setStrokeWidth(sw); arc.setStrokeWidth(sw);
        for (int i = 0; i < 3; i++) {
            float rr = rad - i * gap; r.set(cx - rr, cy - rr, cx + rr, cy + rr); cv.drawOval(r, track); int c = cols[i];
            SweepGradient sg = new SweepGradient(cx, cy, new int[]{Ui.alpha(c, 0.35f), c, c}, new float[]{0f, Math.max(0.01f, shown[i] * 0.9f), 1f}); Matrix m = new Matrix(); m.setRotate(-90, cx, cy); sg.setLocalMatrix(m);
            arc.setShader(sg); cv.drawArc(r, -90, Math.max(1f, 360f * shown[i]), false, arc);
        }
        arc.setShader(null); dot.setColor(Ui.alpha(Color.WHITE, 0.10f)); dot.setStyle(Paint.Style.STROKE); dot.setStrokeWidth(1); cv.drawCircle(cx, cy, rad + Ui.dp(9) * ks, dot);
        txt.setTypeface(Ui.light); txt.setTextSize(Ui.dp(30) * ks); txt.setColor(Ui.TXT); cv.drawText(center, cx, cy + Ui.dp(6) * ks, txt);
        txt.setTypeface(Ui.body); txt.setTextSize(Ui.dp(10.5f) * Math.max(0.8f, ks)); txt.setColor(Ui.TXT2); if (ks > 0.75f) cv.drawText(sub, cx, cy + Ui.dp(24) * ks, txt);
    }

    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2, ks = Math.min(w, h) / Ui.dp(156), rad = Math.min(w, h) / 2 - Ui.dp(10) * ks;
        if (anim != null && anim.isRunning()) anillos(cv, w, h, ks, rad); // mientras cambian los valores, directo
        else { if (sucio || fondo == null) { if (fondo == null) fondo = Bitmap.createBitmap((int) w, (int) h, Bitmap.Config.ARGB_8888); else fondo = fondo.copy(Bitmap.Config.ARGB_8888, true); fondo.eraseColor(0); anillos(new Canvas(fondo), w, h, ks, rad); sucio = false; } cv.drawBitmap(fondo, 0, 0, pb); }
        Calendar k = Calendar.getInstance(); double ang = Math.toRadians((k.get(Calendar.SECOND) + k.get(Calendar.MILLISECOND) / 1000f) * 6 - 90); float orb = rad + Ui.dp(9) * ks, dx = cx + (float) Math.cos(ang) * orb, dy = cy + (float) Math.sin(ang) * orb;
        dot.setStyle(Paint.Style.FILL); dot.setColor(Ui.alpha(0xFFC4B5FD, 0.35f)); cv.drawCircle(dx, dy, Ui.dp(6) * ks, dot); dot.setColor(Color.WHITE); cv.drawCircle(dx, dy, Ui.dp(2.6f) * Math.max(0.7f, ks), dot);
    }
}
