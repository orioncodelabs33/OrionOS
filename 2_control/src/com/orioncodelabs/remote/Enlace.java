package com.orioncodelabs.remote;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** La conexion con la TV cuando la app no esta en pantalla: mismo servidor y misma vinculacion que la app. Se abre para una orden y se cierra sola. */
final class Enlace {
    static final class SinVincular extends IOException { SinVincular() { super("Este celular no está vinculado con la TV"); } }
    private final Socket s; private final InputStream in; private final OutputStream out; private int rid; volatile boolean viva = true; volatile JSONObject estado; long uso = System.currentTimeMillis();
    private final Map<Integer, LinkedBlockingQueue<JSONObject>> esperan = new ConcurrentHashMap<>(); private final LinkedBlockingQueue<JSONObject> saludo = new LinkedBlockingQueue<>(); private final SecureRandom az = new SecureRandom();

    private Enlace(String host, String token, String nombre) throws IOException {
        int k = host.lastIndexOf(':'); String ip = k > 0 ? host.substring(0, k) : host; int puerto = k > 0 ? Integer.parseInt(host.substring(k + 1)) : 33333; s = new Socket();
        try {
            s.connect(new InetSocketAddress(ip, puerto), 1600); s.setTcpNoDelay(true); s.setSoTimeout(4000); in = new BufferedInputStream(s.getInputStream()); out = s.getOutputStream(); byte[] c = new byte[16]; az.nextBytes(c);
            out.write(("GET /ws HTTP/1.1\r\nHost: " + host + "\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: " + Base64.encodeToString(c, Base64.NO_WRAP) + "\r\nSec-WebSocket-Version: 13\r\n\r\n").getBytes("UTF-8")); out.flush();
            StringBuilder b = new StringBuilder(); while (b.indexOf("\r\n\r\n") < 0) { int x = in.read(); if (x < 0 || b.length() > 8000) throw new EOFException(); b.append((char) x); } if (!b.toString().startsWith("HTTP/1.1 101")) throw new IOException("La TV no aceptó la conexión"); s.setSoTimeout(0);
        } catch (IOException e) { try { s.close(); } catch (IOException ignored) { } throw e; }
        new Thread(new Runnable() { public void run() { lee(); } }, "enlace").start();
        try { manda(new JSONObject().put("t", "hello").put("token", token).put("nombre", nombre).put("id", ++rid)); JSONObject r = saludo.poll(4, TimeUnit.SECONDS); if (r == null) throw new IOException("La TV no respondió"); if (!"welcome".equals(r.optString("t"))) throw new SinVincular(); } catch (org.json.JSONException | InterruptedException e) { cierra(); throw new IOException(e); } catch (IOException e) { cierra(); throw e; }
    }

    static SharedPreferences sp(Context c) { return c.getSharedPreferences("orion_remote", Context.MODE_PRIVATE); }
    /** abre la conexion; si la TV cambio de direccion la busca en la red y la sigue con la misma vinculacion */
    static Enlace abrir(Context c) throws IOException {
        SharedPreferences sp = sp(c); String h = sp.getString("host", ""), n = MainActivity.equipo() + " (Orión)"; if (h.isEmpty()) throw new IOException("Primero conectá la app con la TV"); String tk = sp.getString("token." + h, "");
        try { return new Enlace(h, tk, n); } catch (SinVincular e) { throw e; } catch (IOException e) {
            for (String otro : busca().keySet()) if (!otro.equals(h)) try { Enlace x = new Enlace(otro, tk, n); sp.edit().putString("host", otro).putString("token." + otro, tk).putString("mac." + otro, sp.getString("mac." + h, "")).apply(); return x; } catch (IOException ignored) { }
            throw new IOException("No encuentro la TV. ¿Está prendida?");
        }
    }
    static Map<String, JSONObject> busca() {
        Map<String, JSONObject> r = new LinkedHashMap<>(); try (DatagramSocket u = new DatagramSocket()) {
            u.setBroadcast(true); u.setSoTimeout(350); byte[] q = "ORION_DISCOVER".getBytes(), b = new byte[1024]; long fin = System.currentTimeMillis() + 1500, otra = 0;
            while (System.currentTimeMillis() < fin) { if (System.currentTimeMillis() >= otra) { u.send(new DatagramPacket(q, q.length, InetAddress.getByName("255.255.255.255"), 33334)); otra = System.currentTimeMillis() + 500; } try { DatagramPacket p = new DatagramPacket(b, b.length); u.receive(p); JSONObject o = new JSONObject(new String(p.getData(), 0, p.getLength(), "UTF-8")); if ("orion".equals(o.optString("t"))) { r.put(p.getAddress().getHostAddress() + ":" + o.optInt("puerto", 33333), o); fin = Math.min(fin, System.currentTimeMillis() + 350); } } catch (SocketTimeoutException ignored) { } }
        } catch (Exception ignored) { } return r;
    }

