package com.orioncodelabs.boot;

import android.app.role.RoleManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.List;

/** Primeros pasos: lo que una tele recien instalada necesita para que todo funcione. Cada paso se marca solo cuando ya esta hecho. */
final class Primeros implements Orion.Listener {
    final LauncherActivity a; private LinearLayout list; private boolean escribe;
    Primeros(LauncherActivity a) { this.a = a; }

    static boolean botones() { return OrionAccessService.self != null; }
    static boolean avisos() { try { String s = Settings.Secure.getString(Orion.app.getContentResolver(), "enabled_notification_listeners"); return s != null && s.contains(Orion.app.getPackageName()); } catch (Exception e) { return false; } }
    static boolean inicio(Context c) { if (Build.VERSION.SDK_INT >= 29) try { return ((RoleManager) c.getSystemService(Context.ROLE_SERVICE)).isRoleHeld(RoleManager.ROLE_HOME); } catch (Exception ignored) { } return false; }
    /** se muestra sola una unica vez, y nunca en una tele que ya estaba lista */
    static void ofrecer(final LauncherActivity a) {
        if (Orion.flag("primeros", false) || Orion.guest()) return; if (botones() && avisos()) { Orion.setFlag("primeros", true); return; }
        a.h.postDelayed(new Runnable() { public void run() { if (!a.visible || a.sheet != null || botones() && avisos()) return; Orion.setFlag("primeros", true); a.openSheet(new Primeros(a).build(), 440); } }, 4000);
    }

