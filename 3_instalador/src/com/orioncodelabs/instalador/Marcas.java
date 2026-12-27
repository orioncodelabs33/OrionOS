package com.orioncodelabs.instalador;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Reconoce que tele hay en el Wi-Fi de la casa por lo que ella misma cuenta de si: Samsung, LG, Roku y Fire TV.
 *  Solo pregunta "que equipo sos", como hace cualquier app de peliculas al buscar donde reproducir: no manda ordenes ni guarda nada. */
final class Marcas {
    interface Oyente { void vio(String tipo, String nombre, String modelo, String ip, int puerto); }
    interface Sigue { boolean sigue(); }
    private static final String[] TIPOS = {"roku:ecp", "urn:dial-multiscreen-org:service:dial:1", "urn:schemas-upnp-org:device:MediaRenderer:1"};

    /** pregunta a toda la red y espera unos segundos las respuestas */
    static void escucha(String miIp, Oyente o, Sigue s) {
        DatagramSocket c = null; Set<String> ya = new HashSet<>(); try {
            c = new DatagramSocket(new InetSocketAddress(InetAddress.getByName(miIp), 0)); c.setSoTimeout(350); long t0 = System.currentTimeMillis(); int veces = 0; byte[] b = new byte[4096];
            while (s.sigue() && System.currentTimeMillis() - t0 < 5200) {
                if (veces < 3 && System.currentTimeMillis() - t0 >= veces * 900) { veces++; for (String t : TIPOS) { byte[] q = ("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: " + t + "\r\n\r\n").getBytes("UTF-8"); c.send(new DatagramPacket(q, q.length, InetAddress.getByName("239.255.255.250"), 1900)); } }
                DatagramPacket p = new DatagramPacket(b, b.length); try { c.receive(p); } catch (SocketTimeoutException e) { continue; }
                String ip = p.getAddress().getHostAddress(), r = new String(p.getData(), 0, p.getLength(), "UTF-8"), l = linea(r, "LOCATION"); if (ip.equals(miIp) || !ya.add(ip + "|" + l)) continue; responde(ip, linea(r, "SERVER") + " " + linea(r, "USN") + " " + linea(r, "ST"), l, o);
            }
        } catch (Exception e) { /* sin permiso o sin red: queda la busqueda equipo por equipo */ } finally { if (c != null) c.close(); }
    }
    static String linea(String r, String k) { for (String l : r.split("\r?\n")) { int i = l.indexOf(':'); if (i > 0 && l.substring(0, i).trim().equalsIgnoreCase(k)) return l.substring(i + 1).trim(); } return ""; }
    /** la ficha que ofrece el equipo; solo se le pide a el mismo, nunca a otra direccion */
    private static void responde(String ip, String cab, String loc, Oyente o) {
        String x = ""; int p = 80; try { if (loc.startsWith("http://")) { String q = loc.substring(7); int i = q.indexOf('/'); String host = i < 0 ? q : q.substring(0, i), ruta = i < 0 ? "/" : q.substring(i); int d = host.indexOf(':'); if (d > 0) { p = Integer.parseInt(host.substring(d + 1)); host = host.substring(0, d); } if (host.equals(ip)) x = pide(ip, p, ruta, 1500); } } catch (Exception e) {}
        String[] r = decide(cab, x); if (r != null) o.vio(r[0], r[1], r[2], ip, p > 0 ? p : 1);
    }
    /** tipo, nombre y modelo; null si no es una tele de las que interesan (un parlante, una heladera, una impresora) */
    static String[] decide(String cab, String x) {
        String f = dato(x, "manufacturer"), n = dato(x, "friendlyName"), m = dato(x, "modelName"), d = dato(x, "modelDescription"), t = (cab + " " + f + " " + m + " " + d).toLowerCase(Locale.ROOT), tn = (t + " " + n).toLowerCase(Locale.ROOT);
        if (t.contains("roku")) return new String[]{"roku", n, m}; if (t.contains("amazon")) return tn.matches("(?s).*(fire ?tv|\\baft[a-z0-9]+).*") ? new String[]{"fire", n, m} : null;
        if (t.contains("samsung")) return tn.matches("(?s).*(\\btv\\b|dtv|smarttv).*") && !tn.contains("soundbar") ? new String[]{"samsung", limpia(n), m} : null;
        if (t.contains("webos") || f.toLowerCase(Locale.ROOT).startsWith("lg ") && tn.matches("(?s).*\\btv\\b.*")) return new String[]{"lg", limpia(n), m}; return null;
    }
    private static String limpia(String n) { return n.replaceAll("^\\[[A-Za-z]+\\]\\s*", "").trim(); }
    static String dato(String x, String k) { int i = x.indexOf("<" + k + ">"); if (i < 0) return ""; i += k.length() + 2; int j = x.indexOf("</" + k + ">", i); return j < 0 ? "" : x.substring(i, j).replace("&amp;", "&").replace("&quot;", "\"").replace("&apos;", "'").replace("&lt;", "<").replace("&gt;", ">").trim(); }
    private static String json(String x, String k) { int i = x.indexOf("\"" + k + "\""); if (i < 0) return ""; i = x.indexOf(':', i); int a = x.indexOf('"', i + 1), z = a < 0 ? -1 : x.indexOf('"', a + 1); return z < 0 ? "" : x.substring(a + 1, z); }

    /** si el router tapa los avisos, se le pregunta directo a cada equipo por la puerta donde esas teles cuentan que son */
    static boolean mira(String ip, Oyente o) {
        try { if (abierto(ip, 8060, 650)) { String x = pide(ip, 8060, "/query/device-info", 1500); if (x.contains("<device-info>")) { String n = dato(x, "user-device-name"); o.vio("roku", n.isEmpty() ? dato(x, "friendly-device-name") : n, dato(x, "friendly-model-name"), ip, 8060); return true; } } } catch (Exception e) {}
        try { if (abierto(ip, 8001, 650)) { String x = pide(ip, 8001, "/api/v2/", 1500); if (x.contains("Samsung") && x.contains("\"device\"")) { int i = x.indexOf("\"device\""); o.vio("samsung", limpia(json(x.substring(i), "name")), json(x.substring(i), "modelName"), ip, 8001); return true; } } } catch (Exception e) {}
        try { if (abierto(ip, 3001, 650) && abierto(ip, 3000, 650) && pide(ip, 3000, "/", 1500).trim().endsWith("Hello world")) { o.vio("lg", "", "", ip, 3000); return true; } } catch (Exception e) {} return false;
    }
    private static boolean abierto(String ip, int p, int ms) { Socket s = new Socket(); try { s.connect(new InetSocketAddress(ip, p), ms); return true; } catch (Exception e) { return false; } finally { try { s.close(); } catch (Exception e) {} } }
    /** un pedido corto y con tope: la ficha entra en unos pocos KB */
    static String pide(String ip, int p, String ruta, int ms) throws Exception {
        Socket s = new Socket(); try { s.connect(new InetSocketAddress(ip, p), ms); s.setSoTimeout(ms); s.getOutputStream().write(("GET " + ruta + " HTTP/1.0\r\nHost: " + ip + ":" + p + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8")); InputStream i = s.getInputStream(); ByteArrayOutputStream b = new ByteArrayOutputStream(); byte[] q = new byte[4096]; int n; long t = System.currentTimeMillis() + ms * 2; try { while (b.size() < 65536 && System.currentTimeMillis() < t && (n = i.read(q)) > 0) b.write(q, 0, n); } catch (SocketTimeoutException e) {} return b.toString("UTF-8"); } finally { try { s.close(); } catch (Exception e) {} }
    }
}
