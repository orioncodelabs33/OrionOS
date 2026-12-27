package com.orioncodelabs.boot;

import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** Panel de notas/misiones del celular (con borrar), portapapeles compartido y atajos rapidos. */
final class NotesSheet implements Orion.Listener {
    final LauncherActivity a;
    LinearLayout list, body;
    TextView clip;

    NotesSheet(LauncherActivity a) { this.a = a; }

    View build() {
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        body = Ui.col(a);
        sv.addView(body);
        sv.setTag(this);
        body.addView(Ui.line(a, Ui.medium, 22, Ui.TXT, "Notas y misiones"));
        body.addView(Ui.line(a, Ui.body, 12, Ui.TXT3, "OK marca como hecha · ▶ y OK para borrar"), Ui.lpm(-2, -2, 0, Ui.dp(4), 0, Ui.dp(14)));
        list = Ui.col(a);
        body.addView(list);
        TextView ct = Ui.line(a, Ui.semi, 10.5f, Ui.TXT3, "PORTAPAPELES COMPARTIDO");
        ct.setLetterSpacing(0.14f);
        body.addView(ct, Ui.lpm(-2, -2, Ui.dp(2), Ui.dp(14), 0, Ui.dp(8)));
        LinearLayout cb = Ui.col(a);
        cb.setBackground(Ui.round(0x14FFFFFF, 16));
        cb.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12));
        clip = Ui.text(a, Ui.body, 12.5f, Ui.TXT);
        clip.setMaxLines(4);
        cb.addView(clip);
        cb.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, "OK: copiar en la TV para pegarlo en cualquier app"), Ui.lpm(-2, -2, 0, Ui.dp(6), 0, 0));
        cb.setFocusable(true); Comp.sinRealce(cb);
        rowFocus(cb);
        cb.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (!Orion.sharedClip.isEmpty()) { Orion.setClip(Orion.sharedClip); a.toast("clipboard", "Copiado en la TV"); } } });
        body.addView(cb);
        render();
        return sv;
    }

    void render() {
        list.removeAllViews();
        JSONArray n = Orion.notes();
        if (n.length() == 0) {
            LinearLayout e = Ui.col(a);
            e.setBackground(Ui.round(0x0FFFFFFF, 16));
            e.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
            e.addView(Ui.line(a, Ui.medium, 14, Ui.TXT, "Sin notas todavía"));
            TextView t = Ui.text(a, Ui.body, 11.5f, Ui.TXT3);
            t.setText("Desde el celular abrí http://" + Net.ip + ":" + LinkServer.PORT + " y mandá notas, misiones o texto para el portapapeles.");
            e.addView(t, Ui.lpm(-1, -2, 0, Ui.dp(6), 0, 0));
            e.setFocusable(true); Comp.sinRealce(e);
            rowFocus(e);
            list.addView(e);
        }
        for (int i = n.length() - 1; i >= 0; i--) {
            final JSONObject o = n.optJSONObject(i);
            final boolean done = o.optBoolean("hecha");
            LinearLayout r = Ui.row(a);
            LinearLayout main = Ui.row(a);
            main.setBackground(Ui.round(0x14FFFFFF, 16));
            main.setPadding(Ui.dp(12), Ui.dp(11), Ui.dp(12), Ui.dp(11));
            main.addView(Ui.iconView(a, done ? "circle-check" : "mision".equals(o.optString("tipo")) ? "flag" : "sticky-note", done ? Ui.OK : Ui.accentText), Ui.lp(Ui.dp(17), Ui.dp(17)));
            LinearLayout t = Ui.col(a);
            t.setPadding(Ui.dp(11), 0, 0, 0);
            TextView tx = Ui.text(a, Ui.medium, 13, done ? Ui.TXT3 : Ui.TXT);
            tx.setText(o.optString("texto"));
            tx.setMaxLines(3);
            if (done) tx.setPaintFlags(tx.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            t.addView(tx);
            t.addView(Ui.line(a, Ui.body, 10.5f, Ui.TXT3, ("mision".equals(o.optString("tipo")) ? "Misión" : "Nota") + " · " + o.optString("de") + " · " + Orion.ago(o.optLong("ts"))), Ui.lpm(-2, -2, 0, Ui.dp(3), 0, 0));
            main.addView(t, Ui.lp(0, -2, 1));
            main.setFocusable(true); Comp.sinRealce(main);
            rowFocus(main);
            main.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Orion.toggleNote(o.optString("id")); } });
            r.addView(main, Ui.lp(0, -2, 1));
            ImageView del = Ui.iconView(a, "trash-2", Ui.TXT2);
            del.setBackground(Ui.round(0x14FFFFFF, 14));
            del.setPadding(Ui.dp(12), Ui.dp(12), Ui.dp(12), Ui.dp(12));
            del.setFocusable(true); Comp.sinRealce(del);
            del.setClickable(true);
            del.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View v, boolean has) {
                v.setBackground(Ui.round(has ? Ui.BAD : 0x14FFFFFF, 14));
                ((ImageView) v).setColorFilter(has ? 0xFFFFFFFF : Ui.TXT2);
            }});
            del.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Orion.delNote(o.optString("id")); a.toast("trash-2", "Nota borrada"); } });
            r.addView(del, Ui.lpm(Ui.dp(44), Ui.dp(44), Ui.dp(8), 0, 0, 0));
            list.addView(r, Ui.lpm(-1, -2, 0, 0, 0, Ui.dp(8)));
        }
        clip.setText(Orion.sharedClip.isEmpty() ? "Vacío. Enviá texto desde el celular." : Orion.sharedClip);
    }

    void rowFocus(View v) {
        v.setClickable(true);
        v.setOnFocusChangeListener(new View.OnFocusChangeListener() { public void onFocusChange(View x, boolean has) {
            x.setForeground(has ? Ui.round(0x00000000, 16, 0) : null);
            if (has) ((android.graphics.drawable.GradientDrawable) x.getForeground()).setStroke(Ui.dp(2), 0xFFFFFFFF);
        }});
    }

    @Override public void onOrion(String what, Object data) {
        if ("notes".equals(what) || "clip".equals(what)) {
            render();
            View f = LauncherActivity.firstFocusable(list);
            if (a.getCurrentFocus() == null && f != null) f.requestFocus();
        }
    }
}
