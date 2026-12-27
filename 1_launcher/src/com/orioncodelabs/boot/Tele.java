package com.orioncodelabs.boot;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Build;
import android.provider.Settings;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Lo que cambia de una TV a otra: como se llama, que entradas tiene, cual es su inicio de fabrica y en que ciudad esta. Nada de esto va escrito a mano. */
final class Tele {
    /** el nombre que la persona le puso a la TV o, si no, su modelo */
    static String nombre() {
        String n = null; try { n = Settings.Global.getString(Orion.app.getContentResolver(), "device_name"); } catch (Exception ignored) { } if (n == null || n.trim().isEmpty()) n = Build.MODEL; if (n == null || n.trim().isEmpty()) n = "TV"; n = n.trim(); return n.length() > 28 ? n.substring(0, 28) : n;
    }
    static String anuncio() { return "OrionOS · " + nombre(); }

    // ---------------- entradas ----------------
    static final class Entrada { String id, nombre; int n; boolean conectada; }
    /** las entradas HDMI de esta TV, por numero. Vacia en cajas y sticks */
    static List<Entrada> hdmi() {
        List<Entrada> l = new ArrayList<>(); try {
            TvInputManager im = (TvInputManager) Orion.app.getSystemService(Context.TV_INPUT_SERVICE); if (im == null) return l;
            for (TvInputInfo i : im.getTvInputList()) { if (i.getType() != TvInputInfo.TYPE_HDMI || i.getParentId() != null) continue; Entrada e = new Entrada(); e.id = i.getId(); CharSequence q = null; try { q = i.loadCustomLabel(Orion.app); if (q == null || q.length() == 0) q = i.loadLabel(Orion.app); } catch (Exception ignored) { } e.nombre = q == null ? "" : q.toString().trim(); Matcher m = Pattern.compile("(?i)hdmi\\s*-?\\s*(\\d)").matcher(e.nombre + " " + e.id); e.n = m.find() ? Integer.parseInt(m.group(1)) : 0; try { e.conectada = im.getInputState(e.id) == TvInputManager.INPUT_STATE_CONNECTED; } catch (Exception ignored) { } l.add(e); }
        } catch (Exception e) { Orion.log("entradas: " + e.getMessage()); }
        Collections.sort(l, new Comparator<Entrada>() { public int compare(Entrada x, Entrada y) { return x.n != y.n ? x.n - y.n : x.id.compareTo(y.id); } }); boolean sin = false; for (Entrada e : l) sin |= e.n == 0; Set<Integer> ya = new HashSet<>(); for (Entrada e : l) sin |= !ya.add(e.n); for (int i = 0; i < l.size(); i++) { Entrada e = l.get(i); if (sin) e.n = i + 1; if (e.nombre.isEmpty() || e.nombre.length() > 22 || !e.nombre.matches(".*[a-zA-Z].*")) e.nombre = "HDMI " + e.n; } return l;
    }
    /** direccion de la entrada HDMI n; null si no existe */
    static String entrada(int n) { for (Entrada e : hdmi()) if (e.n == n) return e.id; return null; }
    static String nombreEntrada(String id) { for (Entrada e : hdmi()) if (e.id.equals(id)) return e.nombre.toUpperCase().startsWith("HDMI") ? e.nombre : "HDMI " + e.n + " · " + e.nombre; return "HDMI"; }
    /** donde esta la PC o la consola: la que se eligio; si no, la que tenga algo conectado; si no, la primera */
    static String pc() { String c = Orion.cfg.optString("entrada_pc"); if (!c.isEmpty()) return c; List<Entrada> l = hdmi(); for (Entrada e : l) if (e.conectada) return e.id; return l.isEmpty() ? "" : l.get(0).id; }

    // ---------------- el inicio de fabrica ----------------
    private static Map<String, Set<String>> inicios;
    /** paquete -> pantallas de los otros inicios instalados (Google TV, Android TV o el de la marca) */
    static synchronized Map<String, Set<String>> inicios() {
        if (inicios != null) return inicios; inicios = new HashMap<>(); String yo = Orion.app.getPackageName();
        for (ResolveInfo r : Orion.app.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)) { String p = r.activityInfo.packageName; if (p.equals(yo) || p.equals("com.android.settings") || p.equals("com.android.tv.settings") || p.contains("setupwraith") || p.contains("provision")) continue; Set<String> s = inicios.get(p); if (s == null) inicios.put(p, s = new HashSet<>()); s.add(r.activityInfo.name); }
        for (String p : new String[]{OrionAccessService.GTV, "com.google.android.tvlauncher", "com.google.android.leanbacklauncher"}) if (!inicios.containsKey(p)) inicios.put(p, new HashSet<String>());
        return inicios;
    }
    static boolean esInicio(String pkg, CharSequence clase) { if (clase == null) return false; Set<String> s = inicios().get(pkg); return s != null && (s.contains(clase.toString()) || pkg.startsWith("com.google.android.") && clase.toString().matches(".*(?:HomeActivity|MainActivity|LauncherActivity)")); }
    /** abre el inicio original de la TV */
    static boolean original(Context c) { for (Map.Entry<String, Set<String>> e : inicios().entrySet()) for (String s : e.getValue()) if (Orion.start(c, new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setClassName(e.getKey(), s))) return true; return false; }

    // ---------------- la ciudad ----------------
    /** {latitud, longitud, ciudad}. Si nunca se eligio, sale de la zona horaria de la TV. No llamar desde el hilo principal */
    static Object[] lugar() {
        JSONObject w = Orion.cfg.optJSONObject("clima"); if (w != null && w.has("lat")) return new Object[]{w.optDouble("lat"), w.optDouble("lon"), w.optString("ciudad", "tu zona")};
        String z = java.util.TimeZone.getDefault().getID(), g = Orion.str("zona_lugar", ""); if (g.startsWith(z + "|")) { String[] p = g.split("\\|"); return new Object[]{Double.parseDouble(p[1]), Double.parseDouble(p[2]), p[3]}; }
        String c = z.substring(z.lastIndexOf('/') + 1).replace('_', ' '); try { double[] q = Info.lugar(c); if (q != null) { Orion.prefs.edit().putString("zona_lugar", z + "|" + q[0] + "|" + q[1] + "|" + c).apply(); return new Object[]{q[0], q[1], c}; } } catch (Exception ignored) { } return null;
    }
}
