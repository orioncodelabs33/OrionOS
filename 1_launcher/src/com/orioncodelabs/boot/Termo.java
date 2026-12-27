package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import org.json.JSONObject;

/** Temperatura de un nodo de Orion IA: fria = queda mucho cupo, caliente = se esta por agotar. */
final class Termo extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG); private JSONObject o; private float v = 0; private final boolean corto; private final RectF r = new RectF();
    static final int[] COL = {0xFF38BDF8, 0xFF22D3AA, 0xFFFACC15, 0xFFFB923C, 0xFFEF4444};
    Termo(Context c, JSONObject o, boolean corto) { super(c); this.corto = corto; t.setTypeface(Ui.semi); poner(o); }
    void poner(JSONObject x) { o = x == null ? new JSONObject() : x; invalidate(); }
    static int color(float k) { k = Math.max(0, Math.min(.999f, k)) * (COL.length - 1); int i = (int) k; return Ui.mix(COL[i], COL[i + 1], k - i); }
    static String detalle(JSONObject o) {
        if ("sin clave".equals(o.optString("nivel"))) return "Sin clave"; int q = o.optInt("quedan"), de = o.optInt("de"); long e = o.optLong("enfria"); String s = "Quedan unas " + q + " de " + de + " consultas";
        if (o.has("voz_de")) s += "  ·  voz " + o.optInt("voz_quedan") + "/" + o.optInt("voz_de"); if (o.optLong("pausa") > 0) return "Descansa " + o.optLong("pausa") + " s  ·  " + s.toLowerCase(java.util.Locale.ROOT); if (e > 0 && o.optInt("pct") > 60) s += "  ·  se enfría en " + (e >= 90 ? Math.round(e / 60f) + " h" : Math.max(1, e) + " min"); return s;
    }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), d = Ui.dp(1), k = o.optInt("pct") / 100f; v += (k - v) * .18f; if (Math.abs(k - v) > .004f) postInvalidateOnAnimation();
        t.setTextSize(Ui.dp(11)); t.setColor(Ui.TXT2); t.setTypeface(Ui.medium); c.drawText("Temperatura de la IA", 0, 11 * d, t);
        String g = "sin clave".equals(o.optString("nivel")) ? "—" : o.optInt("grados") + "°  " + mayus(o.optString("nivel")); t.setTypeface(Ui.semi); t.setColor(color(v)); t.setTextAlign(Paint.Align.RIGHT); c.drawText(g, w, 11 * d, t); t.setTextAlign(Paint.Align.LEFT);
        float y = 18 * d, a = 7 * d; r.set(0, y, w, y + a); p.setShader(null); p.setColor(0x22FFFFFF); c.drawRoundRect(r, a, a, p); float x = Math.max(a, w * Math.max(.04f, v));
        p.setShader(new LinearGradient(0, 0, w, 0, COL, null, Shader.TileMode.CLAMP)); r.set(0, y, x, y + a); c.drawRoundRect(r, a, a, p); p.setShader(null); p.setColor(0x55FFFFFF & (0x00FFFFFF & color(v)) | 0x55000000); c.drawCircle(x - a / 2, y + a / 2, a * 1.25f, p); p.setColor(0xFFFFFFFF); c.drawCircle(x - a / 2, y + a / 2, a * .5f, p);
        t.setTypeface(Ui.body); t.setTextSize(Ui.dp(corto ? 9.5f : 10.5f)); t.setColor(Ui.TXT3); c.drawText(detalle(o), 0, 40 * d, t);
    }
    static String mayus(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
}
