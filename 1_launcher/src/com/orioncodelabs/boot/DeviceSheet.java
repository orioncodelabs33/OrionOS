package com.orioncodelabs.boot;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Panel de detalle de un equipo de la red: datos, ping y puertos abiertos. */
final class DeviceSheet {
    static final int[] PORTS = {21, 22, 23, 53, 80, 139, 443, 445, 554, 1883, 3389, 5000, 5555, 8000, 8008, 8009, 8080, 8443, 8554, 9100, 34567, 37777, 62078};
    static String portName(int p) {
        switch (p) {
            case 21: return "FTP"; case 22: return "SSH"; case 23: return "Telnet"; case 53: return "DNS"; case 80: return "Web"; case 139: case 445: return "Archivos Windows";
            case 443: return "Web segura"; case 554: case 8554: return "Video RTSP (cámara)"; case 1883: return "MQTT (domótica)"; case 3389: return "Escritorio remoto";
            case 5000: return "UPnP / NAS"; case 5555: return "ADB Android"; case 8000: return "Hikvision"; case 8008: case 8009: return "Chromecast"; case 8080: case 8443: return "Web alternativa";
            case 9100: return "Impresora"; case 34567: return "DVR XMeye"; case 37777: return "Dahua"; case 62078: return "iPhone / iPad";
        }
        return "";
    }
    final LauncherActivity a;
    final Lan.Dev d;
    TextView pingT, portsT;

    DeviceSheet(LauncherActivity a, Lan.Dev d) { this.a = a; this.d = d; }

    View build() {
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout b = Ui.col(a);
        sv.addView(b);
        LinearLayout hd = Ui.row(a);
        hd.addView(Ui.iconView(a, Lan.icon(d.kind), Ui.TXT), Ui.lp(Ui.dp(26), Ui.dp(26)));
        LinearLayout t = Ui.col(a);
        t.setPadding(Ui.dp(12), 0, 0, 0);
        t.addView(Ui.line(a, Ui.medium, 20, Ui.TXT, d.name.isEmpty() ? d.ip : d.name));
        t.addView(Ui.line(a, Ui.body, 12, Ui.TXT3, Lan.kindName(d.kind) + (d.online ? " · en línea" : " · desconectado")));
        hd.addView(t, Ui.lp(0, -2, 1));
        b.addView(hd, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(14)));
        LinearLayout info = box();
        SimpleDateFormat f = new SimpleDateFormat("d/M HH:mm", Locale.ROOT);
        Ui.kv(a, info, "Dirección IP").setText(d.ip);
        Ui.kv(a, info, "Tipo").setText(Lan.kindName(d.kind));
        Ui.kv(a, info, "Servicios").setText(d.svcs.isEmpty() ? "—" : android.text.TextUtils.join(", ", d.svcs));
        if (!d.detail.isEmpty()) Ui.kv(a, info, "Equipo").setText(d.detail);
        Ui.kv(a, info, "Visto primero").setText(d.first > 0 ? f.format(new Date(d.first)) : "—");
        Ui.kv(a, info, "Última vez").setText(d.last > 0 ? f.format(new Date(d.last)) : "—");
        b.addView(info, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(10)));
        LinearLayout pb = box();
        pingT = Ui.line(a, Ui.body, 12, Ui.TXT2, "OK en el botón para medir");
        pb.addView(Ui.line(a, Ui.semi, 10, Ui.TXT3, "CONEXIÓN"));
        pb.addView(pingT, Ui.lpm(-2, -2, 0, Ui.dp(6), 0, 0));
        b.addView(pb, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(8)));
        b.addView(btn("activity", "Probar conexión (5 pings)", new View.OnClickListener() { public void onClick(View v) { ping(); } }), Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(10)));
        LinearLayout po = box();
        portsT = Ui.text(a, Ui.body, 12, Ui.TXT2);
        portsT.setText("Revisa qué servicios ofrece el equipo (web, archivos, impresora, etc.).");
        po.addView(Ui.line(a, Ui.semi, 10, Ui.TXT3, "PUERTOS Y SERVICIOS"));
        po.addView(portsT, Ui.lpm(-1, -2, 0, Ui.dp(6), 0, 0));
        b.addView(po, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(8)));
        b.addView(btn("scan-search", "Escanear puertos", new View.OnClickListener() { public void onClick(View v) { ports(); } }), Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(10)));
        if (d.isNew) b.addView(btn("shield-check", "Marcar como conocido", new View.OnClickListener() { public void onClick(View v) { d.isNew = false; a.toast("shield-check", "Marcado como conocido"); Orion.emit("lan", null); } }), Ui.lp(-1, -2));
        return sv;
    }

    LinearLayout box() { LinearLayout l = Ui.col(a); l.setBackground(Ui.round(0x12FFFFFF, 16, 0x1AFFFFFF)); l.setPadding(Ui.dp(14), Ui.dp(10), Ui.dp(14), Ui.dp(10)); return l; }

    View btn(String icon, String text, View.OnClickListener l) {
        LinearLayout r = Ui.row(a);
        r.setBackground(Ui.round(0x1AFFFFFF, 14, 0x22FFFFFF));
        r.setPadding(Ui.dp(14), Ui.dp(10), Ui.dp(14), Ui.dp(10));
        r.addView(Ui.iconView(a, icon, Ui.TXT), Ui.lp(Ui.dp(15), Ui.dp(15)));
        r.addView(Ui.line(a, Ui.medium, 13, Ui.TXT, "  " + text));
        r.setFocusable(true); Comp.sinRealce(r);
        r.setClickable(true);
        r.setOnClickListener(l);
        r.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View x, boolean has) {
            x.setForeground(has ? Ui.round(0x00000000, 14, 0) : null);
            if (has) ((android.graphics.drawable.GradientDrawable) x.getForeground()).setStroke(Ui.dp(2), 0xFFFFFFFF);
        }});
        return r;
    }

    void ping() {
        pingT.setText("Midiendo…");
        a.bgRun(new Runnable() { public void run() {
            float sum = 0, best = 9999, worst = 0; int ok = 0;
            for (int i = 0; i < 5; i++) { float p = Net.ping(d.ip); if (p >= 0) { ok++; sum += p; best = Math.min(best, p); worst = Math.max(worst, p); } }
            final String r = ok == 0 ? "No responde al ping (puede estar dormido o bloquearlo)"
                    : String.format(Locale.ROOT, "Promedio %.1f ms · mín %.1f · máx %.1f · %d/5 respuestas", sum / ok, best, worst, ok).replace('.', ',');
            a.h.post(new Runnable() { public void run() { pingT.setText(r); } });
        }});
    }

    void ports() {
        portsT.setText("Escaneando " + PORTS.length + " puertos…");
        a.bgRun(new Runnable() { public void run() {
            final StringBuilder sb = new StringBuilder();
            for (int p : PORTS) {
                try (Socket s = new Socket()) { s.connect(new InetSocketAddress(d.ip, p), 350); sb.append("•  ").append(p).append("  ").append(portName(p)).append('\n'); }
                catch (Exception ignored) { }
            }
            a.h.post(new Runnable() { public void run() {
                portsT.setText(sb.length() == 0 ? "Ningún puerto común abierto (equipo protegido o dormido)." : sb.toString().trim());
            }});
        }});
    }
}
