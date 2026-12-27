package com.orioncodelabs.boot;

import com.orioncodelabs.ia.Ia;
import com.orioncodelabs.ia.Timbre;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;

/** Orion graba solo las frases que le faltan cuando la voz en vivo tiene cupo de sobra. Cada frase se graba una vez y queda para siempre. */
final class Grabador {
    private static volatile boolean corre; private static long proximo; private static boolean limpio;
    static File carpeta() { File d = new File(Orion.app.getFilesDir(), "frases"); d.mkdirs(); return d; }
    static File archivo(String id) { return new File(carpeta(), id + ".wav"); }
    private static JSONObject lista() throws Exception { return new JSONObject(Orion.read(Orion.app.getAssets().open("ia/pendientes.json"))); }
    static int faltan() { try { JSONArray l = lista().getJSONArray("lotes"); int n = 0; for (int i = 0; i < l.length(); i++) if (!hecho(l.getJSONObject(i))) n += l.getJSONObject(i).getJSONArray("ids").length(); return n; } catch (Exception e) { return 0; } }
    private static boolean hecho(JSONObject lote) throws Exception { JSONArray a = lote.getJSONArray("ids"); for (int i = 0; i < a.length(); i++) if (!archivo(a.getString(i)).exists() && Voz.raw(a.getString(i)) == 0) return false; return true; }

    /** se llama cada 5 segundos; solo trabaja si sobra cupo, nadie habla y paso un rato desde el ultimo intento */
    static void revisar() {
        long t = System.currentTimeMillis(); if (corre || t < proximo) return; proximo = t + 240000; if (!limpio) { limpio = true; File[] v = carpeta().listFiles(); if (v != null) for (File x : v) if (Voz.raw(x.getName().replace(".wav", "")) != 0) x.delete(); } // ya vienen en la app
        if (Orion.str("grabado_v", "").equals(Orion.VERSION) || !Orion.flag("grabar_solo", true) || !Ia.VOZ_ORION.equals(Voz.voz()) || Cerebro.ia == null || !Cerebro.ia.tiene(Ia.GEMINI) || faltan() == 0 || Voz.hablando || !"reposo".equals(Cerebro.estado)) return;
        if (Cerebro.ia.temperatura(Ia.GEMINI).optInt("voz_quedan") < 7) return;
        corre = true; new Thread(new Runnable() { public void run() { try { String r = grabar(1); Orion.log("grabador: " + r); } catch (Exception e) { Orion.log("grabador: " + e.getMessage()); } finally { corre = false; } } }, "grabador").start();
    }
    /** graba hasta n lotes; devuelve un resumen */
    static String grabar(int n) throws Exception {
        JSONObject o = lista(); JSONArray l = o.getJSONArray("lotes"); int nuevas = 0, mal = 0, quedan = 0;
        for (int i = 0; i < l.length(); i++) {
            JSONObject x = l.getJSONObject(i); if (hecho(x)) continue; if (n-- <= 0) { quedan += x.getJSONArray("ids").length(); continue; }
            JSONArray ids = x.getJSONArray("ids"), tx = x.getJSONArray("textos"); StringBuilder b = new StringBuilder(); for (int k = 0; k < tx.length(); k++) b.append(k > 0 ? "\n\n" : "").append(tx.getString(k));
            byte[] w; try { w = Cerebro.ia.hablar(b.toString(), Ia.VOZ_ORION, o.optString("estilo")); } catch (java.io.IOException e) { proximo = System.currentTimeMillis() + 3 * 3600000L; return nuevas + " frases nuevas. Sin cupo de voz por ahora: sigo solo cuando se renueve."; }
            short[][] c = Timbre.cortar(Timbre.leer(w), ids.length()); w = null; if (c == null) { mal++; quedan += ids.length(); Orion.log("grabador: el lote " + i + " no se pudo separar, lo repito después"); continue; }
            for (int k = 0; k < c.length; k++) { File f = archivo(ids.getString(k)), p = new File(f.getPath() + ".tmp"); try (FileOutputStream s = new FileOutputStream(p)) { s.write(Timbre.escribir(Timbre.aplicar(c[k]))); } p.renameTo(f); nuevas++; }
        }
        if (quedan == 0 && mal == 0) Orion.prefs.edit().putString("grabado_v", Orion.VERSION).apply(); return nuevas + " frases nuevas, faltan " + quedan + ".";
    }
}
