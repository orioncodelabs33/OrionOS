package com.orioncodelabs.boot;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Animacion de apertura: tarjeta de la app con un anillo orbital que carga, su nombre y la voz. */
public class LaunchFx extends FrameLayout {
    private final Ring ring;
    private final View glow, tile;
    private final TextView title, sub, step;
    private final String[] steps;

    static class Ring extends View {
        float p; int color;
        final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG), arc = new Paint(Paint.ANTI_ALIAS_FLAG), dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF r = new RectF();
        Ring(Context c, int color) {
            super(c); this.color = color;
            track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(Ui.dp(2.5f)); track.setColor(0x16FFFFFF);
            arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(Ui.dp(3)); arc.setStrokeCap(Paint.Cap.ROUND);
        }
        @Override protected void onDraw(Canvas cv) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, rad = Math.min(cx, cy) - Ui.dp(8);
            r.set(cx - rad, cy - rad, cx + rad, cy + rad);
            cv.drawOval(r, track);
            SweepGradient sg = new SweepGradient(cx, cy, new int[]{Ui.alpha(color, 0f), color, Color.WHITE}, new float[]{0f, Math.max(0.02f, p * 0.7f), Math.max(0.03f, p)});
            Matrix m = new Matrix(); m.setRotate(-90, cx, cy); sg.setLocalMatrix(m);
            arc.setShader(sg);
            cv.drawArc(r, -90, 360 * p, false, arc);
            double a = Math.toRadians(360 * p - 90);
            float dx = cx + (float) Math.cos(a) * rad, dy = cy + (float) Math.sin(a) * rad;
            dot.setColor(Ui.alpha(color, 0.45f)); cv.drawCircle(dx, dy, Ui.dp(9), dot);
            dot.setColor(Color.WHITE); cv.drawCircle(dx, dy, Ui.dp(3.5f), dot);
        }
    }

    public LaunchFx(Context c, Drawable icon, String iconName, int color, String t, String s, String[] steps) {
        super(c);
        this.steps = steps;
        setBackgroundColor(0xD904050B);
        setClickable(true);
        glow = new View(c);
        GradientDrawable g = new GradientDrawable();
        g.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        g.setGradientRadius(Ui.dp(200));
        g.setColors(new int[]{Ui.alpha(color, 0.55f), Ui.alpha(color, 0f)});
        glow.setBackground(g);
        addView(glow, Ui.flp(Ui.dp(400), Ui.dp(400), Gravity.CENTER));
        glow.setTranslationY(-Ui.dp(34));
        LinearLayout col = Ui.col(c);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout stage = new FrameLayout(c);
        ring = new Ring(c, color);
        stage.addView(ring, Ui.flp(Ui.dp(190), Ui.dp(190), Gravity.CENTER));
        FrameLayout tl = new FrameLayout(c);
        tl.setBackground(Ui.grad(Ui.mix(color, 0xFF0A0C18, 0.25f), Ui.mix(color, 0xFF05060B, 0.65f), 30));
        tl.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        tl.setClipToOutline(true);
        tl.setElevation(Ui.dp(20));
        Comp.sombra(tl, color, 0xFF000000);
        ImageView iv;
        if (icon != null) { iv = new ImageView(c); iv.setImageDrawable(icon); iv.setScaleType(ImageView.ScaleType.FIT_CENTER); tl.addView(iv, Ui.flp(Ui.dp(70), Ui.dp(70), Gravity.CENTER)); }
        else { iv = Ui.iconView(c, iconName == null ? "app-window" : iconName, Color.WHITE); tl.addView(iv, Ui.flp(Ui.dp(52), Ui.dp(52), Gravity.CENTER)); }
        tile = tl;
        stage.addView(tl, Ui.flp(Ui.dp(116), Ui.dp(116), Gravity.CENTER));
        col.addView(stage, Ui.lp(Ui.dp(200), Ui.dp(200)));
        title = Ui.line(c, Ui.medium, 26, Ui.TXT, t);
        col.addView(title, Ui.lpm(-2, -2, 0, Ui.dp(18), 0, Ui.dp(6)));
        sub = Ui.line(c, Ui.body, 13, Ui.TXT2, s);
        col.addView(sub, Ui.lp(-2, -2));
        step = Ui.line(c, Ui.semi, 11.5f, Ui.accentText, steps != null && steps.length > 0 ? steps[0].toUpperCase() : "");
        step.setLetterSpacing(0.14f);
        col.addView(step, Ui.lpm(-2, -2, 0, Ui.dp(16), 0, 0));
        addView(col, Ui.flp(-2, -2, Gravity.CENTER));
    }

    /** reproduce la animacion; en "at" ms ejecuta la accion (abrir la app / cambiar de entrada) */
    public void play(final Runnable action, final long at) {
        setAlpha(0f);
        animate().alpha(1f).setDuration(220).start();
        tile.setScaleX(0.78f); tile.setScaleY(0.78f); tile.setAlpha(0f);
        tile.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(520).setInterpolator(new OvershootInterpolator(1.3f)).start();
        glow.setScaleX(0.6f); glow.setScaleY(0.6f); glow.setAlpha(0f);
        glow.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(900).setInterpolator(new DecelerateInterpolator(2f)).start();
        for (View v : new View[]{title, sub, step}) { v.setAlpha(0f); v.setTranslationY(Ui.dp(12)); }
        title.animate().alpha(1f).translationY(0).setStartDelay(120).setDuration(380).setInterpolator(new DecelerateInterpolator(2f)).start();
        sub.animate().alpha(1f).translationY(0).setStartDelay(220).setDuration(380).start();
        step.animate().alpha(1f).translationY(0).setStartDelay(320).setDuration(380).start();
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(at);
        va.setInterpolator(new PathInterpolator(0.45f, 0.05f, 0.25f, 1f));
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { public void onAnimationUpdate(ValueAnimator a) {
            ring.p = (Float) a.getAnimatedValue(); ring.invalidate();
            if (steps != null && steps.length > 1) {
                int i = Math.min(steps.length - 1, (int) (ring.p * steps.length));
                String s = steps[i].toUpperCase();
                if (!s.contentEquals(step.getText())) step.setText(s);
            }
        }});
        va.start();
        postDelayed(new Runnable() { public void run() {
            tile.animate().scaleX(1.12f).scaleY(1.12f).setDuration(260).start();
            if (action != null) action.run();
        }}, at);
    }
}
