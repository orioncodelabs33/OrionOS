package com.orioncodelabs.ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Conexion con las IA. Acepta hasta tres llaves de los servicios que estan en Prov: cada una es un nodo de Orion, en el orden que elija la
 * persona. Si un modelo se queda sin cupo, falla o fue retirado, contesta el siguiente y despues el otro nodo.
 * Las llaves viven en el almacen privado de la app; nunca se escriben en el registro.
 */
public final class Ia {
    /** para anotar por que se paso de un modelo a otro (nunca incluye claves) */
    public interface Registro { void anota(String s); }
    public static volatile Registro registro;
    private static void anota(String s) { Registro r = registro; if (r != null) r.anota(s); }
    public interface Almacen { String leer(String k, String def); void guardar(String k, String v); }

    public static final String GROQ = "groq", GEMINI = "gemini", YOUTUBE = "youtube";
    public static final String ORDEN = "orden", CHARLA = "charla", DIBUJO = "dibujo", FONDO = "fondo", ULTIMO = "ultimo";
    /** oido: Whisper en Groq; si no hay cupo, escucha Gemini. voz: Gemini */
    static final String[] OIDO = {"whisper-large-v3-turbo", "whisper-large-v3"}, VOZ = {"gemini-3.8-flash-tts", "gemini-3.8-flash-lite-tts"};
    public static final String VOZ_ORION = "Algieba";
    /** la voz propia de Orion en ElevenLabs. Existe solo en la cuenta de OrionCodeLabs33; en otra cuenta se elige una voz grave de las que tenga */
    public static final String VOZ_ONCE = "L4HXc9DzxHVkzUv6dZNT"; public static final int MAX = 3;
    public static final String ESTILO = "Male AI butler of a spaceship. Deep, warm, calm and confident voice, close to the microphone, elegant and slightly cinematic, never robotic, never exaggerated. Natural Rioplatense Spanish from Buenos Aires, medium pace.";
    /** direcciones base (se pueden cambiar solo en las pruebas) */
    public static String baseGroq = "https://api.groq.com/openai/v1";
    public static String baseGemini = "https://generativelanguage.googleapis.com/v1beta";
    public static final Map<String, String> bases = new HashMap<>();
    private static String base(String p) { String b = bases.get(p); if (b != null) return b; if (GROQ.equals(p)) return baseGroq; if (GEMINI.equals(p)) return baseGemini; Prov x = Prov.de(p); return x == null ? "" : x.base; }
    public static String baseYoutube = "https://www.googleapis.com/youtube/v3";

    /** cadena por defecto de cada uso; se puede editar desde la app con "modelos" */
    static final String[][] DEF = {
            {GROQ, ORDEN, "qwen/qwen3.8-27b,openai/gpt-oss-120b"},
            {GROQ, ULTIMO, "openai/gpt-oss-20b"},
            {GROQ, CHARLA, "qwen/qwen3.8-27b,openai/gpt-oss-120b,openai/gpt-oss-20b"},
            {GROQ, DIBUJO, "openai/gpt-oss-120b,qwen/qwen3.8-27b"},
            {GEMINI, ORDEN, "gemini-3.5-flash-lite,gemini-3.8-flash"},
            {GEMINI, ULTIMO, "gemini-3.1-flash-lite,gemini-3.7-flash,gemini-3.6-flash,gemini-3.5-flash,gemini-2.5-flash-lite,gemini-2.5-flash"},
            {GEMINI, CHARLA, "gemini-3.5-flash-lite,gemini-3.8-flash"},
            {GEMINI, DIBUJO, "gemini-3.8-flash,gemini-3.5-flash-lite"},
            {GROQ, FONDO, "openai/gpt-oss-120b,qwen/qwen3.8-27b"},
            {GEMINI, FONDO, "gemini-3.8-flash,gemini-3.5-flash-lite"}};

    public static final class Falla extends IOException {
        public final int codigo; public final long espera;
        public Falla(int c, String m, long e) { super(m); codigo = c; espera = e; }
    }
    public static final class Respuesta { public String texto = "", prov = "", modelo = ""; public int tokens, entrada, salida, intentos = 1; public long ms; /** tiempos que informa el servidor, en ms (0 si no los da) */ public double cola, lectura, escritura; }
    /** decide si una respuesta sirve; si no, la contesta otro modelo */
    public interface Filtro { boolean sirve(String texto); }

    private final Almacen a;
    private final Map<String, Integer> fallas = new HashMap<>(); // fallas seguidas de cada modelo
    private final Map<String, Long> pausa = new HashMap<>();   // "prov|modelo" -> hasta cuando no usarlo
    public volatile String ultimo = "";                         // ultimo error entendible

    public Ia(Almacen a) { this.a = a; }

    // ---------------- llaves ----------------
    public String clave(String prov) { return a.leer("ia." + prov + ".clave", ""); }
    public boolean tiene(String prov) { return clave(prov).length() > 10; }
    /** los nodos cargados, en orden de preferencia (hasta tres) */
    public List<String> orden() {
        List<String> l = new ArrayList<>(); for (String p : a.leer("ia.orden", "").split(",")) if (!p.isEmpty() && Prov.de(p) != null && tiene(p) && !l.contains(p) && l.size() < MAX) l.add(p);
        String pr = a.leer("ia.principal", GROQ); for (String p : GEMINI.equals(pr) ? new String[]{GEMINI, GROQ} : new String[]{GROQ, GEMINI}) if (l.size() < MAX && tiene(p) && !l.contains(p)) l.add(p); return l; // las que ya estaban cargadas antes de las llaves universales
    }
    private void guardarOrden(List<String> l) { StringBuilder b = new StringBuilder(); for (String p : l) b.append(b.length() > 0 ? "," : "").append(p); a.guardar("ia.orden", b.toString()); if (!l.isEmpty()) a.guardar("ia.principal", l.get(0)); }
    private List<String> que(char c) { List<String> l = new ArrayList<>(); for (String p : orden()) { Prov x = Prov.de(p); if (c == 'p' ? x.piensa : c == 'o' ? x.oye : c == 'v' ? x.ve : x.habla) l.add(p); } return l; }
    /** hay al menos un nodo que piensa */
    public boolean lista() { return !que('p').isEmpty(); }
    public boolean habla() { return !que('h').isEmpty(); }
    /** hay al menos un nodo que pasa la voz a texto */
    public boolean oye() { return !que('o').isEmpty(); }
    public boolean ve() { return !que('v').isEmpty(); }
    /**
     * Carga una llave en un lugar (0 a 2; -1 = el primero libre). Con prov vacio se fija de quien es.
     * Devuelve {ok, prov, marca, lugar} o {ok:false, elegir:[{id, nombre}], msg} si hay que preguntar de que servicio es.
     */
    public JSONObject agregar(String clave, String prov, int lugar) {
        JSONObject o = new JSONObject(); try {
            String k = Prov.limpia(clave); if (k.length() < 16) return o.put("ok", false).put("msg", "Esa llave es muy corta. Copiala completa"); List<Prov> l = Prov.reconocer(k); Prov p = prov == null || prov.isEmpty() ? l.size() == 1 ? l.get(0) : null : Prov.de(prov);
            if (p == null) { JSONArray q = new JSONArray(); for (Prov x : l) q.put(new JSONObject().put("id", x.id).put("nombre", x.nombre)); for (Prov x : Prov.TODOS) if (!l.contains(x)) q.put(new JSONObject().put("id", x.id).put("nombre", x.nombre)); return o.put("ok", false).put("elegir", q).put("dudas", l.size()).put("msg", l.isEmpty() ? "No reconozco esta llave. ¿De qué servicio es?" : "Dos servicios usan esta forma de llave. ¿De cuál es?"); }
            if (l.size() == 1 && l.get(0) != p) return o.put("ok", false).put("msg", "Esa llave es de " + l.get(0).nombre); List<String> h = orden(); int ya = h.indexOf(p.id);
            if (ya >= 0) { lugar = ya; } else if (lugar >= 0 && lugar < h.size()) { String v = h.get(lugar); h.set(lugar, p.id); borrar(v); } else if (h.size() >= MAX) return o.put("ok", false).put("msg", "Ya hay tres llaves. Quitá una para cargar esta"); else { h.add(p.id); lugar = h.size() - 1; }
            poner(p.id, k); guardarOrden(h); return o.put("ok", true).put("prov", p.id).put("marca", p.nombre).put("lugar", lugar);
        } catch (Exception e) { return o; }
    }
    private void poner(String prov, String k) {
        a.guardar("ia." + prov + ".clave", k); a.guardar("ia." + prov + ".estado", k.isEmpty() ? "" : "sin probar"); a.guardar("ia." + prov + ".lista", ""); a.guardar("ia." + prov + ".ts", Long.toString(System.currentTimeMillis())); a.guardar("ia." + prov + ".uso", "{}"); if (GEMINI.equals(prov)) a.guardar("ia.gemini.yt", "");
        synchronized (pausa) { for (String x : new ArrayList<>(pausa.keySet())) if (x.startsWith(prov)) pausa.remove(x); fallas.clear(); sin.clear(); }
    }
    private void borrar(String prov) { poner(prov, ""); a.guardar("ia." + prov + ".modelo", ""); }
    /** carga, cambia o borra (vacia) la llave de un servicio */
    public void ponerClave(String prov, String k) {
        k = Prov.limpia(k); List<String> h = orden(); if (k.isEmpty()) { borrar(prov); h.remove(prov); guardarOrden(h); return; }
        if (!h.contains(prov)) { if (h.size() >= MAX) borrar(h.remove(h.size() - 1)); h.add(prov); } poner(prov, k); guardarOrden(h);
    }
    /** pone un nodo en otro lugar de la fila */
    public void mover(String prov, int lugar) { List<String> h = orden(); if (!h.remove(prov)) return; h.add(Math.max(0, Math.min(h.size(), lugar)), prov); guardarOrden(h); }
    /** fecha del ultimo cambio y huella corta de la clave: sirven para saber que equipo tiene la mas nueva sin mostrarla */
    public long fecha(String prov) { try { return Long.parseLong(a.leer("ia." + prov + ".ts", "0")); } catch (Exception e) { return 0; } }
    public void ponerFecha(String prov, long ts) { a.guardar("ia." + prov + ".ts", Long.toString(ts)); }
    public String huella(String prov) { String k = clave(prov); if (k.isEmpty()) return ""; try { byte[] h = java.security.MessageDigest.getInstance("SHA-256").digest(("orion-huella|" + k).getBytes("UTF-8")); StringBuilder b = new StringBuilder(); for (int i = 0; i < 5; i++) b.append(String.format("%02x", h[i])); return b.toString(); } catch (Exception e) { return "?"; } }
    /** cuando habla de si mismo, Orion no nombra marcas: son sus nodos */
    private static final String[] NODO = {"Primer nodo", "Segundo nodo", "Tercer nodo"};
    public String nombre(String prov) { int i = orden().indexOf(prov); return i >= 0 && i < NODO.length ? NODO[i] : "Orión IA"; }
    public static String marca(String prov) { Prov p = Prov.de(prov); return p == null ? "" : p.nombre; }
    public static String sinMarcas(String t) { return t == null ? "" : t.replaceAll("(?i)\\b(?:groq(?:cloud)?|openai|anthropic|openrouter|mistral|deepseek|cerebras|elevenlabs|google ai studio|generative language)\\b(?!\\.)", "Orión IA").replaceAll("(?i)\\b(?:google )?gemini[\\w.-]*|\\b(?:openai/)?gpt-[\\w.-]+|\\bqwen[/\\w.-]+|\\bwhisper-[\\w-]+|\\bclaude-[\\w.-]+", "Orión IA").replaceAll("https?://\\S+", "").trim(); }
    /** por la forma de la clave se sabe de quien es; null si no se reconoce o hay dudas */
    public static String deQuien(String k) { List<Prov> l = Prov.reconocer(k); return l.size() == 1 ? l.get(0).id : null; }
    static String tapada(String k) { return k.length() < 12 ? (k.isEmpty() ? "" : "••••") : "••••" + k.substring(k.length() - 4); }

