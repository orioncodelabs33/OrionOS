package com.orioncodelabs.instalador;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Todo lo que se le hace a la tele, en orden y con vuelta atras.
 * Nunca borra ni desactiva nada de la tele: OrionOS entra como una app mas y el inicio original queda intacto.
 */
final class Instalador {
    static final String B = "com.orioncodelabs.boot", INICIO = B + "/" + B + ".LauncherActivity", ACC = B + "/" + B + ".OrionAccessService", NOT = B + "/" + B + ".OrionNotifService", ARC = "com.orioncodelabs.arcanum", D = "/data/local/tmp/orion";
    static final int MINIMO = 25, PRUEBA = 60;
    /** Android 7 no sabe donde armar los textos largos si no se le dice */
    private static final String TMP = "export TMPDIR=/data/local/tmp; ";
    /** lo que cambia de una prueba a otra: de donde salen los APK */
    interface Paquetes { InputStream abre(String cual) throws IOException; long mide(String cual) throws IOException; }
    interface Oyente { void va(String paso, int pct, String texto); }
    static final class NoSirve extends IOException { final String causa; NoSirve(String c, String t) { super(t); causa = c; } }

    /** como es la tele y como estaba antes de tocar nada */
    static final class Tele {
        int sdk; String version = "", marca = "", fabrica = "", modelo = "", abi = "", fuego = ""; boolean tv, fire, certificada; long libres, memoria, reserva = 200; String inicio = "", orion = "", arcanum = ""; final Map<String, String> antes = new LinkedHashMap<>();
        String nombre() { String m = fabrica.isEmpty() ? marca : fabrica; m = m.isEmpty() ? "" : m.substring(0, 1).toUpperCase() + m.substring(1); return modelo.toLowerCase().startsWith(m.toLowerCase()) ? modelo : (m + " " + modelo).trim(); }
    }
    final Adb a; final Tele t = new Tele(); /** la persona asegura que es un TV Box aunque el equipo diga otra cosa */ boolean forzada;
    Instalador(Adb a) { this.a = a; }

    // ---------------- mirar sin tocar ----------------
    private String una(String o) throws IOException { String r = a.corre(o + " 2>/dev/null"); int i = r.lastIndexOf('\n'); return (i < 0 ? r : r.substring(i + 1)).trim(); }
    private String pone(String o) throws IOException { return a.corre(o + " 2>&1"); }
    private String ajuste(String tabla, String k) throws IOException { String v = una("settings get " + tabla + " " + k); return "null".equals(v) ? "" : v; }
    String inicioActual() throws IOException { String r = una("cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME"); return r.contains("/") ? r : ""; }
    private String version(String p) throws IOException { String r = a.corre("dumpsys package " + p + " 2>/dev/null | grep -m1 versionCode"); int i = r.indexOf("versionCode="); if (i < 0) return ""; r = r.substring(i + 12); int j = 0; while (j < r.length() && Character.isDigit(r.charAt(j))) j++; return r.substring(0, j); }

