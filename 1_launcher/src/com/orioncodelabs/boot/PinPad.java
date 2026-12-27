package com.orioncodelabs.boot;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Teclado de PIN para el control remoto (flechas + OK, o los numeros del control). */
public class PinPad extends LinearLayout {
    interface Done { void onPin(String pin); }
    private final StringBuilder pin = new StringBuilder();
    private final View[] dots = new View[4];
    private final TextView title, sub;
    private final Done done;
    private View first;

    public PinPad(Context c, String t, String s, Done d) {
        super(c);
        done = d;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setBackground(Ui.round(0xF20E1120, 28, 0x24FFFFFF));
        setPadding(Ui.dp(34), Ui.dp(28), Ui.dp(34), Ui.dp(26));
        addView(Ui.iconView(c, "lock", Ui.accentText), Ui.lp(Ui.dp(26), Ui.dp(26)));
        title = Ui.line(c, Ui.medium, 20, Ui.TXT, t);
        title.setGravity(Gravity.CENTER);
        addView(title, Ui.lpm(-2, -2, 0, Ui.dp(12), 0, Ui.dp(4)));
        sub = Ui.line(c, Ui.body, 12.5f, Ui.TXT2, s);
        addView(sub, Ui.lp(-2, -2));
        LinearLayout dr = Ui.row(c);
        for (int i = 0; i < 4; i++) {
            View v = new View(c);
            v.setBackground(Ui.round(0x33FFFFFF, 8));
            dots[i] = v;
            dr.addView(v, Ui.lpm(Ui.dp(14), Ui.dp(14), Ui.dp(8), 0, Ui.dp(8), 0));
        }
        addView(dr, Ui.lpm(-2, -2, 0, Ui.dp(20), 0, Ui.dp(20)));
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "OK"};
        for (int r = 0; r < 4; r++) {
            LinearLayout row = Ui.row(c);
            for (int k = 0; k < 3; k++) {
                final String key = keys[r * 3 + k];
                FrameLayout b = new FrameLayout(c);
                b.setBackground(Ui.round(0x14FFFFFF, 30));
                TextView tv = Ui.line(c, Ui.medium, 18, Ui.TXT, key);
                tv.setGravity(Gravity.CENTER);
                b.addView(tv, Ui.flp(-1, -1, Gravity.CENTER));
                b.setFocusable(true); Comp.sinRealce(b);
                b.setClickable(true);
                b.setOnFocusChangeListener(new OnFocusChangeListener() { public void onFocusChange(View v, boolean has) {
                    v.setBackground(Ui.round(has ? 0xFFFFFFFF : 0x14FFFFFF, 30));
                    ((TextView) ((FrameLayout) v).getChildAt(0)).setTextColor(has ? 0xFF0B0D18 : Ui.TXT);
                    v.animate().scaleX(has ? 1.08f : 1f).scaleY(has ? 1.08f : 1f).setDuration(140).start();
                }});
                b.setOnClickListener(new OnClickListener() { public void onClick(View v) { press(key); } });
                row.addView(b, Ui.lpm(Ui.dp(60), Ui.dp(52), Ui.dp(6), Ui.dp(5), Ui.dp(6), Ui.dp(5)));
                if (first == null) first = b;
            }
            addView(row, Ui.lp(-2, -2));
        }
    }

    View firstKey() { return first; }
    void setTexts(String t, String s) { title.setText(t); sub.setText(s); }

    void press(String k) {
        if ("⌫".equals(k)) { if (pin.length() > 0) pin.setLength(pin.length() - 1); }
        else if ("OK".equals(k)) { if (pin.length() == 4) finish(); }
        else if (pin.length() < 4) { pin.append(k); if (pin.length() == 4) postDelayed(new Runnable() { public void run() { finish(); } }, 160); }
        for (int i = 0; i < 4; i++) dots[i].setBackground(Ui.round(i < pin.length() ? 0xFFFFFFFF : 0x33FFFFFF, 8));
    }

    private void finish() { if (pin.length() != 4) return; String p = pin.toString(); pin.setLength(0); press(""); done.onPin(p); }

    void shake() { ObjectAnimator.ofFloat(this, "translationX", 0, -18, 18, -12, 12, -6, 6, 0).setDuration(420).start(); }

    boolean key(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN) return false;
        int k = e.getKeyCode();
        if (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9) { press(String.valueOf(k - KeyEvent.KEYCODE_0)); return true; }
        if (k == KeyEvent.KEYCODE_DEL) { press("⌫"); return true; }
        return false;
    }
}
