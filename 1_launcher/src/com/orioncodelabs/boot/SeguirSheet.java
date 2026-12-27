package com.orioncodelabs.boot;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Continuar viendo: todo lo que se vio en esta TV, con su imagen y el punto donde quedo. OK sigue; mantener OK lo saca de la lista. */
final class SeguirSheet implements Orion.Listener {
    static final int ANCHO = 884; private static final int COLS = 4, W = 197, H = 111;
    private final LauncherActivity a; private LinearLayout cuerpo, botones; private TextView cuenta; private View primero; private final Map<String, View> fichas = new HashMap<>(); private boolean viva = true, sola; private int vuelta;
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    SeguirSheet(LauncherActivity a) { this.a = a; }

    View build() {
        LinearLayout root = Ui.col(a); root.setTag(this);
        LinearLayout cab = Ui.row(a); ImageView ic = Ui.iconView(a, "history", 0xFFFFFFFF); ic.setBackground(Ui.grad(Ui.violet, Ui.mix(Ui.violet, 0xFF0A0C18, .45f), 12)); ic.setPadding(Ui.dp(9), Ui.dp(9), Ui.dp(9), Ui.dp(9)); cab.addView(ic, Ui.lp(Ui.dp(38), Ui.dp(38)));
        LinearLayout t = Ui.col(a); t.setPadding(Ui.dp(12), 0, 0, 0); t.addView(Ui.line(a, Ui.medium, 21, Ui.TXT, "Continuar viendo")); cuenta = Ui.line(a, Ui.body, 11.5f, Ui.TXT3, "Buscando lo que viste…"); t.addView(cuenta, Ui.lpm(-2, -2, 0, Ui.dp(3), 0, 0)); cab.addView(t, Ui.lp(0, -2, 1));
        botones = Ui.row(a); cab.addView(botones); root.addView(cab, Ui.lpm(-1, -2, Ui.dp(4), 0, Ui.dp(4), Ui.dp(12)));
        ScrollView sv = new ScrollView(a); sv.setVerticalScrollBarEnabled(false); sv.setClipChildren(false); sv.setClipToPadding(false); sv.setPadding(Ui.dp(4), Ui.dp(6), Ui.dp(4), Ui.dp(24)); cuerpo = Ui.col(a); sv.addView(cuerpo); FrameLayout marco = new FrameLayout(a); marco.setClipChildren(true); marco.addView(sv, Ui.flp(-1, -1, Gravity.TOP)); root.addView(marco, Ui.lpm(-1, 0, -Ui.dp(12), 0, -Ui.dp(12), -Ui.dp(20))); ((LinearLayout.LayoutParams) marco.getLayoutParams()).weight = 1; sv.setPadding(Ui.dp(16), Ui.dp(8), Ui.dp(16), Ui.dp(40));
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { public void onViewAttachedToWindow(View v) { Orion.listeners.add(SeguirSheet.this); } public void onViewDetachedFromWindow(View v) { viva = false; Orion.listeners.remove(SeguirSheet.this); hilo.shutdownNow(); } });
        cargar(true); return root;
    }

    private void cargar(final boolean foco) {
        final int yo = ++vuelta; hilo.execute(new Runnable() { public void run() { final List<Historial.Visto> l = Historial.todo(); Orion.main.post(new Runnable() { public void run() { if (viva && yo == vuelta) mostrar(l, foco); } }); } });
    }
    private void mostrar(List<Historial.Visto> l, boolean foco) {
        View f = a.getCurrentFocus(); Object tenia = f == null ? null : f.getTag(R.id.card_header); cuerpo.removeAllViews(); fichas.clear(); primero = null; List<Historial.Visto> medias = new ArrayList<>(), vistos = new ArrayList<>(), lista = new ArrayList<>();
        for (Historial.Visto v : l) { if (Orion.guest() && !Orion.guestApps().contains(v.pkg)) continue; (v.lista ? lista : v.terminado() ? vistos : medias).add(v); }
        int n = medias.size() + vistos.size() + lista.size(); cuenta.setText(n == 0 ? "Se arma solo, a medida que mirás" : n + (n == 1 ? " video" : " videos") + "  ·  OK para seguir, mantené OK para sacarlo de la lista");
        grupo(null, medias); grupo(medias.isEmpty() ? null : "Ya los viste", vistos); grupo("En tu lista", lista); if (n == 0) vacio(); botones(n > 0);
        if (foco || tenia != null) { View q = tenia == null ? null : fichas.get(String.valueOf(tenia)); if (q == null) q = primero; if (q == null) q = botones.getChildAt(0); if (q != null) q.requestFocus(); }
    }
    private void grupo(String titulo, List<Historial.Visto> l) {
        if (l.isEmpty()) return; if (titulo != null) cuerpo.addView(Ui.line(a, Ui.medium, 14, Ui.TXT2, titulo), Ui.lpm(-2, -2, Ui.dp(2), Ui.dp(4), 0, Ui.dp(10)));
        LinearLayout r = null; for (int i = 0; i < l.size(); i++) { if (i % COLS == 0) { r = Ui.row(a); r.setGravity(Gravity.TOP); cuerpo.addView(r, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(14))); } View c = ficha(l.get(i)); r.addView(c, Ui.lpm(Ui.dp(W), -2, 0, 0, i % COLS == COLS - 1 ? 0 : Ui.dp(13), 0)); if (primero == null) primero = c; }
    }

    private View ficha(final Historial.Visto v) {
        final LinearLayout c = Ui.col(a); final FrameLayout box = new FrameLayout(a); Item it = Item.app(a, v.pkg); int col = it == null || it.color == 0 ? Ui.violet : it.color; String app = it == null ? v.pkg : it.title;
        box.setBackground(Ui.grad(Ui.mix(col, 0xFF0A0C18, .55f), Ui.mix(col, 0xFF05060B, .82f), 14)); box.setOutlineProvider(ViewOutlineProvider.BACKGROUND); box.setClipToOutline(true); Comp.sombra(box, col, col);
        final ImageView img = new ImageView(a); img.setScaleType(ImageView.ScaleType.CENTER_CROP); Drawable d = it == null ? null : it.banner; if (d != null) { img.setImageDrawable(d.getConstantState() == null ? d : d.getConstantState().newDrawable().mutate()); img.setAlpha(.5f); } box.addView(img, Ui.flp(-1, -1, Gravity.CENTER));
        View som = new View(a); som.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xB3000000, 0x00000000})); box.addView(som, Ui.flp(-1, Ui.dp(46), Gravity.BOTTOM));
        if (it != null && it.icon != null) { ImageView q = new ImageView(a); q.setImageDrawable(it.icon.getConstantState() == null ? it.icon : it.icon.getConstantState().newDrawable().mutate()); q.setBackground(Ui.round(0xFF0B0E1A, 6)); q.setOutlineProvider(ViewOutlineProvider.BACKGROUND); q.setClipToOutline(true); FrameLayout.LayoutParams p = Ui.flp(Ui.dp(22), Ui.dp(22), Gravity.BOTTOM | Gravity.START); p.setMargins(Ui.dp(8), 0, 0, Ui.dp(10)); box.addView(q, p); }
        String queda = v.lista ? "" : v.dura <= 0 ? v.sistema ? "" : "En vivo" : v.terminado() ? "Visto" : "Quedan " + resta(v.dura - v.pos); if (!queda.isEmpty()) { TextView q = Ui.line(a, Ui.semi, 10, 0xFFFFFFFF, queda); q.setBackground(Ui.round(0xA6000000, 7)); q.setPadding(Ui.dp(6), Ui.dp(3), Ui.dp(6), Ui.dp(3)); FrameLayout.LayoutParams p = Ui.flp(-2, -2, Gravity.BOTTOM | Gravity.END); p.setMargins(0, 0, Ui.dp(8), Ui.dp(11)); box.addView(q, p); }
        if (v.dura > 0 && !v.lista) { FrameLayout b = new FrameLayout(a); b.setBackgroundColor(0x4DFFFFFF); View x = new View(a); x.setBackgroundColor(Ui.violet); b.addView(x, Ui.flp(Math.max(Ui.dp(3), Ui.dp(W) * (v.terminado() ? 100 : v.avance()) / 100), -1, Gravity.START)); box.addView(b, Ui.flp(-1, Ui.dp(3.5f), Gravity.BOTTOM)); }
        if (Orion.isLocked(v.pkg)) { ImageView lk = Ui.iconView(a, "lock", 0xFFFFFFFF); lk.setBackground(Ui.round(0xB3000000, 10)); lk.setPadding(Ui.dp(4), Ui.dp(4), Ui.dp(4), Ui.dp(4)); FrameLayout.LayoutParams p = Ui.flp(Ui.dp(20), Ui.dp(20), Gravity.TOP | Gravity.END); p.setMargins(0, Ui.dp(7), Ui.dp(7), 0); box.addView(lk, p); }
        final View aro = new View(a); aro.setBackground(Ui.round(0, 14)); ((GradientDrawable) aro.getBackground()).setStroke(Ui.dp(2.2f), 0xFFFFFFFF); aro.setAlpha(0f); box.addView(aro, Ui.flp(-1, -1, Gravity.CENTER));
        c.addView(box, Ui.lp(-1, Ui.dp(H))); final TextView t = Ui.line(a, Ui.medium, 12.5f, Ui.TXT2, v.titulo.isEmpty() ? app : v.titulo); c.addView(t, Ui.lpm(-1, -2, Ui.dp(3), Ui.dp(9), Ui.dp(3), 0));
        String s = v.titulo.isEmpty() ? "Seguí desde la app" : v.sub.isEmpty() ? app : v.sub; c.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, s + (v.cuando > 0 ? "  ·  " + Orion.ago(v.cuando) : "")), Ui.lpm(-1, -2, Ui.dp(3), Ui.dp(3), Ui.dp(3), 0));
        c.setTag(R.id.card_header, v.clave()); fichas.put(v.clave(), c); c.setFocusable(true); Comp.sinRealce(c); c.setClickable(true); Ui.quieta(c);
        c.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View x, boolean has) { Ui.foco(x, has, 220); aro.animate().alpha(has ? 1f : 0f).setDuration(150).start(); box.animate().scaleX(has ? 1.07f : 1f).scaleY(has ? 1.07f : 1f).translationZ(has ? Ui.dp(14) : 0).setDuration(220).setInterpolator(has ? new OvershootInterpolator(1.3f) : new DecelerateInterpolator()).start(); t.setTextColor(has ? Ui.TXT : Ui.TXT2); } });
        c.setOnClickListener(new View.OnClickListener() { public void onClick(View x) { Item q = Historial.ficha(a, v); if (q == null) { a.toast("info", "Esa app ya no está instalada"); return; } a.closeSheet(); a.launch(q); } });
        c.setOnLongClickListener(new View.OnLongClickListener() { public boolean onLongClick(View x) { View otro = x.focusSearch(View.FOCUS_RIGHT); if (otro == null || otro == x) otro = x.focusSearch(View.FOCUS_LEFT); final Object k = otro == null ? null : otro.getTag(R.id.card_header); sola = true; Historial.quitar(v); sola = false; a.toast("eye-off", "Listo, ya no aparece en la lista"); x.setTag(R.id.card_header, k == null ? "" : k); cargar(false); return true; } });
        if (!v.img.isEmpty()) try { hilo.execute(new Runnable() { public void run() { final Bitmap b = Historial.imagen(v); if (b != null) Orion.main.post(new Runnable() { public void run() { if (!viva) return; img.setImageBitmap(b); img.setAlpha(1f); if (!c.isFocused()) c.invalidate(); } }); } }); } catch (Exception ignored) { }
        return c;
    }
    private static String resta(long ms) { long m = Math.max(1, Math.round(ms / 60000.0)); return m >= 60 ? m / 60 + " h" + (m % 60 > 0 ? " " + m % 60 + " min" : "") : m + " min"; }

    private void vacio() {
        LinearLayout e = Ui.col(a); e.setGravity(Gravity.CENTER_HORIZONTAL); e.setPadding(0, Ui.dp(70), 0, 0); e.addView(Ui.iconView(a, "clapperboard", Ui.TXT3), Ui.lp(Ui.dp(46), Ui.dp(46))); e.addView(Ui.line(a, Ui.medium, 17, Ui.TXT, Orion.flag("historial", true) ? "Todavía no hay nada para seguir" : "El historial está en pausa"), Ui.lpm(-2, -2, 0, Ui.dp(16), 0, 0));
        TextView t = Ui.text(a, Ui.body, 12.5f, Ui.TXT3); t.setGravity(Gravity.CENTER); t.setLineSpacing(Ui.dp(3), 1f); t.setText(Orion.flag("historial", true) ? "Mirá algo en YouTube, Netflix, Disney+ o la app que quieras.\nVa a aparecer acá solo, con el minuto donde quedaste." : "Activalo arriba para que lo que mires vuelva a aparecer acá."); e.addView(t, Ui.lpm(-2, -2, 0, Ui.dp(8), 0, 0)); cuerpo.addView(e, Ui.lp(-1, -2));
    }

    // ---------------- botones de arriba ----------------
    private boolean seguro;
    private void botones(boolean hay) {
        botones.removeAllViews(); seguro = false;
        if (!Orion.guest() && Item.app(a, Yt.PKG) != null) boton("clapperboard", "Historial de YouTube", new Runnable() { public void run() { Item y = Item.app(a, Yt.PKG); y.intent = Yt.historial(); y.sub = "Tu historial completo"; a.closeSheet(); a.launch(y); } });
        if (!Historial.permiso() && Historial.existe() && !Orion.guest()) boton("tv", "Sumar mis otras apps", new Runnable() { public void run() { a.requestPermissions(new String[]{Historial.PERMISO}, 33); } });
        if (!Orion.guest()) { final boolean on = Orion.flag("historial", true); boton(on ? "pause" : "play", on ? "Pausar" : "Activar", new Runnable() { public void run() { Orion.setFlag("historial", !on); a.toast(on ? "pause" : "play", on ? "No anoto más lo que se ve" : "Vuelvo a anotar lo que se ve"); botones(!fichas.isEmpty()); View b = botones.getChildAt(Math.max(0, botones.getChildCount() - (fichas.isEmpty() ? 1 : 2))); if (b != null) b.requestFocus(); } });
            if (hay) boton("trash-2", "Borrar todo", new Runnable() { public void run() { final View b = botones.getChildAt(botones.getChildCount() - 1); final TextView t = (TextView) ((LinearLayout) b).getChildAt(2); if (!seguro) { seguro = true; t.setText("¿Seguro? OK para borrar"); b.postDelayed(new Runnable() { public void run() { if (seguro && viva) { seguro = false; t.setText("Borrar todo"); } } }, 5000); return; } seguro = false; hilo.execute(new Runnable() { public void run() { Historial.borrar(); } }); a.toast("trash-2", "Historial borrado"); } }); }
    }
    private void boton(String icono, String texto, final Runnable r) {
        final LinearLayout b = Ui.row(a); b.setBackground(Ui.round(0x1FFFFFFF, 12)); b.setPadding(Ui.dp(11), Ui.dp(8), Ui.dp(13), Ui.dp(8)); final ImageView i = Ui.iconView(a, icono, Ui.TXT2); b.addView(i, Ui.lp(Ui.dp(14), Ui.dp(14))); b.addView(Ui.space(a, Ui.dp(8), 1)); final TextView t = Ui.line(a, Ui.medium, 11.5f, Ui.TXT2, texto); b.addView(t); b.setFocusable(true); Comp.sinRealce(b); b.setClickable(true);
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { v.setBackground(Ui.round(has ? 0xFFF2F4FB : 0x1FFFFFFF, 12)); t.setTextColor(has ? 0xFF0B0E1A : Ui.TXT2); i.setColorFilter(has ? 0xFF0B0E1A : Ui.TXT2); } });
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Sonidos.toca("ok"); r.run(); } }); botones.addView(b, Ui.lpm(-2, -2, Ui.dp(8), 0, 0, 0));
    }

    @Override public void onOrion(String que, Object dato) { if ("vistos".equals(que) && viva && !sola) try { cargar(false); } catch (Exception ignored) { } }
}