    Tele mira() throws IOException {
        String[] p = a.corre("for k in ro.build.version.sdk ro.build.version.release ro.product.brand ro.product.manufacturer ro.product.model ro.product.cpu.abilist ro.build.version.fireos ro.build.characteristics; do echo \"=$(getprop $k)\"; done").split("\n"); String[] v = new String[8]; for (int i = 0; i < 8; i++) v[i] = i < p.length && p[i].startsWith("=") ? p[i].substring(1).trim() : "";
        try { t.sdk = Integer.parseInt(v[0]); } catch (Exception e) { throw new IOException("la tele no dice que version tiene"); } t.version = v[1]; t.marca = v[2]; t.fabrica = v[3]; t.modelo = v[4]; t.abi = v[5]; t.fuego = v[6];
        String f = a.corre("pm list features"); t.fire = !t.fuego.isEmpty() || f.contains("amazon.hardware.fire_tv") || "Amazon".equalsIgnoreCase(t.fabrica); t.certificada = f.contains("com.google.android.tv.installed") || f.contains("com.google.android.feature.GOOGLE_EXPERIENCE") || f.contains("com.google.android.tv"); t.tv = t.fire || f.contains("android.software.leanback") || f.contains("android.hardware.type.television") || v[7].contains("tv") || v[7].contains("box") || forzada;
        String df = a.corre(LUGAR); t.libres = espacio(df); t.reserva = reserva(df); for (String l : a.corre("cat /proc/meminfo").split("\n")) if (l.startsWith("MemTotal")) t.memoria = numero(l) / 1024;
        t.inicio = inicioActual(); t.orion = version(B); t.arcanum = version(ARC); return t;
    }
    /** que clase de tele es, para mostrarle a la persona la que corresponde: manda la pantalla de inicio que trajo de fabrica */
    String familia() throws IOException {
        if (t.fire) return "fire"; String i = t.inicio.isEmpty() || t.inicio.startsWith(B) ? inicioDeFabrica() : t.inicio; return familia(i, t.certificada);
    }
    static String familia(String i, boolean certificada) { return i.startsWith("com.google.android.apps.tv.launcherx") ? "google" : i.startsWith("com.google.android.tvlauncher") || i.startsWith("com.google.android.leanbacklauncher") || certificada ? "android" : "box"; }
    static long numero(String l) { StringBuilder s = new StringBuilder(); for (char c : l.toCharArray()) if (Character.isDigit(c)) s.append(c); else if (s.length() > 0) break; return s.length() == 0 ? 0 : Long.parseLong(s.toString()); }
    /** antes de medir el lugar saca lo que haya quedado de una copia que se corto */
    private static final String LUGAR = "rm -f " + D + "/*.apk 2>/dev/null; df -k /data 2>/dev/null || df /data";
    /** megas libres segun df: la columna que esta justo antes del porcentaje */
    static long espacio(String df) { for (String l : df.split("\n")) { String[] c = l.trim().split("\\s+"); for (int i = 2; i < c.length; i++) if (c[i].endsWith("%")) { try { return Long.parseLong(c[i - 1]) / 1024; } catch (Exception e) {} } if (c.length == 5 && l.contains("/data")) return conLetra(c[3]); } return -1; }
    private static long conLetra(String s) { double n; try { n = Double.parseDouble(s.replaceAll("[^0-9.]", "")); } catch (Exception e) { return -1; } return (long) (s.endsWith("G") ? n * 1024 : s.endsWith("K") ? n / 1024 : n); }

