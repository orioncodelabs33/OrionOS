package com.orioncodelabs.boot;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.Intent;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.util.Base64;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * OrionLink: servidor 100 % local en la TV.
 *  - TCP 33333: pagina web del control (/) y WebSocket (/ws) con JSON
 *  - UDP 33334: descubrimiento ("ORION_DISCOVER" -> datos de la TV)
 *  - mDNS: _orionos._tcp
 * Emparejamiento: la TV muestra un codigo de 4 digitos; el celular lo envia y recibe un token que se guarda.
 */
final class LinkServer implements Orion.Listener {
    static final int PORT = 33333, UDP = 33334;
    static LinkServer instance;
    static volatile String pairCode;
    static volatile long pairUntil;
    final Context c;
    final List<Client> clients = new CopyOnWriteArrayList<>();
    private ServerSocket ss;
    private DatagramSocket udp;
    private NsdManager.RegistrationListener reg;
    private volatile boolean alive;

    private static final byte[] LATE = new byte[0];
    final class Client {
        final Socket s; final OutputStream out; String name = "celular", token = "", subeId = ""; volatile boolean authed, fuera; java.io.ByteArrayOutputStream sube;
        /** cada celular tiene su fila de salida: uno que se quedo sin Wi-Fi no frena a los demas ni desordena los avisos */
        private final java.util.concurrent.LinkedBlockingQueue<byte[]> cola = new java.util.concurrent.LinkedBlockingQueue<>(160);
        Client(Socket s, OutputStream o) {
            this.s = s; out = o; Thread t = new Thread(new Runnable() { public void run() { try { while (!fuera) { byte[] b = cola.poll(20, java.util.concurrent.TimeUnit.SECONDS); if (b == null) b = LATE; synchronized (Client.this) { frame(out, b == LATE ? new byte[]{33} : b, b == LATE ? 9 : 1); } } } catch (Exception e) { close(); } } }, "orionlink-sale"); t.setDaemon(true); t.start();
        }
        void send(JSONObject j) { if (fuera) return; try { if (!cola.offer(j.toString().getBytes("UTF-8"))) close(); } catch (Exception e) { close(); } }
        void close() { if (fuera) return; fuera = true; cola.offer(LATE); try { s.close(); } catch (Exception ignored) { } clients.remove(this); Orion.emit("link", null); }
    }

    LinkServer(Context ctx) { c = ctx.getApplicationContext(); }

    static synchronized void ensure(Context ctx) { if (instance == null) { instance = new LinkServer(ctx); instance.start(); } }
    static int authedCount() { int n = 0; if (instance != null) for (Client k : instance.clients) if (k.authed) n++; return n; }

    void start() {
        alive = true;
        Orion.listeners.add(this);
        new Thread(new Runnable() { public void run() { acceptLoop(); } }, "orionlink-tcp").start();
        new Thread(new Runnable() { public void run() { udpLoop(); } }, "orionlink-udp").start();
        try {
            NsdServiceInfo si = new NsdServiceInfo();
            si.setServiceName(Tele.anuncio());
            si.setServiceType("_orionos._tcp");
            si.setPort(PORT);
            reg = new NsdManager.RegistrationListener() {
                public void onRegistrationFailed(NsdServiceInfo s, int e) { Orion.log("mDNS: no se pudo anunciar (" + e + ")"); }
                public void onUnregistrationFailed(NsdServiceInfo s, int e) { }
                public void onServiceRegistered(NsdServiceInfo s) { Orion.log("mDNS: anunciado " + s.getServiceName()); }
                public void onServiceUnregistered(NsdServiceInfo s) { }
            };
            ((NsdManager) c.getSystemService(Context.NSD_SERVICE)).registerService(si, NsdManager.PROTOCOL_DNS_SD, reg);
        } catch (Exception e) { Orion.log("mDNS: " + e.getMessage()); }
    }

    private void acceptLoop() {
        try {
            ss = new ServerSocket(PORT);
            Orion.log("OrionLink escuchando en :" + PORT);
            while (alive) {
                final Socket s = ss.accept();
                new Thread(new Runnable() { public void run() { handle(s); } }, "orionlink-c").start();
            }
        } catch (Exception e) { Orion.log("OrionLink TCP: " + e.getMessage()); }
    }

    private void udpLoop() {
        try {
            udp = new DatagramSocket(UDP);
            udp.setBroadcast(true);
            byte[] buf = new byte[512];
            while (alive) {
                DatagramPacket p = new DatagramPacket(buf, buf.length);
                udp.receive(p);
                String m = new String(p.getData(), 0, p.getLength()).trim();
                if (m.startsWith("ORION_DISCOVER")) {
                    byte[] r = info().toString().getBytes("UTF-8");
                    udp.send(new DatagramPacket(r, r.length, p.getAddress(), p.getPort()));
                }
            }
        } catch (Exception e) { Orion.log("OrionLink UDP: " + e.getMessage()); }
    }

