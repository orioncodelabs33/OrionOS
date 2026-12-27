package com.orioncodelabs.boot;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/** Algo que se puede abrir desde OrionOS: app, PC, entrada HDMI, accion o intent propio. */
final class Item {
    String type = "app", title = "", sub = "", pkg, input, action, iconName, voice;
    Intent intent;
    Drawable icon, banner;
    int color = 0;

    static Item app(Context c, String pkg) {
        PackageManager pm = c.getPackageManager();
        Intent li = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (li == null) li = pm.getLaunchIntentForPackage(pkg);
        if (li == null) return null;
        Item x = new Item();
        x.pkg = pkg; x.intent = li;
        try { x.title = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString(); } catch (Exception e) { x.title = pkg; }
        try { x.icon = pm.getApplicationIcon(pkg); } catch (Exception ignored) { }
        try { x.banner = pm.getApplicationBanner(pkg); } catch (Exception ignored) { }
        x.title = Estilo.nombre(pkg, x.title); Drawable mio = Estilo.icono(c, pkg); if (mio != null) { x.icon = mio; x.banner = null; }
        x.color = Ui.dominant(x.icon, Ui.violet);
        x.voice = Orion.voiceFor(pkg);
        x.sub = "Abriendo";
        return x;
    }

    static Item pc() {
        Item x = new Item();
        x.type = "pc"; x.title = "Estación de trabajo"; x.input = Orion.pcInput(); x.sub = Tele.nombreEntrada(x.input) + " · tu PC"; x.iconName = "monitor"; x.voice = "v_pc";
        x.color = Ui.violet;
        return x;
    }

    static Item from(Context c, JSONObject o) {
        if (o == null) return null;
        String t = o.optString("tipo", "app");
        Item x;
        switch (t) {
            case "app": x = app(c, o.optString("paquete")); if (x == null) return null; break;
            case "accion":
                if ("arrancar".equals(o.optString("accion")) || "pc".equals(o.optString("accion"))) { x = pc(); if (x.input.isEmpty()) return null; break; }
                x = new Item(); x.type = "accion"; x.action = o.optString("accion");
                if ("ajustes".equals(x.action)) {
                    x.title = "Ajustes"; x.iconName = "sliders-horizontal"; x.voice = "v_ajustes"; x.color = 0xFF64748B;
                    try { x.icon = c.getPackageManager().getApplicationIcon("com.android.tv.settings"); } catch (Exception ignored) { }
                }
                break;
            case "entrada":
                x = new Item(); x.type = "entrada"; x.input = o.has("hdmi") ? Tele.entrada(o.optInt("hdmi")) : o.optString("entrada"); if (x.input == null || x.input.isEmpty()) return null; x.iconName = "cable"; x.color = 0xFF0EA5E9;
                x.title = o.optString("titulo", "HDMI"); x.sub = "Entrada externa";
                if (x.input.equals(Tele.entrada(1))) x.voice = "v_hdmi1";
                break;
            case "intent":
                x = new Item(); x.type = "intent"; x.iconName = o.optString("icono", "zap"); x.color = 0xFF8B5CF6;
                Intent i = new Intent();
                if (o.has("accion_android")) i.setAction(o.optString("accion_android"));
                if (o.has("uri")) i.setData(Uri.parse(o.optString("uri")));
                if (o.has("componente")) { ComponentName cn = ComponentName.unflattenFromString(o.optString("componente")); if (cn != null) i.setComponent(cn); }
                if (o.has("paquete")) i.setPackage(o.optString("paquete"));
                x.intent = i;
                break;
            default: return null;
        }
        if (o.has("titulo")) x.title = o.optString("titulo");
        if (o.has("subtitulo")) x.sub = o.optString("subtitulo");
        if (o.has("color")) x.color = Ui.color(o.optString("color"), x.color);
        if (o.has("voz")) x.voice = o.optString("voz");
        return x;
    }

    /** si hay algo propio para hacer al abrirla, va en lugar de la pantalla normal */
    Runnable hace;
    void perform(Context c) {
        switch (type) {
            case "pc": case "entrada": Orion.switchInput(c, input); break;
            case "accion": if ("ajustes".equals(action)) Orion.start(c, new Intent(android.provider.Settings.ACTION_SETTINGS)); break;
            default: if (hace != null) hace.run(); else if (intent != null) Orion.start(c, new Intent(intent));
        }
    }

    /** tile de app estilo tarjeta (banner 16:9 o icono sobre su color) con aro de foco */
    View tile(Context c, int wDp, int hDp, boolean label) {
        LinearLayout col = Ui.col(c);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout box = new FrameLayout(c);
        boolean special = icon == null && iconName != null;
        if (special) box.setBackground(Ui.grad(Ui.mix(color, 0xFFFFFFFF, 0.05f), Ui.mix(color, 0xFF0A0C18, 0.55f), 16));
        else box.setBackground(Ui.grad(Ui.mix(color, 0xFF0A0C18, 0.55f), Ui.mix(color, 0xFF05060B, 0.8f), 16));
        box.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        box.setClipToOutline(true);
        Comp.sombra(box, color == 0 ? Ui.violet : color, color == 0 ? Ui.violet : color);
        if (banner != null) {
            ImageView iv = new ImageView(c); iv.setImageDrawable(banner); iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            box.addView(iv, Ui.flp(-1, -1, Gravity.CENTER));
        } else if (icon != null) {
            ImageView iv = new ImageView(c); iv.setImageDrawable(icon); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            box.addView(iv, Ui.flp(Ui.dp(hDp * 0.58f), Ui.dp(hDp * 0.58f), Gravity.CENTER));
        } else {
            LinearLayout in = Ui.row(c);
            in.addView(Ui.iconView(c, iconName == null ? "app-window" : iconName, 0xFFFFFFFF), Ui.lp(Ui.dp(22), Ui.dp(22)));
            if ("pc".equals(type)) {
                LinearLayout t = Ui.col(c);
                t.setPadding(Ui.dp(10), 0, 0, 0);
                t.addView(Ui.line(c, Ui.medium, 12.5f, 0xFFFFFFFF, "Mi PC"));
                t.addView(Ui.line(c, Ui.body, 10, 0xCCFFFFFF, "HDMI 2"));
                in.addView(t);
            }
            box.addView(in, Ui.flp(-2, -2, Gravity.CENTER));
        }
        View ring = new View(c);
        ring.setBackground(Ui.round(0x00000000, 16, 0));
        ((android.graphics.drawable.GradientDrawable) ring.getBackground()).setStroke(Ui.dp(2.2f), 0xFFFFFFFF);
        ring.setAlpha(0f);
        box.addView(ring, Ui.flp(-1, -1, Gravity.CENTER));
        box.setTag(ring);
        col.addView(box, Ui.lp(Ui.dp(wDp), Ui.dp(hDp)));
        if (label) {
            TextView l = Ui.line(c, Ui.body, 11.5f, Ui.TXT3, title);
            l.setGravity(Gravity.CENTER);
            col.addView(l, Ui.lpm(Ui.dp(wDp), -2, 0, Ui.dp(8), 0, 0));
            col.setTag(l);
        }
        return col;
    }
}