    /** lo que Android se guarda sin dejar usar: la vigesima parte del disco, hasta 500 MB */
    static long reserva(String df) { for (String l : df.split("\n")) { String[] c = l.trim().split("\\s+"); for (int i = 4; i < c.length; i++) if (c[i].endsWith("%")) try { return Math.min(500, Long.parseLong(c[i - 3]) / 1024 / 20); } catch (Exception e) {} } return 200; }
    /** megas libres sin los que no entra de ninguna manera; de ahi para arriba decide Android, que tambien puede hacer lugar */
    static long falta(long pesa) { return pesa / 1048576 + 60; }
    /** frena antes de tocar nada si no va a andar, y dice por que */
    void sirve(long pesa) throws NoSirve {
        if (t.sdk < MINIMO) throw new NoSirve("vieja", "Esta tele tiene Android " + t.version + ". Hace falta 7.1 o más nuevo.");
        if (!t.tv) throw new NoSirve("noes", "Esto no parece una tele. Revise que haya elegido el equipo correcto.");
        if (t.libres >= 0 && t.libres < falta(pesa)) throw new NoSirve("espacio", "Quedan " + t.libres + " MB libres y hacen falta " + falta(pesa) + ". Borre alguna aplicación que no use y pruebe de nuevo.");
        if (t.memoria > 0 && t.memoria < 700) throw new NoSirve("memoria", "La tele tiene " + t.memoria + " MB de memoria. Con menos de 700, OrionOS andaría lento.");
    }
    private static final String[][] GUARDA = {{"secure", "enabled_accessibility_services"}, {"secure", "accessibility_enabled"}, {"secure", "enabled_notification_listeners"}, {"secure", "screensaver_components"}, {"secure", "screensaver_enabled"}, {"secure", "screensaver_activate_on_sleep"}, {"system", "screen_off_timeout"}};
    /** un numero que distingue esta tele de otra igual; no sale del celular */
    String serie() throws IOException { String s = una("getprop ro.serialno"); return s.isEmpty() ? una("getprop ro.boot.serialno") : s; }
    /** el inicio que trajo la tele, cuando ya no se puede preguntar cual era */
    String inicioDeFabrica() throws IOException {
        String[] conocidos = {"com.google.android.apps.tv.launcherx", "com.google.android.tvlauncher", "com.google.android.leanbacklauncher", "com.amazon.tv.launcher", "com.amazon.firehomestarter", "com.droidlogic.mboxlauncher", "com.android.launcher3"}; String r = a.corre("cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME 2>/dev/null"), otro = "";
        List<String> l = new ArrayList<>(); for (String x : r.split("\n")) { x = x.trim(); if (x.contains("/") && !x.contains(" ") && !x.startsWith(B) && !x.contains("settings") && !x.contains("setupwraith") && !x.contains("provision")) l.add(x); } for (String k : conocidos) for (String x : l) if (x.startsWith(k + "/")) return x; return l.isEmpty() ? otro : l.get(0);
    }
    /** segunda copia, en la propia tele: sirve aunque se pierda el celular */
    static final String COPIA = "/sdcard/Download/OrionOS-respaldo.txt";
    void dejaRespaldo(String txt) { try { a.corre(TMP + "mkdir -p /sdcard/Download; cat > " + COPIA + " <<'FIN'\n" + txt + "\nFIN"); } catch (IOException e) { /* la copia principal ya esta en el celular */ } }
    Map<String, String> respaldoEnTele() throws IOException {
        String s = a.corre("cat " + COPIA + " 2>/dev/null"); int i = s.indexOf("Como estaba:"); if (i < 0) return null; Map<String, String> m = new LinkedHashMap<>(); for (String l : s.substring(i).split("\n")) { int j = l.indexOf(" = "); if (l.startsWith("  ") && j > 0) { String v = l.substring(j + 3); m.put(l.substring(2, j), "(vacio)".equals(v) ? "" : v); } else if (l.trim().isEmpty()) break; } return m.isEmpty() ? null : m;
    }
    /** anota como estaba todo lo que despues se puede tocar */
    Map<String, String> anota() throws IOException { t.antes.clear(); t.antes.put("inicio", t.inicio); t.antes.putAll(ajustes()); return t.antes; }
    private Map<String, String> ajustes() throws IOException {
        StringBuilder o = new StringBuilder(); for (String[] g : GUARDA) o.append("echo \"=$(settings get ").append(g[0]).append(' ').append(g[1]).append(" 2>/dev/null)\";"); String[] r = a.corre(o.toString()).split("\n"); Map<String, String> m = new LinkedHashMap<>(); int k = 0;
        for (String l : r) if (l.startsWith("=") && k < GUARDA.length) { String v = l.substring(1).trim(); m.put(GUARDA[k][0] + "." + GUARDA[k][1], "null".equals(v) ? "" : v); k++; } if (k != GUARDA.length) throw new IOException("la tele no contesto todos los ajustes"); return m;
    }
    String respaldo(String fecha) {
        StringBuilder s = new StringBuilder("RESPALDO DE LA TELE - OrionOS Instalador\n" + fecha + "\n" + t.nombre() + " - Android " + t.version + "\n\nComo estaba:\n"); for (Map.Entry<String, String> e : t.antes.entrySet()) s.append("  ").append(e.getKey()).append(" = ").append(e.getValue().isEmpty() ? "(vacio)" : e.getValue()).append('\n');
        return s.append("\nPara volver atras a mano:\n").append(vuelta()).append("  pm uninstall ").append(B).append('\n').toString();
    }
    static String comillas(String v) { return "'" + v.replace("'", "'\\''") + "'"; }
    /** las ordenes que dejan la tele como estaba */
    String vuelta() {
        StringBuilder s = new StringBuilder(); String i = t.antes.get("inicio");
        if (i != null && !i.isEmpty() && !i.startsWith(B)) { s.append("cmd package set-home-activity ").append(comillas(i)).append('\n'); if (t.sdk >= 29) s.append("cmd role add-role-holder android.app.role.HOME ").append(comillas(i.substring(0, i.indexOf('/')))).append('\n'); }
        for (String[] g : GUARDA) { String v = t.antes.get(g[0] + "." + g[1]); if (v == null) continue; s.append(v.isEmpty() ? "settings delete " + g[0] + " " + g[1] : "settings put " + g[0] + " " + g[1] + " " + comillas(v)).append('\n'); } return s.toString();
    }

