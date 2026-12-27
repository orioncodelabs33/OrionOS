package com.orioncodelabs.boot;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Locale;

/** Sistema de diseno de OrionOS 4: colores, tipografia, tarjetas de vidrio, iconos y foco. */
final class Ui {
    static float dens = 1.33f;
    static Typeface light, medium, bold, body, semi;
    static final int TXT = 0xFFF2F4FB, TXT2 = 0xB8C8CDE3, TXT3 = 0x80A3A9C4;
    static final int STROKE = 0x1CFFFFFF; static int CARD = 0xA6070B17, CARD_F = 0xE0101629; static float RADIO = 20;
    static final int OK = 0xFF34D399, WARN = 0xFFFBBF24, BAD = 0xFFF87171;
    static int violet = 0xFF5B8CFF, blue = 0xFF9DB8FF, cyan = 0xFF22D3EE, accentText = 0xFFC7D7FF;
    static final HashMap<String, Bitmap> icons = new HashMap<>();

    static void init(Context c) {
        dens = c.getResources().getDisplayMetrics().density;
        if (light == null) {
            light = font(c, "Jakarta-Light.ttf", Typeface.SANS_SERIF);
            medium = font(c, "Jakarta-Medium.ttf", Typeface.SANS_SERIF);
            bold = font(c, "Jakarta-Bold.ttf", Typeface.DEFAULT_BOLD);
            body = font(c, "Inter-Regular.ttf", Typeface.SANS_SERIF);
            semi = font(c, "Inter-SemiBold.ttf", Typeface.DEFAULT_BOLD);
        }
        violet = color(Estilo.s("acento", Orion.cfg.optString("acento")), 0xFF5B8CFF);
        blue = color(Estilo.s("acento2", Orion.cfg.optString("acento2")), 0xFF9DB8FF); accentText = violet == 0xFF5B8CFF ? 0xFFC7D7FF : mix(violet, 0xFFFFFFFF, .66f);
        CARD = Math.round(Estilo.n("tarjetas", 65) * 2.55f) << 24 | 0x070B17; CARD_F = Math.min(245, Math.round(Estilo.n("tarjetas", 65) * 2.55f) + 58) << 24 | 0x101629; RADIO = Estilo.n("radio", 20);
    }
    static Typeface font(Context c, String f, Typeface fb) { try { return Typeface.createFromAsset(c.getAssets(), "fonts/" + f); } catch (Exception e) { return fb; } }
    static int dp(float v) { return Math.round(v * dens); }
    static int color(String s, int def) { try { return (s == null || s.isEmpty()) ? def : Color.parseColor(s); } catch (Exception e) { return def; } }
    static int alpha(int c, float a) { return (Math.round(255 * Math.max(0, Math.min(1, a))) << 24) | (c & 0xFFFFFF); }
    static int mix(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t), Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    static TextView text(Context c, Typeface tf, float sp, int color) {
        TextView t = new TextView(c);
        t.setTypeface(tf);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        return t;
    }
    static TextView line(Context c, Typeface tf, float sp, int color, String s) {
        TextView t = text(c, tf, sp, color);
        t.setText(s);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }
    static void gradientText(TextView t, int c1, int c2) {
        float w = t.getPaint().measureText(String.valueOf(t.getText()));
        t.getPaint().setShader(new LinearGradient(0, 0, Math.max(1, w), 0, c1, c2, Shader.TileMode.CLAMP));
        t.invalidate();
    }

