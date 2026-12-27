package com.orioncodelabs.boot;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

/** Escritorio 2 - Red: Wi-Fi, trafico, latencia, equipos de la red local y servicios. */
final class DeskNet extends Desk {
    TextView ssid, rssi, kEnlace, kIp, kGw, kDns, kCerca, kBssid;
    LinearLayout pills, bars;
    TextView down, up, totals, rGw, rNet, rJit, rLoss;
    Spark traf, lat;
    LinearLayout devList;
    TextView devTitle, scanBtn, sInternet, sDns, sLink, sAdb, sMdns, sGw;
    long[] lastT; long lastTAt;
    int pings, lost; float lastPing = -1, jitter;

    DeskNet(LauncherActivity a) { super(a); }

    @Override View build() {
        LinearLayout root = Ui.columna(a);
        scanBtn = button("scan-search", "Escanear red", new View.OnClickListener() { public void onClick(View v) { Lan.scan(a); } });
        root.addView(header("Red", "Wi‑Fi, tráfico y equipos en tu red local", scanBtn), Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(14)));
        // fila 1
        LinearLayout r1 = Ui.row(a);
        r1.setGravity(Gravity.TOP);
        LinearLayout wc = Ui.card(a, "wifi", "Wi‑Fi");
        LinearLayout sr = Ui.row(a);
        ssid = Ui.line(a, Ui.medium, 19, Ui.TXT, "…");
        sr.addView(ssid, Ui.lp(0, -2, 1));
        bars = Ui.row(a);
        bars.setGravity(Gravity.BOTTOM);
        for (int i = 0; i < 4; i++) { View b = new View(a); b.setBackground(Ui.round(0x26FFFFFF, 2)); bars.addView(b, Ui.lpm(Ui.dp(5), Ui.dp(6 + i * 4), Ui.dp(2), 0, 0, 0)); }
        sr.addView(bars);
        wc.addView(sr, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, Ui.dp(2)));
        rssi = Ui.line(a, Ui.body, 11.5f, Ui.TXT3, "");
        wc.addView(rssi);
        pills = Ui.row(a);
        wc.addView(pills, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, Ui.dp(4)));
        kEnlace = Ui.kv(a, wc, "Enlace");
        kIp = Ui.kv(a, wc, "IP de la TV");
        kDns = Ui.kv(a, wc, "DNS");
        Ui.focusCard(wc, 1.02f);
        wcRef = wc;
        wc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.openSheet(nearbySheet(), 380); } });
        r1.addView(wc, Ui.lp(Ui.dp(290), -1));
        r1.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout tc = Ui.card(a, "arrow-down", "Tráfico");
        LinearLayout tr = Ui.row(a);
        down = Ui.line(a, Ui.light, 24, Ui.TXT, "—");
        up = Ui.line(a, Ui.light, 24, Ui.TXT2, "—");
        LinearLayout dcol = Ui.col(a); dcol.addView(Ui.line(a, Ui.body, 10.5f, 0xFF22D3EE, "↓ BAJADA")); dcol.addView(down);
        LinearLayout ucol = Ui.col(a); ucol.addView(Ui.line(a, Ui.body, 10.5f, Ui.accentText, "↑ SUBIDA")); ucol.addView(up);
        tr.addView(dcol, Ui.lp(0, -2, 1)); tr.addView(ucol, Ui.lp(0, -2, 1));
        tc.addView(tr, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, Ui.dp(8)));
        traf = new Spark(a, 60, 0xFF22D3EE, Ui.violet);
        tc.addView(traf, Ui.lp(-1, 0, 1));
        totals = Ui.line(a, Ui.body, 10.5f, Ui.TXT3, "");
        tc.addView(totals, Ui.lpm(-1, -2, 0, Ui.dp(6), 0, 0));
        Ui.focusCard(tc, 1.02f);
        tc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.toast("activity", "Tráfico total de la TV, medido cada 2 segundos"); } });
        r1.addView(tc, Ui.lp(0, -1, 1));
        r1.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout lc = Ui.card(a, "activity", "Latencia");
        rGw = Ui.kv(a, lc, "Router");
        rNet = Ui.kv(a, lc, "Internet (1.1.1.1)");
        rJit = Ui.kv(a, lc, "Variación");
        rLoss = Ui.kv(a, lc, "Pérdida");
        lat = new Spark(a, 40, Ui.blue, 0xFF34D399);
        lc.addView(lat, Ui.lpm(-1, 0, 0, Ui.dp(6), 0, 0));
        ((LinearLayout.LayoutParams) lat.getLayoutParams()).weight = 1;
        Ui.focusCard(lc, 1.02f);
        lc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pings = 0; lost = 0; jitter = 0; a.toast("activity", "Estadísticas de latencia reiniciadas"); } });
        r1.addView(lc, Ui.lp(Ui.dp(230), -1));
        root.addView(r1, Ui.lp(-1, Ui.dp(214)));
        // fila 2
        LinearLayout r2 = Ui.row(a);
        r2.setGravity(Gravity.TOP);
        LinearLayout dc = Ui.card(a, "network", "Equipos en tu red");
        devTitle = (TextView) ((LinearLayout) dc.getTag(R.id.card_header)).getChildAt(2);
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        devList = Ui.col(a);
        sv.addView(devList);
        dc.addView(sv, Ui.lpm(-1, 0, 0, Ui.dp(8), 0, 0));
        ((LinearLayout.LayoutParams) sv.getLayoutParams()).weight = 1;
        r2.addView(dc, Ui.lp(0, -1, 1));
        r2.addView(Ui.space(a, Ui.dp(12), 1));
        LinearLayout sc = Ui.card(a, "server", "Servicios");
        sInternet = dotText(a, sc, "Internet");
        sGw = dotText(a, sc, "Router " + Net.gateway);
        sDns = dotText(a, sc, "DNS privado");
        sLink = dotText(a, sc, "OrionLink :33333");
        sAdb = dotText(a, sc, "ADB inalámbrico");
        r2.addView(sc, Ui.lp(Ui.dp(280), -1));
        root.addView(r2, Ui.lpm(-1, 0, 0, Ui.dp(12), 0, 0));
        ((LinearLayout.LayoutParams) r2.getLayoutParams()).weight = 1;
        renderDevs();
        return root;
    }

    View wcRef;
    @Override View first() { return wcRef != null ? wcRef : scanBtn; }

    View nearbySheet() {
        android.widget.ScrollView sv = new android.widget.ScrollView(a);
        final LinearLayout b = Ui.col(a);
        sv.addView(b);
        b.addView(Ui.line(a, Ui.medium, 21, Ui.TXT, "Redes Wi‑Fi cercanas"));
        b.addView(Ui.line(a, Ui.body, 12, Ui.TXT3, "Canales ocupados alrededor de tu TV"), Ui.lpm(-2, -2, 0, Ui.dp(4), 0, Ui.dp(14)));
        try {
            android.net.wifi.WifiManager wm = (android.net.wifi.WifiManager) a.getApplicationContext().getSystemService(android.content.Context.WIFI_SERVICE);
            java.util.List<android.net.wifi.ScanResult> l = wm.getScanResults();
            java.util.Collections.sort(l, new java.util.Comparator<android.net.wifi.ScanResult>() { public int compare(android.net.wifi.ScanResult x, android.net.wifi.ScanResult y) { return y.level - x.level; } });
            if (l.isEmpty()) b.addView(Ui.line(a, Ui.body, 12, Ui.TXT3, "Sin datos todavía (el sistema escanea cada tanto)."));
            for (android.net.wifi.ScanResult r : l) {
                LinearLayout row = Ui.row(a);
                row.setPadding(Ui.dp(4), Ui.dp(7), Ui.dp(4), Ui.dp(7));
                row.setFocusable(true); Comp.sinRealce(row);
                row.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { v.setBackground(has ? Ui.round(0x24FFFFFF, 12) : null); } });
                LinearLayout t = Ui.col(a);
                String name = r.SSID == null || r.SSID.isEmpty() ? "(red oculta)" : r.SSID;
                t.addView(Ui.line(a, Ui.medium, 13, Ui.TXT, name));
                t.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, (r.frequency >= 4900 ? "5 GHz" : "2,4 GHz") + " · canal " + Net.channel(r.frequency) + " · " + r.level + " dBm"));
                row.addView(t, Ui.lp(0, -2, 1));
                int q = Math.max(0, Math.min(100, 2 * (r.level + 100)));
                row.addView(Ui.pill(a, q + " %", Ui.TXT, q > 60 ? 0x3334D399 : q > 35 ? 0x33FBBF24 : 0x33F87171));
                b.addView(row, Ui.lp(-1, -2));
            }
        } catch (Exception e) { b.addView(Ui.line(a, Ui.body, 12, Ui.TXT3, "El sistema no permitió leer las redes cercanas.")); }
        return sv;
    }

    @Override void start() {
        super.start();
        every(2000, new Runnable() { public void run() { traffic(); } });
        every(3000, new Runnable() { public void run() { pings(); } });
        every(6000, new Runnable() { public void run() { wifi(); } });
        every(15000, new Runnable() { public void run() { services(); } });
        if (System.currentTimeMillis() - Lan.lastScan > 3 * 60000) Lan.scan(a);
        h.postDelayed(new Runnable() { public void run() { if (running) { if (System.currentTimeMillis() - Lan.lastScan > 4 * 60000) Lan.scan(a); h.postDelayed(this, 60000); } } }, 60000);
    }

    void traffic() {
        long[] t = Net.traffic();
        long now = System.currentTimeMillis();
        if (lastT != null) {
            float dt = Math.max(0.5f, (now - lastTAt) / 1000f);
            float d = (t[0] - lastT[0]) / dt, u = (t[1] - lastT[1]) / dt;
            down.setText(Ui.rate(d)); up.setText(Ui.rate(u));
            traf.push(d, u);
        }
        totals.setText("Desde que se prendió: ↓ " + Ui.bytes(t[0]) + "  ·  ↑ " + Ui.bytes(t[1]));
        lastT = t; lastTAt = now;
    }

    void pings() {
        a.bgRun(new Runnable() { public void run() {
            final float g = Net.ping(Net.gateway), n = Net.ping("1.1.1.1");
            h.post(new Runnable() { public void run() {
                if (!running) return;
                pings++;
                if (n < 0) lost++;
                if (n >= 0 && lastPing >= 0) jitter = jitter * 0.7f + Math.abs(n - lastPing) * 0.3f;
                if (n >= 0) lastPing = n;
                rGw.setText(g < 0 ? "sin respuesta" : fmt(g));
                rNet.setText(n < 0 ? "sin respuesta" : fmt(n));
                rJit.setText(fmt(jitter));
                rLoss.setText(Math.round(100f * lost / Math.max(1, pings)) + " %");
                lat.push(Math.max(0, g), Math.max(0, n));
            }});
        }});
    }
    static String fmt(float ms) { return ms < 10 ? String.format(Locale.ROOT, "%.1f ms", ms).replace('.', ',') : Math.round(ms) + " ms"; }

    void wifi() {
        a.bgRun(new Runnable() { public void run() {
            final JSONObject w = Net.wifi(a);
            h.post(new Runnable() { public void run() {
                if (!running) return;
                String s = w.optString("ssid");
                ssid.setText(s.isEmpty() ? (w.optBoolean("conectado") ? w.optString("tipo", "Red") + " conectado" : "Sin conexión") : s);
                int lvl = w.optInt("nivel"), max = Math.max(1, w.optInt("nivel_max", 4));
                int on = Math.round(4f * lvl / max);
                for (int i = 0; i < 4; i++) bars.getChildAt(i).setBackground(Ui.round(i < on ? (on >= 3 ? Ui.OK : on == 2 ? Ui.WARN : Ui.BAD) : 0x26FFFFFF, 2));
                rssi.setText(w.has("rssi") ? w.optInt("rssi") + " dBm · señal " + w.optInt("calidad") + " %" + (s.isEmpty() ? " · nombre oculto por el sistema" : "") : "");
                pills.removeAllViews();
                for (String p : new String[]{w.optString("banda"), w.optInt("canal") > 0 ? "Canal " + w.optInt("canal") : "", w.optString("estandar")}) {
                    if (p.isEmpty()) continue;
                    pills.addView(Ui.pill(a, p, Ui.TXT, 0x1FFFFFFF), Ui.lpm(-2, -2, 0, 0, Ui.dp(6), 0));
                }
                int cerca = w.optInt("cercanas", -1);
                if (cerca > 0) pills.addView(Ui.pill(a, cerca + " redes cerca", Ui.TXT2, 0x14FFFFFF));
                kEnlace.setText(w.optInt("rx") > 0 ? "↓ " + w.optInt("rx") + " / ↑ " + w.optInt("tx") + " Mbps" : w.optInt("enlace") + " Mbps");
                kIp.setText(w.optString("ip") + "/" + w.optInt("prefijo"));
                String dn = w.optString("dns_nombre");
                kDns.setText(w.optBoolean("dns_privado") ? (dn.contains("adguard") ? "AdGuard (cifrado)" : dn.isEmpty() ? "Privado" : dn) : firstDns(w.optJSONArray("dns")));
                setDot(sDns, w.optBoolean("dns_privado") ? (dn.contains("adguard") ? "AdGuard ✓" : "Activo") : "Apagado", w.optBoolean("dns_privado") ? Ui.OK : Ui.WARN);
                setDot(sInternet, w.optBoolean("internet") ? "Conectado" : "Sin validar", w.optBoolean("internet") ? Ui.OK : Ui.BAD);
            }});
        }});
    }
    static String firstDns(JSONArray a) { return a == null || a.length() == 0 ? "—" : a.optString(0); }

    void services() {
        a.bgRun(new Runnable() { public void run() {
            final boolean adb = Net.port("127.0.0.1", 5555, 300);
            final float g = Net.ping(Net.gateway);
            h.post(new Runnable() { public void run() {
                if (!running) return;
                setDot(sAdb, adb ? "Puerto 5555 abierto" : "Cerrado", adb ? Ui.WARN : Ui.OK);
                setDot(sGw, g >= 0 ? "Responde" : "No responde", g >= 0 ? Ui.OK : Ui.BAD);
                int n = LinkServer.authedCount();
                setDot(sLink, LinkServer.instance != null ? (n > 0 ? n + " celular" + (n > 1 ? "es" : "") : "Esperando celular") : "Apagado", LinkServer.instance != null ? Ui.OK : Ui.BAD);
            }});
        }});
    }

    void renderDevs() {
        int had = -1;
        for (int i = 0; i < devList.getChildCount(); i++) if (devList.getChildAt(i).hasFocus() || devList.getChildAt(i).isFocused()) had = i;
        renderDevs0();
        if (had >= 0 && devList.getChildCount() > 0) devList.getChildAt(Math.min(had, devList.getChildCount() - 1)).requestFocus();
    }

    void renderDevs0() {
        devList.removeAllViews();
        List<Lan.Dev> l = Lan.list();
        devTitle.setText(("Equipos en tu red · " + (Lan.scanning ? "buscando…" : Lan.online() + " en línea")).toUpperCase(new Locale("es")));
        if (scanBtn != null) scanBtn.setText(Lan.scanning ? "  Buscando…" : "  Escanear red");
        if (l.isEmpty()) {
            devList.addView(Ui.line(a, Ui.body, 12, Ui.TXT3, Lan.scanning ? "Buscando equipos (barrido, mDNS, UPnP y NetBIOS)…" : "Tocá Escanear red"), Ui.lpm(-2, -2, 0, Ui.dp(8), 0, 0));
            return;
        }
        for (Lan.Dev d : l) {
            LinearLayout r = Ui.row(a);
            r.setPadding(Ui.dp(8), Ui.dp(7), Ui.dp(10), Ui.dp(7));
            r.setFocusable(true); Comp.sinRealce(r);
            r.setClickable(true);
            final Lan.Dev dev = d;
            r.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.openSheet(new DeviceSheet(a, dev).build(), 380); } });
            r.addView(Ui.space(a, 0, 0));
            r.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { v.setBackground(has ? Ui.round(0x24FFFFFF, 12) : null); } });
            r.addView(Ui.iconView(a, Lan.icon(d.kind), d.online ? Ui.TXT : Ui.TXT3), Ui.lp(Ui.dp(18), Ui.dp(18)));
            LinearLayout t = Ui.col(a);
            t.setPadding(Ui.dp(12), 0, 0, 0);
            t.addView(Ui.line(a, Ui.medium, 13, d.online ? Ui.TXT : Ui.TXT3, d.name.isEmpty() ? d.ip : d.name));
            String sub = d.ip + " · " + Lan.kindName(d.kind) + (d.detail.isEmpty() ? "" : " · " + d.detail);
            t.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, sub), Ui.lpm(-2, -2, 0, Ui.dp(2), 0, 0));
            r.addView(t, Ui.lp(0, -2, 1));
            if (d.isNew) r.addView(Ui.pill(a, "NUEVO", 0xFF0B0D18, Ui.WARN), Ui.lpm(-2, -2, 0, 0, Ui.dp(8), 0));
            View dot = new View(a);
            dot.setBackground(Ui.round(d.online ? Ui.OK : 0x40FFFFFF, 4));
            r.addView(dot, Ui.lp(Ui.dp(8), Ui.dp(8)));
            r.addView(Ui.iconView(a, "chevron-right", Ui.TXT3), Ui.lpm(Ui.dp(14), Ui.dp(14), Ui.dp(8), 0, 0, 0));
            devList.addView(r, Ui.lp(-1, -2));
        }
    }

    @Override void event(String what, Object data) {
        if ("lan".equals(what) || "lan_start".equals(what)) renderDevs();
    }
}
