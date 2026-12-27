package com.orioncodelabs.boot;

import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Base de un escritorio de OrionOS. Solo refresca mientras esta visible (start/stop). */
abstract class Desk {
    final LauncherActivity a;
    final Handler h = new Handler(Looper.getMainLooper());
    View root, lastFocus;
    boolean running;

    Desk(LauncherActivity a) { this.a = a; }
    abstract View build();
    View first() { return null; }
    View focus() { return lastFocus != null && lastFocus.isAttachedToWindow() && lastFocus.isShown() ? lastFocus : first(); }
    void start() { running = true; }
    void stop() { running = false; h.removeCallbacksAndMessages(null); }
    void event(String what, Object data) { }
    /** alguien toco el control; true = la tecla ya se uso */
    boolean toque(android.view.KeyEvent e) { return false; }

    void every(final long ms, final Runnable r) {
        h.post(new Runnable() { public void run() { if (!running) return; r.run(); h.postDelayed(this, ms); } });
    }

    LinearLayout header(String title, String sub, View right) {
        LinearLayout r = Ui.row(a);
        LinearLayout c = Ui.col(a);
        c.addView(Ui.line(a, Ui.medium, 26, Ui.TXT, title));
        if (sub != null) c.addView(Ui.line(a, Ui.body, 12.5f, Ui.TXT3, sub), Ui.lpm(-2, -2, 0, Ui.dp(4), 0, 0));
        r.addView(c, Ui.lp(0, -2, 1));
        if (right != null) r.addView(right);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    /** boton tipo pastilla enfocable */
    TextView button(String icon, String text, View.OnClickListener l) {
        final TextView b = Ui.line(a, Ui.semi, 12, Ui.TXT, "  " + text);
        android.graphics.Bitmap bm = Ui.icon(a, icon);
        if (bm != null) {
            android.graphics.drawable.BitmapDrawable d = new android.graphics.drawable.BitmapDrawable(a.getResources(), bm);
            d.setBounds(0, 0, Ui.dp(14), Ui.dp(14));
            d.setTint(Ui.TXT);
            b.setCompoundDrawables(d, null, null, null);
        }
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setBackground(Ui.round(0x1FFFFFFF, 20, 0x1AFFFFFF));
        b.setPadding(Ui.dp(14), Ui.dp(8), Ui.dp(16), Ui.dp(8));
        b.setFocusable(true); Comp.sinRealce(b);
        b.setClickable(true);
        b.setOnClickListener(l);
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) {
            v.setBackground(Ui.round(has ? 0xFFFFFFFF : 0x1FFFFFFF, 20, 0x1AFFFFFF));
            ((TextView) v).setTextColor(has ? 0xFF0B0D18 : Ui.TXT);
            android.graphics.drawable.Drawable d = ((TextView) v).getCompoundDrawables()[0];
            if (d != null) d.setTint(has ? 0xFF0B0D18 : Ui.TXT);
            v.animate().scaleX(has ? 1.05f : 1f).scaleY(has ? 1.05f : 1f).setDuration(150).start();
        }});
        return b;
    }

    static TextView dotText(LauncherActivity a, LinearLayout parent, String label) {
        LinearLayout r = Ui.row(a);
        r.setPadding(0, Ui.dp(3.5f), 0, Ui.dp(3.5f));
        View dot = new View(a);
        dot.setBackground(Ui.round(Ui.TXT3, 4));
        r.addView(dot, Ui.lp(Ui.dp(8), Ui.dp(8)));
        r.addView(Ui.space(a, Ui.dp(10), 1));
        r.addView(Ui.line(a, Ui.body, 12, Ui.TXT2, label), Ui.lp(0, -2, 1));
        TextView v = Ui.line(a, Ui.semi, 12, Ui.TXT, "…");
        r.addView(v);
        v.setTag(dot);
        parent.addView(r, Ui.lp(-1, -2));
        return v;
    }
    static void setDot(TextView v, String text, int color) { v.setText(text); ((View) v.getTag()).setBackground(Ui.round(color, 4)); }
}