    JSONObject info() { return Orion.obj("t", "orion", "nombre", Tele.anuncio(), "ip", Net.ip, "puerto", PORT, "version", Orion.VERSION); }

    private void handle(Socket s) {
        try {
            s.setSoTimeout(0);
            InputStream in = new BufferedInputStream(s.getInputStream());
            OutputStream out = s.getOutputStream();
            String req = readHead(in);
            if (req == null) { s.close(); return; }
            String first = req.split("\r\n")[0];
            String path = first.split(" ").length > 1 ? first.split(" ")[1] : "/";
            String key = header(req, "Sec-WebSocket-Key");
            if (key != null) {
                String acc = Base64.encodeToString(MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes("UTF-8")), Base64.NO_WRAP);
                out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + acc + "\r\n\r\n").getBytes("UTF-8"));
                out.flush();
                Client cl = new Client(s, out);
                clients.add(cl); s.setSoTimeout(75000); s.setTcpNoDelay(true); // la TV saluda cada 20 s: si en 75 no llego nada, el celular ya no esta
                wsLoop(cl, in);
                return;
            }
            serve(out, path);
            out.flush();
            s.close();
        } catch (Exception e) { try { s.close(); } catch (Exception ignored) { } }
    }


    /** pagina web, recursos (img, sfx, fonts) y la app para Android; todo local */
    private void serve(OutputStream out, String path) throws IOException {
        int q = path.indexOf('?'); if (q >= 0) path = path.substring(0, q);
        byte[] body = null; String type = "text/html; charset=utf-8"; String cache = "no-store";
        try {
            if (path.startsWith("/info")) { body = info().toString().getBytes("UTF-8"); type = "application/json"; }
            else if (path.equals("/OrionRemote.apk")) {
                InputStream in = c.getAssets().open("OrionRemote.apk");
                ByteArrayOutputStream bo = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n;
                while ((n = in.read(b)) > 0) bo.write(b, 0, n);
                in.close(); body = bo.toByteArray(); type = "application/vnd.android.package-archive";
            } else {
                String f = path.equals("/") || path.isEmpty() ? "index.html" : path.substring(1);
                if (f.contains("..") || f.contains("\\")) f = "index.html";
                InputStream in = c.getAssets().open("web/" + f);
                ByteArrayOutputStream bo = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n;
                while ((n = in.read(b)) > 0) bo.write(b, 0, n);
                in.close(); body = bo.toByteArray();
                if (f.endsWith(".png")) type = "image/png"; else if (f.endsWith(".webp")) type = "image/webp"; else if (f.endsWith(".jpg")) type = "image/jpeg"; else if (f.endsWith(".mp4")) type = "video/mp4"; else if (f.endsWith(".mp3")) type = "audio/mpeg"; else if (f.endsWith(".woff2")) type = "font/woff2";
                else if (f.endsWith(".js")) type = "text/javascript"; else if (f.endsWith(".json")) type = "application/json";
                if (!f.equals("index.html")) cache = "public, max-age=86400";
            }
        } catch (IOException e) { body = null; }
        if (body == null) { out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".getBytes("UTF-8")); return; }
        String extra = type.startsWith("application/vnd.android") ? "Content-Disposition: attachment; filename=\"OrionOS-Remote.apk\"\r\n" : "";
        out.write(("HTTP/1.1 200 OK\r\nContent-Type: " + type + "\r\nContent-Length: " + body.length + "\r\nCache-Control: " + cache + "\r\n" + extra + "Connection: close\r\n\r\n").getBytes("UTF-8"));
        out.write(body);
    }

    private void wsLoop(Client cl, InputStream in) {
        try {
            while (true) {
                int b0 = in.read(), b1 = in.read();
                if (b0 < 0 || b1 < 0) break;
                int op = b0 & 0x0f;
                long len = b1 & 0x7f;
                if (len == 126) len = (in.read() << 8) | in.read();
                else if (len == 127) { len = 0; for (int i = 0; i < 8; i++) len = (len << 8) | in.read(); }
                if (len > 65536) break;
                byte[] mask = new byte[4];
                boolean masked = (b1 & 0x80) != 0;
                if (masked) readFully(in, mask);
                byte[] data = new byte[(int) len];
                readFully(in, data);
                if (masked) for (int i = 0; i < data.length; i++) data[i] ^= mask[i % 4];
                if (op == 8) break;
                if (op == 9) { synchronized (cl) { frame(cl.out, data, 10); } continue; }
                if (op == 1) onMessage(cl, new String(data, "UTF-8"));
            }
        } catch (Exception ignored) { }
        cl.close();
    }

    private void onMessage(Client cl, String txt) {
        JSONObject m;
        try { m = new JSONObject(txt); } catch (Exception e) { return; }
        String t = m.optString("t");
        Object rid = m.opt("id");
        if ("hello".equals(t)) {
            cl.name = m.optString("nombre", "celular");
            if (validToken(m.optString("token"))) { cl.authed = true; cl.token = m.optString("token"); for (Client k : clients) if (k != cl && k.authed && k.token.equals(cl.token) && k.name.equals(cl.name)) k.close(); /* el mismo celular volvio: la conexion vieja sobra */ cl.send(Orion.obj("t", "welcome", "tv", info(), "rid", rid)); cl.send(state()); Orion.emit("link", null); }
            else cl.send(Orion.obj("t", "need_pair", "rid", rid));
            return;
        }
        if ("pair_request".equals(t)) {
            pairCode = String.format(Locale.ROOT, "%04d", new Random().nextInt(10000));
            pairUntil = System.currentTimeMillis() + 120000;
            cl.name = m.optString("nombre", cl.name);
            Orion.emit("pair_code", pairCode);
            Orion.log("pedido de vinculacion de " + cl.name);
            cl.send(Orion.obj("t", "pair_shown", "rid", rid));
            return;
        }
        if ("pair".equals(t)) {
            if (pairCode != null && System.currentTimeMillis() < pairUntil && pairCode.equals(m.optString("code"))) {
                String tok = Orion.token();
                Set<String> s = new HashSet<>(Orion.prefs.getStringSet("link_tokens", new HashSet<String>()));
                s.add(tok + "|" + cl.name.replace("|", " "));
                Orion.prefs.edit().putStringSet("link_tokens", s).apply();
                pairCode = null;
                cl.authed = true; cl.token = tok;
                Orion.emit("pair_done", cl.name);
                Orion.say("v_vinculado");
                Orion.log("vinculado: " + cl.name);
                cl.send(Orion.obj("t", "paired", "token", tok, "tv", info(), "rid", rid));
                cl.send(state());
            } else cl.send(Orion.obj("t", "error", "msg", "Código incorrecto o vencido", "rid", rid));
            return;
        }
        if (!cl.authed) { cl.send(Orion.obj("t", "need_pair", "rid", rid)); return; }
        if ("unpair".equals(t)) {
            Set<String> ts = new HashSet<>(Orion.prefs.getStringSet("link_tokens", new HashSet<String>()));
            Set<String> keep = new HashSet<>();
            for (String x : ts) if (cl.token.isEmpty() || !x.startsWith(cl.token + "|")) keep.add(x);
            Orion.prefs.edit().putStringSet("link_tokens", keep).apply();
            cl.authed = false; cl.token = "";
            cl.send(Orion.obj("t", "ok", "rid", rid, "data", true));
            return;
        }
        if (t.startsWith("ia.")) { ia(cl, m, t, rid); return; }
        if (t.startsWith("estilo")) { estilo(cl, m, t, rid); return; }
        try { cl.send(Orion.obj("t", "ok", "rid", rid, "data", command(m))); }
        catch (Exception e) { cl.send(Orion.obj("t", "error", "msg", String.valueOf(e.getMessage()), "rid", rid)); }
    }

    static String ficha() { String t = Orion.token(); Set<String> s = new HashSet<>(Orion.prefs.getStringSet("link_tokens", new HashSet<String>())); s.add(t + "|prueba"); Orion.prefs.edit().putStringSet("link_tokens", s).apply(); return t; }
    /** un acceso especial solo se acepta si ya estaba en la barra: desde el celular se puede mover, no inventar */
    private static boolean ya(JSONObject o) { JSONArray f = Orion.cfg().optJSONArray("favoritos"); for (int i = 0; f != null && i < f.length(); i++) { JSONObject q = f.optJSONObject(i); if (q == null || q.length() != o.length()) continue; boolean si = true; for (java.util.Iterator<String> k = q.keys(); k.hasNext(); ) { String x = k.next(); if (!String.valueOf(q.opt(x)).equals(String.valueOf(o.opt(x)))) { si = false; break; } } if (si) return true; } return false; }
    /** Personalizar: todo lo que cambia la app de como se ve la TV */
    private void estilo(final Client cl, final JSONObject m, final String t, final Object rid) {
        try {
            if (Orion.guest()) throw new Exception("No disponible en modo invitado"); Object r = true;
            switch (t) {
                case "estilo": r = Estilo.paraCelular(); break;
                case "estilo.poner": Estilo.poner(m.getJSONObject("c")); break;
                case "estilo.barra": { JSONArray l = m.getJSONArray("l"); if (l.length() == 0 || l.length() > 24) throw new Exception("La barra necesita entre 1 y 24 lugares"); JSONArray g = new JSONArray(); for (int i = 0; i < l.length(); i++) { JSONObject o = l.getJSONObject(i); String tp = o.optString("tipo", "app"); if ((tp.matches("app|accion|entrada") || ya(o)) && Item.from(c, o) != null) g.put(o); } Cerebro.editar("favoritos", g); Orion.emit("estilo", "barra"); break; }
                case "estilo.inicio": { String k = m.optString("k"); if (k.equals("operador")) { String v = m.optString("v").trim(); Cerebro.editar("operador", v.length() > 24 ? v.substring(0, 24) : v); } else if (k.equals("reloj")) Orion.prefs.edit().putBoolean("ia_reloj_grande", m.optBoolean("v")).apply(); else if (k.matches("saludo|fecha|chips|esfera")) { Object v = m.opt("v"); Cerebro.inicio(k, v instanceof String && ((String) v).length() > 40 ? ((String) v).substring(0, 40) : v); } else throw new Exception("No existe ese ajuste"); Orion.emit("estilo", "todo"); break; }
                case "estilo.subir": { // la imagen llega en pedazos
                    if (m.optInt("i") == 0) { cl.sube = new java.io.ByteArrayOutputStream(); cl.subeId = m.optString("sid"); } if (cl.sube == null || !cl.subeId.equals(m.optString("sid"))) throw new Exception("Se cortó la subida. Probá de nuevo"); byte[] d = Base64.decode(m.getString("d"), Base64.DEFAULT); if (cl.sube.size() + d.length > 6 << 20) { cl.sube = null; throw new Exception("Esa imagen es demasiado grande"); } cl.sube.write(d); if (m.optInt("i") + 1 < m.optInt("n")) break;
                    byte[] todo = cl.sube.toByteArray(); cl.sube = null; String uso = m.optString("uso"), f = Estilo.imagen(todo, uso.startsWith("icono") ? "icono" : uso); if (uso.startsWith("icono:")) Estilo.app(uso.substring(6), Orion.obj("i", f)); else if (uso.equals("marco")) Estilo.poner(Orion.obj("marco", f)); else { String pi = m.optString("pintura"); Estilo.poner(Orion.obj("fondo", "foto", "foto", f, "tema", JSONObject.NULL, "pintura", pi.isEmpty() ? JSONObject.NULL : pi)); } r = Orion.obj("f", f, "m", Estilo.chica(f, uso.startsWith("icono") ? 96 : 240, uso.startsWith("icono") ? 96 : uso.equals("marco") ? 118 : 135)); break; }
                case "estilo.foto": { String f = new java.io.File(m.optString("f")).getName(); r = f.startsWith("f") ? Estilo.chica(f, 720, 405) : null; if (r == null) throw new Exception("Esa foto ya no está"); break; }
                case "estilo.foto.borrar": Estilo.borrarFoto(m.optString("f")); break;
                case "estilo.app": Estilo.app(m.getString("p"), m.getJSONObject("c")); break;
                case "estilo.tema": { if (m.has("e")) Estilo.tema(m.optString("n", "Mi tema"), m.getJSONObject("e")); else if (!Estilo.porNombre(m.optString("n"))) throw new Exception("No encontré ese tema"); break; }
                case "estilo.guardar": Estilo.guardarTema(m.optString("n")); r = Estilo.mios(); break;
                case "estilo.borrar": Estilo.borrarTema(m.optString("n")); r = Estilo.mios(); break;
                case "estilo.fabrica": Estilo.fabrica(); break;
                case "estilo.crear": new Thread(new Runnable() { public void run() { try { Cerebro.R q = Estilo.crear(m.optString("pedido")); cl.send(Orion.obj("t", "ok", "rid", rid, "data", Orion.obj("ok", q.ok, "texto", q.di == null ? "" : q.di))); } catch (Exception e) { cl.send(Orion.obj("t", "error", "msg", String.valueOf(e.getMessage()), "rid", rid)); } } }, "estilo-ia").start(); return;
                default: throw new Exception("comando desconocido: " + t);
            }
            cl.send(Orion.obj("t", "ok", "rid", rid, "data", r));
        } catch (Exception e) { cl.send(Orion.obj("t", "error", "msg", String.valueOf(e.getMessage()), "rid", rid)); }
    }

    /** comandos de la IA: pueden tardar, asi que cada uno va en su propio hilo y no frenan el control */
    private void ia(final Client cl, final JSONObject m, final String t, final Object rid) {
        if ("ia.nivel".equals(t)) { Orbe.mic = (float) Math.max(0, Math.min(1, m.optDouble("v", 0))); Orbe.micTs = android.os.SystemClock.uptimeMillis(); return; } // sin respuesta: llega varias veces por segundo
        if ("limpiar".equals(t)) { if (Orion.guest()) { cl.send(Orion.obj("t", "error", "rid", rid, "msg", "No disponible en modo invitado")); return; } new Thread(new Runnable() { public void run() { OrionAccessService.aviso("brush-cleaning", "Limpiando la caché…"); JSONObject r = Limpieza.limpiar(true); OrionAccessService.aviso("brush-cleaning", r.optString("texto")); cl.send(Orion.obj("t", "ok", "rid", rid, "data", r)); } }, "limpieza").start(); return; }
        if ("ia.orden".equals(t)) { Cerebro.orden(m.optString("texto"), new Cerebro.Listo() { public void fin(JSONObject r) { cl.send(Orion.obj("t", "ok", "rid", rid, "data", r)); } }); return; }
        new Thread(new Runnable() { public void run() {
            try {
                Object r; String p = m.optString("prov"); com.orioncodelabs.ia.Ia x = Cerebro.ia; if (Orion.guest() && !"ia.estado".equals(t) && !"ia.charla".equals(t)) throw new Exception("No disponible en modo invitado");
                switch (t) {
                    case "ia.estado": r = iaEstado(); break;
                    case "ia.hist": { JSONArray h = new JSONArray(); synchronized (Cerebro.historial) { for (JSONObject o : Cerebro.historial) h.put(o); } r = h; break; }
                    case "ia.charla": r = Cerebro.charlar(m.getJSONArray("msgs")); break;
                    case "ia.escucha": Cerebro.poner(m.optBoolean("on") ? "escuchando" : "reposo", ""); if (m.optBoolean("on")) { Oreja.escucha(); x.calentar(); } else Oreja.suelta(); if (m.optBoolean("on")) { Voz.callar(); Capa.hablar("escuchando", ""); } else Capa.hablar("reposo", " "); r = true; break;
                    case "ia.voz": r = Orion.obj("voz", Voz.voz()); break;
                    case "ia.callar": Voz.callar(); r = true; break;
                    case "ia.clave": { // llega cifrada con el token de vinculacion
                        String k = com.orioncodelabs.ia.Cifra.abrir(cl.token, m.getString("cifrada")); if (com.orioncodelabs.ia.Prov.de(p) == null) throw new Exception("Servicio desconocido");
                        x.ponerClave(p, k); if (m.optLong("ts") > 0) x.ponerFecha(p, m.optLong("ts")); Orion.log("llave " + (k.isEmpty() ? "borrada" : "actualizada") + " desde " + cl.name); r = Orion.obj("msg", k.isEmpty() ? "Llave borrada de la TV" : x.probar(p), "estado", iaEstado()); break; }
                    case "ia.agregar": { // llave universal: la TV se fija de quien es; si hay dudas, pregunta
                        JSONObject q = x.agregar(com.orioncodelabs.ia.Cifra.abrir(cl.token, m.getString("cifrada")), p, m.optInt("lugar", -1)); if (q.optBoolean("ok")) { q.put("msg", x.probar(q.optString("prov"))); Orion.log("llave de " + q.optString("marca") + " cargada desde " + cl.name); Orion.emit("ia_claves", null); } r = q.put("estado", iaEstado()); break; }
                    case "ia.probar": r = Orion.obj("msg", x.probar(p), "estado", iaEstado()); break;
                    case "ia.modelo": x.ponerModelo(p, m.optString("modelo")); r = iaEstado(); break;
                    case "ia.principal": x.ponerPrincipal(p); Orion.emit("ia_claves", null); r = iaEstado(); break;
                    case "ia.copiar": { JSONObject o = new JSONObject(); JSONObject f = new JSONObject(); JSONArray l = new JSONArray(); java.util.LinkedHashSet<String> qs = new java.util.LinkedHashSet<>(x.orden()); for (String q : qs) l.put(q); qs.add("groq"); qs.add("gemini"); for (String q : qs) { o.put(q, com.orioncodelabs.ia.Cifra.cerrar(cl.token, x.clave(q))); f.put(q, x.fecha(q)); } o.put("ts", f).put("lista", l); r = o; break; }
                    case "ia.quitar": Capa.borrar(m.optString("nombre").isEmpty() ? null : m.optString("nombre")); r = true; break;
                    default: throw new Exception("comando desconocido: " + t);
                }
                cl.send(Orion.obj("t", "ok", "rid", rid, "data", r));
            } catch (Exception e) { cl.send(Orion.obj("t", "error", "msg", String.valueOf(e.getMessage()), "rid", rid)); }
        } }, "orion-ia").start();
    }
    private static JSONArray dibujos() { JSONArray a = new JSONArray(); for (String k : Lienzo.obras.keySet()) a.put(k); for (String k : Capa.dibujos.keySet()) a.put(k); return a; }
    private JSONObject iaEstado() {
        JSONObject o = Cerebro.ver(); try { o.put("claves", Cerebro.ia.estado()); o.put("pista", Cerebro.pista()); o.put("voz", Voz.voz()); o.put("dibujos", dibujos()); JSONArray r = new JSONArray(); for (java.util.Iterator<String> i = Cerebro.rutinas().keys(); i.hasNext(); ) r.put(i.next()); o.put("rutinas", r); o.put("pedidos", new JSONArray(Orion.str("ia_pedidos", "[]"))); } catch (Exception ignored) { } return o;
    }

    private static final Set<String> DESPIERTA = new HashSet<>(java.util.Arrays.asList("cursor", "text", "anim", "input", "desk", "desk_old", "open", "pc", "home", "macro.run", "skip"));
    /** comandos del celular */
    private Object command(final JSONObject m) throws Exception {
        String t = m.optString("t"); if (DESPIERTA.contains(t)) Viaje.despertar(); // el protector de pantalla no deja al control sin funcionar
        switch (t) {
            case "state": return state();
            case "note.add": return Orion.addNote(m.optString("texto"), m.optString("tipo", "nota"), m.optString("de", "celular"));
            case "note.del": Orion.delNote(m.optString("id")); return true;
            case "note.toggle": Orion.toggleNote(m.optString("id")); return true;
            case "notes": return Orion.notes();
            case "clip.set": Orion.setClip(m.optString("texto")); return true;
            case "clip.get": return Orion.sharedClip;
            case "macros": return Orion.macros();
            case "macro.run": ui(new Runnable() { public void run() { Orion.runMacro(c, m.optString("id")); } }); return true;
            case "key": {
                String k = m.optString("k"); if ("ok".equals(k) && Yt.cuidaOk()) { Orion.log("youtube: OK sobre el micrófono, no lo aprieto"); return true; } if (!"mute".equals(k)) Yt.soltar();
                if ("settings".equals(k)) { Orion.start(c, new Intent(android.provider.Settings.ACTION_SETTINGS)); return true; }
                if (!OrionAccessService.key(k)) throw new Exception("Activá el servicio OrionOS en Accesibilidad");
                return true;
            }
            case "cursor": if (!"move".equals(m.optString("act", "move"))) Yt.soltar(); if (!OrionAccessService.cursor(m.optString("act", "move"), (float) m.optDouble("dx", 0), (float) m.optDouble("dy", 0))) throw new Exception("Activá el servicio OrionOS en Accesibilidad"); return true;
            case "skip": { new Thread(new Runnable() { public void run() { Cerebro.R r = Anuncio.pedir(); OrionAccessService.aviso("skip-forward", r.voz.equals("anuncio") ? "Anuncio omitido" : r.voz.equals("anuncio_espera") ? "Lo omito apenas se pueda" : "No veo un anuncio para omitir"); } }, "saltar").start(); return true; }
            case "viaje": if (Viaje.activo() && Viaje.despertar()) return Orion.obj("on", false); ui(new Runnable() { public void run() { Viaje.abrir(c); } }); return Orion.obj("on", true);
            case "text": if (!OrionAccessService.typeText(m.optString("texto"), m.optBoolean("enter"))) throw new Exception("Seleccioná un campo de texto en la TV"); return true;
            case "info": return infoData();
            case "anim": { final String w = m.optString("cual", "intro"); ui(new Runnable() { public void run() { Orion.home(c, "anim", w); } }); return true; }
            case "power": {
                String a = m.optString("accion", "menu");
                if (!OrionAccessService.key("sleep".equals(a) ? "sleep" : "power_menu")) throw new Exception("Activá el servicio OrionOS en Accesibilidad");
                return true;
            }
            case "input": { Yt.soltar(); String q = m.optString("entrada"), e = q.matches("hdmi\\d") ? Tele.entrada(q.charAt(4) - '0') : q.contains("/") ? q : Orion.pcInput(); if (e == null || e.isEmpty()) throw new Exception("Esta TV no tiene esa entrada"); Orion.switchInput(c, e); return true; }
            case "desk": { Yt.soltar();
                if (m.optBoolean("control")) { ui(new Runnable() { public void run() { Orion.home(c, "control", "1"); } }); return true; }
                ui(new Runnable() { public void run() { Orion.home(c, "desk", String.valueOf(m.optInt("n", 1))); } }); return true; }
            case "desk_old": ui(new Runnable() { public void run() { Orion.home(c, "desk", String.valueOf(m.optInt("n", 1))); } }); return true;
            case "open": { Yt.soltar(); final String p = m.optString("paquete"); if (c.getPackageManager().getLeanbackLaunchIntentForPackage(p) == null && c.getPackageManager().getLaunchIntentForPackage(p) == null) throw new Exception("Esa app ya no está instalada en la TV"); ui(new Runnable() { public void run() { OrionAccessService.tapar(); Orion.home(c, "launch", p); } }); return true; }
            case "pc": Yt.soltar(); ui(new Runnable() { public void run() { Orion.home(c, "launch", "pc"); } }); return true;
            case "home": Yt.soltar(); ui(new Runnable() { public void run() { Orion.home(c, null, null); } }); return true;
            case "media": Yt.soltar(); Media.cmd(m.optString("cmd", "toggle")); return true;
            case "volume": if (m.has("nivel")) Orion.setVolumePct(m.optInt("nivel")); else Orion.volume(m.optInt("dir", 1)); return Sys.audio(c);
            case "mode": {
                String k = m.optString("modo");
                if ("noche".equals(k)) Orion.setStr("noche", m.optString("valor", "auto"));
                else if ("cine_auto".equals(k) || "autoskip".equals(k) || "voz".equals(k) || "animaciones".equals(k) || "dev".equals(k) || "sonidos".equals(k)) Orion.setFlag(k, m.optBoolean("on"));
                else if ("invitado".equals(k) && m.optBoolean("on")) { Orion.setFlag("invitado", true); Orion.say("v_invitado_on"); }
                return true;
            }
            case "sleep": Orion.setSleep(m.optInt("min", 0)); return true;
            case "apps": return apps(m.optBoolean("iconos"));
            case "lan": { JSONArray a = new JSONArray(); for (Lan.Dev d : Lan.list()) a.put(Orion.obj("ip", d.ip, "nombre", d.name, "tipo", d.kind, "online", d.online, "nuevo", d.isNew)); return a; }
            case "logs": return new JSONArray(Orion.lastLogs(40));
        }
        throw new Exception("comando desconocido: " + t);
    }

    private void ui(Runnable r) { Orion.main.post(r); }

    JSONObject state() {
        JSONObject o = Orion.obj("t", "state");
        try { o.put("n", serie.incrementAndGet());
            o.put("notas", Orion.notes());
            o.put("clip", Orion.sharedClip);
            o.put("macros", Orion.macros());
            o.put("media", Orion.obj("titulo", Media.title, "artista", Media.artist, "app", Media.appName, "play", Media.playing, "disponible", Media.available));
            o.put("modos", Orion.obj("noche", Orion.str("noche", "auto"), "noche_activa", Orion.night(), "cine", Orion.cine, "cine_auto", Orion.flag("cine_auto", true), "sonidos", Orion.flag("sonidos", true),
                    "invitado", Orion.guest(), "autoskip", Orion.flag("autoskip", false), "timer", Orion.sleepMinutesLeft(), "voz", Orion.flag("voz", true), "dev", Orion.dev()));
            o.put("mem", Sys.mem(c));
            o.put("termico", Sys.thermal(c));
            o.put("audio", Sys.audio(c));
            o.put("primer_plano", Orion.fgPkg);
        } catch (Exception ignored) { }
        return o;
    }

    private final Map<String, String> iconCache = new HashMap<>();
    private JSONArray apps(boolean icons) {
        JSONArray a = new JSONArray();
        PackageManager pm = c.getPackageManager();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
            String p = ri.activityInfo.packageName;
            if (!seen.add(p) || p.equals(c.getPackageName())) continue;
            if (Orion.guest() && !Orion.guestApps().contains(p)) continue;
            JSONObject o = Orion.obj("paquete", p, "nombre", String.valueOf(ri.loadLabel(pm)));
            if (icons) { String ic = icon(pm, ri, p); if (ic != null) try { o.put("icono", ic); } catch (Exception ignored) { } }
            a.put(o);
        }
        return a;
    }


    private String icon(PackageManager pm, ResolveInfo ri, String pkg) {
        String k = iconCache.get(pkg); if (k != null) return k;
        try {
            Drawable d = ri.activityInfo.loadBanner(pm); if (d == null) d = ri.loadIcon(pm);
            int w = 96, h = d.getIntrinsicHeight() > 0 && d.getIntrinsicWidth() > d.getIntrinsicHeight() * 1.3 ? 54 : 96;
            Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(bm); d.setBounds(0, 0, w, h); d.draw(cv);
            ByteArrayOutputStream bo = new ByteArrayOutputStream(); bm.compress(Bitmap.CompressFormat.PNG, 90, bo); bm.recycle();
            k = Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP); iconCache.put(pkg, k); return k;
        } catch (Throwable t) { return null; }
    }

    /** datos de las secciones de OrionOS para mostrarlas en el celular */
    private JSONObject infoData() throws Exception {
        JSONObject o = new JSONObject();
        Calendar cal = Calendar.getInstance();
        o.put("hora", String.format(Locale.ROOT, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)));
        o.put("saludo", Orion.greeting());
        o.put("operador", Orion.cfg.optString("operador"));
        o.put("clima", DeskHome.wTemp.startsWith("-") ? "" : DeskHome.wTemp + (DeskHome.wDesc.isEmpty() ? "" : " · " + DeskHome.wDesc));
        JSONObject mem = Sys.mem(c);
        long tot = mem.optLong("total"), lib = mem.optLong("libre");
        o.put("ram", Orion.obj("usada", (tot - lib) / 1048576, "total", tot / 1048576));
        long[] st = Sys.storage();
        o.put("almac", Orion.obj("usado", Sys.gb(st[0] - st[1]), "total", Sys.gb(st[0])));
        o.put("termico", Sys.thermal(c).optString("nombre", "Normal"));
        long up = android.os.SystemClock.elapsedRealtime() / 60000;
        o.put("encendida", (up / 60) + " h " + (up % 60) + " min");
        JSONObject w = Net.wifi(c);
        o.put("wifi", Orion.obj("ssid", w.optString("ssid"), "senal", w.optInt("calidad"), "banda", w.optString("banda"), "ping", (double) Net.ping(Net.gateway)));
        o.put("primer_plano", Orion.fgPkg);
        o.put("mac", mac());
        return o;
    }

    /** MAC del Wi-Fi de la TV (para encenderla desde el celular con Wake-on-LAN); en Android 14 puede no estar disponible */
    private String mac() {
        try {
            for (String f : new String[]{"/sys/class/net/wlan0/address", "/sys/class/net/eth0/address"}) {
                java.io.File x = new java.io.File(f);
                if (x.canRead()) { String v = Orion.read(new java.io.FileInputStream(x)).trim(); if (v.matches("([0-9a-fA-F]{2}:){5}[0-9a-fA-F]{2}") && !v.startsWith("02:00:00")) return v; }
            }
        } catch (Exception ignored) { }
        return "";
    }

    private boolean validToken(String tok) {
        if (tok == null || tok.isEmpty()) return false;
        for (String s : Orion.prefs.getStringSet("link_tokens", new HashSet<String>())) if (s.startsWith(tok + "|")) return true;
        return false;
    }

    @Override public void onOrion(String what, Object data) {
        if ("ia".equals(what) || "ia_claves".equals(what)) {
            if (clients.isEmpty()) return; final JSONObject j = "ia".equals(what) ? (JSONObject) data : Orion.obj("t", "ia_estado", "data", iaEstado());
            for (Client k : clients) if (k.authed) k.send(j); return;
        }
        if (!("notes".equals(what) || "media".equals(what) || "modes".equals(what) || "clip".equals(what) || "sleep".equals(what) || "cine".equals(what) || "volume".equals(what) || "fg".equals(what))) return;
        if (clients.isEmpty() || !pendiente.compareAndSet(false, true)) return; // ya hay un aviso por salir: va a llevar lo ultimo
        avisa.schedule(new Runnable() { public void run() { pendiente.set(false); try { JSONObject st = state(); for (Client k : clients) if (k.authed) k.send(st); } catch (Exception e) { Orion.log("avisos: " + e.getMessage()); } } }, 130, java.util.concurrent.TimeUnit.MILLISECONDS);
    }
    static final java.util.concurrent.atomic.AtomicLong serie = new java.util.concurrent.atomic.AtomicLong(); private final java.util.concurrent.atomic.AtomicBoolean pendiente = new java.util.concurrent.atomic.AtomicBoolean();
    private final java.util.concurrent.ScheduledExecutorService avisa = java.util.concurrent.Executors.newSingleThreadScheduledExecutor();

    // ---- utilidades de protocolo ----
    static void frame(OutputStream out, byte[] data, int op) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(0x80 | op);
        if (data.length < 126) b.write(data.length);
        else if (data.length < 65536) { b.write(126); b.write(data.length >> 8); b.write(data.length & 0xff); }
        else { b.write(127); for (int i = 7; i >= 0; i--) b.write((int) ((long) data.length >> (8 * i)) & 0xff); }
        b.write(data);
        out.write(b.toByteArray());
        out.flush();
    }
    static void readFully(InputStream in, byte[] b) throws IOException { int o = 0; while (o < b.length) { int n = in.read(b, o, b.length - o); if (n < 0) throw new IOException("eof"); o += n; } }
    static String readHead(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int st = 0, ch;
        while ((ch = in.read()) >= 0) {
            b.write(ch);
            st = (ch == '\r' && (st == 0 || st == 2)) ? st + 1 : (ch == '\n' && (st == 1 || st == 3)) ? st + 1 : 0;
            if (st == 4) return b.toString("UTF-8");
            if (b.size() > 8192) return null;
        }
        return null;
    }
    static String header(String req, String h) { return Lan.header(req, h); }
}
