package com.orioncodelabs.boot;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;

import com.orioncodelabs.ia.Dicc;

import org.json.JSONObject;

/** Ajustes de la propia TV que Orion puede cambiar. Es una lista cerrada y cada cambio guarda el valor anterior para poder volver. */
final class Ajustes {
    private static final String NOMBRES = "protector (si/no), protector_minutos, subtitulos (si/no), animaciones_tv (rapidas/normales/no), tamano_texto (chico/normal/grande), omitir_anuncios (si/no), sonidos (si/no)";
    private static ContentResolver r() { return Orion.app.getContentResolver(); }
    static Cerebro.R poner(String clave, String valor) {
        String k = Dicc.norm(clave).replace(' ', '_'), v = Dicc.norm(valor); boolean si = !v.matches("no|false|0|apagado|desactivado|off|sacar|quitar");
        try {
            if (k.equals("deshacer")) return deshacer();
            if (k.startsWith("omitir") || k.contains("anuncio")) { Orion.setFlag("autoskip", si); if (si) Anuncio.automatico(); return si ? new Cerebro.R("anuncio_auto") : Cerebro.R.di2("listo", "Ya no omito los anuncios solo."); }
            if (k.startsWith("sonido")) { Orion.setFlag("sonidos", si); return new Cerebro.R(si ? "sonidos_si" : "sonidos_no"); }
            if (k.startsWith("protector_min") || k.equals("minutos_protector")) { int m = Math.max(1, Math.min(120, (int) Double.parseDouble(v.replaceAll("[^0-9.]", "")))); guardar("system", Settings.System.SCREEN_OFF_TIMEOUT); Settings.System.putInt(r(), Settings.System.SCREEN_OFF_TIMEOUT, m * 60000); return Cerebro.R.di2("accion_ok", "El protector aparece a los " + m + " minutos."); }
            if (k.startsWith("protector")) { guardar("secure", "screensaver_enabled"); Settings.Secure.putInt(r(), "screensaver_enabled", si ? 1 : 0); return new Cerebro.R(si ? "protector_si" : "protector_no"); }
            if (k.startsWith("subt")) { guardar("secure", "accessibility_captioning_enabled"); Settings.Secure.putInt(r(), "accessibility_captioning_enabled", si ? 1 : 0); return Cerebro.R.di2("accion_ok", si ? "Subtítulos del sistema activados. Cada app decide si los muestra." : "Subtítulos del sistema desactivados."); }
            if (k.startsWith("animac")) { String e = v.startsWith("rap") ? "0.5" : v.matches("no|sin|0|false") ? "0" : "1"; for (String q : new String[]{"window_animation_scale", "transition_animation_scale", "animator_duration_scale"}) { guardar("global", q); if (!(e.equals("0") && q.startsWith("animator"))) Settings.Global.putString(r(), q, e); } return Cerebro.R.di2("accion_ok", "Animaciones de la TV: " + (e.equals("0") ? "sin animaciones" : e.equals("0.5") ? "rápidas" : "normales") + "."); }
            if (k.contains("texto") || k.contains("letra")) { float e = v.startsWith("ch") ? .9f : v.startsWith("gr") ? 1.15f : 1f; guardar("system", Settings.System.FONT_SCALE); Settings.System.putFloat(r(), Settings.System.FONT_SCALE, e); return Cerebro.R.di2("accion_ok", "Tamaño de texto cambiado."); }
        } catch (SecurityException e) { return Cerebro.R.mal("accion_mal", "La TV todavía no me dio permiso para cambiar ese ajuste."); }
        catch (Exception e) { return Cerebro.R.mal("no_entendi", "No entendí el valor para " + clave + "."); }
        return Cerebro.R.mal("accion_mal", "Puedo cambiar: " + NOMBRES + ". Para lo demás abro ajustes.abrir.");
    }
    private static String leer(String t, String k) { return t.equals("system") ? Settings.System.getString(r(), k) : t.equals("secure") ? Settings.Secure.getString(r(), k) : Settings.Global.getString(r(), k); }
    private static void guardar(String t, String k) { String v = leer(t, k); try { JSONObject o = new JSONObject(Orion.str("ajustes_antes", "{}")); if (!o.has(t + "|" + k)) o.put(t + "|" + k, v == null ? "" : v); Orion.prefs.edit().putString("ajustes_antes", o.toString()).putString("ajuste_ultimo", t + "|" + k + "|" + (v == null ? "" : v)).apply(); } catch (Exception ignored) { } cuando = System.currentTimeMillis(); Orion.log("ajuste de la TV " + k + ": antes " + v); }
    private static volatile long cuando;
    /** hay un cambio de hace poco al que se pueda volver */
    static boolean reciente() { return System.currentTimeMillis() - cuando < 600000; }
    static void olvidar() { cuando = 0; }
    /** cambios propios (brillo, volumen) que tambien se pueden deshacer */
    static void anotar(String t, String k, String v) { cuando = System.currentTimeMillis(); Orion.prefs.edit().putString("ajuste_ultimo", t + "|" + k + "|" + (v == null ? "" : v)).apply(); }
    private static Cerebro.R deshacer() { String[] u = Orion.str("ajuste_ultimo", "").split("\\|", 3); if (u.length < 3) return Cerebro.R.di("No hay ningún ajuste para deshacer."); String v = u[2].isEmpty() ? null : u[2]; cuando = 0;
        if (u[0].equals("capa")) { Capa.brillo(Integer.parseInt(v)); return Cerebro.R.di2("accion_ok", "Volví al valor anterior."); } if (u[0].equals("vol")) { Orion.setVolumePct(Integer.parseInt(v)); return Cerebro.R.di2("accion_ok", "Volví al volumen anterior."); } if (u[0].equals("system")) Settings.System.putString(r(), u[1], v); else if (u[0].equals("secure")) Settings.Secure.putString(r(), u[1], v); else Settings.Global.putString(r(), u[1], v); return Cerebro.R.di2("accion_ok", "Volví al valor anterior."); }

    static String info() {
        Context c = Orion.app; StatFs s = new StatFs(Environment.getDataDirectory().getPath()); JSONObject m = Sys.mem(c), w = Net.wifi(c); android.util.DisplayMetrics d = c.getResources().getDisplayMetrics(); long h = android.os.SystemClock.elapsedRealtime() / 3600000;
        return "TV " + Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE + ", OrionOS " + Orion.VERSION + ". Imagen " + d.widthPixels + "x" + d.heightPixels + ". Memoria libre " + m.optLong("libre") / 1048576 + " MB. Espacio libre " + String.format(java.util.Locale.US, "%.1f", s.getAvailableBytes() / 1e9) + " GB. Wi-Fi " + w.optString("ssid", w.optString("nombre", "")) + " al " + w.optInt("calidad") + "%. Encendida hace " + h + " horas. App en pantalla: " + Cerebro.nombreApp(Orion.fgPkg) + ". Volumen " + Sys.audio(c).optInt("volumen") + ".";
    }
}