    /** pide algo y espera la respuesta */
    JSONObject pide(JSONObject m, long ms) throws IOException {
        int id; synchronized (this) { id = ++rid; } LinkedBlockingQueue<JSONObject> q = new LinkedBlockingQueue<>(); esperan.put(id, q);
        try { manda(m.put("id", id)); JSONObject r = q.poll(ms, TimeUnit.MILLISECONDS); if (r == null) throw new IOException("La TV no respondió"); if (r.has("corte")) throw new IOException("Se cortó la conexión con la TV"); if ("error".equals(r.optString("t"))) throw new IOException(r.optString("msg", "La TV no pudo")); return r; }
        catch (org.json.JSONException | InterruptedException e) { throw new IOException(e); } finally { esperan.remove(id); uso = System.currentTimeMillis(); }
    }
    static JSONObject o(Object... kv) { JSONObject j = new JSONObject(); try { for (int i = 0; i < kv.length; i += 2) j.put((String) kv[i], kv[i + 1]); } catch (Exception ignored) { } return j; }
    void manda(JSONObject m) throws IOException {
        byte[] d = m.toString().getBytes("UTF-8"), k = new byte[4]; az.nextBytes(k); ByteArrayOutputStream b = new ByteArrayOutputStream(d.length + 14); b.write(0x81);
        if (d.length < 126) b.write(0x80 | d.length); else if (d.length < 65536) { b.write(0x80 | 126); b.write(d.length >> 8); b.write(d.length); } else throw new IOException("Mensaje demasiado largo"); b.write(k); for (int i = 0; i < d.length; i++) b.write(d[i] ^ k[i & 3]); synchronized (out) { out.write(b.toByteArray()); out.flush(); }
    }
    private int un() throws IOException { int x = in.read(); if (x < 0) throw new EOFException(); return x; }
    private void lee() {
        ByteArrayOutputStream junta = new ByteArrayOutputStream();
        try { while (viva) {
            int a = un(), b = un(), op = a & 15; long n = b & 127; if (n == 126) n = un() << 8 | un(); else if (n == 127) { n = 0; for (int i = 0; i < 8; i++) n = n << 8 | un(); } if (n > 4 << 20) throw new IOException("Mensaje demasiado largo"); byte[] m = (b & 128) != 0 ? new byte[]{(byte) un(), (byte) un(), (byte) un(), (byte) un()} : null, d = new byte[(int) n]; int k = 0; while (k < n) { int x = in.read(d, k, (int) n - k); if (x < 0) throw new EOFException(); k += x; } if (m != null) for (int i = 0; i < d.length; i++) d[i] ^= m[i & 3];
            if (op == 8) break; if (op == 9) { synchronized (out) { out.write(new byte[]{(byte) 0x8A, (byte) 0x80, 0, 0, 0, 0}); out.flush(); } continue; } if (op == 10) continue; junta.write(d); if ((a & 128) == 0) continue; String t = junta.toString("UTF-8"); junta.reset(); JSONObject j; try { j = new JSONObject(t); } catch (Exception e) { continue; } String q = j.optString("t"); if ("welcome".equals(q) || "need_pair".equals(q)) saludo.offer(j); if ("state".equals(q)) estado = j; LinkedBlockingQueue<JSONObject> l = esperan.get(j.optInt("rid", -1)); if (l != null) l.offer(j);
        } } catch (IOException ignored) { } cierra();
    }
    void cierra() { viva = false; try { s.close(); } catch (IOException ignored) { } for (LinkedBlockingQueue<JSONObject> q : esperan.values()) q.offer(o("corte", 1)); saludo.offer(o("t", "corte")); }
}
