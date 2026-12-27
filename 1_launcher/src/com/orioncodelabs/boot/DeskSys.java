package com.orioncodelabs.boot;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

/** Escritorio 3 - Sistema: termico, memoria, almacenamiento, lo conectado a la TV, equipo y consola dev. */
final class DeskSys extends Desk {
    TextView thName, thTemp, thNote, memBig, memAlert, kLibre, kTotal, kUmbral, kOrion, stBig, kSLibre, kSTotal;
    FrameLayout thBar, memBar, stBar;
    LinearLayout conn, devInfo, console;
    View focusFirst, devCard;
    boolean devShown;

    DeskSys(LauncherActivity a) { super(a); }

    @Override View build() {
        LinearLayout root = Ui.columna(a);
        root.addView(header("Sistema", "Estado del televisor en tiempo real", null), Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(14)));
        LinearLayout r1 = Ui.row(a);
        r1.setGravity(Gravity.TOP);
        LinearLayout tc = Ui.card(a, "thermometer", "Temperatura");
        thName = Ui.line(a, Ui.medium, 24, Ui.TXT, "—");
        tc.addView(thName, Ui.lpm(-2, -2, 0, Ui.dp(12), 0, Ui.dp(2)));
        thTemp = Ui.line(a, Ui.body, 12, Ui.TXT2, "");
        tc.addView(thTemp);
        thBar = Ui.bar(a, 0xFF22D3EE, Ui.WARN);
        tc.addView(thBar, Ui.lpm(-1, Ui.dp(6), 0, Ui.dp(14), 0, Ui.dp(8)));
        thNote = Ui.text(a, Ui.body, 10.5f, Ui.TXT3);
        tc.addView(thNote);
        r1.addView(tc, Ui.lp(Ui.dp(250), -1));
        r1.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout mc = Ui.card(a, "memory-stick", "Memoria");
        LinearLayout mr = Ui.row(a);
        memBig = Ui.line(a, Ui.light, 26, Ui.TXT, "—");
        mr.addView(memBig, Ui.lp(0, -2, 1));
        memAlert = Ui.pill(a, "OK", 0xFF0B0D18, Ui.OK);
        mr.addView(memAlert);
        mc.addView(mr, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, 0));
        memBar = Ui.bar(a, Ui.violet, Ui.blue);
        mc.addView(memBar, Ui.lpm(-1, Ui.dp(6), 0, Ui.dp(12), 0, Ui.dp(6)));
        kLibre = Ui.kv(a, mc, "Libre");
        kUmbral = Ui.kv(a, mc, "Umbral del sistema");
        kOrion = Ui.kv(a, mc, "OrionOS usa");
        r1.addView(mc, Ui.lp(0, -1, 1));
        r1.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout sc = Ui.card(a, "hard-drive", "Almacenamiento");
        stBig = Ui.line(a, Ui.light, 26, Ui.TXT, "—");
        sc.addView(stBig, Ui.lpm(-2, -2, 0, Ui.dp(10), 0, 0));
        stBar = Ui.bar(a, Ui.blue, 0xFF22D3EE);
        sc.addView(stBar, Ui.lpm(-1, Ui.dp(6), 0, Ui.dp(12), 0, Ui.dp(6)));
        kSLibre = Ui.kv(a, sc, "Libre");
        kSTotal = Ui.kv(a, sc, "Total");
        r1.addView(sc, Ui.lp(Ui.dp(230), -1));
        root.addView(r1, Ui.lp(-1, Ui.dp(196)));
        LinearLayout r2 = Ui.row(a);
        r2.setGravity(Gravity.TOP);
        LinearLayout cc = Ui.card(a, "plug", "Conectado a la TV");
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        conn = Ui.col(a);
        sv.addView(conn);
        cc.addView(sv, Ui.lpm(-1, 0, 0, Ui.dp(6), 0, 0));
        ((LinearLayout.LayoutParams) sv.getLayoutParams()).weight = 1;
        r2.addView(cc, Ui.lp(0, -1, 1.2f));
        r2.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout ec = Ui.card(a, "tv", "Equipo");
        devInfo = ec;
        r2.addView(ec, Ui.lp(Ui.dp(250), -1));
        r2.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout lg = Ui.card(a, "terminal", "Consola");
        console = Ui.col(a);
        lg.addView(console, Ui.lpm(-1, 0, 0, Ui.dp(8), 0, 0));
        ((LinearLayout.LayoutParams) console.getLayoutParams()).weight = 1;
        devCard = lg;
        Ui.focusCard(lg, 1.02f);
        lg.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (!Orion.dev()) Orion.setFlag("dev", true); renderConsole(); } });
        r2.addView(lg, Ui.lp(0, -1, 1f));
        root.addView(r2, Ui.lpm(-1, 0, 0, Ui.dp(12), 0, 0));
        ((LinearLayout.LayoutParams) r2.getLayoutParams()).weight = 1;
        focusFirst = cc;
        Ui.focusCard(cc, 1.02f);
        cc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { refresh(); } });
        renderConsole();
        return root;
    }

    @Override View first() { return focusFirst; }

    @Override void start() {
        super.start();
        every(4000, new Runnable() { public void run() { refresh(); } });
    }

    void refresh() {
        a.bgRun(new Runnable() { public void run() {
            final JSONObject th = Sys.thermal(a), m = Sys.mem(a), bt = Sys.bluetooth(a), au = Sys.audio(a), dv = Sys.device(a);
            final JSONArray in = Sys.inputs(a);
            final long[] st = Sys.storage();
            h.post(new Runnable() { public void run() {
                if (!running) return;
                int s = th.optInt("estado");
                thName.setText(th.optString("nombre", "Normal"));
                thName.setTextColor(s <= 1 ? Ui.OK : s <= 3 ? Ui.WARN : Ui.BAD);
                if (th.has("temp")) { thTemp.setText(Math.round(th.optDouble("temp")) + " °C · sensor " + th.optString("sensor")); thNote.setText("Lectura real del sensor del chip"); }
                else { thTemp.setText("Estado térmico real del sistema"); thNote.setText("El sistema no deja leer los °C a las apps; muestra el estado oficial y el margen."); }
                double hr = th.optDouble("margen", Double.NaN);
                Ui.setBar(thBar, Double.isNaN(hr) ? (s + 1) / 7f : (float) Math.min(1, hr));
                long free = m.optLong("libre"), tot = Math.max(1, m.optLong("total"));
                memBig.setText((tot - free) / 1048576 + " / " + tot / 1048576 + " MB");
                boolean al = m.optBoolean("alerta");
                memAlert.setText(al ? "MEMORIA BAJA" : "OK");
                memAlert.setBackground(Ui.round(al ? Ui.BAD : Ui.OK, 20));
                Ui.setBar(memBar, (tot - free) / (float) tot);
                kLibre.setText(free / 1048576 + " MB");
                kUmbral.setText(m.optLong("umbral") / 1048576 + " MB");
                kOrion.setText(m.optLong("orion") / 1048576 + " MB");
                stBig.setText(Sys.gb(st[0] - st[1]) + " GB usados");
                Ui.setBar(stBar, (st[0] - st[1]) / (float) Math.max(1, st[0]));
                kSLibre.setText(Sys.gb(st[1]) + " GB");
                kSTotal.setText(Sys.gb(st[0]) + " GB");
                renderConn(in, bt, au);
                renderDevice(dv);
                if (Orion.dev()) renderConsole();
            }});
        }});
    }

    void section(String t) {
        TextView s = Ui.line(a, Ui.semi, 10, Ui.TXT3, t.toUpperCase(new Locale("es")));
        s.setLetterSpacing(0.12f);
        conn.addView(s, Ui.lpm(-2, -2, 0, Ui.dp(conn.getChildCount() == 0 ? 2 : 10), 0, Ui.dp(2)));
    }
    void item(String icon, String name, String state, int color) {
        LinearLayout r = Ui.row(a);
        r.setPadding(0, Ui.dp(4), 0, Ui.dp(4));
        r.addView(Ui.iconView(a, icon, Ui.TXT2), Ui.lp(Ui.dp(15), Ui.dp(15)));
        r.addView(Ui.line(a, Ui.body, 12, Ui.TXT, "  " + name), Ui.lp(0, -2, 1));
        TextView v = Ui.line(a, Ui.semi, 11.5f, color, state);
        r.addView(v);
        conn.addView(r, Ui.lp(-1, -2));
    }

    void renderConn(JSONArray in, JSONObject bt, JSONObject au) {
        conn.removeAllViews();
        section("Entradas HDMI");
        int n = 0;
        for (int i = 0; i < in.length(); i++) {
            JSONObject o = in.optJSONObject(i);
            if (o.optBoolean("hijo")) continue;
            n++;
            item(o.optBoolean("pc") ? "monitor" : "cable", o.optString("nombre") + (o.optBoolean("pc") ? " · PC" : ""), o.optString("estado"), "Conectado".equals(o.optString("estado")) ? Ui.OK : Ui.TXT2);
        }
        for (int i = 0; i < in.length(); i++) { JSONObject o = in.optJSONObject(i); if (o.optBoolean("hijo")) item("link", o.optString("nombre"), "CEC", Ui.TXT2); }
        if (n == 0) item("cable", "Sin datos de entradas", "", Ui.TXT3);
        section("Audio");
        item(au.optString("salida").startsWith("Bluetooth") ? "headphones" : "speaker", au.optString("salida", "Parlantes"), (au.optBoolean("mute") ? "Silencio" : au.optInt("volumen") + " %"), Ui.TXT);
        section("Bluetooth");
        if (!bt.optBoolean("permiso", true)) item("bluetooth", "Permiso pendiente", "", Ui.TXT3);
        else if (!bt.optBoolean("activo")) item("bluetooth", "Apagado", "", Ui.TXT3);
        else {
            JSONArray e = bt.optJSONArray("equipos");
            if (e == null || e.length() == 0) item("bluetooth", "Sin equipos emparejados", "", Ui.TXT3);
            else for (int i = 0; i < e.length(); i++) { JSONObject d = e.optJSONObject(i); item("control".equals(d.optString("tipo")) ? "gamepad-2" : "audio".equals(d.optString("tipo")) ? "headphones" : "bluetooth", d.optString("nombre"), d.optBoolean("conectado") ? "Conectado" : "Emparejado", d.optBoolean("conectado") ? Ui.OK : Ui.TXT3); }
        }
        section("Celulares (OrionLink)");
        int c = LinkServer.authedCount();
        item("smartphone", c > 0 ? c + " conectado" + (c > 1 ? "s" : "") : "Ninguno conectado", "http://" + Net.ip + ":" + LinkServer.PORT, c > 0 ? Ui.OK : Ui.TXT3);
    }

    void renderDevice(JSONObject d) {
        while (devInfo.getChildCount() > 1) devInfo.removeViewAt(1);
        devInfo.addView(Ui.space(a, 1, Ui.dp(6)));
        Ui.kv(a, devInfo, "Modelo").setText(d.optString("modelo"));
        Ui.kv(a, devInfo, "Android").setText(d.optString("android"));
        Ui.kv(a, devInfo, "Chip").setText(d.optString("chip"));
        Ui.kv(a, devInfo, "Pantalla").setText(d.optString("pantalla"));
        Ui.kv(a, devInfo, "HDR").setText(d.optString("hdr"));
        Ui.kv(a, devInfo, "Encendida").setText(d.optString("encendida"));
        Ui.kv(a, devInfo, "OrionOS").setText(Orion.VERSION);
    }

    void renderConsole() {
        console.removeAllViews();
        if (!Orion.dev()) {
            console.addView(Ui.line(a, Ui.medium, 14, Ui.TXT, "Modo desarrollador apagado"));
            TextView t = Ui.text(a, Ui.body, 11.5f, Ui.TXT3);
            t.setText("OK para activarlo y ver en vivo los registros de OrionOS: escaneos, celulares, modos y aperturas.");
            console.addView(t, Ui.lpm(-1, -2, 0, Ui.dp(6), 0, 0));
            return;
        }
        List<String> l = Orion.lastLogs(11);
        for (String s : l) {
            TextView t = Ui.line(a, Typeface.MONOSPACE, 9.5f, s.contains("NUEVO") ? Ui.WARN : 0xFFAEB6D6, s);
            console.addView(t, Ui.lpm(-1, -2, 0, Ui.dp(2), 0, 0));
        }
    }

    @Override void event(String what, Object data) {
        if ("log".equals(what) && running && Orion.dev()) renderConsole();
        if ("modes".equals(what) && "dev".equals(data)) renderConsole();
    }
}
