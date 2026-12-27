package com.orioncodelabs.ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Diccionario de ordenes: entiende las frases comunes sin internet y arma el catalogo que se le manda a la IA. */
public final class Dicc {
    public static final class Accion {
        public String id, voz, que; public boolean confirma; public List<Pattern> pat = new ArrayList<>(); public List<String> params = new ArrayList<>(); public String firma;
    }
    public static final class Orden {
        public final String id; public final JSONObject p;
        public Orden(String id, JSONObject p) { this.id = id; this.p = limpia(p); }
        /** a veces la IA copia la marca del tipo en el nombre ("nivel#", "activo?"): se la saco */
        static JSONObject limpia(JSONObject p) { if (p == null) return new JSONObject(); JSONObject o = new JSONObject(); try { for (Iterator<String> it = p.keys(); it.hasNext(); ) { String k = it.next(); Object v = p.get(k); if (v == JSONObject.NULL) continue; if ("true".equals(v) || "false".equals(v)) v = Boolean.valueOf((String) v); o.put(k.replaceAll("[^A-Za-z_].*$", ""), v); } } catch (Exception e) { return p; } return o; }
        @Override public String toString() { return id + p; }
    }
    public final Map<String, Accion> acciones = new HashMap<>();
    private final List<Accion> orden = new ArrayList<>();
    public String catalogo = "";

