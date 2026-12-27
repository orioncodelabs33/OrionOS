package com.orioncodelabs.boot;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Escritorio 4 - todas las apps en tarjetas. Mantener OK = bloquear/desbloquear con PIN. */
final class DeskApps extends Desk {
    LinearLayout grid;
    View first;
    TextView count;

    DeskApps(LauncherActivity a) { super(a); }

    @Override View build() {
        LinearLayout root = Ui.columna(a);
        count = Ui.line(a, Ui.body, 12, Ui.TXT3, "");
        root.addView(header("Aplicaciones", Orion.guest() ? "Modo invitado: solo apps permitidas" : "Mantené OK sobre una app para bloquearla con PIN", count), Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(14)));
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipChildren(false);
        sv.setClipToPadding(false);
        sv.setPadding(Ui.dp(6), Ui.dp(8), Ui.dp(6), Ui.dp(30));
        grid = Ui.col(a);
        sv.addView(grid);
        root.addView(sv, Ui.lp(-1, 0, 1));
        fill();
        return root;
    }

    void fill() {
        grid.removeAllViews();
        first = null;
        List<Item> apps = apps();
        count.setText(apps.size() + " apps");
        int cols = 6;
        LinearLayout row = null;
        for (int i = 0; i < apps.size(); i++) {
            if (i % cols == 0) { row = Ui.row(a); row.setGravity(Gravity.TOP); grid.addView(row, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(16))); }
            final Item it = apps.get(i);
            final View t = it.tile(a, 118, 66, true);
            final View box = ((LinearLayout) t).getChildAt(0);
            final TextView label = (TextView) t.getTag();
            t.setFocusable(true); Comp.sinRealce(t);
            t.setClickable(true);
            t.setTag(R.id.ambient, it.color);
            Ui.quieta(t);
            t.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { Ui.foco(v, has, 220);
                ((View) box.getTag()).animate().alpha(has ? 1f : 0f).setDuration(150).start();
                box.animate().scaleX(has ? 1.1f : 1f).scaleY(has ? 1.1f : 1f).translationZ(has ? Ui.dp(16) : 0).setDuration(220)
                        .setInterpolator(has ? new android.view.animation.OvershootInterpolator(1.3f) : new android.view.animation.DecelerateInterpolator()).start();
                label.setTextColor(has ? Ui.TXT : Ui.TXT3);
            }});
            t.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.launch(it); } });
            t.setOnLongClickListener(new View.OnLongClickListener() { public boolean onLongClick(View v) { toggleLock(it); return true; } });
            if (Orion.isLocked(it.pkg)) {
                ImageView lk = Ui.iconView(a, "lock", 0xFFFFFFFF);
                lk.setBackground(Ui.round(0xB3000000, 10));
                lk.setPadding(Ui.dp(4), Ui.dp(4), Ui.dp(4), Ui.dp(4));
                ((FrameLayout) box).addView(lk, Ui.flp(Ui.dp(20), Ui.dp(20), Gravity.TOP | Gravity.END));
            }
            row.addView(t, Ui.lpm(-2, -2, 0, 0, Ui.dp(16), 0));
            if (first == null) first = t;
        }
    }

    List<Item> apps() {
        Set<String> skip = new HashSet<>();
        skip.add(a.getPackageName());
        JSONArray hide = Orion.cfg.optJSONArray("ocultar");
        if (hide != null) for (int i = 0; i < hide.length(); i++) skip.add(hide.optString(i));
        PackageManager pm = a.getPackageManager();
        List<Item> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
            String p = ri.activityInfo.packageName;
            if (skip.contains(p) || Estilo.oculta(p) || !seen.add(p)) continue;
            if (Orion.guest() && !Orion.guestApps().contains(p)) continue;
            Item x = Item.app(a, p);
            if (x != null) out.add(x);
        }
        Collections.sort(out, new Comparator<Item>() { public int compare(Item x, Item y) { return x.title.compareToIgnoreCase(y.title); } });
        return out;
    }

    void toggleLock(final Item it) {
        if (Orion.guest()) return;
        if (!Orion.hasPin()) { a.toast("lock", "Primero creá un PIN en el Centro de control"); return; }
        a.withPin("Cambiar bloqueo de " + it.title, new Runnable() { public void run() {
            boolean on = !Orion.isLocked(it.pkg);
            Orion.setLocked(it.pkg, on);
            a.toast(on ? "lock" : "lock-open", it.title + (on ? " bloqueada con PIN" : " desbloqueada"));
            fill();
        }});
    }

    @Override View first() { return first; }
    @Override void event(String what, Object data) { if ("modes".equals(what) && ("invitado".equals(data) || "reset".equals(data))) fill(); }
}