    static GradientDrawable round(int color, float r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g; }
    static GradientDrawable round(int color, float r, int stroke) { GradientDrawable g = round(color, r); g.setStroke(1, stroke); return g; }
    static GradientDrawable grad(int c1, int c2, float r) { GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2}); g.setCornerRadius(dp(r)); return g; }

    static Bitmap icon(Context c, String name) {
        Bitmap b = icons.get(name);
        if (b == null) { try { b = BitmapFactory.decodeStream(c.getAssets().open("icons/" + name + ".png")); icons.put(name, b); } catch (Exception e) { return null; } }
        return b;
    }
    static ImageView iconView(Context c, String name, int tint) {
        ImageView iv = new ImageView(c);
        Bitmap b = icon(c, name);
        if (b != null) iv.setImageBitmap(b);
        iv.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return iv;
    }
    static void setIcon(ImageView iv, Context c, String name) { Bitmap b = icon(c, name); if (b != null) iv.setImageBitmap(b); }

    static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    static LinearLayout.LayoutParams lp(int w, int h, float weight) { return new LinearLayout.LayoutParams(w, h, weight); }
    static LinearLayout.LayoutParams lpm(int w, int h, int l, int t, int r, int b) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h); p.setMargins(l, t, r, b); return p; }
    static FrameLayout.LayoutParams flp(int w, int h, int g) { return new FrameLayout.LayoutParams(w, h, g); }
    static View space(Context c, int w, int h) { View v = new View(c); v.setLayoutParams(new LinearLayout.LayoutParams(w, h)); return v; }
    static View hair(Context c) { View v = new View(c); v.setBackgroundColor(0x12FFFFFF); v.setLayoutParams(lpm(-1, 1, 0, dp(8), 0, dp(8))); return v; }

    static LinearLayout row(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); l.setClipChildren(false); l.setClipToPadding(false); return l; }
    static LinearLayout col(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); l.setClipChildren(false); l.setClipToPadding(false); return l; }

    /** lo que no cambia se dibuja una sola vez y se reusa en cada cuadro. Lo que tiene el foco va siempre directo, asi agrandado no pierde nitidez */
    static <T extends View> T quieta(T v) { v.setLayerType(View.LAYER_TYPE_HARDWARE, null); return v; }
    static void suelta(View v) { v.setLayerType(View.LAYER_TYPE_NONE, null); }
    static void foco(final View v, boolean has, long ms) { if (has) suelta(v); else v.postDelayed(new Runnable() { public void run() { if (!v.isFocused() && !v.hasFocus()) quieta(v); } }, ms + 40); }
    /** columna de una seccion: sus tarjetas no se pisan, asi que tambien se atenua sin costo */
    static LinearLayout columna(Context c) { LinearLayout l = new LinearLayout(c) { @Override public boolean hasOverlappingRendering() { return false; } }; l.setOrientation(LinearLayout.VERTICAL); l.setClipChildren(false); l.setClipToPadding(false); return l; }
    /** grupo que se vuelve transparente sin una pasada extra de la placa de video */
    static class Grupo extends FrameLayout { Grupo(Context c) { super(c); } @Override public boolean hasOverlappingRendering() { return false; } }

    /** tarjeta de vidrio con encabezado (icono + titulo) */
    static LinearLayout card(Context c, String icon, String title) {
        LinearLayout card = col(c);
        card.setBackground(round(CARD, RADIO, STROKE));
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setClipChildren(true);
        card.setClipToPadding(true);
        card.setOutlineProvider(ViewOutlineProvider.BACKGROUND); quieta(card);
        if (title != null) {
            LinearLayout h = row(c);
            if (icon != null) { h.addView(iconView(c, icon, TXT3), lp(dp(14), dp(14))); h.addView(space(c, dp(7), 1)); }
            TextView t = line(c, semi, 10.5f, TXT3, title.toUpperCase(new Locale("es")));
            t.setLetterSpacing(0.12f);
            h.addView(t, lp(0, -2, 1));
            card.addView(h, lp(-1, -2));
            card.setTag(R.id.card_header, h);
        }
        return card;
    }

    /** foco de tarjeta: escala suave, vidrio mas claro, borde y sombra con color */
    static void focusCard(final View v, final float scale) {
        v.setFocusable(true); Comp.sinRealce(v);
        v.setClickable(true);
        final Drawable normal = v.getBackground(); final boolean capa = v.getLayerType() == View.LAYER_TYPE_HARDWARE;
        v.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View x, boolean has) { if (capa) foco(x, has, 200);
            if (has) {
                GradientDrawable g = round(CARD_F, RADIO);
                g.setStroke(dp(1.5f), alpha(Color.WHITE, 0.55f));
                x.setBackground(g);
                Comp.sombra(x, violet, violet);
            } else x.setBackground(normal);
            x.animate().scaleX(has ? scale : 1f).scaleY(has ? scale : 1f).translationZ(has ? dp(14) : 0)
                    .setDuration(200).setInterpolator(new DecelerateInterpolator(2f)).start();
        }});
    }
    /** foco de tile de app (sin cambiar fondo, solo aro + escala + sombra) */
    static void focusTile(final View tile, final View ring, final float scale, final Runnable onFocus) {
        tile.setFocusable(true); Comp.sinRealce(tile);
        tile.setClickable(true);
        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View x, boolean has) {
            ring.animate().alpha(has ? 1f : 0f).setDuration(160).start();
            x.animate().scaleX(has ? scale : 1f).scaleY(has ? scale : 1f).translationZ(has ? dp(16) : 0).translationY(has ? -dp(3) : 0)
                    .setDuration(240).setInterpolator(has ? new OvershootInterpolator(1.4f) : new DecelerateInterpolator()).start();
            if (has && onFocus != null) onFocus.run();
        }});
    }

    static TextView pill(Context c, String s, int fg, int bg) {
        TextView t = line(c, semi, 11, fg, s);
        t.setBackground(round(bg, 20));
        t.setPadding(dp(10), dp(5), dp(10), dp(5));
        return t;
    }
    static LinearLayout chip(Context c, String icon, String s) {
        LinearLayout l = row(c);
        l.setBackground(round(0x1FFFFFFF, 20, 0x14FFFFFF));
        l.setPadding(dp(10), dp(6), dp(12), dp(6));
        l.addView(iconView(c, icon, TXT2), lp(dp(13), dp(13)));
        l.addView(space(c, dp(6), 1));
        TextView t = line(c, body, 12, TXT2, s);
        l.addView(t);
        l.setTag(t);
        return l;
    }

    /** barra de progreso redondeada con degradado; devuelve el track (el tag es el relleno) */
    static FrameLayout bar(Context c, int c1, int c2) {
        FrameLayout track = new FrameLayout(c);
        track.setBackground(round(0x1AFFFFFF, 3));
        View fill = new View(c);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{c1, c2});
        g.setCornerRadius(dp(3));
        fill.setBackground(g);
        fill.setPivotX(0);
        fill.setScaleX(0.001f);
        track.addView(fill, new FrameLayout.LayoutParams(-1, -1));
        track.setTag(fill);
        return track;
    }
    static void setBar(View track, float v) {
        View fill = (View) track.getTag();
        fill.animate().scaleX(Math.max(0.001f, Math.min(1f, v))).setDuration(700).setInterpolator(new DecelerateInterpolator(2f)).start();
    }

    /** fila clave/valor */
    static TextView kv(Context c, LinearLayout parent, String k) {
        LinearLayout r = row(c);
        r.setPadding(0, dp(3.5f), 0, dp(3.5f));
        r.addView(line(c, body, 12, TXT3, k), lp(0, -2, 1));
        TextView v = line(c, semi, 12, TXT, "—");
        v.setGravity(Gravity.END);
        r.addView(v, lp(-2, -2));
        parent.addView(r, lp(-1, -2));
        return v;
    }

    /** color dominante y saturado de un icono, para el color ambiente */
    static int dominant(Drawable d, int def) {
        if (d == null) return def;
        try {
            Bitmap b = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(b);
            d.setBounds(0, 0, 10, 10);
            d.draw(cv);
            float best = -1; int pick = def;
            float[] hsv = new float[3];
            for (int y = 0; y < 10; y++) for (int x = 0; x < 10; x++) {
                int p = b.getPixel(x, y);
                if (Color.alpha(p) < 160) continue;
                Color.colorToHSV(p, hsv);
                float score = hsv[1] * (0.4f + hsv[2]);
                if (hsv[2] < 0.18f) continue;
                if (score > best) { best = score; pick = p; }
            }
            b.recycle();
            if (best < 0.15f) return def;
            Color.colorToHSV(pick, hsv);
            hsv[1] = Math.min(1f, hsv[1] * 1.1f); hsv[2] = Math.max(0.65f, hsv[2]);
            return Color.HSVToColor(hsv);
        } catch (Exception e) { return def; }
    }

    static void stagger(ViewGroup g, long base) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i); if (v instanceof TextView && ((TextView) v).length() == 0) continue; // un cartel vacio no entra en escena
            v.setAlpha(0f);
            v.setTranslationY(dp(14));
            android.view.ViewPropertyAnimator p = v.animate().alpha(1f).translationY(0).setStartDelay(base + i * 45L).setDuration(380).setInterpolator(new DecelerateInterpolator(2.2f)); if (v instanceof ViewGroup && v.hasOverlappingRendering()) p.withLayer(); p.start();
        }
    }
    static void countTo(final TextView t, final float to, final String fmt) {
        ValueAnimator va = ValueAnimator.ofFloat(0f, to);
        va.setDuration(600);
        va.setInterpolator(new DecelerateInterpolator());
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { public void onAnimationUpdate(ValueAnimator a) { t.setText(String.format(Locale.ROOT, fmt, (Float) a.getAnimatedValue())); } });
        va.start();
    }
    static String bytes(long b) {
        if (b < 1024) return b + " B";
        if (b < 1048576) return String.format(Locale.ROOT, "%.0f KB", b / 1024f);
        if (b < 1073741824L) return String.format(Locale.ROOT, "%.1f MB", b / 1048576f);
        return String.format(Locale.ROOT, "%.2f GB", b / 1073741824f);
    }
    static String rate(double bytesPerSec) {
        double bits = bytesPerSec * 8;
        if (bits < 1000) return String.format(Locale.ROOT, "%.0f b/s", bits);
        if (bits < 1e6) return String.format(Locale.ROOT, "%.0f kb/s", bits / 1e3);
        return String.format(Locale.ROOT, "%.1f Mb/s", bits / 1e6);
    }
}
