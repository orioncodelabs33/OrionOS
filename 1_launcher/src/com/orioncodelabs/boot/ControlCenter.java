package com.orioncodelabs.boot;

import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Panel derecho tipo celular: modos, temporizador, PIN, invitado, volumen, vinculacion y atajos. */
final class ControlCenter implements Orion.Listener {
    final LauncherActivity a;
    LinearLayout grid, body;
    TextView volTxt, linkTxt;
    FrameLayout volBar;
    static final int[] TIMERS = {0, 15, 30, 60, 90, 120};
    static final int[] FILTERS = {0, 15, 30, 45};

    ControlCenter(LauncherActivity a) { this.a = a; }

    View build() {
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        body = Ui.col(a);
        sv.addView(body);
        sv.setTag(this);
        LinearLayout hd = Ui.row(a);
        hd.addView(Ui.iconView(a, "orion", 0xFFDCE6FF), Ui.lp(Ui.dp(26), Ui.dp(26)));
        hd.addView(Ui.line(a, Ui.medium, 21, Ui.TXT, "  Centro de control"), Ui.lp(0, -2, 1));
        hd.addView(Ui.line(a, Ui.body, 13, Ui.TXT3, new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date())));
        body.addView(hd, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(16)));
        grid = Ui.col(a);
        body.addView(grid);
        tiles();
        // volumen
        LinearLayout vol = Ui.col(a);
        vol.setBackground(Ui.round(0x12FFFFFF, 18, 0x1AFFFFFF));
        vol.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(14));
        LinearLayout vr = Ui.row(a);
        vr.addView(Ui.iconView(a, "volume-2", Ui.TXT), Ui.lp(Ui.dp(16), Ui.dp(16)));
        vr.addView(Ui.line(a, Ui.medium, 13, Ui.TXT, "  Volumen"), Ui.lp(0, -2, 1));
        volTxt = Ui.line(a, Ui.semi, 12, Ui.TXT2, "");
        vr.addView(volTxt);
        vol.addView(vr);
        volBar = Ui.bar(a, Ui.violet, Ui.blue);
        vol.addView(volBar, Ui.lpm(-1, Ui.dp(6), 0, Ui.dp(10), 0, Ui.dp(4)));
        vol.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, "◀ ▶ para ajustar · OK silencia"));
        vol.setFocusable(true); Comp.sinRealce(vol);
        vol.setTag(R.id.ownkeys, Boolean.TRUE);
        focusable(vol);
        vol.setOnKeyListener(new View.OnKeyListener() { public boolean onKey(View v, int k, KeyEvent e) {
            if (e.getAction() != KeyEvent.ACTION_DOWN) return false;
            if (k == KeyEvent.KEYCODE_DPAD_RIGHT) { Orion.volume(1); h(); return true; }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) { Orion.volume(-1); h(); return true; }
            return false;
        }});
        vol.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Orion.volume(0); h(); } });
        body.addView(vol, Ui.lpm(-1, -2, 0, Ui.dp(4), 0, Ui.dp(12)));
        volume();
        // vincular celular
        LinearLayout lk = Ui.col(a);
        lk.setBackground(Ui.round(0x12FFFFFF, 18, 0x1AFFFFFF));
        lk.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12));
        LinearLayout lr = Ui.row(a);
        lr.addView(Ui.iconView(a, "smartphone", Ui.TXT), Ui.lp(Ui.dp(16), Ui.dp(16)));
        lr.addView(Ui.line(a, Ui.medium, 13, Ui.TXT, "  Vincular celular"), Ui.lp(0, -2, 1));
        lk.addView(lr);
        linkTxt = Ui.text(a, Ui.body, 11.5f, Ui.TXT2);
        linkTxt.setText("Abrí  http://" + Net.ip + ":" + LinkServer.PORT + "  en el navegador del celular (mismo Wi‑Fi). La TV te muestra un código.\n" + LinkServer.authedCount() + " conectado(s) ahora.");
        lk.addView(linkTxt, Ui.lpm(-1, -2, 0, Ui.dp(8), 0, 0));
        body.addView(lk, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(12)));
        // atajos
        JSONArray m = Orion.macros();
        if (m.length() > 0 && !Orion.guest()) {
            TextView at = Ui.line(a, Ui.semi, 10.5f, Ui.TXT3, "ATAJOS");
            at.setLetterSpacing(0.14f);
            body.addView(at, Ui.lpm(-2, -2, Ui.dp(2), Ui.dp(4), 0, Ui.dp(8)));
            for (int i = 0; i < m.length(); i++) {
                final JSONObject o = m.optJSONObject(i);
                LinearLayout r = Ui.row(a);
                r.setBackground(Ui.round(0x12FFFFFF, 16, 0x1AFFFFFF));
                r.setPadding(Ui.dp(14), Ui.dp(11), Ui.dp(14), Ui.dp(11));
                r.addView(Ui.iconView(a, o.optString("icono", "zap"), Ui.accentText), Ui.lp(Ui.dp(16), Ui.dp(16)));
                LinearLayout t = Ui.col(a);
                t.setPadding(Ui.dp(12), 0, 0, 0);
                t.addView(Ui.line(a, Ui.medium, 13, Ui.TXT, o.optString("titulo")));
                if (o.has("descripcion")) t.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, o.optString("descripcion")));
                r.addView(t, Ui.lp(0, -2, 1));
                r.setFocusable(true); Comp.sinRealce(r);
                focusable(r);
                r.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.closeSheet(); Orion.runMacro(a, o.optString("id")); } });
                body.addView(r, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(8)));
            }
        }
        return sv;
    }

    void h() { a.h.postDelayed(new Runnable() { public void run() { volume(); } }, 150); }

    void volume() {
        JSONObject au = Sys.audio(a);
        volTxt.setText(au.optBoolean("mute") ? "Silencio" : au.optInt("volumen") + " %");
        Ui.setBar(volBar, au.optBoolean("mute") ? 0 : au.optInt("volumen") / 100f);
    }

    private static volatile String limpia = "";
    void tiles() {
        grid.removeAllViews();
        boolean g = Orion.guest();
        String noche = Orion.str("noche", "auto");
        int timer = Orion.sleepMinutesLeft(), filt = Orion.num("filtro", 0);
        LinearLayout row = null;
        int n = 0;
        Object[][] T = g ? new Object[][]{
                {"user-round", "Invitado", "Activo · salir", true, "invitado"},
                {"timer", "Temporizador", timer > 0 ? timer + " min" : "Apagado", timer > 0, "timer"},
        } : new Object[][]{
                {"clapperboard", "Modo cine", Orion.flag("cine_auto", true) ? "Automático" : "Apagado", Orion.flag("cine_auto", true), "cine"},
                {"moon", "Modo noche", "auto".equals(noche) ? (Orion.night() ? "Auto · activo" : "Automático") : "on".equals(noche) ? "Encendido" : "Apagado", Orion.night(), "noche"},
                {"timer", "Temporizador", timer > 0 ? timer + " min" : "Apagado", timer > 0, "timer"},
                {"sun", "Filtro nocturno", filt == 0 ? "Sin filtro" : filt + " %", filt > 0, "filtro"},
                {"user-round", "Invitado", "Apagado", false, "invitado"},
                {"lock", "Bloqueo PIN", Orion.hasPin() ? "Configurado" : "Sin PIN", Orion.hasPin(), "pin"},
                {"power", "PIN al prender", Orion.flag("pin_encender", false) ? "Encendido" : "Apagado", Orion.flag("pin_encender", false), "pin_encender"},
                {"volume-2", "Voz", Orion.flag("voz", true) ? "Encendida" : "Apagada", Orion.flag("voz", true), "voz"},
                {"sparkles", "Animaciones", Orion.flag("animaciones", true) ? "Encendidas" : "Apagadas", Orion.flag("animaciones", true), "animaciones"},
                {"brush-cleaning", "Limpiar caché", limpia.isEmpty() ? "Temporales y memoria" : limpia, false, "limpiar"},
                {"terminal", "Desarrollador", Orion.dev() ? "Consola visible" : "Apagado", Orion.dev(), "dev"},
                {"flag", "Primeros pasos", Primeros.botones() && Primeros.avisos() ? "Todo listo" : "Falta configurar", !(Primeros.botones() && Primeros.avisos()), "primeros"},
        };
        for (Object[] t : T) {
            if (n % 2 == 0) { row = Ui.row(a); grid.addView(row, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(10))); }
            row.addView(tile((String) t[0], (String) t[1], (String) t[2], (Boolean) t[3], (String) t[4]), Ui.lpm(0, Ui.dp(80), 0, 0, n % 2 == 0 ? Ui.dp(10) : 0, 0));
            ((LinearLayout.LayoutParams) row.getChildAt(row.getChildCount() - 1).getLayoutParams()).weight = 1;
            n++;
        }
    }

    View tile(String icon, String title, String state, boolean on, final String key) {
        LinearLayout t = Ui.col(a);
        t.setPadding(Ui.dp(14), Ui.dp(11), Ui.dp(12), Ui.dp(10));
        if (on) { android.graphics.drawable.GradientDrawable g = Ui.grad(0x665B8CFF, 0x339DB8FF, 18); g.setStroke(1, 0x889DB8FF); t.setBackground(g); }
        else t.setBackground(Ui.round(0x12FFFFFF, 18, 0x1AFFFFFF));
        ImageView iv = Ui.iconView(a, icon, on ? 0xFFFFFFFF : Ui.TXT2);
        t.addView(iv, Ui.lp(Ui.dp(17), Ui.dp(17)));
        t.addView(Ui.line(a, Ui.medium, 12.5f, Ui.TXT, title), Ui.lpm(-2, -2, 0, Ui.dp(8), 0, 0));
        t.addView(Ui.line(a, Ui.body, 10.5f, on ? 0xDDFFFFFF : Ui.TXT3, state), Ui.lpm(-2, -2, 0, Ui.dp(2), 0, 0));
        t.setFocusable(true); Comp.sinRealce(t);
        t.setTag(key);
        focusable(t);
        t.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { act(key); } });
        return t;
    }

    void focusable(final View v) {
        v.setClickable(true);
        v.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View x, boolean has) {
            x.setForeground(has ? Ui.round(0x00000000, 18, 0) : null);
            if (has) ((android.graphics.drawable.GradientDrawable) x.getForeground()).setStroke(Ui.dp(2), 0xFFFFFFFF);
            x.animate().scaleX(has ? 1.04f : 1f).scaleY(has ? 1.04f : 1f).setDuration(150).start();
        }});
    }

    void act(String key) {
        switch (key) {
            case "cine": Orion.setFlag("cine_auto", !Orion.flag("cine_auto", true)); break;
            case "noche": {
                String m = Orion.str("noche", "auto");
                String nx = "auto".equals(m) ? "on" : "on".equals(m) ? "off" : "auto";
                Orion.setStr("noche", nx);
                if ("on".equals(nx)) Orion.say("v_noche");
                break;
            }
            case "timer": {
                int cur = Orion.sleepMinutesLeft(), next = 0;
                for (int t : TIMERS) if (t > cur) { next = t; break; }
                Orion.setSleep(next);
                break;
            }
            case "filtro": {
                int cur = Orion.num("filtro", 0), next = 0;
                for (int i = 0; i < FILTERS.length; i++) if (FILTERS[i] == cur) next = FILTERS[(i + 1) % FILTERS.length];
                Orion.setNum("filtro", next);
                if (next > 0 && !Orion.night()) a.toast("sun", "El filtro se aplica cuando el modo noche está activo");
                break;
            }
            case "invitado":
                if (!Orion.guest()) { Orion.setFlag("invitado", true); Orion.say("v_invitado_on"); a.closeSheet(); a.recreate(); }
                else a.withPin("Salir del modo invitado", new Runnable() { public void run() { Orion.setFlag("invitado", false); Orion.say("v_invitado_off"); a.closeSheet(); a.recreate(); } });
                return;
            case "pin":
                if (!Orion.hasPin()) a.setPinFlow();
                else a.withPin("Quitar el PIN", new Runnable() { public void run() { Orion.setPin(null); a.toast("lock-open", "PIN eliminado · apps desbloqueadas"); } });
                break;
            case "pin_encender":
                if (!Orion.hasPin()) { a.toast("lock", "Primero creá un PIN"); return; }
                a.withPin("Cambiar PIN al prender", new Runnable() { public void run() { Orion.setFlag("pin_encender", !Orion.flag("pin_encender", false)); } });
                break;
            case "voz": case "animaciones": Orion.setFlag(key, !Orion.flag(key, true)); break;
            case "limpiar": { final LauncherActivity act = a; a.closeSheet(); a.toast("brush-cleaning", "Limpiando la caché…"); new Thread(new Runnable() { public void run() { final JSONObject r = Limpieza.limpiar(true); limpia = r.optString("texto").replaceAll("\\..*", ""); Orion.main.postDelayed(new Runnable() { public void run() { act.toast("brush-cleaning", r.optString("texto")); } }, 700); } }, "limpieza").start(); return; }
            case "dev": Orion.setFlag("dev", !Orion.dev()); break;
            case "primeros": a.openSheet(new Primeros(a).build(), 440); return;
        }
    }

    @Override public void onOrion(String what, Object data) {
        if ("modes".equals(what) || "sleep".equals(what)) {
            View f = a.getCurrentFocus();
            Object key = f == null ? null : f.getTag();
            tiles();
            if (key instanceof String) { View n = grid.findViewWithTag(key); if (n != null) n.requestFocus(); }
        }
        if ("volume".equals(what)) volume();
    }
}
