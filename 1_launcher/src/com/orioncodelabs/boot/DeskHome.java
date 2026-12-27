package com.orioncodelabs.boot;

import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Escritorio 1 - Inicio. A la izquierda: hora, saludo y 4 widgets compactos. A la derecha queda el cielo con Orion
 * y la marca OrionCodeLabs33. Abajo: las apps en una capsula chica estilo dock de Linux.
 */
final class DeskHome extends Desk {
    static String wTemp = "--°", wDesc = "";
    static long wAt; private int wMal;
    TextView over, clock, greet, npTitle, npSub, notesCount, notesPrev, netBig, netSub, tip;
    TextView[] sysVals = new TextView[3];
    LinearLayout wifiChip, pingChip, ramChip, wxChip, dock;
    OrbitView orbit;
    ImageView npArt;
    Spark netSpark;
    View firstDock, npCard; private View npCardV;
    FrameLayout root; private LinearLayout izq;
    Orbe orbe; TextView orbeT;
    final List<View> docks = new ArrayList<>();
    long[] lastTraffic;

    DeskHome(LauncherActivity a) { super(a); }

    @Override View build() {
        root = new Ui.Grupo(a);
        root.setClipChildren(false);
        LinearLayout todo = Ui.col(a), left = Ui.quieta(Ui.col(a)); // la hora, el saludo y los datos: se redibujan solo cuando cambian
        over = Ui.line(a, Ui.semi, 11, Ui.TXT3, "");
        over.setLetterSpacing(0.18f);
        left.addView(over, Ui.lpm(-2, -2, Ui.dp(3), Ui.dp(4), 0, 0));
        clock = Ui.text(a, Estilo.reloj(a), Estilo.relojTam(), "acento".equals(Estilo.s("reloj_color", "blanco")) ? Ui.mix(Ui.violet, 0xFFFFFFFF, .18f) : Ui.TXT);
        clock.setLetterSpacing("fino".equals(Estilo.s("reloj", "fino")) || "grueso".equals(Estilo.s("reloj", "fino")) ? -0.03f : 0f);
        left.addView(clock, Ui.lpm(-2, -2, 0, Ui.dp(2), 0, 0));
        if (!Orion.flag("ia_reloj_grande", true)) clock.setVisibility(View.INVISIBLE);
        greet = Ui.line(a, Ui.medium, 19, Ui.TXT, "");
        left.addView(greet, Ui.lpm(-2, -2, Ui.dp(3), Ui.dp(2), 0, 0));
        LinearLayout chips = Ui.row(a);
        wifiChip = Ui.chip(a, "wifi", "Wi‑Fi");
        pingChip = Ui.chip(a, "activity", "— ms");
        ramChip = Ui.chip(a, "memory-stick", "RAM");
        wxChip = Ui.chip(a, "cloud-sun", wTemp);
        for (View v : new View[]{wifiChip, pingChip, ramChip, wxChip}) { chips.addView(v); chips.addView(Ui.space(a, Ui.dp(7), 1)); }
        left.addView(chips, Ui.lpm(-2, -2, Ui.dp(1), Ui.dp(14), 0, Ui.dp(16))); todo.addView(left);
        if (!Cerebro.ve("chips")) chips.setVisibility(View.GONE); if (!Cerebro.ve("fecha")) over.setVisibility(View.GONE);
        // widgets 2x2 (la IA puede mostrar u ocultar cada uno)
        LinearLayout r1 = Ui.row(a), r2 = Ui.row(a);
        r1.setGravity(Gravity.TOP); r2.setGravity(Gravity.TOP);
        View sc = sysCard(); npCard = nowPlayingCard();
        final List<String> orden = Estilo.widgets(); List<View> ws = new ArrayList<>();
        if (Orion.guest()) {
            LinearLayout gc = Ui.card(a, "user-round", "Modo invitado");
            gc.addView(Ui.line(a, Ui.medium, 14, Ui.TXT, "Solo apps permitidas"), Ui.lpm(-2, -2, 0, Ui.dp(10), 0, Ui.dp(4)));
            gc.addView(Ui.line(a, Ui.body, 11, Ui.TXT3, "OK para salir" + (Orion.hasPin() ? " (con PIN)" : "")));
            Ui.focusCard(gc, 1.03f);
            gc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.withPin("Salir del modo invitado", new Runnable() { public void run() { Orion.setFlag("invitado", false); Orion.say("v_invitado_off"); a.recreate(); } }); } });
            r2.addView(gc, Ui.lp(Ui.dp(434), Ui.dp(104)));
            if (orden.contains("sistema")) ws.add(sc); if (orden.contains("musica")) ws.add(npCard); for (View w : ws) { if (r1.getChildCount() > 0) r1.addView(Ui.space(a, Ui.dp(10), 1)); r1.addView(w, Ui.lp(Ui.dp(212), Ui.dp(104))); }
        } else {
            View nc = notesCard(), rc = netCard(); for (String k : orden) ws.add(k.equals("sistema") ? sc : k.equals("musica") ? npCard : k.equals("notas") ? nc : k.equals("red") ? rc : k.equals("clima") ? climaCard() : k.equals("frase") ? fraseCard() : fotoCard());
            for (int i = 0; i < ws.size(); i++) { LinearLayout f = i < 2 ? r1 : r2; if (f.getChildCount() > 0) f.addView(Ui.space(a, Ui.dp(10), 1)); f.addView(ws.get(i), Ui.lp(Ui.dp(212), Ui.dp(104))); }
        }
        todo.addView(r1);
        todo.addView(r2, Ui.lpm(-2, -2, 0, Ui.dp(10), 0, 0));
        izq = todo; root.addView(todo, Ui.flp(-2, -2, Gravity.TOP | Gravity.START));
        if (!Orion.guest() && Cerebro.ve("esfera")) { // Orion vivo, en la esquina
            final FrameLayout ob = new FrameLayout(a); ob.setClipChildren(false); orbe = new Orbe(a, 0.30f, 30).conPulso(); ob.addView(orbe, Ui.flp(Ui.dp(124), Ui.dp(124), Gravity.CENTER));
            orbeT = Ui.line(a, Ui.semi, 11, 0xFF0B0D18, "Hablar con Orión"); orbeT.setBackground(Ui.round(0xF2FFFFFF, 12)); orbeT.setPadding(Ui.dp(10), Ui.dp(5), Ui.dp(10), Ui.dp(5)); orbeT.setAlpha(0f); ob.addView(orbeT, Ui.flp(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
            ob.setFocusable(true); Comp.sinRealce(ob); ob.setClickable(true);
            ob.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { orbe.animate().scaleX(has ? 1.14f : 1f).scaleY(has ? 1.14f : 1f).setDuration(220).start(); orbeT.animate().alpha(has ? 1f : 0f).setDuration(160).start(); orbe.estado(has ? "escuchando" : Cerebro.estado); } });
            ob.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.showDesk(5, true); View f = a.desks[5].focus(); if (f != null) f.requestFocus(); } });
            FrameLayout.LayoutParams op = Ui.flp(Ui.dp(128), Ui.dp(136), Gravity.TOP | Gravity.END); op.topMargin = -Ui.dp(16); op.rightMargin = -Ui.dp(14); root.addView(ob, op);
        }
        // dock capsula
        tip = Ui.line(a, Ui.semi, 12, 0xFF0B0D18, "");
        tip.setBackground(Ui.round(0xF2FFFFFF, 12));
        tip.setPadding(Ui.dp(10), Ui.dp(5), Ui.dp(10), Ui.dp(5));
        tip.setAlpha(0f);
        FrameLayout.LayoutParams tl = Ui.flp(-2, -2, Gravity.BOTTOM | Gravity.START);
        tl.bottomMargin = Ui.dp(76);
        root.addView(tip, tl);
        dock = Ui.row(a);
        int fb = Estilo.n("barra_fondo", 65); dock.setBackground(fb < 4 ? null : Ui.round(Math.round(fb * 2.55f) << 24 | 0x0A0E1C, 22, 0x26FFFFFF));
        dock.setPadding(Ui.dp(10), Ui.dp(7), Ui.dp(10), Ui.dp(7));
        if (fb >= 4) dock.setElevation(Ui.dp(10)); final String lu = Estilo.s("barra_lugar", "centro");
        root.addView(dock, Ui.flp(-2, -2, Gravity.BOTTOM | (lu.startsWith("izq") ? Gravity.START : lu.startsWith("der") ? Gravity.END : Gravity.CENTER_HORIZONTAL)));
        JSONObject ini = Orion.cfg.optJSONObject("inicio"); String tam = Estilo.s("barra", ini == null ? "" : ini.optString("dock")); final float dk = tam.startsWith("ch") ? .84f : tam.startsWith("gr") ? 1.2f : 1f;
        dock.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { public void onLayoutChange(View v, int l, int t, int r, int b, int l0, int t0, int r0, int b0) { int w = r - l; if (w <= 0 || w == r0 - l0 && dock.getTag() != null) return; dock.setTag(true); float k = Math.min(dk, (root.getWidth() + Ui.dp(14)) / (float) w); dock.setPivotX(lu.startsWith("izq") ? 0 : lu.startsWith("der") ? w : w / 2f); dock.setPivotY(b - t); dock.setScaleX(k); dock.setScaleY(k); } }); // nunca se sale de la pantalla
        buildDock();
        tick();
        return root;
    }

    /** el espacio que dejan libre los widgets y el dock, en una pantalla de 1280x720: ahi se integran los dibujos */
    int[] libre() {
        int W = a.getResources().getDisplayMetrics().widthPixels; if (izq == null || dock == null || izq.getWidth() == 0 || dock.getHeight() == 0 || W == 0) return null; float k = 1280f / W; int[] p = new int[2]; izq.getLocationOnScreen(p); int x = Math.round((p[0] + izq.getWidth()) * k) + 14; dock.getLocationOnScreen(p); int ab = Math.round(p[1] * k) - 10; if (x > 860 || ab < 300) return null; return new int[]{x, 34, 1266 - x, Math.min(ab, 690) - 34};
    }

    // ---------- dock ----------
    void buildDock() {
        dock.removeAllViews();
        docks.clear();
        firstDock = null;
        JSONArray fav = Orion.cfg.optJSONArray("favoritos");
        if (fav == null) fav = new JSONArray();
        for (int i = 0; i < fav.length(); i++) {
            Item it = Item.from(a, fav.optJSONObject(i));
            if (it == null) continue;
            if (Orion.guest() && (it.pkg == null || !Orion.guestApps().contains(it.pkg))) continue;
            addDock(it, null);
            if (i == 0 && "pc".equals(it.type)) { View sep = new View(a); sep.setBackgroundColor(0x26FFFFFF); dock.addView(sep, Ui.lpm(1, Ui.dp(26), Ui.dp(6), 0, Ui.dp(6), 0)); }
        }
        View sep = new View(a); sep.setBackgroundColor(0x26FFFFFF); dock.addView(sep, Ui.lpm(1, Ui.dp(26), Ui.dp(6), 0, Ui.dp(6), 0));
        Item ver = new Item(); ver.type = "accion"; ver.action = "vistos"; ver.title = "Continuar viendo"; ver.iconName = "history";
        addDock(ver, new Runnable() { public void run() { a.openVistos(); } });
        Item apps = new Item(); apps.type = "accion"; apps.action = "apps"; apps.title = "Todas las apps"; apps.iconName = "layout-grid";
        addDock(apps, new Runnable() { public void run() { a.showDesk(3, true); View f = a.desks[3].focus(); if (f != null) f.requestFocus(); } });
        if (!Orion.guest()) {
            Item cc = new Item(); cc.type = "accion"; cc.action = "control"; cc.title = "Centro de control"; cc.iconName = "sliders-horizontal";
            addDock(cc, new Runnable() { public void run() { a.openControl(); } });
        }
        dock.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED); ViewGroup.LayoutParams lp = dock.getLayoutParams(); if (lp != null && lp.width != dock.getMeasuredWidth()) { lp.width = dock.getMeasuredWidth(); dock.setLayoutParams(lp); } // con muchas apps mide mas que la pantalla: se achica entera, no se corta
    }

    /**
     * Una orden a Orion podia dejar la barra con una sola app. Devuelve, por unica vez, las que faltan y estan instaladas. Si la TV no tiene
     * ninguna de las conocidas, pone las primeras que encuentre: la barra nunca queda vacia.
     */
    static void repararBarra(android.content.Context c) {
        if (Orion.flag("barra_81", false)) return; Orion.prefs.edit().putBoolean("barra_81", true).apply();
        try {
            JSONArray f = Orion.cfg.optJSONArray("favoritos"), archivo = null, fabrica = new JSONObject(Orion.read(c.getResources().openRawResource(R.raw.default_launcher))).optJSONArray("favoritos"), g = new JSONArray(); if (f == null) f = new JSONArray(); try { archivo = new JSONObject(Orion.read(new java.io.FileInputStream(new java.io.File(Orion.dir(), "launcher.json")))).optJSONArray("favoritos"); } catch (Exception ignored) { }
            java.util.LinkedHashMap<String, JSONObject> apps = new java.util.LinkedHashMap<>(); List<String> tenia = new ArrayList<>(); for (int i = 0; i < f.length(); i++) { String p = f.getJSONObject(i).optString("paquete"); if (!p.isEmpty() && abre(c, p)) tenia.add(p); }
            for (JSONArray q : new JSONArray[]{archivo, fabrica, f}) if (q != null) for (int i = 0; i < q.length(); i++) { JSONObject o = q.getJSONObject(i); String p = o.optString("paquete"); if (!p.isEmpty() && !apps.containsKey(p) && abre(c, p)) apps.put(p, o); }
            if (apps.isEmpty()) for (android.content.pm.ResolveInfo r : c.getPackageManager().queryIntentActivities(new android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) { String p = r.activityInfo.packageName; if (apps.size() < 6 && !p.equals(c.getPackageName()) && !p.contains("settings") && !p.contains("inputplayer") && !p.contains("tvcenter")) apps.put(p, Orion.obj("tipo", "app", "paquete", p)); }
            if (apps.size() <= tenia.size()) return; boolean puestas = false; for (int i = 0; i < f.length(); i++) { JSONObject o = f.getJSONObject(i); if (!o.optString("paquete").isEmpty()) continue; g.put(o); if (!puestas) { puestas = true; for (JSONObject x : apps.values()) g.put(x); } } if (!puestas) for (JSONObject x : apps.values()) g.put(x);
            Cerebro.editar("favoritos", g); Orion.log("barra: vuelven " + (apps.size() - tenia.size()) + " apps");
        } catch (Exception e) { Orion.log("barra: " + e.getMessage()); }
    }
    private static boolean abre(android.content.Context c, String p) { android.content.pm.PackageManager m = c.getPackageManager(); return m.getLeanbackLaunchIntentForPackage(p) != null || m.getLaunchIntentForPackage(p) != null; }

    private static String breve(Item it) { return "pc".equals(it.type) ? "Arrancar" : "vistos".equals(it.action) ? "Seguir" : "apps".equals(it.action) ? "Apps" : "control".equals(it.action) ? "Control" : it.title.replaceAll("^(Google|Amazon)[\\s\\u00A0]+(?=\\S)", ""); }
    void addDock(final Item it, final Runnable custom) {
        final FrameLayout box = new FrameLayout(a);
        box.setFocusable(true); Comp.sinRealce(box);
        box.setClickable(true);
        box.setClipChildren(false);
        FrameLayout ic = new FrameLayout(a);
        ic.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        ic.setClipToOutline(true);
        final boolean esp = Estilo.especial(it), nom = Estilo.b("barra_nombres", false); if (esp) { ImageView iv = new ImageView(a); iv.setImageBitmap(Estilo.pieza(a, it, Ui.dp(48))); ic.setClipToOutline(false); ic.addView(iv, Ui.flp(-1, -1, Gravity.CENTER)); }
        else if ("pc".equals(it.type)) {
            ImageView iv = new ImageView(a); iv.setImageResource(R.drawable.orion_pc); iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ic.setBackground(Ui.round(0xFF0B1226, 11));
            ic.addView(iv, Ui.flp(-1, -1, Gravity.CENTER));
        } else if (it.icon != null || it.banner != null) {
            ic.setBackground(Ui.round(0xFF151A2C, 11));
            ImageView iv = new ImageView(a);
            Drawable d = it.icon != null && it.icon.getIntrinsicWidth() > 1 ? it.icon : it.banner;
            iv.setImageDrawable(d);
            iv.setScaleType(d == it.banner ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
            ic.addView(iv, Ui.flp(-1, -1, Gravity.CENTER));
        } else {
            ic.setBackground(Ui.round(0x1FFFFFFF, 11, 0x1FFFFFFF));
            ic.addView(Ui.iconView(a, it.iconName == null ? "app-window" : it.iconName, Ui.TXT), Ui.flp(Ui.dp(18), Ui.dp(18), Gravity.CENTER));
        }
        FrameLayout.LayoutParams ip = Ui.flp(Ui.dp(38), Ui.dp(38), nom ? Gravity.TOP | Gravity.CENTER_HORIZONTAL : Gravity.CENTER); if (nom) ip.topMargin = Ui.dp(5); box.addView(ic, ip);
        if (nom) { TextView nt = Ui.line(a, Ui.body, 9, Ui.TXT2, breve(it)); nt.setGravity(Gravity.CENTER); box.addView(nt, Ui.flp(-1, -2, Gravity.BOTTOM)); }
        final View ring = new View(a);
        if (esp) ring.setBackground(Estilo.aro(Ui.dp(2))); else { ring.setBackground(Ui.round(0x00000000, 13, 0));
        ((android.graphics.drawable.GradientDrawable) ring.getBackground()).setStroke(Ui.dp(2), 0xFFFFFFFF); }
        ring.setAlpha(0f);
        FrameLayout.LayoutParams rp = Ui.flp(Ui.dp(esp ? 46 : 44), Ui.dp(esp ? 46 : 44), nom ? Gravity.TOP | Gravity.CENTER_HORIZONTAL : Gravity.CENTER); if (nom) rp.topMargin = Ui.dp(esp ? 1 : 2); box.addView(ring, rp);
        if (it.pkg != null && Orion.isLocked(it.pkg)) {
            ImageView lk = Ui.iconView(a, "lock", 0xFFFFFFFF);
            lk.setBackground(Ui.round(0xE6000000, 8));
            lk.setPadding(Ui.dp(3), Ui.dp(3), Ui.dp(3), Ui.dp(3));
            box.addView(lk, Ui.flp(Ui.dp(15), Ui.dp(15), Gravity.TOP | Gravity.END));
        }
        Ui.quieta(box);
        box.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { Ui.foco(v, has, 200);
            ring.animate().alpha(has ? 1f : 0f).setDuration(140).start();
            v.animate().scaleX(has ? 1.24f : 1f).scaleY(has ? 1.24f : 1f).translationY(has ? -Ui.dp(5) : 0).setDuration(200)
                    .setInterpolator(has ? new OvershootInterpolator(1.6f) : new DecelerateInterpolator()).start();
            if (has) showTip(v, it.title);
            else h.postDelayed(new Runnable() { public void run() { if (!dock.hasFocus()) tip.animate().alpha(0f).setDuration(150).start(); } }, 60);
        }});
        box.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (custom != null) custom.run(); else a.launch(it); } });
        box.setOnLongClickListener(new View.OnLongClickListener() { public boolean onLongClick(View v) { lockToggle(it); return true; } });
        dock.addView(box, Ui.lpm(Ui.dp(nom ? 56 : 48), Ui.dp(nom ? 58 : 48), Ui.dp(nom ? 0 : 2), 0, Ui.dp(nom ? 0 : 2), 0));
        docks.add(box);
        if (firstDock == null) firstDock = box;
    }

    void showTip(final View icon, String text) {
        tip.setText(text);
        tip.post(new Runnable() { public void run() {
            int[] a1 = new int[2], a2 = new int[2];
            icon.getLocationInWindow(a1); root.getLocationInWindow(a2);
            float x = a1[0] - a2[0] + icon.getWidth() / 2f - tip.getWidth() / 2f;
            tip.setTranslationX(x);
            tip.animate().alpha(1f).setDuration(160).start();
        }});
    }

    void lockToggle(Item it) {
        if (it.pkg == null) return;
        if (!Orion.hasPin()) { a.toast("lock", "Primero creá un PIN en el Centro de control"); return; }
        final String p = it.pkg, n = it.title;
        a.withPin("Cambiar bloqueo de " + n, new Runnable() { public void run() {
            boolean on = !Orion.isLocked(p);
            Orion.setLocked(p, on);
            a.toast(on ? "lock" : "lock-open", n + (on ? " bloqueada con PIN" : " desbloqueada"));
            buildDock();
        }});
    }

    // ---------- widgets ----------
    View sysCard() {
        LinearLayout c = Ui.card(a, null, null); Ui.suelta(c); // el satelite se mueve todo el tiempo
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(Ui.dp(10), Ui.dp(8), Ui.dp(12), Ui.dp(8));
        orbit = new OrbitView(a);
        c.addView(orbit, Ui.lp(Ui.dp(86), Ui.dp(86)));
        LinearLayout t = Ui.quieta(Ui.col(a));
        t.setPadding(Ui.dp(10), 0, 0, 0);
        String[] n = {"RAM", "Almac.", "Térmico"};
        int[] col = {Ui.violet, Ui.blue, 0xFF22D3EE};
        for (int i = 0; i < 3; i++) {
            LinearLayout r = Ui.row(a);
            View d = new View(a); d.setBackground(Ui.round(col[i], 3));
            r.addView(d, Ui.lp(Ui.dp(6), Ui.dp(6)));
            r.addView(Ui.line(a, Ui.body, 10, Ui.TXT3, "  " + n[i]), Ui.lp(0, -2, 1));
            t.addView(r);
            sysVals[i] = Ui.line(a, Ui.semi, 11.5f, Ui.TXT, "—");
            t.addView(sysVals[i], Ui.lpm(-2, -2, Ui.dp(12), 0, 0, Ui.dp(3)));
        }
        c.addView(t, Ui.lp(0, -2, 1));
        Ui.focusCard(c, 1.03f);
        c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.showDesk(2, true); } });
        return c;
    }

    View nowPlayingCard() {
        LinearLayout c = Ui.card(a, "music", "Reproduciendo"); npCardV = c;
        LinearLayout r = Ui.row(a);
        npArt = new ImageView(a);
        npArt.setBackground(Ui.round(0x1AFFFFFF, 10));
        npArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        npArt.setClipToOutline(true);
        npArt.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        r.addView(npArt, Ui.lp(Ui.dp(40), Ui.dp(40)));
        LinearLayout t = Ui.col(a);
        t.setPadding(Ui.dp(10), 0, 0, 0);
        npTitle = Ui.line(a, Ui.medium, 13, Ui.TXT, "");
        npSub = Ui.line(a, Ui.body, 10.5f, Ui.TXT3, "");
        t.addView(npTitle); t.addView(npSub, Ui.lpm(-2, -2, 0, Ui.dp(3), 0, 0));
        r.addView(t, Ui.lp(0, -2, 1));
        c.addView(r, Ui.lpm(-1, -2, 0, Ui.dp(10), 0, 0));
        Ui.focusCard(c, 1.03f);
        c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (Media.current != null && !Media.title.isEmpty()) Media.cmd("toggle"); else if (medias != null) { Item q = Historial.ficha(a, medias); if (q != null) a.launch(q); } else a.toast("music", Media.available ? "No hay nada reproduciéndose" : "Falta el permiso de Reproduciendo ahora"); } });
        c.setOnKeyListener(new View.OnKeyListener() { public boolean onKey(View v, int k, android.view.KeyEvent e) {
            if (e.getAction() != android.view.KeyEvent.ACTION_DOWN || Media.current == null) return false;
            if (k == android.view.KeyEvent.KEYCODE_MEDIA_NEXT) { Media.cmd("next"); return true; }
            if (k == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS) { Media.cmd("prev"); return true; }
            return false;
        }});
        updateMedia();
        return c;
    }

    /** sin nada puesto, el widget ofrece lo ultimo que quedo a medias */
    private Historial.Visto medias; private int vueltaM;
    private void npCabeza(String t) { try { ((TextView) ((LinearLayout) npCardV.getTag(R.id.card_header)).getChildAt(2)).setText(t.toUpperCase(new java.util.Locale("es"))); } catch (Exception ignored) { } }
    private void medias() {
        final int yo = ++vueltaM; if (Orion.guest()) { medias = null; npCabeza("Reproduciendo"); return; }
        new Thread(new Runnable() { public void run() { final Historial.Visto u = Historial.ultimo(); final android.graphics.Bitmap b = u == null ? null : Historial.imagen(u); h.post(new Runnable() { public void run() {
            if (yo != vueltaM || Media.current != null && !Media.title.isEmpty()) return; medias = u; npCabeza(u == null ? "Reproduciendo" : "Continuar viendo"); if (u == null) return; String app = Historial.etiqueta(u.pkg); npTitle.setText(u.titulo.isEmpty() ? app : u.titulo); npSub.setText(u.dura > 0 ? app + " · vas por el " + u.avance() + " %" : app); if (b != null) { npArt.setImageBitmap(b); npArt.clearColorFilter(); npArt.setPadding(0, 0, 0, 0); }
        } }); } }, "medias").start();
    }

    void updateMedia() {
        if (npTitle == null) return;
        if (Media.current == null || Media.title.isEmpty() && !Media.playing) {
            npTitle.setText("Nada sonando");
            npSub.setText(Media.available ? "Spotify, YouTube, Netflix…" : "Permiso pendiente");
            npArt.setImageBitmap(Ui.icon(a, "music"));
            npArt.setColorFilter(Ui.TXT3);
            npArt.setPadding(Ui.dp(10), Ui.dp(10), Ui.dp(10), Ui.dp(10)); medias();
        } else { medias = null; npCabeza("Reproduciendo");
            npTitle.setText((Media.playing ? "▶ " : "❚❚ ") + (Media.title.isEmpty() ? Media.appName : Media.title));
            npSub.setText(Media.artist.isEmpty() ? Media.appName : Media.artist + " · " + Media.appName);
            if (Media.art != null) { npArt.setImageBitmap(Media.art); npArt.clearColorFilter(); npArt.setPadding(0, 0, 0, 0); }
        }
    }

    View notesCard() {
        LinearLayout c = Ui.card(a, "sticky-note", "Notas");
        notesCount = Ui.line(a, Ui.medium, 14, Ui.TXT, "");
        c.addView(notesCount, Ui.lpm(-2, -2, 0, Ui.dp(10), 0, Ui.dp(3)));
        notesPrev = Ui.line(a, Ui.body, 10.5f, Ui.TXT3, "");
        c.addView(notesPrev);
        Ui.focusCard(c, 1.03f);
        c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.openNotes(); } });
        updateNotes();
        return c;
    }

    void updateNotes() {
        if (notesCount == null) return;
        JSONArray n = Orion.notes();
        int pend = 0; String last = "";
        for (int i = 0; i < n.length(); i++) { JSONObject o = n.optJSONObject(i); if (!o.optBoolean("hecha")) { pend++; last = o.optString("texto"); } }
        notesCount.setText(pend == 0 ? "Todo al día" : pend + (pend == 1 ? " pendiente" : " pendientes"));
        notesPrev.setText(pend == 0 ? "Mandalas desde el celular" : last);
    }

    /** la barra de nuevo, con sus iconos y su forma, sin rehacer la pantalla */
    void barra() { if (dock == null) return; int fb = Estilo.n("barra_fondo", 65); dock.setBackground(fb < 4 ? null : Ui.round(Math.round(fb * 2.55f) << 24 | 0x0A0E1C, 22, 0x26FFFFFF)); boolean tenia = dock.hasFocus(); int i = tenia ? docks.indexOf(dock.findFocus()) : -1; dock.setTag(null); buildDock(); if (tenia && !docks.isEmpty()) docks.get(Math.max(0, Math.min(i, docks.size() - 1))).requestFocus(); }

    private TextView clT, clD; private ImageView clI;
    View climaCard() {
        LinearLayout c = Ui.card(a, "cloud-sun", "Clima"), r = Ui.row(a); clI = Ui.iconView(a, "cloud-sun", Ui.accentText); r.addView(clI, Ui.lp(Ui.dp(34), Ui.dp(34))); LinearLayout t = Ui.col(a); t.setPadding(Ui.dp(12), 0, 0, 0); clT = Ui.line(a, Ui.light, 27, Ui.TXT, wTemp); clD = Ui.line(a, Ui.body, 11, Ui.TXT3, wDesc); t.addView(clT); t.addView(clD, Ui.lpm(-2, -2, 0, Ui.dp(1), 0, 0)); r.addView(t, Ui.lp(0, -2, 1)); c.addView(r, Ui.lpm(-1, -2, 0, Ui.dp(9), 0, 0));
        Ui.focusCard(c, 1.03f); c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { wAt = 0; weather(); a.toast("cloud-sun", "Actualizando el clima"); } }); return c;
    }
    View fraseCard() {
        String s = Estilo.s("frase", ""); LinearLayout c = Ui.card(a, null, null); c.setGravity(Gravity.CENTER_VERTICAL); TextView t = Ui.text(a, Ui.medium, s.length() > 46 ? 13.5f : s.length() > 22 ? 16 : 20, Ui.TXT); t.setMaxLines(3); t.setLineSpacing(Ui.dp(2), 1f); t.setText(s.isEmpty() ? "Escribí tu frase desde el celular" : s); c.addView(t, Ui.lp(-1, -2)); Ui.focusCard(c, 1.03f); return c;
    }
    View fotoCard() {
        final FrameLayout c = new FrameLayout(a); c.setBackground(Ui.round(Ui.CARD, Ui.RADIO, Ui.STROKE)); c.setOutlineProvider(ViewOutlineProvider.BACKGROUND); c.setClipToOutline(true); final String m = Estilo.s("marco", ""); final ImageView iv = new ImageView(a); iv.setScaleType(ImageView.ScaleType.CENTER_CROP); c.addView(iv, Ui.flp(-1, -1, Gravity.CENTER));
        if (m.isEmpty()) { TextView t = Ui.text(a, Ui.medium, 13, Ui.TXT2); t.setGravity(Gravity.CENTER); t.setText("Elegí una foto\ndesde el celular"); c.addView(t, Ui.flp(-2, -2, Gravity.CENTER)); } else new Thread(new Runnable() { public void run() { final android.graphics.Bitmap b = android.graphics.BitmapFactory.decodeFile(new java.io.File(Estilo.dir(), m).getPath()); h.post(new Runnable() { public void run() { if (b != null) iv.setImageBitmap(b); } }); } }, "marco").start();
        final View aro = new View(a); aro.setBackground(Ui.round(0, Ui.RADIO)); ((android.graphics.drawable.GradientDrawable) aro.getBackground()).setStroke(Ui.dp(2), 0xE6FFFFFF); aro.setAlpha(0f); c.addView(aro, Ui.flp(-1, -1, Gravity.CENTER)); c.setFocusable(true); Comp.sinRealce(c); c.setClickable(true);
        c.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) { aro.animate().alpha(has ? 1f : 0f).setDuration(150).start(); v.animate().scaleX(has ? 1.03f : 1f).scaleY(has ? 1.03f : 1f).setDuration(200).start(); } }); return c;
    }

    View netCard() {
        LinearLayout c = Ui.card(a, "radar", "Red");
        netBig = Ui.line(a, Ui.medium, 14, Ui.TXT, "—");
        netSub = Ui.line(a, Ui.body, 10.5f, Ui.TXT3, "");
        c.addView(netBig, Ui.lpm(-2, -2, 0, Ui.dp(10), 0, Ui.dp(3)));
        c.addView(netSub);
        netSpark = new Spark(a, 30, 0xFF7DD3FC);
        c.addView(netSpark, Ui.lpm(-1, 0, 0, Ui.dp(4), 0, 0));
        ((LinearLayout.LayoutParams) netSpark.getLayoutParams()).weight = 1;
        Ui.focusCard(c, 1.03f);
        c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { a.showDesk(1, true); } });
        return c;
    }

    @Override View first() { return firstDock != null ? firstDock : npCard; }

    void tick() {
        Date now = new Date();
        Locale es = new Locale("es", "AR");
        String hf = (Estilo.b("h24", true) ? "HH:mm" : "h:mm") + (Estilo.b("segundos", false) ? ":ss" : ""), ho = new SimpleDateFormat(hf, es).format(now); if (!ho.contentEquals(clock.getText())) { clock.setText(ho); if ("degrade".equals(Estilo.s("reloj_color", "blanco"))) Ui.gradientText(clock, Ui.mix(Ui.violet, 0xFFFFFFFF, .22f), Ui.mix(Ui.blue, 0xFFFFFFFF, .22f)); }
        over.setText(new SimpleDateFormat("EEEE d 'de' MMMM", es).format(now).toUpperCase(es));
        JSONObject ini = Orion.cfg.optJSONObject("inicio"); String propio = ini == null ? "" : ini.optString("saludo").trim();
        greet.setText(!propio.isEmpty() ? propio : Orion.greeting() + (Orion.cfg.optString("operador").isEmpty() ? "" : ", " + Orion.cfg.optString("operador")));
        greet.post(new Runnable() { public void run() { Ui.gradientText(greet, 0xFFFFFFFF, Ui.accentText); } });
    }

    @Override void start() {
        super.start();
        orbit.setRunning(true);
        if (orbe != null) { orbe.correr(true); orbe.estado(Cerebro.estado); }
        every(Estilo.b("segundos", false) ? 1000 : 15000, new Runnable() { public void run() { tick(); } });
        every(6000, new Runnable() { public void run() { refresh(); } });
        if (wAt == 0) try { String[] u = Orion.str("clima_ult", "").split("\\|"); if (u.length > 1 && System.currentTimeMillis() - Long.parseLong(u[0]) < 3 * 3600000L) { wTemp = u[1]; wDesc = u.length > 2 ? u[2] : ""; } } catch (Exception ignored) { } /* mientras llega el de ahora */ if (System.currentTimeMillis() - wAt > 30 * 60000) weather(); showWeather();
        updateMedia();
        updateNotes();
    }
    @Override void stop() { super.stop(); if (orbit != null) orbit.setRunning(false); if (orbe != null) orbe.correr(false); }

    void refresh() {
        a.bgRun(new Runnable() { public void run() {
            final JSONObject w = Net.wifi(a), m = Sys.mem(a), th = Sys.thermal(a);
            final long[] st = Sys.storage();
            final float ping = Net.ping(Net.gateway);
            final long[] tr = Net.traffic();
            h.post(new Runnable() { public void run() {
                if (!running) return;
                String ssid = w.optString("ssid");
                ((TextView) wifiChip.getTag()).setText((ssid.isEmpty() ? w.optString("tipo", "Red") : ssid.length() > 18 ? ssid.substring(0, 18) + "…" : ssid));
                ((TextView) pingChip.getTag()).setText(ping < 0 ? "sin respuesta" : Math.round(ping) + " ms");
                long free = m.optLong("libre"), tot = Math.max(1, m.optLong("total"));
                ((TextView) ramChip.getTag()).setText((free / 1048576) + " MB libres");
                ramChip.setBackground(Ui.round(m.optBoolean("alerta") ? 0x33F87171 : 0x1FFFFFFF, 20, 0x14FFFFFF));
                int ts = th.optInt("estado");
                float heat = th.has("temp") ? (float) Math.min(1, th.optDouble("temp") / 90.0) : (ts + 1) / 7f;
                orbit.setValues((tot - free) / (float) tot, (st[0] - st[1]) / (float) Math.max(1, st[0]), heat);
                sysVals[0].setText((tot - free) / 1048576 + " / " + tot / 1048576 + " MB");
                sysVals[1].setText(Sys.gb(st[0] - st[1]) + " / " + Sys.gb(st[0]) + " GB");
                sysVals[2].setText(th.has("temp") ? Math.round(th.optDouble("temp")) + " °C" : th.optString("nombre", "Normal"));
                if (netBig != null) {
                    netBig.setText(w.optInt("calidad") + " % · " + (ping >= 0 ? Math.round(ping) + " ms" : "—"));
                    netSub.setText(Lan.lastScan > 0 ? Lan.online() + " equipos en tu red" : w.optString("ip"));
                    if (lastTraffic != null) netSpark.push((tr[0] - lastTraffic[0]) / 6f);
                }
                lastTraffic = tr;
            }});
        }});
    }

    void showWeather() { orbit.setCenter(wTemp, ""); ((TextView) wxChip.getTag()).setText(wTemp + (wDesc.isEmpty() ? "" : " " + wDesc)); if (clT != null) { clT.setText(wTemp); clD.setText(wDesc); } }

    void weather() {
        a.bgRun(new Runnable() { public void run() {
            try {
                Object[] lu = Tele.lugar(); if (lu == null) throw new Exception("sin lugar"); double lat = (Double) lu[0], lon = (Double) lu[1]; HttpURLConnection c = (HttpURLConnection) new URL(String.format(Locale.ROOT, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code", lat, lon)).openConnection();
                c.setConnectTimeout(6000); c.setReadTimeout(6000);
                JSONObject j = new JSONObject(Orion.read(c.getInputStream())).getJSONObject("current");
                wTemp = Math.round(j.getDouble("temperature_2m")) + "°";
                wDesc = wname(j.getInt("weather_code"));
                wAt = System.currentTimeMillis(); wMal = 0; Orion.prefs.edit().putString("clima_ult", wAt + "|" + wTemp + "|" + wDesc).apply();
            } catch (Exception e) { final int n = wMal++; if (n < 8) h.postDelayed(new Runnable() { public void run() { if (running) weather(); } }, Math.min(300000, 12000L << n)); }
            h.post(new Runnable() { public void run() { showWeather(); } });
        }});
    }
    static String wname(int c) {
        if (c == 0) return "despejado"; if (c <= 2) return "algo nublado"; if (c == 3) return "nublado"; if (c == 45 || c == 48) return "niebla";
        if (c >= 51 && c <= 57) return "llovizna"; if (c >= 61 && c <= 67) return "lluvia"; if (c >= 71 && c <= 77) return "nieve";
        if (c >= 80 && c <= 82) return "chaparrones"; if (c >= 95) return "tormenta"; return "variable";
    }

    @Override void event(String what, Object data) {
        if ("ia".equals(what) && orbe != null) orbe.estado(Cerebro.estado);
        if ("media".equals(what) || "vistos".equals(what)) updateMedia();
        else if ("notes".equals(what)) updateNotes();
        else if ("modes".equals(what) && ("lock".equals(data) || "pin".equals(data))) buildDock();
    }
}
