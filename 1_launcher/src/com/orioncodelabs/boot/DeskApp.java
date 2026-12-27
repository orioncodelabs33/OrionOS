package com.orioncodelabs.boot;

import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Escritorio 5 - App móvil: el código para conectar el celular (siempre con la dirección de esta TV), el juego y lo demás que creamos. */
final class DeskApp extends Desk {
    private ImageView qr; private TextView urlT, estado, sinRed; private View first; private String url = "";
    /** la página oficial del control: el mismo archivo que da la TV, para bajarlo por internet */
    static final String WEB = "https://orioncodelabs33.github.io/OrionOS/remote/";

    DeskApp(LauncherActivity a) { super(a); }

    @Override View build() {
        LinearLayout root = Ui.columna(a);
        root.addView(header("App móvil", "Escaneá cualquiera de los dos códigos y bajás el control, OriónOS Remote. Al abrirlo, encuentra la TV solo", null), Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(14)));
        LinearLayout body = Ui.row(a); body.setGravity(Gravity.TOP);
        // ---- las dos formas de bajar el control: por el Wi-Fi de casa, o por internet
        FrameLayout caja = new FrameLayout(a); caja.setBackground(Ui.round(0xFFFFFFFF, 16)); qr = new ImageView(a); caja.addView(qr, Ui.flp(Ui.dp(130), Ui.dp(130), Gravity.CENTER));
        sinRed = Ui.text(a, Ui.medium, 12, 0xFF3A4260); sinRed.setGravity(Gravity.CENTER); sinRed.setText("Conectá la TV al Wi‑Fi y el código aparece solo"); sinRed.setPadding(Ui.dp(12), 0, Ui.dp(12), 0); caja.addView(sinRed, Ui.flp(-1, -1, Gravity.CENTER));
        urlT = Ui.line(a, Ui.semi, 12, Ui.accentText, ""); estado = Ui.line(a, Ui.body, 11, Ui.TXT3, "");
        LinearLayout qc = via("house-wifi", "Por tu Wi‑Fi", caja, urlT, estado); qc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (url.isEmpty()) a.toast("wifi", "Primero conectá la TV al Wi‑Fi"); else grande("Por tu Wi‑Fi", url, "Escaneá con la cámara del celular. Tiene que estar en el mismo Wi‑Fi que la TV.", 0); } });
        FrameLayout caj2 = new FrameLayout(a); caj2.setBackground(Ui.round(0xFFFFFFFF, 16)); ImageView qw = new ImageView(a); try { qw.setImageBitmap(Qr.bitmap(WEB, Ui.dp(130), 0xFF0B0D18, 0xFFFFFFFF)); } catch (Exception e) { Orion.log("QR: " + e.getMessage()); } caj2.addView(qw, Ui.flp(Ui.dp(130), Ui.dp(130), Gravity.CENTER));
        LinearLayout qi = via("globe", "Desde la web", caj2, Ui.line(a, Ui.semi, 12, Ui.accentText, "orioncodelabs33.github.io"), Ui.line(a, Ui.body, 11, Ui.TXT3, "/OrionOS/remote, por internet")); qi.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { grande("Desde la web", WEB, "Es la misma app, bajada por internet. Después conectá el celular al mismo Wi‑Fi que la TV.", 0); } });
        first = qc; body.addView(qc, Ui.lp(0, Ui.dp(236), 1f)); body.addView(Ui.space(a, Ui.dp(12), 1)); body.addView(qi, Ui.lp(0, Ui.dp(236), 1f)); body.addView(Ui.space(a, Ui.dp(12), 1));
        // ---- el juego; si no esta instalado, para que sirve la app
        final Item arc = Item.app(a, "com.orioncodelabs.arcanum"); body.addView(arc != null ? juego(arc) : usos(), Ui.lp(0, Ui.dp(236), 1.16f)); root.addView(body, Ui.lp(-1, -2));
        // ---- lo demas
        root.addView(Ui.line(a, Ui.medium, 15, Ui.TXT, "También creamos"), Ui.lpm(-2, -2, Ui.dp(2), Ui.dp(16), 0, Ui.dp(10)));
        LinearLayout f = Ui.row(a); f.setGravity(Gravity.TOP);
        f.addView(marca(R.drawable.logo_orion33, "OrionCodeLabs33", "La empresa de software que está detrás de OrionOS, Orión y ARCANUM: apps, sistemas y experiencias con inteligencia artificial.", "orioncodelabs33.com"), Ui.lp(0, Ui.dp(130), 1)); f.addView(Ui.space(a, Ui.dp(12), 1));
        f.addView(marca(R.drawable.logo_cv33, "CvStudio33", "Estudio online que arma y mejora tu currículum para que pase los filtros y lo lea una persona. También cartas, LinkedIn y práctica de entrevistas.", "cvstudio33.com.ar"), Ui.lp(0, Ui.dp(130), 1));
        root.addView(f, Ui.lp(-1, -2)); refresh(); return root;
    }

    /** una de las dos formas de bajar el control: el código, y abajo la dirección */
    private LinearLayout via(String icono, String titulo, View codigo, TextView link, TextView pie) {
        LinearLayout c = Ui.card(a, icono, titulo); c.setGravity(Gravity.CENTER_HORIZONTAL); c.addView(codigo, Ui.lpm(Ui.dp(143), Ui.dp(143), 0, Ui.dp(8), 0, Ui.dp(6))); link.setGravity(Gravity.CENTER); pie.setGravity(Gravity.CENTER); c.addView(link, Ui.lp(-2, -2)); c.addView(pie, Ui.lpm(-2, -2, 0, Ui.dp(2), 0, 0)); Ui.focusCard(c, 1.02f); return c;
    }
    private View juego(final Item arc) {
        LinearLayout c = Ui.card(a, "gamepad-2", "Juego"); LinearLayout f = Ui.row(a); f.setGravity(Gravity.CENTER_VERTICAL); ImageView im = new ImageView(a); im.setImageDrawable(arc.icon); im.setScaleType(ImageView.ScaleType.FIT_CENTER); f.addView(im, Ui.lp(Ui.dp(76), Ui.dp(76)));
        LinearLayout t = Ui.col(a); t.setPadding(Ui.dp(14), 0, 0, 0); t.addView(Ui.line(a, Ui.medium, 20, Ui.TXT, "ARCANUM")); TextView d = Ui.text(a, Ui.body, 12, Ui.TXT2); d.setText("33 magos, un solo ganador"); t.addView(d, Ui.lpm(-1, -2, 0, Ui.dp(3), 0, 0)); f.addView(t, Ui.lp(0, -2, 1)); c.addView(f, Ui.lpm(-1, -2, 0, Ui.dp(12), 0, 0));
        TextView q = Ui.text(a, Ui.body, 12, Ui.TXT3); q.setText("Historia, torneo y uno contra uno. El celular es el mando: abrí la app y entrá en Juegos."); c.addView(q, Ui.lpm(-1, -2, 0, Ui.dp(12), 0, 0)); c.addView(Ui.space(a, 1, 0), Ui.lp(1, 0, 1));
        TextView b = Ui.line(a, Ui.semi, 12.5f, 0xFF0B0D18, "Jugar"); b.setGravity(Gravity.CENTER); b.setBackground(Ui.round(0xFFC7D7FF, 18)); b.setPadding(Ui.dp(22), Ui.dp(8), Ui.dp(22), Ui.dp(8)); c.addView(b, Ui.lp(-2, -2));
        Ui.focusCard(c, 1.02f); c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.launch(arc); } }); return c;
    }
    private View usos() {
        LinearLayout c = Ui.card(a, "sparkles", "Qué podés hacer"); String[][] l = {{"gamepad-2", "Usar el celular como control y como puntero"}, {"mic", "Hablarle a Orión y pedirle lo que quieras"}, {"keyboard", "Escribir en la TV con el teclado del celular"}, {"sticky-note", "Mandar notas y recordatorios a la pantalla"}};
        for (int i = 0; i < l.length; i++) { LinearLayout r = Ui.row(a); r.setGravity(Gravity.CENTER_VERTICAL); r.addView(Ui.iconView(a, l[i][0], Ui.accentText), Ui.lp(Ui.dp(16), Ui.dp(16))); TextView x = Ui.text(a, Ui.body, 12.5f, Ui.TXT2); x.setText(l[i][1]); x.setPadding(Ui.dp(12), 0, 0, 0); r.addView(x, Ui.lp(0, -2, 1)); c.addView(r, Ui.lpm(-1, -2, 0, Ui.dp(i == 0 ? 14 : 13), 0, 0)); }
        Ui.focusCard(c, 1.02f); return c;
    }
    private View marca(final int logo, final String nombre, final String que, final String sitio) {
        LinearLayout c = Ui.card(a, null, null); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(Gravity.CENTER_VERTICAL); ImageView im = new ImageView(a); im.setImageResource(logo); im.setScaleType(ImageView.ScaleType.FIT_CENTER); c.addView(im, Ui.lp(Ui.dp(66), Ui.dp(66)));
        LinearLayout t = Ui.col(a); t.setPadding(Ui.dp(14), 0, Ui.dp(12), 0); t.addView(Ui.line(a, Ui.medium, 16, Ui.TXT, nombre)); TextView d = Ui.text(a, Ui.body, 11, Ui.TXT2); d.setText(que); d.setMaxLines(4); d.setLineSpacing(0, 1.05f); t.addView(d, Ui.lpm(-1, -2, 0, Ui.dp(3), 0, 0)); t.addView(Ui.line(a, Ui.semi, 11.5f, Ui.accentText, sitio), Ui.lpm(-2, -2, 0, Ui.dp(5), 0, 0)); c.addView(t, Ui.lp(0, -2, 1));
        FrameLayout q = new FrameLayout(a); q.setBackground(Ui.round(0xFFFFFFFF, 12)); ImageView z = new ImageView(a); try { z.setImageBitmap(Qr.bitmap("https://" + sitio, Ui.dp(82), 0xFF0B0D18, 0xFFFFFFFF)); } catch (Exception e) { Orion.log("QR: " + e.getMessage()); } q.addView(z, Ui.flp(Ui.dp(82), Ui.dp(82), Gravity.CENTER)); c.addView(q, Ui.lp(Ui.dp(94), Ui.dp(94)));
        Ui.focusCard(c, 1.02f); c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { grande(nombre, "https://" + sitio, que, logo); } }); return c;
    }
    /** el codigo bien grande, para escanearlo desde el sillon */
    private void grande(String titulo, String link, String texto, int logo) {
        LinearLayout b = Ui.col(a); b.setGravity(Gravity.CENTER_HORIZONTAL); b.setFocusable(true); Comp.sinRealce(b); b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.closeSheet(); } });
        if (logo != 0) { ImageView im = new ImageView(a); im.setImageResource(logo); b.addView(im, Ui.lpm(Ui.dp(72), Ui.dp(72), 0, Ui.dp(8), 0, Ui.dp(12))); } b.addView(Ui.line(a, Ui.medium, 22, Ui.TXT, titulo), Ui.lp(-2, -2));
        FrameLayout q = new FrameLayout(a); q.setBackground(Ui.round(0xFFFFFFFF, 22)); ImageView z = new ImageView(a); try { z.setImageBitmap(Qr.bitmap(link, Ui.dp(232), 0xFF0B0D18, 0xFFFFFFFF)); } catch (Exception ignored) { } q.addView(z, Ui.flp(Ui.dp(232), Ui.dp(232), Gravity.CENTER)); b.addView(q, Ui.lpm(Ui.dp(260), Ui.dp(260), 0, Ui.dp(16), 0, Ui.dp(14)));
        b.addView(Ui.line(a, Ui.semi, 14, Ui.accentText, link.replace("https://", "")), Ui.lp(-2, -2)); TextView d = Ui.text(a, Ui.body, 12, Ui.TXT2); d.setGravity(Gravity.CENTER); d.setText(texto); b.addView(d, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, 0)); a.openSheet(b, 380);
    }
    @Override View first() { return first; }
    @Override void start() { super.start(); every(5000, new Runnable() { public void run() { red(); } }); }
    /** la direccion puede cambiar (otra casa, otro router): se vuelve a mirar y el codigo se rehace solo */
    private void red() { a.bgRun(new Runnable() { public void run() { Net.wifi(a); h.post(new Runnable() { public void run() { if (running) refresh(); } }); } }); }
    void refresh() {
        String u = Net.ip.isEmpty() ? "" : "http://" + Net.ip + ":" + LinkServer.PORT; if (!u.equals(url) || urlT.length() == 0) { url = u; urlT.setText(u.isEmpty() ? "Sin conexión" : u); sinRed.setVisibility(u.isEmpty() ? View.VISIBLE : View.GONE); try { qr.setImageBitmap(u.isEmpty() ? null : Qr.bitmap(u, Ui.dp(130), 0xFF0B0D18, 0xFFFFFFFF)); } catch (Exception e) { Orion.log("QR: " + e.getMessage()); } }
        int c = LinkServer.authedCount(); estado.setText(u.isEmpty() ? "Cuando haya Wi‑Fi, el código aparece acá" : LinkServer.instance == null ? "Conexión con el celular apagada" : c > 0 ? c + " celular" + (c > 1 ? "es conectados" : " conectado") : "Esperando que se conecte un celular…");
    }
}