    /** estado para mostrar en pantalla (la clave va siempre tapada) */
    public JSONObject estado() {
        JSONObject o = new JSONObject();
        try {
            List<String> h = orden(); JSONArray l = new JSONArray(); java.util.LinkedHashSet<String> ps = new java.util.LinkedHashSet<>(h); ps.add(GROQ); ps.add(GEMINI); for (Prov q : Prov.TODOS) if (fecha(q.id) > 0) ps.add(q.id); // las borradas tambien cuentan: asi el borrado llega a los otros equipos
            for (String p : ps) {
                Prov q = Prov.de(p); JSONObject x = new JSONObject(); x.put("prov", p).put("marca", q.nombre).put("hace", q.hace()).put("tiene", tiene(p)).put("clave", tapada(clave(p))).put("estado", a.leer("ia." + p + ".estado", "")).put("ts", fecha(p)).put("huella", huella(p)).put("nombre", nombre(p)).put("donde", q.donde);
                if (q.piensa) x.put("orden", modelos(p, ORDEN).toString().replaceAll("[\\[\\]]", "")).put("lista", new JSONArray(a.leer("ia." + p + ".lista", "").isEmpty() ? "[]" : a.leer("ia." + p + ".lista", "[]")));
                x.put("temp", temperatura(p)).put("rutas", rutas(p)); o.put(p, x); if (h.contains(p)) l.put(x);
            }
            JSONArray t = new JSONArray(); for (Prov q : Prov.TODOS) t.put(new JSONObject().put("id", q.id).put("nombre", q.nombre).put("donde", q.donde).put("hace", q.hace()));
            o.put("llaves", l).put("max", MAX).put("servicios", t).put("principal", principal()).put("ultimo", ultimo).put("total", temperaturaTotal());
        } catch (Exception ignored) { }
        return o;
    }
    public String principal() { List<String> l = que('p'); return l.isEmpty() ? GROQ : l.get(0); }
    public void ponerPrincipal(String p) { mover(p, 0); }

    // ---------------- modelos ----------------
    public List<String> modelos(String prov, String uso) {
        String v = a.leer("ia." + prov + ".modelos." + uso, "");
        if (v.isEmpty()) for (String[] d : DEF) if (d[0].equals(prov) && d[1].equals(uso)) v = d[2];
        if (v.isEmpty() && !GROQ.equals(prov) && !GEMINI.equals(prov)) return elegidos(prov, uso);
        List<String> l = new ArrayList<>();
        String elegido = a.leer("ia." + prov + ".modelo", "");
        if (!elegido.isEmpty()) l.add(elegido);
        for (String m : v.split(",")) { m = m.trim(); if (!m.isEmpty() && !l.contains(m)) l.add(m); }
        // si ya sabemos que modelos ofrece la cuenta, saco los que fueron retirados y, si no queda ninguno, elijo de la lista real
        String disp = a.leer("ia." + prov + ".lista", "");
        if (!disp.isEmpty()) try {
            JSONArray d = new JSONArray(disp); List<String> hay = new ArrayList<>();
            for (int i = 0; i < d.length(); i++) hay.add(d.getString(i));
            List<String> ok = new ArrayList<>(); for (String m : l) if (hay.contains(m)) ok.add(m);
            if (ok.isEmpty()) for (String m : hay) if (sirveParaChat(prov, m) && ok.size() < 3) ok.add(m);
            if (!ok.isEmpty()) return ok;
        } catch (Exception ignored) { }
        return l;
    }
    public void ponerModelo(String prov, String m) { a.guardar("ia." + prov + ".modelo", m == null ? "" : m.trim()); }
    static boolean sirveParaChat(String prov, String m) {
        String x = m.toLowerCase();
        for (String no : new String[]{"whisper", "guard", "orpheus", "tts", "embedding", "image", "live", "transcribe", "veo", "imagen", "robotics", "research", "omni", "banana", "lyria", "aqa", "allam", "computer-use", "customtools", "nano", "orpheus"}) if (x.contains(no)) return false;
        return !GEMINI.equals(prov) || x.startsWith("gemini");
    }
    private static final java.util.regex.Pattern NO = java.util.regex.Pattern.compile("whisper|guard|tts|embed|image|audio|realtime|live|transcri|moderation|search|rerank|ocr|vision-only|codex|instruct-v|davinci|babbage|sora|dall|veo|imagen|robot|research|computer|clip|parakeet|nemoretriever|reward|safety|translate|math|coder-?[13]b|flux|stable|lyria|cyber|rosalind|bio|daybreak|voxtral|omni-mod|base$");
    /** de la lista real de la cuenta, los que convienen para ese uso: chicos y rapidos para ordenes, grandes para dibujar */
    private List<String> elegidos(String prov, String uso) {
        List<String> l = new ArrayList<>(); String el = a.leer("ia." + prov + ".modelo", ""); if (!el.isEmpty()) l.add(el); Prov p = Prov.de(prov); if (p == null || !p.piensa) return l;
        if ("openrouter".equals(prov)) { boolean gratis = !"pago".equals(a.leer("ia.openrouter.plan", "gratis")); for (String m : gratis ? new String[]{"openrouter/free"} : new String[]{"openrouter/auto", "openrouter/free"}) if (!l.contains(m)) l.add(m); return l; } // su propio repartidor elige el modelo
        if ("perplexity".equals(prov)) { if (!l.contains("sonar")) l.add("sonar"); return l; }
        List<String> hay = new ArrayList<>(); try { JSONArray d = new JSONArray(a.leer("ia." + prov + ".lista", "[]")); for (int i = 0; i < d.length(); i++) if (!NO.matcher(d.getString(i).toLowerCase()).find()) hay.add(d.getString(i)); } catch (Exception ignored) { }
        boolean arte = DIBUJO.equals(uso) || FONDO.equals(uso), reserva = ULTIMO.equals(uso); int tope = reserva ? 3 : 2;
        for (String q : (arte ? p.grande + "|" + p.chico : reserva ? p.grande : p.chico).split("\\|(?![^(]*\\))")) { if (q.isEmpty()) continue; java.util.regex.Pattern r = java.util.regex.Pattern.compile(q); int n = 0; for (String m : hay) if (l.size() < tope && n < 2 && r.matcher(m.toLowerCase()).find() && !l.contains(m)) { l.add(m); n++; } }
        for (String m : hay) if (l.size() < tope && !l.contains(m)) l.add(m); return l;
    }

    private String[] cab(String prov) { String k = clave(prov); switch (Prov.de(prov).tipo) { case Prov.GOOGLE: return new String[]{"x-goog-api-key", k}; case Prov.CLAUDE: return new String[]{"x-api-key", k, "anthropic-version", "2023-06-01"}; case Prov.ELEVEN: return new String[]{"xi-api-key", k}; default: return new String[]{"Authorization", "Bearer " + k}; } }
    /** comprueba la clave sin gastar cupo (pide la lista de modelos). Devuelve un texto para mostrar. */
    public String probar(String prov) {
        String k = clave(prov); Prov p = Prov.de(prov); if (p == null) return "Servicio desconocido";
        if (k.isEmpty()) return "Falta la llave";
        try {
            String bien = p.nombre + ": llave verificada. " + "Orión la usa para " + p.para();
            if (p.tipo == Prov.ELEVEN) { cupoVoz(true); a.guardar("ia." + prov + ".estado", "ok"); return p.nombre + ": llave verificada. Orión la usa para hablar"; }
            if ("openrouter".equals(prov)) { JSONObject d = new JSONObject(http("GET", base(prov) + "/key", cab(prov), null, 9000)).optJSONObject("data"); a.guardar("ia.openrouter.plan", d != null && !d.optBoolean("is_free_tier", true) ? "pago" : "gratis"); a.guardar("ia." + prov + ".estado", "ok"); return bien; }
            if ("perplexity".equals(prov)) { compatible(prov, "sonar", CHARLA, "Respondé solo: ok", java.util.Collections.singletonList(new String[]{"user", "ok"}), false, 16, 15000); a.guardar("ia." + prov + ".estado", "ok"); return bien; }
            String r = http("GET", base(prov) + "/models" + (p.tipo == Prov.GOOGLE ? "?pageSize=200" : p.tipo == Prov.CLAUDE ? "?limit=100" : ""), cab(prov), null, 12000);
            JSONArray d = r.trim().startsWith("[") ? new JSONArray(r) : new JSONObject(r).optJSONArray(p.tipo == Prov.GOOGLE ? "models" : "data"), l = new JSONArray(); List<JSONObject> v = new ArrayList<>(); if (d != null) for (int i = 0; i < d.length(); i++) v.add(d.getJSONObject(i));
            if (!GROQ.equals(prov) && !GEMINI.equals(prov)) java.util.Collections.sort(v, new java.util.Comparator<JSONObject>() { public int compare(JSONObject x, JSONObject y) { int c = Long.compare(y.optLong("created"), x.optLong("created")); return c != 0 ? c : y.optString("created_at").compareTo(x.optString("created_at")); } }); // lo mas nuevo primero
            for (JSONObject x : v) { String m = p.tipo == Prov.GOOGLE ? x.optString("name").replace("models/", "") : x.optString("id"); if (!x.optBoolean("active", true) || m.isEmpty()) continue; boolean fecha = m.matches(".*-20\\d{2}-?\\d{2}-?\\d{2}$") && p.tipo == Prov.OPENAI; if (sirveParaChat(prov, m) && !fecha && l.length() < 160 || "openai".equals(prov) && !fecha && m.matches(".*(?:transcribe|tts|whisper).*") && !m.matches(".*(?:live|realtime|diarize).*")) l.put(m); }
            if (l.length() > 0) a.guardar("ia." + prov + ".lista", l.toString());
            a.guardar("ia." + prov + ".estado", "ok");
            return bien;
        } catch (Falla f) {
            String m = explicar(prov, f); a.guardar("ia." + prov + ".estado", f.codigo == 401 || f.codigo == 403 || f.codigo == 400 ? "clave" : "error"); ultimo = m; return p.nombre + m.substring(Math.max(0, m.indexOf(':')));
        } catch (Exception e) { ultimo = "Sin conexión a internet"; return ultimo; }
    }
    String explicar(String prov, Falla f) {
        String n = nombre(prov);
        if (f.codigo == 401 || f.codigo == 403) return n + ": la llave no es válida. Revisala o cargá otra";
        if (f.codigo == 402) return n + ": esa cuenta se quedó sin saldo";
        if (f.codigo == 429) return n + ": temperatura al límite, se está enfriando";
        if (f.codigo >= 500) return n + ": está inestable en este momento";
        return n + ": error " + f.codigo + ". " + sinMarcas(f.getMessage());
    }

