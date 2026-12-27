package com.orioncodelabs.boot;

import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Escritorio 6 - Orion: la esfera a pantalla completa en Full HD. No se escribe aca: se le habla o se le escribe desde el celular. */
final class DeskOrion extends Desk {
    static volatile boolean visible;
    static final String[] VOCES = {"Algieba", "Charon", "Orus", "Alnilam", "Iapetus"};
    static final String[] IDEAS = {"Abrí YouTube y poné De Música Ligera", "¿Va a llover mañana?", "Creá un fondo de aurora boreal", "Buscá una de ciencia ficción en CineReel", "Poné un pulpito abajo a la derecha", "Leeme las noticias", "Avisame en 20 minutos de la pizza", "Bajá el brillo y activá el modo cine"};
    Consola.Cupo cupo; Consola.Panel panel; TextView estado, sub, yo, el, idea, bVoz, bTono; LinearLayout bs, sub2; View primero; int k;

    DeskOrion(LauncherActivity a) { super(a); }

    @Override View build() {
        FrameLayout r = new FrameLayout(a); r.setClipChildren(false); panel = new Consola.Panel(a); r.addView(panel, Ui.flp(-1, -1, Gravity.CENTER));
        LinearLayout t = Ui.col(a); t.addView(Ui.line(a, Ui.medium, 26, Ui.TXT, "Orión")); LinearLayout e = Ui.row(a); e.setGravity(Gravity.CENTER_VERTICAL); estado = Ui.line(a, Ui.semi, 10.5f, Ui.accentText, "EN LÍNEA"); estado.setLetterSpacing(.28f); e.addView(estado); t.addView(e, Ui.lpm(-2, -2, 0, Ui.dp(5), 0, 0));
        sub = Ui.line(a, Ui.body, 11.5f, Ui.TXT3, ""); t.addView(sub, Ui.lpm(-2, -2, 0, Ui.dp(5), 0, 0)); cupo = new Consola.Cupo(a); t.addView(cupo, Ui.lpm(Ui.dp(210), Ui.dp(46), 0, Ui.dp(10), 0, 0)); r.addView(t, Ui.flp(-2, -2, Gravity.TOP | Gravity.START));
        // lo ultimo que se dijo, como subtitulos de pelicula
        sub2 = Ui.col(a); sub2.setGravity(Gravity.CENTER_HORIZONTAL); GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xCC03050D, 0x8803050D, 0x0003050D}); sub2.setBackground(g); sub2.setPadding(Ui.dp(40), Ui.dp(44), Ui.dp(40), Ui.dp(64));
        yo = Ui.text(a, Ui.body, 13, Ui.TXT2); yo.setGravity(Gravity.CENTER); yo.setMaxLines(1); yo.setEllipsize(android.text.TextUtils.TruncateAt.END); sub2.addView(yo, Ui.lp(Ui.dp(640), -2));
        el = Ui.text(a, Ui.medium, 19, Ui.TXT); el.setGravity(Gravity.CENTER); el.setMaxLines(4); el.setEllipsize(android.text.TextUtils.TruncateAt.END); el.setLineSpacing(0, 1.12f); el.setShadowLayer(14, 0, 1, 0xB0000000); sub2.addView(el, Ui.lpm(Ui.dp(700), -2, 0, Ui.dp(6), 0, 0));
        panel.caja = sub2; panel.t1 = yo; panel.t2 = el; FrameLayout.LayoutParams sl = Ui.flp(-1, -2, Gravity.BOTTOM); sl.leftMargin = -Ui.dp(100); sl.rightMargin = -Ui.dp(30); sl.bottomMargin = -Ui.dp(22); r.addView(sub2, sl);
        idea = Ui.line(a, Ui.body, 12, Ui.TXT3, ""); idea.setEllipsize(android.text.TextUtils.TruncateAt.END); FrameLayout.LayoutParams dl = Ui.flp(Ui.dp(430), -2, Gravity.BOTTOM | Gravity.START); dl.bottomMargin = Ui.dp(8); r.addView(idea, dl);
        bs = Ui.row(a); LinearLayout.LayoutParams sp;
        View c = button("key-round", "Llaves", new View.OnClickListener() { public void onClick(View v) { a.openSheet(new ClavesSheet(a).build(), 420); } }); primero = c; bs.addView(c); bs.addView(Ui.space(a, Ui.dp(8), 1));
        bVoz = button("volume-2", "Voz", new View.OnClickListener() { public void onClick(View v) { Orion.setFlag("voz", !Orion.flag("voz", true)); if (!Orion.flag("voz", true)) Voz.callar(); textos(); } }); bs.addView(bVoz); bs.addView(Ui.space(a, Ui.dp(8), 1));
        bTono = button("palette", "Tono", new View.OnClickListener() { public void onClick(View v) { tono(); } }); bs.addView(bTono); bs.addView(Ui.space(a, Ui.dp(8), 1));
        bs.addView(button("trash-2", "Limpiar", new View.OnClickListener() { public void onClick(View v) { Cerebro.olvidar(); Capa.borrar(null); pintar(); } })); r.addView(bs, Ui.flp(-2, -2, Gravity.BOTTOM | Gravity.END));
        textos(); pintar(); return r;
    }
    /** pasa a la siguiente voz y la hace escuchar */
    private void tono() { String v = Voz.voz(); int i = 0; for (int j = 0; j < VOCES.length; j++) if (VOCES[j].equals(v)) i = j; Orion.prefs.edit().putString("ia_voz", VOCES[(i + 1) % VOCES.length]).apply(); textos(); h.removeCallbacks(muestra); h.postDelayed(muestra, 900); }
    private final Runnable muestra = new Runnable() { public void run() { if (com.orioncodelabs.ia.Ia.VOZ_ORION.equals(Voz.voz())) Voz.frase("voz_nueva"); else Voz.decir("Así suena mi voz ahora, señor."); } };
    /** sin tocar el control unos segundos, los botones se van y queda la esfera sola */
    private final Runnable limpio = new Runnable() { public void run() { if (a.sheet != null) { h.postDelayed(this, 4000); return; } bs.animate().alpha(0f).translationY(Ui.dp(10)).setDuration(700).start(); idea.animate().cancel(); idea.setAlpha(0f); solo = true; } };
    private boolean solo;
    private boolean traga;
    @Override boolean toque(android.view.KeyEvent e) {
        int k = e.getKeyCode(); boolean cruz = k >= 19 && k <= 23 || k == 66; boolean estaba = solo; if (e.getAction() == 0) interactua(); // con los botones escondidos la primera tecla solo los muestra
        if (cruz && estaba) { traga = true; return true; } if (traga && cruz) { if (e.getAction() == 1) traga = false; return true; } return false;
    }
    private void interactua() { h.removeCallbacks(limpio); h.postDelayed(limpio, 9000); if (solo) { solo = false; bs.animate().alpha(1f).translationY(0).setDuration(220).start(); idea.setAlpha(1f); } }
    void textos() { bVoz.setText(Orion.flag("voz", true) ? "  Voz: sí" : "  Voz: no"); bTono.setText("  " + (com.orioncodelabs.ia.Ia.VOZ_ORION.equals(Voz.voz()) ? "Orión" : Voz.voz())); }

    void pintar() {
        if (el == null) return; String u = "", o = ""; List<JSONObject> l; synchronized (Cerebro.historial) { l = new ArrayList<>(Cerebro.historial); }
        for (JSONObject x : l) if ("yo".equals(x.optString("de"))) { u = x.optString("texto"); o = ""; } else o = x.optString("texto");
        yo.setText(u.isEmpty() ? "" : "“" + u + "”"); el.setText(o.isEmpty() ? u.isEmpty() ? "Lo escucho, señor." : "" : Voz.limpio(o));
    }
    void estado() {
        String e = Cerebro.estado; if (Voz.hablando && !"escuchando".equals(e)) e = "hablando"; if (a.orbe != null) a.orbe.estado(e); panel.estado(e);
        boolean esc = "escuchando".equals(e), pen = "pensando".equals(e), hab = "hablando".equals(e);
        estado.setText(esc ? "ESCUCHANDO" : pen ? "PENSANDO" : hab ? "HABLANDO" : "EN LÍNEA"); estado.setTextColor(esc ? 0xFF7CF5EC : pen ? 0xFFD7A9FF : hab ? 0xFFFFCE94 : Ui.accentText);
        if (esc) { yo.setText(""); el.setText("Lo escucho…"); } else if (pen && !Cerebro.texto.isEmpty()) el.setText(Cerebro.texto); else if (!pen) pintar();
        int n = Cerebro.ia.orden().size(); boolean piensa = Cerebro.ia.lista(); sub.setText(n == 0 ? "Falta cargar una llave: entrá en Llaves o usá la app del celular" : !piensa ? "Puede hablar, pero le falta una llave para pensar" : n == 1 ? "Un nodo en línea" : n == 2 ? "Dos nodos en línea" : "Tres nodos en línea");
        cupo.poner(Cerebro.ia.temperaturaTotal()); cupo.setVisibility(piensa ? View.VISIBLE : View.GONE);
    }

    @Override View first() { return primero; }
    @Override void start() {
        super.start(); visible = true; Capa.quitarGlobo(); a.esfera(true); panel.correr(true); estado(); every(20000, new Runnable() { public void run() { cupo.poner(Cerebro.ia.temperaturaTotal()); } }); pintar(); textos(); interactua();
        every(7000, new Runnable() { public void run() { if (solo) return; final String s = "Decile: “" + IDEAS[k++ % IDEAS.length] + "”"; idea.animate().alpha(0f).setDuration(300).withEndAction(new Runnable() { public void run() { idea.setText(s); if (!solo) idea.animate().alpha(1f).setDuration(400).start(); } }).start(); } });
    }
    @Override void stop() { super.stop(); visible = false; panel.correr(false); a.esfera(false); }
    @Override void event(String what, Object data) { if ("ia".equals(what) || "ia_habla".equals(what) || "ia_claves".equals(what)) estado(); else if ("ia_hist".equals(what)) pintar(); else if ("modes".equals(what)) textos(); }
}
