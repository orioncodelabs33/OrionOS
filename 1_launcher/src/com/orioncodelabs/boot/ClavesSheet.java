package com.orioncodelabs.boot;

import android.graphics.Bitmap;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

/** Las llaves de Orion IA: hasta tres, de cualquier servicio. Se pega la llave y Orion se da cuenta de quien es. Siempre se muestran tapadas. */
final class ClavesSheet implements Orion.Listener {
    final LauncherActivity a; LinearLayout list; private int editando = -1, avisoDe = -1; private String aviso = "", dudosa = ""; private JSONArray elegir;
    private static final String[] IDEA = {"Recomendada: Google AI Studio. Es gratis y sirve para pensar, escuchar, ver y hablar  ·  aistudio.google.com/apikey", "Recomendada: Groq. Es gratis y es la más rápida  ·  console.groq.com/keys", "La que quieras: ElevenLabs para la voz propia, OpenAI, Claude, OpenRouter, Mistral, DeepSeek, Grok…"};
    ClavesSheet(LauncherActivity a) { this.a = a; }

    View build() {
        ScrollView sv = new ScrollView(a); sv.setVerticalScrollBarEnabled(false); sv.setTag(this); sv.setClipToPadding(false);
        LinearLayout b = Ui.col(a); sv.addView(b);
        b.addView(Ui.line(a, Ui.medium, 22, Ui.TXT, "Llaves de Orión IA"));
        TextView s = Ui.text(a, Ui.body, 12, Ui.TXT3); s.setText("Cargá hasta tres, de cualquier servicio: Orión reconoce sola de quién es cada una. Si un nodo se calienta, sigue con el otro. Quedan guardadas solo en esta TV."); b.addView(s, Ui.lpm(-1, -2, 0, Ui.dp(4), 0, Ui.dp(14)));
        list = Ui.col(a); b.addView(list);
        LinearLayout q = Ui.row(a); q.setBackground(Ui.round(0x0FFFFFFF, 18)); q.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12));
        q.addView(Ui.iconView(a, "smartphone", Ui.accentText), Ui.lp(Ui.dp(18), Ui.dp(18)));
        TextView t = Ui.text(a, Ui.body, 11.5f, Ui.TXT2); t.setPadding(Ui.dp(12), 0, 0, 0); t.setText("Más fácil desde el celular: Orión › Llaves, pegás la llave y se copia sola a la TV."); q.addView(t, Ui.lp(0, -2, 1)); b.addView(q, Ui.lpm(-1, -2, 0, Ui.dp(4), 0, Ui.dp(20)));
        render(); return sv;
    }

    void render() {
        View foc = a.getCurrentFocus(); Object fk = foc == null ? null : foc.getTag(); list.removeAllViews(); JSONArray l = Cerebro.ia.estado().optJSONArray("llaves"); if (l == null) l = new JSONArray();
        for (int i = 0; i < Ia.MAX; i++) if (i <= l.length()) list.addView(lugar(i, l.optJSONObject(i))); // el siguiente lugar aparece cuando se llena el anterior
        if (fk instanceof String) { View n = list.findViewWithTag(fk); if (n != null) n.requestFocus(); }
    }

    private View lugar(final int i, final JSONObject o) {
        final boolean tiene = o != null; final String p = tiene ? o.optString("prov") : ""; String st = tiene ? o.optString("estado") : "";
        LinearLayout c = Ui.col(a); c.setBackground(Ui.round(0x14FFFFFF, 18, i == 0 && tiene ? 0x669DB8FF : 0x1AFFFFFF)); c.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12)); c.setLayoutParams(Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(10)));
        LinearLayout h = Ui.row(a); View dot = new View(a); dot.setBackground(Ui.round(!tiene ? Ui.TXT3 : "ok".equals(st) ? Ui.OK : "clave".equals(st) || "error".equals(st) ? Ui.BAD : "cupo".equals(st) ? Ui.WARN : Ui.TXT3, 5)); h.addView(dot, Ui.lp(Ui.dp(9), Ui.dp(9)));
        h.addView(Ui.line(a, Ui.medium, 15, Ui.TXT, "  " + (tiene ? o.optString("marca") : "Llave " + (i + 1))), Ui.lp(0, -2, 1));
        h.addView(Ui.line(a, Ui.semi, 11, !tiene ? Ui.TXT3 : "ok".equals(st) ? Ui.OK : Ui.TXT2, !tiene ? "Libre" : "ok".equals(st) ? "Activa" : "clave".equals(st) ? "Rechazada" : "cupo".equals(st) ? "Enfriándose" : "Sin probar")); c.addView(h);
        TextView d = Ui.text(a, Ui.body, 10.5f, Ui.TXT3); d.setText(tiene ? o.optString("nombre") + "  ·  " + o.optString("hace") + "  ·  " + o.optString("clave") : IDEA[i]); c.addView(d, Ui.lpm(-1, -2, 0, Ui.dp(5), 0, 0));
        if (tiene && o.optJSONObject("temp") != null) c.addView(new Termo(a, o.optJSONObject("temp"), false), Ui.lpm(-1, Ui.dp(46), 0, Ui.dp(8), 0, 0));
        if (i == avisoDe && !aviso.isEmpty()) { TextView av = Ui.text(a, Ui.body, 11.5f, Ui.accentText); av.setText(aviso); c.addView(av, Ui.lpm(-1, -2, 0, Ui.dp(6), 0, 0)); }
        if (i == editando && elegir != null) { // no se reconoce o hay dos servicios con la misma forma
            LinearLayout f = null; for (int k = 0; k < elegir.length(); k++) { final JSONObject x = elegir.optJSONObject(k); if (k % 3 == 0) { f = Ui.row(a); c.addView(f, Ui.lpm(-1, -2, 0, Ui.dp(8), 0, 0)); } f.addView(chico("el" + k, x.optString("nombre"), new Runnable() { public void run() { String q = dudosa; dudosa = ""; elegir = null; guardar(i, q, x.optString("id")); } })); }
        } else if (i == editando) {
            final EditText ed = new EditText(a); ed.setSingleLine(true); ed.setTextSize(13); ed.setTypeface(Ui.body); ed.setTextColor(Ui.TXT); ed.setHintTextColor(Ui.TXT3); ed.setHint("Pegá la llave, de cualquier servicio"); ed.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD); ed.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            ed.setBackground(Ui.round(0x22FFFFFF, 12, 0x889DB8FF)); ed.setPadding(Ui.dp(12), Ui.dp(9), Ui.dp(12), Ui.dp(9)); ed.setTag("ed"); c.addView(ed, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, 0));
            ed.setOnEditorActionListener(new TextView.OnEditorActionListener() { public boolean onEditorAction(TextView v, int id, KeyEvent ev) { guardar(i, ed.getText().toString(), ""); return true; } });
            ed.post(new Runnable() { public void run() { ed.requestFocus(); ((InputMethodManager) a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).showSoftInput(ed, 0); } });
        }
        LinearLayout r = Ui.row(a);
        r.addView(chico(i + ".ed", i == editando ? "Cancelar" : tiene ? "Cambiar" : "Cargar", new Runnable() { public void run() { editando = i == editando ? -1 : i; elegir = null; dudosa = ""; if (avisoDe == i) aviso = ""; render(); } }));
        if (tiene) r.addView(chico(i + ".pr", "Probar", new Runnable() { public void run() { probar(i, p); } }));
        if (tiene && i > 0 && Cerebro.ia.orden().size() > 1) r.addView(chico(i + ".pp", "Poner primera", new Runnable() { public void run() { Cerebro.ia.ponerPrincipal(p); avisoDe = 0; aviso = "Ahora es la primera que responde"; render(); } }));
        if (tiene) r.addView(chico(i + ".qu", "Quitar", new Runnable() { public void run() { Cerebro.ia.ponerClave(p, ""); avisoDe = -1; aviso = ""; render(); a.toast("key-round", "Llave borrada de esta TV"); } }));
        c.addView(r, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, 0)); return c;
    }
    private TextView chico(String tag, String t, final Runnable x) {
        final TextView b = Ui.line(a, Ui.semi, 11, Ui.TXT, t); b.setGravity(Gravity.CENTER); b.setPadding(Ui.dp(11), Ui.dp(7), Ui.dp(11), Ui.dp(7)); b.setBackground(Ui.round(0x1FFFFFFF, 14)); b.setFocusable(true); Comp.sinRealce(b); b.setClickable(true); b.setTag(tag); b.setLayoutParams(Ui.lpm(-2, -2, 0, 0, Ui.dp(7), 0));
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { b.setBackground(Ui.round(has ? 0xFFFFFFFF : 0x1FFFFFFF, 14)); b.setTextColor(has ? 0xFF0B0D18 : Ui.TXT); } });
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { x.run(); } }); return b;
    }
    private void guardar(int i, String k, String prov) {
        JSONObject r = Cerebro.ia.agregar(k, prov, i); avisoDe = i; aviso = r.optString("msg"); if (r.optJSONArray("elegir") != null) { elegir = r.optJSONArray("elegir"); dudosa = k; render(); View v = list.findViewWithTag("el0"); if (v != null) v.requestFocus(); return; }
        if (!r.optBoolean("ok")) { render(); return; } editando = -1; elegir = null; probar(r.optInt("lugar", i), r.optString("prov"));
    }
    private void probar(final int i, final String p) {
        avisoDe = i; aviso = "Probando…"; render();
        a.bgRun(new Runnable() { public void run() { final String s = Cerebro.ia.probar(p); a.h.post(new Runnable() { public void run() { aviso = s; render(); Voz.frase("ok".equals(Cerebro.ia.estado().optJSONObject(p) == null ? "" : Cerebro.ia.estado().optJSONObject(p).optString("estado")) ? "clave_ok" : "clave_no"); } }); } });
    }
    @Override public void onOrion(String what, Object data) { if ("ia_claves".equals(what) && editando < 0 && list.isAttachedToWindow()) render(); }
}
