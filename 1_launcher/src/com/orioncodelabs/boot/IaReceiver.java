package com.orioncodelabs.boot;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/** Carga de claves y pruebas desde la PC. Solo lo puede usar ADB (protegido con el permiso DUMP). La clave nunca se escribe en el registro. */
public class IaReceiver extends BroadcastReceiver {
    @Override public void onReceive(final Context c, final Intent i) {
        Cerebro.init(c); final String a = String.valueOf(i.getAction()); final PendingResult pr = goAsync(); final boolean[] ya = {false};
        final Runnable tarde = new Runnable() { public void run() { fin(pr, ya, 2, "sigue en curso: mirar el registro"); } }; Orion.main.postDelayed(tarde, a.endsWith("IA_ESTADO") ? 8000 : 48000);
        new Thread(new Runnable() { public void run() {
            try {
                if (a.endsWith("IA_CLAVE")) {
                    String prov = i.getStringExtra("prov"), k = i.getStringExtra("clave");
                    if (prov == null || prov.isEmpty()) prov = com.orioncodelabs.ia.Ia.deQuien(k); if (com.orioncodelabs.ia.Prov.de(prov) == null) { fin(pr, ya, 0, "No reconozco esa llave: indicá el servicio"); return; }
                    Cerebro.ia.ponerClave(prov, k); Orion.log("clave de " + prov + " actualizada desde la PC");
                    fin(pr, ya, 1, k == null || k.isEmpty() ? "Llave borrada" : Cerebro.ia.probar(prov)); Orion.emit("ia_claves", null);
                } else if (a.endsWith("IA_ORDEN")) orden(txt(i, "texto"), pr, ya);
                else if (a.endsWith("IA_VOZ")) { // genera un audio con la voz de Orion y lo deja en la carpeta de pruebas
                    long t = System.currentTimeMillis(); byte[] w = Cerebro.ia.hablar(txt(i, "texto"), i.getStringExtra("voz"), txt(i, "estilo"), i.getStringExtra("modelo")); File f = new File(carpeta(), i.getStringExtra("archivo")); try (FileOutputStream o = new FileOutputStream(f)) { o.write(w); } fin(pr, ya, 1, "listo " + w.length + " en " + (System.currentTimeMillis() - t) + " ms");
                } else if (a.endsWith("IA_OIR")) { // audio -> texto -> orden, igual que cuando se habla por el celular
                    File f = new File(carpeta(), i.getStringExtra("archivo")); byte[] b = new byte[(int) f.length()]; try (FileInputStream in = new FileInputStream(f)) { int n = 0, k; while (n < b.length && (k = in.read(b, n, b.length - n)) > 0) n += k; }
                    long t = System.currentTimeMillis(); String[] r = Cerebro.ia.oir(b, Cerebro.pista(), i.getStringExtra("prov")); String s = "oyó \"" + r[0] + "\" con " + r[2] + " en " + (System.currentTimeMillis() - t) + " ms"; Orion.log(s);
                    if (i.getBooleanExtra("ejecutar", false)) orden(r[0], pr, ya); else fin(pr, ya, 1, s);
                } else if (a.endsWith("IA_ORBE")) { OrbeHD.medir = i.getBooleanExtra("medir", false); final int n = i.getIntExtra("res", -1); if (n >= 0) { OrbeHD.nivelRes = n; Orion.prefs.edit().putInt("orbe_res", n).apply(); } fin(pr, ya, 1, OrbeHD.info);
                } else if (a.endsWith("IA_GRABAR")) { fin(pr, ya, 1, Grabador.grabar(i.getIntExtra("lotes", 1)));
                } else if (a.endsWith("IA_VIAJE")) { boolean v = i.getBooleanExtra("cerrar", false) ? Viaje.despertar() : Viaje.abrir(Orion.app); fin(pr, ya, 1, "viaje " + v + ", protector " + Viaje.puesto());
                } else if (a.endsWith("IA_VER")) { String d = Ojos.describir(); Orion.log("veo: " + d); fin(pr, ya, 1, d);
                } else if (a.endsWith("IA_REGISTRO")) { StringBuilder b = new StringBuilder(); synchronized (Orion.logs) { for (String x : Orion.logs) b.append(x).append('\n'); } fin(pr, ya, 1, b.toString());
                } else if (a.endsWith("IA_FICHA")) { fin(pr, ya, 1, LinkServer.ficha()); // un celular de mentira para probar la app desde la PC; se borra con "unpair"
                } else if (a.endsWith("IA_VOLUMEN")) { Orion.setVolumePct(i.getIntExtra("nivel", 10)); fin(pr, ya, 1, "ok");
                } else if (a.endsWith("IA_PRINCIPAL")) { Cerebro.ia.ponerPrincipal(i.getStringExtra("prov")); fin(pr, ya, 1, "principal: " + Cerebro.ia.principal()); }
                else fin(pr, ya, 1, Cerebro.ia.estado().toString());
            } catch (Exception e) { Orion.log("prueba: " + e.getMessage()); fin(pr, ya, 0, "ERROR " + e.getMessage()); }
        } }).start();
    }
    /** el texto puede venir en base64 (texto64) para no perder acentos en el camino */
    static String txt(Intent i, String k) { String b = i.getStringExtra(k + "64"); return b == null ? i.getStringExtra(k) : new String(android.util.Base64.decode(b, android.util.Base64.DEFAULT), java.nio.charset.StandardCharsets.UTF_8); }
    static File carpeta() { File d = new File(Orion.dir(), "prueba"); d.mkdirs(); return d; }
    static void orden(String t, final PendingResult pr, final boolean[] ya) { final long t0 = System.currentTimeMillis(); Cerebro.orden(t, new Cerebro.Listo() { public void fin(org.json.JSONObject r) { Orion.log("respuesta (" + (System.currentTimeMillis() - t0) + " ms): " + r); IaReceiver.fin(pr, ya, 1, r.toString()); } }); }
    static void fin(PendingResult pr, boolean[] ya, int c, String s) { synchronized (ya) { if (ya[0]) return; ya[0] = true; } try { pr.setResultCode(c); pr.setResultData(s); pr.finish(); } catch (Exception ignored) { } }
}