    // ---------------- instalar ----------------
    /** copia el APK a la tele y lo instala desde ahi. Si no entra dos veces, lo manda directo: ocupa la mitad, pero algunas teles se traban con ese camino */
    void copia(String cual, Paquetes p, final Oyente o, final int de, final int hasta, final String txt) throws IOException {
        final long n = p.mide(cual); final String f = D + "/" + cual + ".apk"; long hay = espacio(a.corre(LUGAR)); final int fin = de + (hasta - de) * 86 / 100; Adb.Avance av = new Adb.Avance() { int u = -1; public void va(long h, long tot) { int k = de + (int) ((fin - de) * h / Math.max(1, tot)); if (k != u) { u = k; o.va("copia", k, txt); } } }; String r = "";
        boolean cabe = hay < 0 || hay > n / 1048576 * 2 + t.reserva + 30;
        if (cabe) { InputStream e = p.abre(cual); try { pone("mkdir -p " + D); a.sube("cat > " + f, e, n, av, new Adb.Medida() { public long van() throws IOException { String q = una("wc -c < " + f); return q.matches("\\d+") ? Long.parseLong(q) : 0; } }); } finally { e.close(); } String q = ""; for (int k = 0; k < 4 && !String.valueOf(n).equals(q); k++) { if (k > 0) dormir(700); q = una("wc -c < " + f); } if (!String.valueOf(n).equals(q)) { pone("rm -f " + f); throw new IOException("la copia llego incompleta: " + q + " de " + n); }
            o.va("copia", fin, "Instalando"); try { r = a.corre("pm install -r -g " + f + " 2>&1", null, 0, null, 420).trim(); } finally { if (a.vivo()) pone("rm -f " + f); } if (a.vivo() && sinLugar(r)) cabe = false; }
        if (!cabe) { InputStream e = p.abre(cual); try { r = a.corre("cmd package install -r -g -S " + n + " 2>&1", e, n, av, 420).trim(); } finally { e.close(); } }
        if (r.contains("Success")) { o.va("copia", hasta, txt); return; } if (!a.vivo()) throw new IOException("se corto la conexion con la tele"); String m = motivo(r); throw new NoSirve("instalar", m != null ? m : "La tele no dejó instalar: " + (r.length() > 160 ? r.substring(0, 160) : r));
    }
    private static void dormir(int ms) throws IOException { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new IOException("se cancelo"); } }
    private static boolean sinLugar(String r) { return r.contains("INSUFFICIENT_STORAGE") || r.contains("not enough space"); }
    static String motivo(String r) {
        if (sinLugar(r)) return "La tele se quedó sin espacio. Borre alguna aplicación que no use y pruebe de nuevo."; if (r.contains("UPDATE_INCOMPATIBLE")) return "Ya hay otra versión de OrionOS con una firma distinta. Hay que sacarla primero."; if (r.contains("VERSION_DOWNGRADE")) return "La tele ya tiene una versión más nueva de OrionOS.";
        if (r.contains("OLDER_SDK")) return "Esta tele tiene un Android demasiado viejo."; if (r.contains("NO_MATCHING_ABIS")) return "El procesador de esta tele no es compatible."; if (r.contains("USER_RESTRICTED") || r.contains("VERIFICATION_FAILURE") || r.contains("ABORTED")) return "La tele frenó la instalación. Si preguntó algo en la pantalla, elija Instalar de todos modos y pruebe otra vez."; return null;
    }
    static String suma(String lista, String uno) { if (lista == null || lista.isEmpty()) return uno; for (String x : lista.split(":")) if (x.equals(uno)) return lista; return lista + ":" + uno; }
    /** permisos: cada uno tiene su para que, y la app se los explica a la persona */
    void permisos() throws IOException {
        StringBuilder o = new StringBuilder(); for (String p : new String[]{"WRITE_SECURE_SETTINGS", "READ_TV_LISTINGS"}) o.append("pm grant ").append(B).append(" android.permission.").append(p).append(';'); for (String p : new String[]{"SYSTEM_ALERT_WINDOW", "WRITE_SETTINGS"}) o.append("appops set ").append(B).append(' ').append(p).append(" allow;"); if (t.sdk >= 33) o.append("appops set ").append(B).append(" ACCESS_RESTRICTED_SETTINGS allow;"); if (t.sdk >= 27) o.append("cmd notification allow_listener ").append(NOT).append(';'); a.corre("{ " + o + " } 2>&1", null, 0, null, 120);
        Map<String, String> h = ajustes(); String n = h.get("secure.enabled_notification_listeners"), s = h.get("secure.enabled_accessibility_services"); o.setLength(0); if (!n.contains(NOT) && !n.contains(B + "/.OrionNotifService")) o.append("settings put secure enabled_notification_listeners ").append(comillas(suma(n, NOT))).append(';'); if (!s.contains(ACC) && !s.contains(B + "/.OrionAccessService")) o.append("settings put secure enabled_accessibility_services ").append(comillas(suma(s, ACC))).append(';'); a.corre("{ " + o + "settings put secure accessibility_enabled 1; } 2>&1", null, 0, null, 120); protector(h);
    }
    static final String VIAJE = B + "/" + B + ".Viaje$Protector";
    /** el viaje espacial queda como protector de pantalla, a los diez minutos sin uso. Si ya estaba puesto, los minutos los eligio la persona: no se tocan */
    private void protector(Map<String, String> h) throws IOException {
        String s = h.get("secure.screensaver_components"); long m = numero(h.get("system.screen_off_timeout")); boolean era = s != null && s.contains("Viaje$Protector");
        a.corre("{ settings put secure screensaver_components " + comillas(VIAJE) + "; settings put secure screensaver_enabled 1; settings put secure screensaver_activate_on_sleep 1;" + (!era || m < 60000 || m > 7200000 ? " settings put system screen_off_timeout 600000;" : "") + " } 2>&1", null, 0, null, 120);
    }
    /** el protector de pantalla quedo puesto */
    boolean conProtector() throws IOException { return ajustes().get("secure.screensaver_components").contains("Viaje$Protector"); }

    /** deja un cuidador corriendo en la tele: si nadie confirma, la tele vuelve sola aunque el celular se apague. Si no lo ve vivo, no sigue */
    void cuidador(int seg) throws IOException {
        String vez = Long.toHexString(System.nanoTime()); pone("mkdir -p " + D + "; rm -f " + D + "/si " + D + "/volvio.txt " + D + "/vivo " + D + "/hasta; echo " + vez + " > " + D + "/vez"); a.corre(TMP + "cat > " + D + "/vuelve.sh <<'FIN'\n" + vuelta() + "FIN");
        // cada prueba tiene su propio cuidador: si empieza otra, el anterior se da cuenta y se va sin tocar nada
        a.corre(TMP + "cat > " + D + "/cuida.sh <<'FIN'\necho $$ > " + D + "/vivo\nread u r < /proc/uptime; t=$((${u%%.*}+" + seg + "))\nwhile :; do read u r < /proc/uptime; [ -s " + D + "/hasta ] && read t < " + D + "/hasta; [ ${u%%.*} -ge $t ] && break; [ -f " + D + "/si ] && exit 0; v=; read v < " + D + "/vez; [ \"$v\" = " + vez + " ] || exit 0; sleep 1; done\n[ -f " + D + "/si ] && exit 0\necho empieza > " + D + "/volvio.txt\nsh " + D + "/vuelve.sh >> " + D + "/volvio.txt 2>&1\ninput keyevent 3\nexit 0\nFIN");
        // al cerrarse la orden que lo lanza, algunas teles cortan a sus hijos (senal 1): el cuidador nace ignorandola, y la orden espera hasta verlo andando
        String sh = "sh " + D + "/cuida.sh > /dev/null 2>&1 < /dev/null &", lanza = "trap '' 1; if command -v setsid > /dev/null; then setsid " + sh + " else " + sh + " fi; n=0; while [ ! -s " + D + "/vivo ] && [ $n -lt 20 ]; do sleep 1; n=$((n+1)); done; p=; read p < " + D + "/vivo; [ -n \"$p\" ] && [ -d /proc/$p ] && echo vive";
        for (int k = 0; k < 3; k++) if (una(lanza).endsWith("vive")) return; throw new IOException("no se pudo preparar la vuelta atras");
    }
    /** la cuenta para la persona arranca recien cuando la tele ya quedo lista para apretar el boton */
    void desdeAhora(int seg) throws IOException { a.corre("read u r < /proc/uptime; echo $((${u%%.*}+" + seg + ")) > " + D + "/hasta"); }
    /** despues de volver sola, la tele queda sin los permisos: para probar otra vez hay que darlos de nuevo */
    boolean conPermisos() throws IOException { String s = ajustes().get("secure.enabled_accessibility_services"); return s != null && (s.contains(ACC) || s.contains(B + "/.OrionAccessService")); }
    /** el boton Inicio lo atiende un servicio de OrionOS: espera a que la tele lo prenda */
    void despierta() throws IOException { for (int k = 0; k < 14; k++) { if (!una("pidof " + B).isEmpty()) { dormir(1500); return; } dormir(1500); } }
    boolean cuidando() throws IOException { return una("ls " + D + "/cuida.sh").endsWith("cuida.sh") && una("ls " + D + "/si").isEmpty() && una("ls " + D + "/volvio.txt").isEmpty(); }
    /** true si la tele acepta a OrionOS como pantalla de inicio */
    boolean comoInicio() throws IOException { pone("cmd package set-home-activity " + INICIO); if (t.sdk >= 29) pone("cmd role add-role-holder android.app.role.HOME " + B); return inicioActual().startsWith(B); }
    /** aprieta la casita por la persona; si la tele esta ocupada y no contesta, no pasa nada: la persona la aprieta en el control */
    void aprietaInicio() { try { a.corre("trap '' 1; input keyevent 3 > /dev/null 2>&1 &", null, 0, null, 15); } catch (IOException e) { } }
    void abreOrion() throws IOException { pone("am start -n " + INICIO); }
    /** si la tele llevaba rato sin que nadie la toque, el protector recien puesto aparece en el acto: lo saca, para que se vea OrionOS */
    void despeja() throws IOException { pone("sleep 2; dumpsys power | grep -q 'mWakefulness=Dreaming' && input keyevent 224"); }
    String enPantalla() throws IOException { String r = a.corre("dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity|ResumedActivity:' | head -1"); int i = r.indexOf(" u0 "); if (i < 0) return ""; r = r.substring(i + 4); int j = r.indexOf(' '); return j < 0 ? r.replace("}", "") : r.substring(0, j); }
    void comprueba() throws IOException { if (version(B).isEmpty()) throw new NoSirve("instalar", "La copia terminó, pero la tele no muestra OrionOS. Pruebe otra vez."); }
    /** por si el cuidador de la tele no llego a correr */
    void deshaceSolo() throws IOException { a.corre("touch " + D + "/si; { " + vuelta().replace("\n", ";") + " } 2>&1", null, 0, null, 150); }
    boolean confirma() throws IOException { pone("touch " + D + "/si"); return una("ls " + D + "/volvio.txt").isEmpty(); }
    boolean volvioSola() throws IOException { return !una("ls " + D + "/volvio.txt").isEmpty(); }

    // ---------------- volver atras ----------------
    /** deja la tele como estaba y comprueba, dato por dato, que quedo igual. Devuelve lo que no coincide (vacio = perfecto) */
    List<String> deshace(boolean sacaArcanum) throws IOException {
        sinOrion(); String i = t.antes.get("inicio"); StringBuilder vs = new StringBuilder(); for (String l : vuelta().split("\n")) if (l.startsWith("settings")) vs.append(l).append(';'); a.corre("touch " + D + "/si; { " + vuelta().replace("\n", ";") + (i != null && i.contains("/") ? "am start -n " + comillas(i) + ";" : "") + " } 2>&1", null, 0, null, 150);
        if (!version(B).isEmpty()) a.corre("pm uninstall " + B + " 2>&1", null, 0, null, 150); if (sacaArcanum && !version(ARC).isEmpty()) a.corre("pm uninstall " + ARC + " 2>&1", null, 0, null, 150); a.corre("{ " + vs + "rm -rf " + D + "; } 2>&1", null, 0, null, 150);
        List<String> mal = new ArrayList<>(); if (!version(B).isEmpty()) mal.add("OrionOS sigue instalado"); String h = inicioActual(); if (i != null && !i.isEmpty() && !i.equals(h)) mal.add("inicio: " + h + " en vez de " + i);
        Map<String, String> q = ajustes(); for (Map.Entry<String, String> e : q.entrySet()) { String x = t.antes.get(e.getKey()); if (x != null && !igual(x, e.getValue())) mal.add(e.getKey().substring(e.getKey().indexOf('.') + 1) + ": " + (e.getValue().isEmpty() ? "vacio" : e.getValue()) + " en vez de " + (x.isEmpty() ? "vacio" : x)); } return mal;
    }
    boolean hayArcanum() throws IOException { return !version(ARC).isEmpty(); }
    /** si la tele ya tenia OrionOS cuando se anoto, aparece en lo anotado: al sacarlo, sus propios servicios no se vuelven a poner */
    private void sinOrion() throws IOException {
        String i = t.antes.get("inicio"); if (i == null || i.isEmpty() || i.startsWith(B)) t.antes.put("inicio", inicioDeFabrica());
        for (String k : new String[]{"secure.enabled_accessibility_services", "secure.enabled_notification_listeners", "secure.screensaver_components"}) { String v = t.antes.get(k); if (v == null || !v.contains(B + "/")) continue; StringBuilder s = new StringBuilder(); for (String x : v.split(":")) if (!x.startsWith(B + "/")) s.append(s.length() > 0 ? ":" : "").append(x); t.antes.put(k, s.toString()); if (s.length() == 0 && k.endsWith("accessibility_services")) t.antes.put("secure.accessibility_enabled", "0"); }
    }
    /** las listas de servicios valen lo mismo en cualquier orden, y escritas cortas o largas */
    static boolean igual(String x, String y) { if (x.equals(y)) return true; if (!x.contains("/") || !y.contains("/")) return false; java.util.TreeSet<String> a = new java.util.TreeSet<>(), b = new java.util.TreeSet<>(); for (String q : x.split(":")) a.add(larga(q)); for (String q : y.split(":")) b.add(larga(q)); return a.equals(b); }
    private static String larga(String c) { int i = c.indexOf('/'); return i > 0 && i + 1 < c.length() && c.charAt(i + 1) == '.' ? c.substring(0, i + 1) + c.substring(0, i) + c.substring(i + 1) : c; }
    /** cierra la puerta que se abrio para instalar */
    void apagaDepuracion() throws IOException { pone("settings get global adb_enabled"); /* si la tele ya no contesta, falla aca y se avisa */ try { pone("settings put global adb_wifi_enabled 0; settings put global adb_enabled 0"); } catch (IOException e) { /* al apagarla se corta la conexion: es lo esperado */ } }
}