    public Dicc(String json) throws Exception {
        JSONArray a = new JSONObject(json).getJSONArray("acciones"); StringBuilder cat = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i); Accion x = new Accion();
            x.id = o.getString("id"); x.voz = o.optString("voz"); x.que = o.optString("que_hace"); x.confirma = o.optBoolean("confirma");
            JSONArray ps = o.getJSONArray("patrones"); for (int k = 0; k < ps.length(); k++) x.pat.add(Pattern.compile(ps.getString(k).replace("(?P<", "(?<")));
            JSONObject pr = o.getJSONObject("parametros"); StringBuilder f = new StringBuilder();
            for (Iterator<String> it = pr.keys(); it.hasNext(); ) {
                String n = it.next(); x.params.add(n); JSONObject d = pr.getJSONObject(n); String t = d.optString("tipo"); if (f.length() > 0) f.append(',');
                f.append(n); if ("numero".equals(t)) f.append(":nro"); else if ("si_no".equals(t)) f.append(":si/no"); else if ("opcion".equals(t)) f.append(':').append(d.getJSONArray("valores").join("/").replace("\"", "")); else if ("lista".equals(t)) f.append(":[pasos]");
            }
            x.firma = x.id + (f.length() > 0 ? "(" + f + ")" : ""); acciones.put(x.id, x); orden.add(x); String q = o.has("corto") ? o.optString("corto") : x.que; cat.append(x.firma); if (!q.isEmpty()) cat.append(" = ").append(q); cat.append('\n');
        }
        catalogo = cat.toString();
    }

    public static String norm(String s) {
        s = Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "").replaceAll("[¿?¡!.,;\"«»]", " ").replaceAll("\\s+", " ").trim();
        s = s.replaceAll("^(?:(?:hola|che|ey|oye|orion|por favor|porfa|podes|podrias)\\s+)+", "");
        return s.replaceAll("(?:\\s+(?:por favor|porfa|gracias)|(?<! de)\\s+orion)+$", "");
    }

    private Orden una(String s, String original) {
        for (Accion x : orden) for (Pattern p : x.pat) {
            Matcher m = p.matcher(s);
            if (!m.find()) continue;
            JSONObject o = new JSONObject();
            try {
                boolean no = false;
                for (String n : x.params) { String v = grupo(m, n, p); if (v != null) o.put(n, conAcentos(v, original)); }
                if (p.pattern().contains("(?<no>") && grupo(m, "no", p) != null) no = true;
                if (no) o.put("activo", false);
            } catch (Exception ignored) { }
            return new Orden(x.id, o);
        }
        return null;
    }
    private static String grupo(Matcher m, String n, Pattern p) { int k = lugar(p.pattern(), n); return k < 1 || k > m.groupCount() ? null : m.group(k); }
    /** que numero de grupo le toca a un nombre: Android 7 entiende (?<nombre>...) pero no deja pedirlo por nombre */
    private static final java.util.concurrent.ConcurrentHashMap<String, Integer> LUGAR = new java.util.concurrent.ConcurrentHashMap<>();
    static int lugar(String p, String n) {
        String c = n + "|" + p; Integer y = LUGAR.get(c); if (y != null) return y; int k = 0, r = 0; boolean clase = false; String b = "(?<" + n + ">";
        for (int i = 0; i < p.length(); i++) { char x = p.charAt(i); if (x == '\\') { i++; continue; } if (clase) { if (x == ']') clase = false; continue; } if (x == '[') { clase = true; continue; } if (x != '(') continue; boolean cuenta = i + 1 >= p.length() || p.charAt(i + 1) != '?' || p.startsWith("(?<", i) && i + 3 < p.length() && p.charAt(i + 3) != '=' && p.charAt(i + 3) != '!'; if (cuenta) { k++; if (p.startsWith(b, i)) { r = k; break; } } }
        LUGAR.put(c, r); return r;
    }
    /** devuelve el tramo con los acentos y mayusculas que escribio la persona */
    static String conAcentos(String v, String original) {
        String o = original.replaceAll("[¿?¡!;\"«»]", " "); String n = Normalizer.normalize(o.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        if (n.length() != Normalizer.normalize(o, Normalizer.Form.NFC).length()) return v;
        int i = n.lastIndexOf(v); return i < 0 ? v : Normalizer.normalize(o, Normalizer.Form.NFC).substring(i, i + v.length()).trim();
    }

    /** lista de ordenes si TODA la frase se entiende sin IA; si no, null */
    public List<Orden> resolver(String frase) {
        List<Orden> r = new ArrayList<>(); Orden o = una(norm(frase), frase);
        if (o != null) { r.add(o); return r; }
        String[] ps = frase.split("\\s*,\\s*|\\s+[yY]\\s+"); if (ps.length < 2) return null;
        for (String p : ps) { String n = norm(p); if (n.isEmpty() || n.equals("orion")) continue; Orden x = una(n, p); if (x == null) return null; r.add(x); }
        return r.size() > 1 ? r : null;
    }

    // ---------------- numeros y duraciones ----------------
    static final String[] NUM = {"cero", "un", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez", "once", "doce", "trece", "catorce", "quince", "dieciseis", "diecisiete", "dieciocho", "diecinueve", "veinte", "veintiuno", "veintidos", "veintitres", "veinticuatro", "veinticinco", "veintiseis", "veintisiete", "veintiocho", "veintinueve"};
    /** numero de 0 a 99 en cifras o en una palabra; -1 si no es un numero */
    public static int numero(String w) { int v = num(w); return v < 0 ? -1 : v; }
    static int num(String w) {
        try { return Integer.parseInt(w); } catch (Exception ignored) { }
        if (w.equals("una") || w.equals("uno")) return 1; if (w.equals("media")) return -2;
        for (int i = 0; i < NUM.length; i++) if (NUM[i].equals(w)) return i;
        String[] d = {"treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"}; for (int i = 0; i < d.length; i++) if (d[i].equals(w)) return 30 + i * 10;
        return -1;
    }
    /** "una hora y media", "10 minutos", "30 segundos", "1:30" -> segundos; -1 si no se entiende. Un numero solo son minutos. */
    public static long segundos(String s) {
        s = norm(s); Matcher c = Pattern.compile("^(\\d+):(\\d{2})$").matcher(s); if (c.find()) return Long.parseLong(c.group(1)) * 60 + Long.parseLong(c.group(2));
        long t = 0; int n = -1; long ultU = 0; boolean algo = false;
        for (String w : s.split(" ")) {
            int v = num(w); long u = w.startsWith("hora") || w.equals("h") ? 3600 : w.startsWith("minut") || w.equals("min") || w.equals("m") ? 60 : w.startsWith("segund") || w.equals("seg") || w.equals("s") ? 1 : 0;
            if (u > 0) { t += n == -2 ? u / 2 : (n < 0 ? 1 : n) * u; n = -1; ultU = u; algo = true; }
            else if (v == -2 && ultU > 0) { t += ultU / 2; n = -1; }
            else if (w.equals("cuarto") && ultU > 0) { t += ultU / 4; }
            else if (v != -1) n = n > 20 && v > 0 && v < 10 ? n + v : v;
        }
        if (!algo && n > 0) return n * 60L;
        return algo ? t : -1;
    }
}