    View build() {
        ScrollView sv = new ScrollView(a); sv.setVerticalScrollBarEnabled(false); sv.setClipToPadding(false); sv.setTag(this); LinearLayout b = Ui.col(a); sv.addView(b);
        b.addView(Ui.line(a, Ui.medium, 22, Ui.TXT, "Primeros pasos"));
        TextView s = Ui.text(a, Ui.body, 12, Ui.TXT3); s.setText("Dejá OrionOS a tu medida. Cada paso se marca solo cuando está listo."); b.addView(s, Ui.lpm(-1, -2, 0, Ui.dp(4), 0, Ui.dp(14)));
        list = Ui.col(a); b.addView(list, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(20))); sv.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            private final Runnable mira = new Runnable() { public void run() { if (list.isAttachedToWindow()) { if (!escribe && !firma().equals(ultima)) render(); a.h.postDelayed(this, 1200); } } };
            public void onViewAttachedToWindow(View v) { a.h.postDelayed(mira, 1200); } public void onViewDetachedFromWindow(View v) { a.h.removeCallbacks(mira); } });
        render(); return sv;
    }
    private String ultima = "";
    private String firma() { return Orion.cfg.optString("operador") + botones() + avisos() + inicio(a) + Orion.cfg.optString("entrada_pc") + LinkServer.authedCount() + Historial.permiso() + Viaje.puesto() + Cerebro.ia.orden().size(); }

    private void render() {
        ultima = firma(); View f = a.getCurrentFocus(); Object fk = f == null ? null : f.getTag(); list.removeAllViews(); String n = Orion.cfg.optString("operador"); final boolean bo = botones(), av = avisos(), in = inicio(a);
        if (escribe) list.addView(nombre()); else paso("user-round", "Tu nombre", n.isEmpty() ? "Así te saluda la pantalla de inicio" : n, !n.isEmpty(), new Runnable() { public void run() { escribe = true; render(); } });
        paso("gamepad-2", "Botones del control", bo ? "OrionOS responde al botón Inicio y Orión aparece sobre las apps" : "Activá OrionOS en Accesibilidad. Es lo que le deja abrirse con Inicio y mostrar a Orión sobre las apps", bo, new Runnable() { public void run() { abre(Settings.ACTION_ACCESSIBILITY_SETTINGS); } });
        paso("music", "Lo que está sonando", av ? "OrionOS ve qué música o video está puesto" : "Dale acceso a las notificaciones para ver y manejar la música y los videos", av, new Runnable() { public void run() { abre(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS); } });
        paso("house", "Pantalla de inicio", in ? "OrionOS es tu pantalla de inicio" : bo ? "El botón Inicio ya abre OrionOS. También podés elegirlo como inicio de fábrica" : "Elegí OrionOS como pantalla de inicio", in, new Runnable() { public void run() { elegir(); } });
        final boolean pr = Viaje.puesto(); paso("moon", "Protector de pantalla", pr ? "Cuando nadie usa la TV, aparece el viaje espacial" : Viaje.puede() ? "Poné el viaje espacial, para cuando nadie usa la TV" : "Elegí «Viaje espacial de Orión» en los ajustes de la TV", pr, new Runnable() { public void run() { if (pr) { a.closeSheet(); Viaje.abrir(a); } else if (Viaje.poner()) render(); else abre(Settings.ACTION_DREAM_SETTINGS); } });
        if (Historial.existe()) { final boolean vi = Historial.permiso(); paso("history", "Continuar viendo", vi ? "Junta lo que quedó a medias en todas tus apps" : "Dejale leer la lista de tus apps para seguir cada video donde quedó", vi, new Runnable() { public void run() { if (!vi) a.requestPermissions(new String[]{Historial.PERMISO}, 33); else { a.closeSheet(); a.openVistos(); } } }); }
        final List<Tele.Entrada> h = Tele.hdmi(); if (!h.isEmpty()) { final String pc = Orion.cfg.optString("entrada_pc"); paso("monitor", "Dónde está la PC o la consola", pc.isEmpty() ? "Sin elegir: uso la entrada que tenga algo conectado" : Tele.nombreEntrada(pc), !pc.isEmpty(), new Runnable() { public void run() { int k = -1; for (int i = 0; i < h.size(); i++) if (h.get(i).id.equals(pc)) k = i; Cerebro.editar("entrada_pc", k + 1 >= h.size() ? "" : h.get(k + 1).id); Orion.emit("ia_tema", null); render(); } }); }
        paso("smartphone", "Tu celular", LinkServer.authedCount() > 0 ? "Conectado" : "Escaneá el código y usá el celular como control", LinkServer.authedCount() > 0, new Runnable() { public void run() { a.closeSheet(); a.showDesk(4, true); } });
        int l = Cerebro.ia.orden().size(); paso("key-round", "Llaves de Orión", l == 0 ? "Con una llave gratis de inteligencia artificial, Orión entiende todo lo que le pidas" : l == 1 ? "Una llave cargada" : l + " llaves cargadas", l > 0, new Runnable() { public void run() { a.openSheet(new ClavesSheet(a).build(), 420); } });
        if (fk instanceof String) { View v = list.findViewWithTag(fk); if (v != null) v.requestFocus(); }
    }
    private void paso(String ic, String t, String d, boolean ok, final Runnable r) {
        final LinearLayout c = Ui.row(a); c.setTag("p." + t); c.setBackground(Ui.round(ok ? 0x0FFFFFFF : 0x1AFFFFFF, 18, ok ? 0x14FFFFFF : 0x559DB8FF)); c.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12)); c.addView(Ui.iconView(a, ic, ok ? Ui.TXT2 : Ui.accentText), Ui.lp(Ui.dp(19), Ui.dp(19)));
        LinearLayout x = Ui.col(a); x.setPadding(Ui.dp(13), 0, Ui.dp(10), 0); x.addView(Ui.line(a, Ui.medium, 14, Ui.TXT, t)); TextView q = Ui.text(a, Ui.body, 11, Ui.TXT3); q.setText(d); x.addView(q, Ui.lpm(-1, -2, 0, Ui.dp(2), 0, 0)); c.addView(x, Ui.lp(0, -2, 1));
        c.addView(Ui.iconView(a, ok ? "circle-check" : "chevron-right", ok ? Ui.OK : Ui.TXT3), Ui.lp(Ui.dp(18), Ui.dp(18))); c.setFocusable(true); Comp.sinRealce(c); c.setClickable(true); c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { r.run(); } });
        c.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { c.setForeground(has ? Ui.round(0, 18, 0xFFFFFFFF) : null); c.animate().scaleX(has ? 1.02f : 1f).scaleY(has ? 1.02f : 1f).setDuration(150).start(); } }); list.addView(c, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(9)));
    }
    private View nombre() {
        final EditText e = new EditText(a); e.setSingleLine(true); e.setTextSize(14); e.setTypeface(Ui.body); e.setTextColor(Ui.TXT); e.setHintTextColor(Ui.TXT3); e.setHint("Escribí tu nombre"); e.setText(Orion.cfg.optString("operador")); e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS); e.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        e.setBackground(Ui.round(0x22FFFFFF, 18, 0x889DB8FF)); e.setPadding(Ui.dp(16), Ui.dp(14), Ui.dp(16), Ui.dp(14)); e.setLayoutParams(Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(9)));
        e.setOnEditorActionListener(new TextView.OnEditorActionListener() { public boolean onEditorAction(TextView v, int id, KeyEvent ev) { String t = v.getText().toString().trim(); escribe = false; Cerebro.editar("operador", t.length() > 24 ? t.substring(0, 24) : t); Orion.emit("ia_tema", null); ((InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(), 0); render(); View n = list.findViewWithTag("p.Tu nombre"); if (n != null) n.requestFocus(); return true; } });
        e.post(new Runnable() { public void run() { e.requestFocus(); e.setSelection(e.length()); ((InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(e, 0); } }); return e;
    }
    private void abre(String q) { try { a.startActivity(new Intent(q)); } catch (Exception e) { try { a.startActivity(new Intent(Settings.ACTION_SETTINGS)); a.toast("info", "Buscá OrionOS en los ajustes de la TV"); } catch (Exception x) { a.toast("info", "Esta TV no muestra ese ajuste"); } } }
    private void elegir() {
        if (inicio(a)) { abre(Settings.ACTION_HOME_SETTINGS); return; }
        if (Build.VERSION.SDK_INT >= 29) try { RoleManager r = (RoleManager) a.getSystemService(Context.ROLE_SERVICE); if (r.isRoleAvailable(RoleManager.ROLE_HOME)) { a.startActivityForResult(r.createRequestRoleIntent(RoleManager.ROLE_HOME), 77); return; } } catch (Exception ignored) { } abre(Settings.ACTION_HOME_SETTINGS);
    }
    @Override public void onOrion(String what, Object data) { if (("ia_claves".equals(what) || "link".equals(what)) && !escribe) a.h.post(new Runnable() { public void run() { render(); } }); }
}
