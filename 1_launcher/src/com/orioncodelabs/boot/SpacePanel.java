package com.orioncodelabs.boot;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import java.util.Random;

/** Fondo de los paneles laterales: vidrio oscuro translucido con polvo de estrellas y un borde de luz. */
final class SpacePanel extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), st = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] sx = new float[110], sy = new float[110], ss = new float[110], sa = new float[110];

    SpacePanel() {
        Random r = new Random(33);
        for (int i = 0; i < sx.length; i++) { sx[i] = r.nextFloat(); sy[i] = r.nextFloat(); ss[i] = 0.4f + r.nextFloat() * (r.nextFloat() < 0.1f ? 1.4f : 0.6f); sa[i] = 0.25f + r.nextFloat() * 0.6f; }
    }

    private android.graphics.Bitmap hecho;
    @Override protected void onBoundsChange(Rect b) { hecho = null; }
    @Override public void draw(Canvas c) {
        Rect b = getBounds(); if (b.isEmpty()) return;
        if (hecho == null) try { android.graphics.Bitmap q = android.graphics.Bitmap.createBitmap(b.width(), b.height(), android.graphics.Bitmap.Config.ARGB_8888); Canvas k = new Canvas(q); k.translate(-b.left, -b.top); pintar(k, b); hecho = q; } catch (Throwable e) { pintar(c, b); return; }
        c.drawBitmap(hecho, b.left, b.top, null);
    }
    private void pintar(Canvas c, Rect b) {
        p.setAlpha(255);
        p.setShader(new LinearGradient(b.left, b.top, b.left, b.bottom, new int[]{0xF7070B18, 0xFA060913, 0xFC04060D}, null, Shader.TileMode.CLAMP));
        c.drawRect(b, p);
        p.setShader(new LinearGradient(b.left, 0, b.left + Ui.dp(140), 0, 0x225B8CFF, 0x005B8CFF, Shader.TileMode.CLAMP));
        c.drawRect(b.left, b.top, b.left + Ui.dp(140), b.bottom, p);
        p.setShader(null);
        for (int i = 0; i < sx.length; i++) {
            st.setColor(0xFFFFFFFF);
            st.setAlpha(Math.round(255 * sa[i] * 0.7f));
            c.drawCircle(b.left + sx[i] * b.width(), b.top + sy[i] * b.height(), Ui.dens * ss[i], st);
        }
        p.setShader(new LinearGradient(0, b.top, 0, b.bottom, new int[]{0x005B8CFF, 0x889DB8FF, 0x005B8CFF}, null, Shader.TileMode.CLAMP));
        c.drawRect(b.left, b.top, b.left + Math.max(1, Ui.dens), b.bottom, p);
        p.setShader(null);
    }
    @Override public void setAlpha(int a) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