    // ---------------- temperatura: cuanto cupo le queda a cada nodo ----------------
    /** el cupo diario se renueva a la medianoche del Pacifico */
    static String dia() { java.text.SimpleDateFormat d = new java.text.SimpleDateFormat("yyyyMMdd"); d.setTimeZone(java.util.TimeZone.getTimeZone("America/Los_Angeles")); return d.format(new java.util.Date()); }
    static long finDelDia() { java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("America/Los_Angeles")); c.add(java.util.Calendar.DAY_OF_YEAR, 1); c.set(java.util.Calendar.HOUR_OF_DAY, 0); c.set(java.util.Calendar.MINUTE, 2); c.set(java.util.Calendar.SECOND, 0); return c.getTimeInMillis(); }
    /** el segundo nodo cuenta por dia; el primero se recupera de a poco durante 24 horas, por eso su cuenta no se borra a la medianoche */
    private JSONObject cuenta(String prov) { try { JSONObject o = new JSONObject(a.leer("ia." + prov + ".uso", "{}")); if (o.has("m") && o.optInt("v") < 2) o.put("tope", new JSONObject()).put("v", 2); if (o.optJSONObject("m") == null || o.optJSONObject("n") == null || !GROQ.equals(prov) && !dia().equals(o.optString("dia"))) { JSONObject l = o.optJSONObject("tope"); o = new JSONObject().put("dia", dia()).put("tope", l == null ? new JSONObject() : l).put("n", new JSONObject()).put("m", new JSONObject()).put("v", 2); } return o; } catch (Exception e) { return new JSONObject(); } }
    static final double DIA = 86400000.0; static final int TOKENS_DIA = 200000;
    /** cuantas consultas le quedan ahora a un modelo del primer nodo: {quedan, tope}. Mira las consultas y los tokens del dia, lo que se acabe antes */
    private static double[] restan(JSONObject q, long now, double media) {
        double lr = q == null || q.optInt("lr") <= 0 ? 100 : q.optInt("lr"), rr = q == null || q.optInt("lr") <= 0 ? lr : Math.min(lr, q.optInt("rr") + Math.max(0, now - q.optLong("ts")) * lr / DIA);
        double td = q == null || q.optInt("td") <= 0 ? TOKENS_DIA : q.optInt("td"), tu = q == null ? 0 : Math.max(0, q.optDouble("tu", 0) - Math.max(0, now - q.optLong("tt")) * td / DIA);
        double tope = Math.min(lr, td / media), quedan = Math.min(rr, (td - tu) / media); if (q != null && q.optBoolean("diario") && q.optLong("frena") > now) quedan = 0; return new double[]{Math.max(0, Math.min(tope, quedan)), Math.max(1, tope)};
    }
    /** anota un pedido hecho; el primer nodo informa cuanto queda en cada respuesta, el segundo solo avisa cuando se agota */
    private void gasto(String prov, String modelo, int codigo, String msg, long espera) { gasto(prov, modelo, codigo, msg, espera, 0); }
    private synchronized void gasto(String prov, String modelo, int codigo, String msg, long espera, int tokens) {
        try {
            long now = System.currentTimeMillis(); JSONObject o = cuenta(prov), n = o.getJSONObject("n"), m = o.getJSONObject("m"), tp = o.getJSONObject("tope"); if (codigo < 400) n.put(modelo, n.optInt(modelo) + 1);
            JSONObject x = m.optJSONObject(modelo); if (x == null) x = new JSONObject();
            Map<String, String> h = CAB.get();
            if (GROQ.equals(prov)) {
                if (h != null && h.containsKey("limit-requests")) { int lr = ent(h.get("limit-requests")), rr = ent(h.get("remaining-requests")), lt = ent(h.get("limit-tokens")), rt = ent(h.get("remaining-tokens")); if (lr > 0) x.put("lr", lr).put("rr", rr).put("lt", lt).put("rt", rt).put("ts", now); }
                if (tokens > 0) { double td = x.optInt("td") > 0 ? x.optInt("td") : TOKENS_DIA; x.put("tu", Math.max(0, x.optDouble("tu", 0) - Math.max(0, now - x.optLong("tt", now)) * td / DIA) + tokens).put("tt", now); double me = o.optDouble("media", 2400); o.put("media", Math.max(900, Math.min(6000, me * .9 + tokens * .1))); }
            }
            if (codigo == 429) {
                String t = msg == null ? "" : msg.toLowerCase(); boolean diario = t.contains("per day") || t.contains("perday") || t.contains("(rpd)") || t.contains("(tpd)") || t.contains("daily") || espera > 600000;
                x.put("frena", now + (!GROQ.equals(prov) && diario ? finDelDia() - now : Math.max(4000, espera))).put("diario", diario);
                if (!GROQ.equals(prov) && diario) { java.util.regex.Matcher q = java.util.regex.Pattern.compile("limit:?\\s*(\\d+)").matcher(t); if (q.find() && ent(q.group(1)) > 0) tp.put(modelo, ent(q.group(1))); }
                if (GROQ.equals(prov) && (t.contains("(tpd)") || t.contains("tokens per day"))) { java.util.regex.Matcher q = java.util.regex.Pattern.compile("limit\\s*(\\d+),\\s*used\\s*(\\d+)").matcher(t.replaceAll("(\\d),(\\d{3})", "$1$2")); if (q.find()) x.put("td", ent(q.group(1))).put("tu", ent(q.group(2))).put("tt", now); }
            } else if (codigo < 400) { x.remove("frena"); x.remove("diario"); }
            m.put(modelo, x); a.guardar("ia." + prov + ".uso", o.toString());
        } catch (Exception ignored) { }
    }
    static int ent(String s) { try { return (int) Double.parseDouble(s.trim()); } catch (Exception e) { return 0; } }
    /** "2m59.56s", "1h3m", "850ms" -> milisegundos */
    static long dura(String s) { if (s == null) return 0; double t = 0; java.util.regex.Matcher q = java.util.regex.Pattern.compile("([0-9.]+)(ms|d|h|m|s)").matcher(s); while (q.find()) { double v = Double.parseDouble(q.group(1)); String u = q.group(2); t += v * (u.equals("ms") ? 1 : u.equals("s") ? 1000 : u.equals("m") ? 60000 : u.equals("h") ? 3600000 : 86400000); } return (long) t; }
    /** topes diarios de referencia del segundo nodo hasta que el servicio informe el real */
    static int topeBase(String prov, String modelo) { return !GEMINI.equals(prov) ? "openrouter".equals(prov) ? 50 : 1000 : modelo.contains("tts") ? 10 : modelo.contains("lite") ? 500 : 20; }
    private JSONObject armar(double quedan, double de, long enfria, int frenados, int total, boolean exacto) throws Exception {
        double cal = de <= 0 ? 0 : Math.max(0, Math.min(1, 1 - quedan / de)); long now = System.currentTimeMillis();
        return new JSONObject().put("grados", (int) Math.round(18 + 77 * cal)).put("pct", (int) Math.round(cal * 100)).put("nivel", cal < .25 ? "óptima" : cal < .55 ? "estable" : cal < .8 ? "caliente" : cal < .97 ? "crítica" : "al límite").put("quedan", (int) Math.round(quedan)).put("de", (int) Math.round(de)).put("exacto", exacto).put("enfria", enfria == 0 ? 0 : Math.max(0, (enfria - now) / 60000)).put("pausa", frenados >= total && total > 0 && enfria > now ? (enfria - now) / 1000 : 0);
    }
    /** {grados, pct (usado), nivel, quedan, de, enfria (min), pausa (s), voz_quedan, voz_de}. Solo mide el cupo del dia: un minuto con muchas preguntas no la mueve */
    public JSONObject temperatura(String prov) {
        try {
            if (!tiene(prov)) return new JSONObject().put("nivel", "sin clave").put("grados", 0).put("pct", 0);
            if (Prov.de(prov).tipo == Prov.ELEVEN) { JSONObject c = new JSONObject(a.leer("ia." + prov + ".cupo", "{}")); double tope = c.optDouble("tope", 10000), us = c.optDouble("usados", 0); return armar(Math.max(0, tope - us) / 70, tope / 70, c.optLong("renueva") * 1000, 0, 1, true).put("voz_quedan", (int) (Math.max(0, tope - us) / 70)).put("voz_de", (int) (tope / 70)); }
            JSONObject o = cuenta(prov), n = o.optJSONObject("n"), m = o.optJSONObject("m"), tp = o.optJSONObject("tope"); if (n == null) n = new JSONObject(); if (m == null) m = new JSONObject(); if (tp == null) tp = new JSONObject(); long now = System.currentTimeMillis();
            List<String> ms = new ArrayList<>(); for (String u : GEMINI.equals(prov) ? new String[]{ORDEN, CHARLA} : new String[]{ORDEN, CHARLA, ULTIMO}) for (String x : modelos(prov, u)) if (!ms.contains(x)) ms.add(x); if (GEMINI.equals(prov)) for (String x : modelos(prov, ULTIMO)) if (n.optInt(x) > 0 && !ms.contains(x)) ms.add(x);
            double de = 0, quedan = 0; long enfria = 0; int frenados = 0;
            for (String x : ms) {
                JSONObject q = m.optJSONObject(x); double l, k; if (GROQ.equals(prov)) { double[] v = restan(q, now, o.optDouble("media", 2400)); k = v[0]; l = v[1]; } else { l = tp.optInt(x) > 0 ? tp.optInt(x) : topeBase(prov, x); k = Math.max(0, l - n.optInt(x)); }
                if (q != null && q.optLong("frena") > now) { frenados++; if (q.optBoolean("diario")) k = 0; enfria = enfria == 0 ? q.optLong("frena") : Math.min(enfria, q.optLong("frena")); } de += l; quedan += k;
            }
            if (!GROQ.equals(prov) && (enfria == 0 || frenados < ms.size())) enfria = finDelDia(); else if (frenados < ms.size()) enfria = 0;
            JSONObject r = armar(quedan, de, enfria, frenados, ms.size(), false);
            if (GEMINI.equals(prov)) { int vd = 0, vq = 0; for (String x : VOZ) { int l = tp.optInt(x) > 0 ? tp.optInt(x) : topeBase(prov, x); JSONObject q = m.optJSONObject(x); vd += l; vq += q != null && q.optLong("frena") > now && q.optBoolean("diario") ? 0 : Math.max(0, l - n.optInt(x)); } r.put("voz_quedan", vq).put("voz_de", vd); }
            return r;
        } catch (Exception e) { return new JSONObject(); }
    }
    /** todos los nodos que piensan, juntos: es la temperatura de Orion IA */
    public JSONObject temperaturaTotal() {
        try { double q = 0, d = 0; boolean alguno = false; JSONObject v = null; long e = 0; for (String p : que('p')) { JSONObject t = temperatura(p); alguno = true; q += t.optInt("quedan"); d += t.optInt("de"); if (t.has("voz_de")) v = t; e = Math.max(e, t.optLong("enfria")); }
            if (!alguno) return new JSONObject().put("nivel", "sin clave").put("grados", 0).put("pct", 0); JSONObject r = armar(q, d, e == 0 ? 0 : System.currentTimeMillis() + e * 60000 + 30000, 0, 1, false); if (v != null) r.put("voz_quedan", v.optInt("voz_quedan")).put("voz_de", v.optInt("voz_de")); return r;
        } catch (Exception e) { return new JSONObject(); }
    }

    // ---------------- pedido con respaldo ----------------
    private boolean pausado(String prov, String m, long now) { synchronized (pausa) { Long p = pausa.get(prov), h = pausa.get(prov + "|" + m); return p != null && p > now || h != null && h > now; } }
    private void pausar(String id, long ms) { synchronized (pausa) { pausa.put(id, System.currentTimeMillis() + ms); } }
    /** cuanto descansa un modelo que fallo: poco la primera vez, cada vez mas si sigue fallando */
    private long castigo(String id, long base, long max) { synchronized (pausa) { Integer n = fallas.get(id); n = n == null ? 1 : n + 1; fallas.put(id, n); return Math.min(max, base * (long) Math.pow(3, Math.min(6, n - 1))); } }
    /** ese modelo contesto mal: que por un rato piense otro */
    public void descansar(String prov, String modelo, long ms) { pausar(prov + "|" + modelo, ms); }
    /** milisegundos hasta que se libere el primer modelo de esos usos; 0 si ya hay uno libre */
    public long enfria(String... usos) { long n = System.currentTimeMillis(), m = Long.MAX_VALUE; for (String u : usos) for (String[] c : todas(u)) { Long h, p; synchronized (pausa) { h = pausa.get(c[0] + "|" + c[1]); p = pausa.get(c[0]); } m = Math.min(m, Math.max(0, Math.max(h == null ? 0 : h, p == null ? 0 : p) - n)); } return m == Long.MAX_VALUE ? 0 : m; }

    /** todos los modelos que pueden contestar ese uso, en orden de preferencia: los de ese uso, los del otro nodo y despues las reservas de los dos */
    private List<String[]> todas(String uso) {
        final boolean arte = DIBUJO.equals(uso) || FONDO.equals(uso); List<String> ps = que('p'); if (DIBUJO.equals(uso)) java.util.Collections.sort(ps, new java.util.Comparator<String>() { public int compare(String x, String y) { return Boolean.compare(rapido(x), rapido(y)); } }); List<String[]> l = new ArrayList<>(); java.util.Set<String> ya = new java.util.HashSet<>();
        for (String u : new String[]{uso, ULTIMO, ORDEN}) for (String p : ps) for (String m : modelos(p, u)) if (ya.add(p + "|" + m)) l.add(new String[]{p, m});
        if (arte) java.util.Collections.sort(l, new java.util.Comparator<String[]>() { public int compare(String[] x, String[] y) { return Boolean.compare(chico(x[1]), chico(y[1])); } }); // para dibujar, primero los modelos grandes
        return l;
    }
    private static boolean rapido(String p) { return GROQ.equals(p) || "cerebras".equals(p); }
    static boolean chico(String m) { return m.contains("lite") || m.contains("20b") || m.contains("nano") || m.contains("luna") || m.contains("haiku"); }
    /** los que pueden contestar ahora mismo. Los que casi no tienen tokens en este minuto van al final */
    private List<String[]> cadena(String uso, int tokens) {
        List<String[]> ya = new ArrayList<>(), justo = new ArrayList<>(); long now = System.currentTimeMillis(); Map<String, JSONObject> cu = new HashMap<>(); for (String p : orden()) cu.put(p, cuenta(p).optJSONObject("m"));
        for (String[] c : todas(uso)) { if (pausado(c[0], c[1], now)) continue; JSONObject cm = cu.get(c[0]), q = cm == null ? null : cm.optJSONObject(c[1]); if (q != null && q.optLong("frena") > now) continue;
            boolean corto = q != null && q.optInt("lt") > 0 && Math.min(q.optInt("lt"), q.optInt("rt") + (now - q.optLong("ts")) * q.optInt("lt") / 60000.0) < tokens; (corto ? justo : ya).add(c); }
        ya.addAll(justo); return ya;
    }
    /** {sanas, total}: cuantos caminos tiene Orion para contestar en este momento */
    public JSONObject rutas(String prov) { try { int s = 0, t = 0; long now = System.currentTimeMillis(); JSONObject m = prov == null ? null : cuenta(prov).optJSONObject("m"); for (String[] c : todas(ORDEN)) if (prov == null || prov.equals(c[0])) { t++; JSONObject q = m == null ? null : m.optJSONObject(c[1]); if (!pausado(c[0], c[1], now) && (q == null || q.optLong("frena") <= now)) s++; } return new JSONObject().put("sanas", s).put("total", t); } catch (Exception e) { return new JSONObject(); } }

    /** msgs: pares {rol, texto} con rol "user" o "assistant" */
    public Respuesta pedir(String uso, String sistema, List<String[]> msgs, boolean json, int maxTokens) throws IOException { return pedir(uso, sistema, msgs, json, maxTokens, json ? new Filtro() { public boolean sirve(String t) { try { json(t); return true; } catch (Exception e) { return false; } } } : null); }
    /**
     * Pregunta a un modelo y, si falla, contesta mal o tarda, pasa solo al siguiente (los dos nodos y sus reservas).
     * Si el primero esta lento no lo espera: larga otro en paralelo y gana el que conteste bien primero.
     */
    private volatile int corte; private final java.util.Set<HttpURLConnection> vivas = java.util.Collections.synchronizedSet(new java.util.HashSet<HttpURLConnection>()); private static final ThreadLocal<java.util.Set<HttpURLConnection>> ANOTA = new ThreadLocal<>();
    /** llego una orden nueva: lo que se estaba pensando se abandona ya mismo (los dibujos y el chat siguen) */
    public void cortar() { corte++; List<HttpURLConnection> l; synchronized (vivas) { l = new ArrayList<>(vivas); vivas.clear(); } for (final HttpURLConnection c : l) { Thread t = new Thread(new Runnable() { public void run() { try { c.disconnect(); } catch (Exception ignored) { } } }, "corta"); t.setDaemon(true); t.start(); } }
    /** deja abierta la conexion con el primer nodo mientras la persona habla: la respuesta llega antes */
    public void calentar() { final List<String> l = que('p'); if (l.isEmpty()) return; Thread t = new Thread(new Runnable() { public void run() { try { http("GET", base(l.get(0)) + "/models" + (GEMINI.equals(l.get(0)) ? "?pageSize=1" : ""), cab(l.get(0)), null, 5000); } catch (Exception ignored) { } } }, "nodo-abre"); t.setDaemon(true); t.start(); }
    public Respuesta pedir(final String uso, final String sistema, final List<String[]> msgs, final boolean json, final int maxTokens, final Filtro filtro) throws IOException {
        final int mio = corte; final boolean orden = ORDEN.equals(uso);
        if (!lista()) { ultimo = "Falta cargar una llave de Orión IA"; throw new Falla(401, ultimo, 0); }
        final boolean arte = DIBUJO.equals(uso) || FONDO.equals(uso); int largo = sistema.length(); for (String[] x : msgs) largo += x[1].length(); List<String[]> cad = cadena(uso, largo / 4 + maxTokens / 2);
        final java.util.concurrent.LinkedBlockingQueue<Object> buzon = new java.util.concurrent.LinkedBlockingQueue<>(); final long t0 = System.currentTimeMillis(), relevo = arte ? 15000 : CHARLA.equals(uso) ? 6000 : 3800, limite = t0 + (arte ? 70000 : 32000); final List<String[]> copia = new ArrayList<>(msgs);
        int i = 0, vivos = 0; IOException ult = null; long espera = 0; java.util.Set<String> sinRed = new java.util.HashSet<>();
        while (true) {
            if (orden && mio != corte) throw new Cortada();
            while (i < cad.size() && pausado(cad.get(i)[0], cad.get(i)[1], System.currentTimeMillis())) i++; // cayo todo el nodo mientras probaba
            if (i < cad.size() && vivos < 3 && espera <= System.currentTimeMillis()) {
                final String[] c = cad.get(i++); if (vivos++ > 0) anota("lento: largo también " + c[1]); espera = System.currentTimeMillis() + relevo;
                Thread h = new Thread(new Runnable() { public void run() { if (orden) ANOTA.set(vivas); buzon.add(intento(c[0], c[1], uso, sistema, copia, json, maxTokens, filtro, arte ? 45000 : 20000)); } }, "nodo"); h.setDaemon(true); h.start();
            }
            if (vivos == 0) break; Object x; long now = System.currentTimeMillis(); if (now >= limite) break;
            try { x = buzon.poll(Math.max(20, Math.min(orden ? 60 : 60000, Math.min(limite, i < cad.size() && vivos < 3 ? espera : limite) - now)), java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException e) { throw new IOException("cancelado"); }
            if (x == null) continue; vivos--;
            if (x instanceof Respuesta) { Respuesta r = (Respuesta) x; r.intentos = i; ultimo = ""; return r; }
            ult = (IOException) x; espera = 0; // fallo: el siguiente sale ya
            if (ult instanceof SinRed) { sinRed.add(((SinRed) ult).nodo); if (sinRed.size() >= Math.min(2, que('p').size())) break; } // no se llega a ninguno de los dos: es la conexion
        }
        if (ult instanceof SinRed) ultimo = "Sin conexión a internet";
        if (ult == null) { boolean tarde = vivos > 0; ultimo = tarde ? "Los nodos están tardando demasiado" : "Los nodos están al límite. Se están enfriando"; ult = new Falla(tarde ? 504 : 429, ultimo, 0); }
        throw ult;
    }
    private static String corta(String s) { s = String.valueOf(s).replaceAll("\\s+", " "); return s.length() > 110 ? s.substring(0, 110) : s; }
    /** la persona pidio otra cosa mientras pensaba */
    public static final class Cortada extends IOException { Cortada() { super("cortada"); } }
    /** no se llego al servidor: no es culpa del modelo */
    static final class SinRed extends IOException { final String nodo; SinRed(String n) { super("sin conexión"); nodo = n; } }
    private IOException sinRed(String prov) { pausar(prov, 4000); return new SinRed(prov); }
    /** un intento con un modelo. Devuelve la Respuesta o la IOException que explica por que no sirvio, y deja anotado cuanto tiene que descansar */
    private Object intento(String prov, String m, String uso, String sistema, List<String[]> msgs, boolean json, int max, Filtro filtro, int tope) {
        String id = prov + "|" + m; long t = System.currentTimeMillis(); final int mio = corte;
        try {
            int tp = Prov.de(prov).tipo; Respuesta r; for (int v = 0; ; v++) try { r = GROQ.equals(prov) ? groq(m, uso, sistema, msgs, json, max, tope) : tp == Prov.GOOGLE ? gemini(m, uso, sistema, msgs, json, max, tope) : tp == Prov.CLAUDE ? claude(m, uso, sistema, msgs, max, tope) : compatible(prov, m, uso, sistema, msgs, json, max, tope); break; }
            catch (Falla e) { throw e; } catch (java.net.SocketTimeoutException e) { throw e; } catch (java.net.UnknownHostException e) { throw e; } catch (java.net.ConnectException e) { throw e; } catch (java.net.NoRouteToHostException e) { throw e; } catch (IOException e) { if (v > 1 || mio != corte || System.currentTimeMillis() - t > 2500) throw e; } // la conexion guardada ya estaba cerrada: se abre otra
            r.prov = prov; r.modelo = m; r.ms = System.currentTimeMillis() - t; gasto(prov, m, 200, "", 0, r.tokens);
            if (r.texto.trim().isEmpty() || filtro != null && !filtro.sirve(r.texto)) throw new Falla(502, "respuesta que no sirve", 0);
            synchronized (pausa) { fallas.remove(id); pausa.remove(id); } a.guardar("ia." + prov + ".estado", "ok"); return r;
        } catch (Falla f) {
            if (mio != corte && ORDEN.equals(uso)) return f; // la corto una orden nueva: no es culpa del modelo
            anota(m + " falló: " + f.codigo + " " + corta(f.getMessage())); if (f.codigo != 502) gasto(prov, m, f.codigo, f.getMessage(), f.espera); ultimo = explicar(prov, f); String t2 = String.valueOf(f.getMessage()).toLowerCase();
            if (f.codigo == 401 || f.codigo == 403 || f.codigo == 402) { a.guardar("ia." + prov + ".estado", f.codigo == 402 ? "cupo" : "clave"); pausar(prov, 300000); } // clave mala: por un rato contesta el otro nodo
            else if (f.codigo == 429) { a.guardar("ia." + prov + ".estado", "cupo"); pausar(id, Math.max(4000, f.espera)); }
            else if (f.codigo == 404 || f.codigo == 410) pausar(id, 24 * 3600000L);
            else if (f.codigo == 400 && !t2.contains("json") && !t2.contains("generate")) pausar(id, 600000);
            else pausar(id, castigo(id, 5000, 600000));
            return f;
        } catch (java.net.SocketTimeoutException e) { if (mio != corte && ORDEN.equals(uso)) return new Falla(504, "cortada", 0); anota(m + " no contestó a tiempo"); pausar(id, castigo(id, 30000, 600000)); ultimo = nombre(prov) + ": está tardando demasiado"; return new Falla(504, "tardó demasiado", 0); }
        catch (java.net.UnknownHostException e) { return sinRed(prov); } catch (java.net.ConnectException e) { return sinRed(prov); } catch (java.net.NoRouteToHostException e) { return sinRed(prov); }
        catch (IOException e) { if (mio == corte) pausar(id, castigo(id, 1500, 120000)); return new Falla(503, "se cortó la conexión", 0); }
        catch (Exception e) { pausar(id, castigo(id, 5000, 600000)); return new Falla(502, "respuesta que no se entiende", 0); }
    }

    private Respuesta groq(String m, String uso, String sistema, List<String[]> msgs, boolean json, int max, int tope) throws Exception {
        for (int intento = 0; ; intento++) {
            JSONObject b = new JSONObject(); JSONArray ms = new JSONArray();
            ms.put(new JSONObject().put("role", "system").put("content", sistema));
            for (String[] x : msgs) ms.put(new JSONObject().put("role", x[0]).put("content", x[1]));
            b.put("model", m); b.put("messages", ms); b.put("temperature", ORDEN.equals(uso) ? 0.2 : 0.7); b.put("max_completion_tokens", max);
            if (json) b.put("response_format", new JSONObject().put("type", "json_object"));
            if (intento == 0) { // ajustes de razonamiento propios de cada familia
                if (m.startsWith("qwen/")) { b.put("reasoning_effort", DIBUJO.equals(uso) ? "low" : "none"); b.put("reasoning_format", "hidden"); }
                else if (m.contains("gpt-oss")) { b.put("reasoning_effort", DIBUJO.equals(uso) ? "medium" : "low"); b.put("include_reasoning", false); }
            }
            try {
                JSONObject j = new JSONObject(http("POST", base(GROQ) + "/chat/completions", cab(GROQ), b.toString(), tope));
                Respuesta r = new Respuesta(); JSONObject c = j.getJSONArray("choices").getJSONObject(0).getJSONObject("message");
                r.texto = limpiar(c.optString("content", "")); JSONObject u = j.optJSONObject("usage"); if (u != null) { r.tokens = u.optInt("total_tokens"); r.entrada = u.optInt("prompt_tokens"); r.salida = u.optInt("completion_tokens"); r.cola = u.optDouble("queue_time", 0) * 1000; r.lectura = u.optDouble("prompt_time", 0) * 1000; r.escritura = u.optDouble("completion_time", 0) * 1000; } return r;
            } catch (Falla f) { if (f.codigo == 400 && intento == 0 && f.getMessage().toLowerCase().contains("reasoning")) continue; throw f; }
        }
    }

    /** ajustes que un modelo no acepto: no se le vuelven a mandar */
    private final Map<String, java.util.Set<String>> sin = java.util.Collections.synchronizedMap(new HashMap<String, java.util.Set<String>>());
    private boolean quita(String id, String que) { java.util.Set<String> q; synchronized (sin) { q = sin.get(id); if (q == null) sin.put(id, q = new java.util.HashSet<>()); } return q.add(que); }
    private boolean va(String id, String que) { java.util.Set<String> q = sin.get(id); return q == null || !q.contains(que); }
    /** cualquier servicio que hable el formato mas comun (chat/completions) */
    private Respuesta compatible(String prov, String m, String uso, String sistema, List<String[]> msgs, boolean json, int max, int tope) throws Exception {
        String id = prov + "|" + m; boolean arte = DIBUJO.equals(uso) || FONDO.equals(uso), oa = "openai".equals(prov);
        for (int intento = 0; ; intento++) {
            JSONObject b = new JSONObject(); JSONArray ms = new JSONArray(); ms.put(new JSONObject().put("role", "system").put("content", sistema)); for (String[] x : msgs) ms.put(new JSONObject().put("role", x[0]).put("content", x[1])); b.put("model", m).put("messages", ms);
            if (va(id, "temperature") && !oa) b.put("temperature", ORDEN.equals(uso) ? 0.2 : 0.7); int mx = arte ? 14000 : max + (oa || !va(id, "corto") ? 1500 : 500); if (va(id, "max_completion_tokens") && oa) b.put("max_completion_tokens", mx); else if (va(id, "max_tokens")) b.put("max_tokens", mx);
            if (json && va(id, "response_format")) b.put("response_format", new JSONObject().put("type", "json_object")); if (oa || m.contains("gpt-oss")) { String e = arte ? "medium" : oa && va(id, "none") ? "none" : "low"; if (va(id, "reasoning")) b.put("reasoning_effort", e); }
            try {
                JSONObject j = new JSONObject(http("POST", base(prov) + "/chat/completions", cab(prov), b.toString(), tope)); Respuesta r = new Respuesta(); JSONObject c = j.getJSONArray("choices").getJSONObject(0).getJSONObject("message"); Object t = c.opt("content"); if (t instanceof JSONArray) { StringBuilder q = new StringBuilder(); for (int i = 0; i < ((JSONArray) t).length(); i++) { JSONObject x = ((JSONArray) t).optJSONObject(i); if (x != null && !x.optString("type").contains("think")) q.append(x.optString("text")); } r.texto = limpiar(q.toString()); } else r.texto = limpiar(c.isNull("content") ? "" : c.optString("content", ""));
                if (r.texto.isEmpty() && va(id, "corto") && intento < 2) { quita(id, "corto"); continue; } // penso tanto que no le quedo lugar para contestar
                JSONObject u = j.optJSONObject("usage"); if (u != null) { r.tokens = u.optInt("total_tokens"); r.entrada = u.optInt("prompt_tokens"); r.salida = u.optInt("completion_tokens"); } return r;
            } catch (Falla f) {
                String t = String.valueOf(f.getMessage()).toLowerCase(); if (f.codigo != 400 && f.codigo != 422 || intento > 5) throw f; boolean otra = false;
                if (t.contains("temperature")) otra = quita(id, "temperature"); else if (t.contains("max_completion_tokens") && !t.contains("max_tokens")) otra = quita(id, "max_completion_tokens"); else if (t.contains("max_tokens")) { otra = oa ? quita(id, "max_tokens") : quita(id, "max_tokens"); } else if (t.contains("reason") || t.contains("effort")) otra = "none".equals(b.optString("reasoning_effort")) ? quita(id, "none") : quita(id, "reasoning"); else if (t.contains("response_format") || t.contains("json")) otra = quita(id, "response_format"); if (!otra) throw f;
            }
        }
    }
    private Respuesta claude(String m, String uso, String sistema, List<String[]> msgs, int max, int tope) throws Exception {
        String id = "anthropic|" + m; boolean arte = DIBUJO.equals(uso) || FONDO.equals(uso);
        for (int intento = 0; ; intento++) {
            JSONArray ms = new JSONArray(); String ant = ""; StringBuilder q = new StringBuilder(); for (String[] x : msgs) { if (ms.length() == 0 && q.length() == 0 && !"user".equals(x[0])) continue; if (!x[0].equals(ant) && q.length() > 0) { ms.put(new JSONObject().put("role", ant).put("content", q.toString())); q.setLength(0); } ant = x[0]; q.append(q.length() > 0 ? "\n" : "").append(x[1]); } if (q.length() > 0) ms.put(new JSONObject().put("role", ant).put("content", q.toString()));
            JSONObject b = new JSONObject().put("model", m).put("max_tokens", arte ? 14000 : max + 300).put("messages", ms); // las instrucciones se repiten en cada orden: guardadas del lado del servicio salen mas rapido y mas barato
            b.put("system", new JSONArray().put(new JSONObject().put("type", "text").put("text", sistema))); if (va(id, "temperature") && !arte) b.put("temperature", ORDEN.equals(uso) ? 0.2 : 0.7);
            try {
                JSONObject j = new JSONObject(http("POST", base("anthropic") + "/messages", cab("anthropic"), b.toString(), tope)); Respuesta r = new Respuesta(); StringBuilder t = new StringBuilder(); JSONArray c = j.optJSONArray("content"); if (c != null) for (int i = 0; i < c.length(); i++) if ("text".equals(c.getJSONObject(i).optString("type"))) t.append(c.getJSONObject(i).optString("text"));
                r.texto = limpiar(t.toString()); JSONObject u = j.optJSONObject("usage"); if (u != null) { r.entrada = u.optInt("input_tokens"); r.salida = u.optInt("output_tokens"); r.tokens = r.entrada + r.salida; } return r;
            } catch (Falla f) { if (f.codigo == 400 && intento < 2 && String.valueOf(f.getMessage()).toLowerCase().contains("temperature") && quita(id, "temperature")) continue; throw f; }
        }
    }

    private Respuesta gemini(String m, String uso, String sistema, List<String[]> msgs, boolean json, int max, int tope) throws Exception {
        for (int intento = 0; ; intento++) {
            JSONObject b = new JSONObject(); JSONArray cs = new JSONArray();
            for (String[] x : msgs) cs.put(new JSONObject().put("role", "assistant".equals(x[0]) ? "model" : "user").put("parts", new JSONArray().put(new JSONObject().put("text", x[1]))));
            b.put("systemInstruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", sistema))));
            b.put("contents", cs);
            JSONObject g = new JSONObject().put("temperature", ORDEN.equals(uso) ? 0.2 : 0.8).put("maxOutputTokens", DIBUJO.equals(uso) ? 14000 : max + 1200);
            if (json) g.put("responseMimeType", "application/json");
            if (intento == 0) g.put("thinkingConfig", new JSONObject().put("thinkingLevel", "low"));
            b.put("generationConfig", g);
            try {
                JSONObject j = new JSONObject(http("POST", base(GEMINI) + "/models/" + m + ":generateContent", cab(GEMINI), b.toString(), tope));
                JSONArray ca = j.optJSONArray("candidates"); StringBuilder s = new StringBuilder();
                if (ca != null && ca.length() > 0) { JSONObject co = ca.getJSONObject(0).optJSONObject("content"); JSONArray ps = co == null ? null : co.optJSONArray("parts"); if (ps != null) for (int i = 0; i < ps.length(); i++) if (!ps.getJSONObject(i).optBoolean("thought")) s.append(ps.getJSONObject(i).optString("text")); }
                Respuesta r = new Respuesta(); r.texto = limpiar(s.toString()); JSONObject u = j.optJSONObject("usageMetadata"); if (u != null) { r.tokens = u.optInt("totalTokenCount"); r.entrada = u.optInt("promptTokenCount"); r.salida = u.optInt("candidatesTokenCount"); } return r;
            } catch (Falla f) { if (f.codigo == 400 && intento == 0 && f.getMessage().toLowerCase().contains("think")) continue; throw f; }
        }
    }

    // ---------------- oido: de audio a texto ----------------
    /** wav de 16 kHz mono. pista: nombres propios que ayudan a escribir bien. Devuelve {texto, proveedor, modelo} */
    public String[] oir(byte[] wav, String pista) throws IOException { return oir(wav, pista, null); }
    public String[] oir(byte[] wav, String pista, String solo) throws IOException {
        IOException ult = null; List<String> ps = que('o'); java.util.Collections.sort(ps, new java.util.Comparator<String>() { public int compare(String x, String y) { return rango(x) - rango(y); } }); // el que mas rapido oye, primero
        for (String p : ps) { if (solo != null && !solo.equals(p)) continue; try { return GEMINI.equals(p) ? oirGemini(wav, pista) : oirArchivo(p, wav, pista); } catch (IOException e) { ult = e; } }
        if (ult == null) ult = new Falla(lista() ? 429 : 401, lista() ? "Ningún nodo puede escuchar en este momento" : "Falta cargar una llave de Orión IA", 0);
        throw ult;
    }
    private static int rango(String p) { return GROQ.equals(p) ? 0 : "openai".equals(p) ? 1 : GEMINI.equals(p) ? 2 : 3; }
    private List<String> oidos(String p) { if (GROQ.equals(p)) return java.util.Arrays.asList(OIDO); if ("elevenlabs".equals(p)) return java.util.Collections.singletonList("scribe_v2"); List<String> l = new ArrayList<>(); try { JSONArray d = new JSONArray(a.leer("ia." + p + ".lista", "[]")); for (int i = 0; i < d.length(); i++) if (d.getString(i).contains("transcribe")) l.add(d.getString(i)); } catch (Exception ignored) { } l.add("whisper-1"); return l; }
    private String[] oirArchivo(String p, byte[] wav, String pista) throws IOException {
        IOException ult = new Falla(429, "Los nodos están al límite", 0); long now = System.currentTimeMillis(); boolean once = "elevenlabs".equals(p), groq = GROQ.equals(p);
        for (String m : oidos(p)) {
            String id = p + "|" + m; synchronized (pausa) { Long h = pausa.get(id); if (h != null && h > now) continue; }
            try {
                String b = "----orion" + System.nanoTime(); ByteArrayOutputStream o = new ByteArrayOutputStream();
                String[][] cs = once ? new String[][]{{"model_id", m}, {"language_code", "es"}} : new String[][]{{"model", m}, {"language", "es"}, {"response_format", groq ? "verbose_json" : "json"}, {"prompt", pista == null ? "" : pista}, {"temperature", "0"}};
                for (String[] c : cs) if (groq || !c[0].equals("temperature")) o.write(("--" + b + "\r\nContent-Disposition: form-data; name=\"" + c[0] + "\"\r\n\r\n" + c[1] + "\r\n").getBytes("UTF-8"));
                o.write(("--" + b + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"voz.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes("UTF-8")); o.write(wav); o.write(("\r\n--" + b + "--\r\n").getBytes("UTF-8"));
                JSONObject j = new JSONObject(new String(pedirBytes("POST", base(p) + (once ? "/speech-to-text" : "/audio/transcriptions"), cab(p), o.toByteArray(), "multipart/form-data; boundary=" + b, 30000), "UTF-8"));
                String t = j.optString("text").trim(); JSONArray sg = j.optJSONArray("segments"); double ns = 0; int n = 0;
                if (sg != null) for (; n < sg.length(); n++) ns += sg.getJSONObject(n).optDouble("no_speech_prob", 0);
                if (n > 0 && ns / n > .85 || fantasma(t)) t = "";
                return new String[]{t, p, m};
            } catch (Falla f) { ult = f; ultimo = explicar(p, f); if (f.codigo == 401 || f.codigo == 403) break; synchronized (pausa) { pausa.put(id, System.currentTimeMillis() + (f.codigo == 429 ? Math.max(8000, f.espera) : f.codigo == 404 ? 24 * 3600000L : 15000)); } }
            catch (IOException e) { ult = e; ultimo = "Sin conexión a internet"; } catch (Exception e) { ult = new IOException(e.getMessage()); }
        }
        throw ult;
    }
    private String[] oirGemini(byte[] wav, String pista) throws IOException {
        IOException ult = null;
        for (String m : reservas()) {
            try {
                JSONArray ps = new JSONArray().put(new JSONObject().put("inlineData", new JSONObject().put("mimeType", "audio/wav").put("data", b64(wav)))).put(new JSONObject().put("text", "Transcribí exactamente lo que dice la persona, en español. Respondé solo con sus palabras, sin comillas ni comentarios. Si no hay voz, respondé vacío. Nombres que puede decir: " + pista));
                JSONObject b = new JSONObject().put("contents", new JSONArray().put(new JSONObject().put("role", "user").put("parts", ps))).put("generationConfig", new JSONObject().put("temperature", 0).put("maxOutputTokens", 600));
                String t = textoGemini(http("POST", base(GEMINI) + "/models/" + m + ":generateContent", cab(GEMINI), b.toString(), 20000)).replaceAll("^[\"“]|[\"”]$", "").trim(); return new String[]{fantasma(t) ? "" : t, GEMINI, m};
            } catch (Falla f) { gasto(GEMINI, m, f.codigo, f.getMessage(), f.espera); ult = f; ultimo = explicar(GEMINI, f); if (f.codigo == 401 || f.codigo == 403) break; pausar(GEMINI + "|" + m, f.codigo == 404 ? 24 * 3600000L : Math.max(8000, f.espera)); } catch (IOException e) { ult = e; ultimo = "Sin conexión a internet"; } catch (Exception e) { ult = new IOException(e.getMessage()); }
        }
        throw ult == null ? new Falla(429, "Los nodos están al límite", 0) : ult;
    }
    /** con ruido a veces "oye" islandes, ruso o chino: si hay demasiadas letras que no son de aca, no se entendio */
    static boolean ajeno(String t) { int n = 0, m = 0; for (int i = 0; i < t.length(); i++) { char c = Character.toLowerCase(t.charAt(i)); if (!Character.isLetter(c)) continue; n++; if (!(c >= 'a' && c <= 'z') && "áéíóúüñàèìòùâêîôûäëïöçãõ".indexOf(c) < 0) m += c > 0x24F ? 3 : 1; } return m > 2 && m * 100 > n * 12; }
    /** Whisper a veces inventa estas frases cuando hay silencio */
    static boolean fantasma(String t) { if (ajeno(t)) return true; String x = t.toLowerCase().replaceAll("[¡!¿?.,…]", "").trim(); return x.isEmpty() || x.startsWith("subtítulos") || x.startsWith("subtitulos") || x.contains("amara.org") || x.equals("gracias por ver el video") || x.equals("gracias por ver") || x.equals("suscríbete") || x.equals("música"); }
    static String textoGemini(String r) throws Exception { JSONArray ca = new JSONObject(r).optJSONArray("candidates"); StringBuilder s = new StringBuilder(); if (ca != null && ca.length() > 0) { JSONObject co = ca.getJSONObject(0).optJSONObject("content"); JSONArray p = co == null ? null : co.optJSONArray("parts"); if (p != null) for (int i = 0; i < p.length(); i++) if (!p.getJSONObject(i).optBoolean("thought")) s.append(p.getJSONObject(i).optString("text")); } return limpiar(s.toString()); }

    private List<String> reservas() { List<String> l = new ArrayList<>(); long now = System.currentTimeMillis(); for (String u : new String[]{ORDEN, ULTIMO}) for (String m : modelos(GEMINI, u)) if (!l.contains(m) && !pausado(GEMINI, m, now)) l.add(m); return l; }
    /** mira una imagen (JPEG) y contesta el primer nodo que pueda ver */
    public String mirar(byte[] jpg, String pregunta) throws IOException {
        IOException ult = new Falla(401, "Para mirar la pantalla hace falta una llave de Google, OpenAI o Claude", 0); if (!ve()) { ultimo = ult.getMessage(); throw ult; }
        for (String p : que('v')) try { return GEMINI.equals(p) ? mirarGemini(jpg, pregunta) : mirarOtro(p, jpg, pregunta); } catch (IOException e) { ult = e; } throw ult;
    }
    private String mirarOtro(String p, byte[] jpg, String pregunta) throws IOException {
        IOException ult = new Falla(429, "Los nodos están al límite", 0); boolean cl = Prov.de(p).tipo == Prov.CLAUDE;
        for (String m : modelos(p, ORDEN)) try {
            JSONObject img = cl ? new JSONObject().put("type", "image").put("source", new JSONObject().put("type", "base64").put("media_type", "image/jpeg").put("data", b64(jpg))) : new JSONObject().put("type", "image_url").put("image_url", new JSONObject().put("url", "data:image/jpeg;base64," + b64(jpg)));
            JSONObject b = new JSONObject().put("model", m).put("messages", new JSONArray().put(new JSONObject().put("role", "user").put("content", new JSONArray().put(img).put(new JSONObject().put("type", "text").put("text", pregunta))))); b.put("openai".equals(p) ? "max_completion_tokens" : "max_tokens", 1800);
            JSONObject j = new JSONObject(http("POST", base(p) + (cl ? "/messages" : "/chat/completions"), cab(p), b.toString(), 30000)); gasto(p, m, 200, "", 0); if (!cl) return limpiar(j.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content")); StringBuilder t = new StringBuilder(); JSONArray c = j.optJSONArray("content"); if (c != null) for (int i = 0; i < c.length(); i++) t.append(c.getJSONObject(i).optString("text")); return limpiar(t.toString());
        } catch (Falla f) { gasto(p, m, f.codigo, f.getMessage(), f.espera); ult = f; ultimo = explicar(p, f); if (f.codigo == 401 || f.codigo == 403) break; } catch (IOException e) { ult = e; } catch (Exception e) { ult = new IOException(e.getMessage()); }
        throw ult;
    }
    private String mirarGemini(byte[] jpg, String pregunta) throws IOException {
        IOException ult = new Falla(429, "Los nodos están al límite", 0);
        for (String m : reservas()) try {
            JSONArray ps = new JSONArray().put(new JSONObject().put("inlineData", new JSONObject().put("mimeType", "image/jpeg").put("data", b64(jpg)))).put(new JSONObject().put("text", pregunta));
            JSONObject b = new JSONObject().put("contents", new JSONArray().put(new JSONObject().put("role", "user").put("parts", ps))).put("generationConfig", new JSONObject().put("temperature", 0.2).put("maxOutputTokens", 900));
            String rr = textoGemini(http("POST", base(GEMINI) + "/models/" + m + ":generateContent", cab(GEMINI), b.toString(), 30000)); gasto(GEMINI, m, 200, "", 0); return rr;
        } catch (Falla f) { gasto(GEMINI, m, f.codigo, f.getMessage(), f.espera); ult = f; ultimo = explicar(GEMINI, f); if (f.codigo == 401 || f.codigo == 403) break; pausar(GEMINI + "|" + m, f.codigo == 404 ? 24 * 3600000L : Math.max(8000, f.espera)); } catch (IOException e) { ult = e; } catch (Exception e) { ult = new IOException(e.getMessage()); }
        throw ult;
    }

    // ---------------- voz: de texto a audio ----------------
    /** devuelve un WAV (24 kHz, mono, 16 bits) con la voz de Orion */
    public byte[] hablar(String texto, String voz, String estilo) throws IOException { return hablar(texto, voz, estilo, null); }
    /** quien hablo la ultima vez: la voz propia de ElevenLabs no necesita tratamiento */
    public volatile String hablo = "";
    public byte[] hablar(String texto, String voz, String estilo, String solo) throws IOException {
        IOException ult = new Falla(401, "Ningún nodo puede hablar", 0); List<String> l = que('h'); if (l.remove("elevenlabs")) l.add(0, "elevenlabs"); // si esta, es la voz propia de Orion
        for (String p : l) try { byte[] w = "elevenlabs".equals(p) ? once(texto) : GEMINI.equals(p) ? hablarGemini(texto, voz, estilo, solo) : hablarOtro(p, texto, estilo); hablo = p; return w; } catch (IOException e) { ult = e; } throw ult;
    }
    /** cuantas letras le quedan este mes a la voz propia */
    public JSONObject cupoVoz(boolean ya) throws IOException {
        try { JSONObject c = new JSONObject(a.leer("ia.elevenlabs.cupo", "{}")); if (!ya && System.currentTimeMillis() - c.optLong("ts") < 1800000L) return c;
            JSONObject s = new JSONObject(http("GET", base("elevenlabs") + "/user/subscription", cab("elevenlabs"), null, 9000)); c = new JSONObject().put("usados", s.optLong("character_count")).put("tope", s.optLong("character_limit", 10000)).put("renueva", s.optLong("next_character_count_reset_unix")).put("ts", System.currentTimeMillis()); a.guardar("ia.elevenlabs.cupo", c.toString()); return c; } catch (IOException e) { throw e; } catch (Exception e) { return new JSONObject(); }
    }
    /** la voz de Orion en ElevenLabs. Los textos largos usan el modelo rapido, que gasta la mitad */
    private byte[] once(String t) throws IOException {
        String id = "elevenlabs|voz"; synchronized (pausa) { Long h = pausa.get(id); if (h != null && h > System.currentTimeMillis()) throw new Falla(429, "La voz propia llegó a su límite", 0); }
        try {
            String v = a.leer("ia.elevenlabs.voz", VOZ_ONCE), m = t.length() > 220 ? "eleven_flash_v2_5" : "eleven_v4";
            for (int i = 0; ; i++) try {
                JSONObject b = new JSONObject().put("text", t).put("model_id", m); if (m.contains("flash")) b.put("language_code", "es"); byte[] w = pedirBytes("POST", base("elevenlabs") + "/text-to-speech/" + v + "?output_format=pcm_24000", cab("elevenlabs"), b.toString().getBytes("UTF-8"), "application/json", 45000); if (w.length < 2000) throw new Falla(502, "no devolvió audio", 0);
                try { JSONObject c = new JSONObject(a.leer("ia.elevenlabs.cupo", "{}")); a.guardar("ia.elevenlabs.cupo", c.put("usados", c.optLong("usados") + (m.contains("flash") ? t.length() / 2 : t.length())).toString()); } catch (Exception ignored) { } return Timbre.escribir(muestras(w));
            } catch (Falla f) { String q = String.valueOf(f.getMessage()).toLowerCase(); if (i > 1) throw f; if (f.codigo == 404 || q.contains("voice")) { String o = otraVoz(v); if (o == null) throw f; v = o; a.guardar("ia.elevenlabs.voz", v); } else if (f.codigo == 400 && q.contains("model") && !m.contains("flash")) m = "eleven_flash_v2_5"; else throw f; }
        } catch (Falla f) { ultimo = explicar("elevenlabs", f); pausar(id, f.codigo == 401 || f.codigo == 402 || String.valueOf(f.getMessage()).contains("quota") ? 3600000L : Math.max(20000, f.espera)); throw f; } catch (IOException e) { throw e; } catch (Exception e) { throw new IOException(e.getMessage()); }
    }
    private static short[] muestras(byte[] w) { short[] s = new short[w.length / 2]; for (int i = 0; i < s.length; i++) s[i] = (short) ((w[i * 2] & 255) | w[i * 2 + 1] << 8); return s; }
    /** en otra cuenta la voz propia no existe: usa la que se llame Orion o, si no hay, la masculina mas grave */
    private String otraVoz(String mala) throws Exception {
        JSONArray l = new JSONObject(http("GET", base("elevenlabs") + "/voices", cab("elevenlabs"), null, 12000)).optJSONArray("voices"); String mejor = null; int pm = 0; if (l != null) for (int i = 0; i < l.length(); i++) { JSONObject v = l.getJSONObject(i); String q = (v.optString("name") + " " + v.optString("description") + " " + v.optJSONObject("labels")).toLowerCase(); if (v.optString("voice_id").equals(mala)) continue; int n = (q.startsWith("ori") ? 100 : 0) + (q.contains("\"male") ? 20 : 0) + (q.contains("deep") ? 12 : 0) + (q.contains("calm") || q.contains("authorit") || q.contains("wise") ? 5 : 0); if (n > pm) { pm = n; mejor = v.optString("voice_id"); } } return mejor;
    }
    private byte[] hablarOtro(String p, String t, String estilo) throws IOException {
        IOException ult = new Falla(404, "Ese nodo no tiene voz", 0); List<String> l = new ArrayList<>(); try { JSONArray d = new JSONArray(a.leer("ia." + p + ".lista", "[]")); for (int i = 0; i < d.length(); i++) if (d.getString(i).contains("tts")) l.add(d.getString(i)); } catch (Exception ignored) { }
        for (String m : l) { if (pausado(p, m, System.currentTimeMillis())) continue; try { JSONObject b = new JSONObject().put("model", m).put("voice", "onyx").put("input", t).put("response_format", "pcm"); if (!m.startsWith("tts-1")) b.put("instructions", estilo == null || estilo.isEmpty() ? ESTILO : estilo); byte[] w = pedirBytes("POST", base(p) + "/audio/speech", cab(p), b.toString().getBytes("UTF-8"), "application/json", 45000); gasto(p, m, 200, "", 0); return Timbre.escribir(muestras(w)); } catch (Falla f) { ult = f; pausar(p + "|" + m, f.codigo == 404 ? 24 * 3600000L : Math.max(15000, f.espera)); } catch (Exception e) { ult = new IOException(e.getMessage()); } } throw ult;
    }
    private byte[] hablarGemini(String texto, String voz, String estilo, String solo) throws IOException {
        IOException ult = new Falla(401, "Falta un nodo que hable", 0); long now = System.currentTimeMillis();
        for (String m : VOZ) {
            if (solo != null && !m.equals(solo)) continue;
            String id = GEMINI + "|" + m; synchronized (pausa) { Long h = pausa.get(id); if (h != null && h > now) { ult = new Falla(429, "La voz en vivo llegó a su límite por hoy", 0); continue; } }
            try {
                JSONObject t = new JSONObject().put("type", "text").put("text", texto).put("annotations", new JSONArray().put(new JSONObject().put("type", "speech_metadata").put("style", estilo == null || estilo.isEmpty() ? ESTILO : estilo)));
                JSONObject b = new JSONObject().put("model", m).put("input", new JSONArray().put(new JSONObject().put("type", "user_input").put("content", new JSONArray().put(t)))).put("response_format", new JSONObject().put("type", "audio")).put("generation_config", new JSONObject().put("speech_config", new JSONArray().put(new JSONObject().put("voice", voz == null || voz.isEmpty() ? VOZ_ORION : voz))));
                JSONObject r = new JSONObject(http("POST", base(GEMINI) + "/interactions", cab(GEMINI), b.toString(), texto.length() > 400 ? 240000 : 60000));
                JSONArray st = r.optJSONArray("steps"); if (st == null) st = r.optJSONArray("outputs"); String d = null;
                if (st != null) for (int i = 0; i < st.length(); i++) { JSONObject x = st.getJSONObject(i); JSONArray c = x.optJSONArray("content"); if (c == null) { if ("audio".equals(x.optString("type"))) d = x.optString("data"); continue; } for (int k = 0; k < c.length(); k++) if ("audio".equals(c.getJSONObject(k).optString("type"))) d = c.getJSONObject(k).optString("data"); }
                if (d == null || d.length() < 100) throw new Falla(502, "no devolvió audio: " + r.toString().substring(0, Math.min(160, r.toString().length())), 0);
                gasto(GEMINI, m, 200, "", 0); return db64(d);
            } catch (Falla f) { gasto(GEMINI, m, f.codigo, f.getMessage(), f.espera); ult = f; synchronized (pausa) { pausa.put(id, System.currentTimeMillis() + (f.codigo == 429 ? Math.max(20000, f.espera) : f.codigo == 404 ? 24 * 3600000L : 10000)); } }
            catch (IOException e) { ult = e; } catch (Exception e) { ult = new IOException(e.getMessage()); }
        }
        throw ult;
    }
    static final char[] A64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();
    static String b64(byte[] b) { StringBuilder s = new StringBuilder(b.length * 4 / 3 + 4); for (int i = 0; i < b.length; i += 3) { int v = (b[i] & 255) << 16 | (i + 1 < b.length ? (b[i + 1] & 255) << 8 : 0) | (i + 2 < b.length ? b[i + 2] & 255 : 0); s.append(A64[v >> 18]).append(A64[v >> 12 & 63]).append(i + 1 < b.length ? A64[v >> 6 & 63] : '=').append(i + 2 < b.length ? A64[v & 63] : '='); } return s.toString(); }
    static byte[] db64(String s) { int[] t = new int[128]; for (int i = 0; i < 64; i++) t[A64[i]] = i; t['-'] = 62; t['_'] = 63; ByteArrayOutputStream o = new ByteArrayOutputStream(s.length() * 3 / 4); int v = 0, n = 0; for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c == '=' || c == '\n' || c == '\r') continue; v = v << 6 | t[c & 127]; if (++n == 4) { o.write(v >> 16); o.write(v >> 8); o.write(v); v = 0; n = 0; } } if (n == 3) { o.write(v >> 10); o.write(v >> 2); } else if (n == 2) o.write(v >> 4); return o.toByteArray(); }

    static String limpiar(String s) { return s.replaceAll("(?s)<think>.*?</think>", "").trim(); }

    /** saca el objeto JSON de la respuesta aunque venga con texto o cercos alrededor */
    public static JSONObject json(String s) throws Exception {
        int i = s.indexOf('{'), j = s.lastIndexOf('}');
        if (i < 0 || j <= i) throw new Exception("la IA no devolvió datos");
        return new JSONObject(s.substring(i, j + 1));
    }

    /**
     * Primer video de YouTube para una busqueda: {id, titulo}. Usa la llave de Google si esa cuenta tiene activada la busqueda de YouTube
     * (YouTube Data API); si no, null. Lo averigua una vez, por atras, para no hacer esperar a nadie.
     */
    public String[] video(final String q) {
        if (!tiene(GEMINI)) return null; String e = a.leer("ia.gemini.yt", ""); long n = System.currentTimeMillis();
        if (!e.startsWith("si")) { long h = 0; try { h = Long.parseLong(e.replaceAll("\\D", "")); } catch (Exception ignored) { } if (h < n) { a.guardar("ia.gemini.yt", "no" + (n + 600000L)); Thread t = new Thread(new Runnable() { public void run() { try { buscar(q, 9000); a.guardar("ia.gemini.yt", "si"); } catch (Falla f) { sinVideo(f); } catch (Exception ignored) { } } }, "videos"); t.setDaemon(true); t.start(); } return null; }
        try { return buscar(q, 3500); } catch (Falla f) { sinVideo(f); return null; } catch (Exception x) { return null; }
    }
    private void sinVideo(Falla f) { a.guardar("ia.gemini.yt", "no" + (System.currentTimeMillis() + (f.codigo == 429 || String.valueOf(f.getMessage()).toLowerCase().contains("quota") ? 6 * 3600000L : f.codigo >= 500 ? 600000L : 5 * 86400000L))); }
    private String[] buscar(String q, int espera) throws Exception {
        JSONArray it = new JSONObject(http("GET", baseYoutube + "/search?part=snippet&type=video&maxResults=1&q=" + java.net.URLEncoder.encode(q, "UTF-8"), new String[]{"x-goog-api-key", clave(GEMINI)}, null, espera)).optJSONArray("items"); if (it == null || it.length() == 0) return null; JSONObject v = it.getJSONObject(0);
        return new String[]{v.getJSONObject("id").optString("videoId"), v.getJSONObject("snippet").optString("title").replace("&amp;", "&").replace("&#39;", "'").replace("&quot;", "\"")};
    }

    public static String http(String metodo, String url, String[] cab, String cuerpo, int espera) throws IOException { return new String(pedirBytes(metodo, url, cab, cuerpo == null ? null : cuerpo.getBytes("UTF-8"), "application/json; charset=utf-8", espera), "UTF-8"); }
    /** cabeceras de cupo de la ultima respuesta de este hilo */
    static final ThreadLocal<Map<String, String>> CAB = new ThreadLocal<>();
    static byte[] pedirBytes(String metodo, String url, String[] cab, byte[] b, String tipo, int espera) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection(); java.util.Set<HttpURLConnection> an = ANOTA.get(); if (an != null) an.add(c); boolean bien = false;
        try {
            c.setRequestMethod(metodo); c.setConnectTimeout(6000); c.setReadTimeout(espera);
            if (cab != null) for (int i = 0; i + 1 < cab.length; i += 2) c.setRequestProperty(cab[i], cab[i + 1]); c.setRequestProperty("Accept", "application/json, */*"); c.setRequestProperty("User-Agent", "OrionOS/8");
            if (b != null) { c.setDoOutput(true); c.setRequestProperty("Content-Type", tipo); c.setFixedLengthStreamingMode(b.length); try (OutputStream o = c.getOutputStream()) { o.write(b); } }
            int code = c.getResponseCode(); Map<String, String> hs = new HashMap<>(); for (String k : new String[]{"limit-requests", "remaining-requests", "reset-requests", "limit-tokens", "remaining-tokens"}) { String v = c.getHeaderField("x-ratelimit-" + k); if (v != null) hs.put(k, v); } CAB.set(hs);
            if (code >= 400) {
                String r = leer(c.getErrorStream()), m = "error";
                try { JSONObject e = new JSONObject(r.trim().startsWith("[") ? r.trim().substring(1) : r).optJSONObject("error"); if (e != null) { m = e.optString("message", m); if (code == 429 && r.contains("PerDay")) m = "per day " + m; } else { JSONObject q = new JSONObject(r); Object d = q.opt("detail"); m = d instanceof JSONObject ? ((JSONObject) d).optString("status") + " " + ((JSONObject) d).optString("message") : d instanceof JSONArray || d == null ? q.optString("message", q.optString("error", m)) : String.valueOf(d); } } catch (Exception ignored) { }
                long esp = 0; String ra = c.getHeaderField("retry-after"); try { if (ra != null) esp = (long) (Double.parseDouble(ra) * 1000); } catch (Exception ignored) { }
                if (esp == 0 && code == 429) { java.util.regex.Matcher q = java.util.regex.Pattern.compile("(?:retry|try again) in ([0-9.hmsd]+)").matcher(m.toLowerCase()); if (q.find()) esp = dura(q.group(1)); }
                if (code == 400 && m.toLowerCase().contains("api key")) code = 401;
                throw new Falla(code, m.length() > 260 ? m.substring(0, 260) : m, esp);
            }
            try (InputStream i = c.getInputStream(); ByteArrayOutputStream o = new ByteArrayOutputStream()) { byte[] q = new byte[16384]; int n; while ((n = i.read(q)) > 0) o.write(q, 0, n); bien = true; return o.toByteArray(); }
        } finally { if (an != null) an.remove(c); if (!bien) c.disconnect(); } // si salio bien, la conexion queda abierta: el pedido siguiente se ahorra el saludo
    }
    static String leer(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream i = in; ByteArrayOutputStream o = new ByteArrayOutputStream()) { byte[] b = new byte[8192]; int n; while ((n = i.read(b)) > 0) o.write(b, 0, n); return o.toString("UTF-8"); }
    }
}
