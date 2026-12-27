package com.orioncodelabs.instalador;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.PowerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Lo que pide la pantalla, hecho en orden y de a una cosa por vez. Sigue vivo aunque la pantalla se vuelva a armar. */
final class Motor implements Instalador.Paquetes, Buscador.Oyente {
    interface Salida { void evento(String tipo, JSONObject o); }
    private static Motor uno; static synchronized Motor yo(Context c) { if (uno == null) uno = new Motor(c.getApplicationContext()); return uno; }
    static final String NOMBRE = "OrionOS Instalador";
    final Context c; final SharedPreferences sp; final Buscador bus; private final ExecutorService obra = Executors.newSingleThreadExecutor(); volatile Salida salida; private volatile JSONObject ultimo; private volatile Llave llave; private volatile Adb adb; private volatile Instalador ins; private String ip = "", clave = ""; private volatile int turno; private PowerManager.WakeLock wl; private WifiManager.WifiLock wf;
    private Motor(Context c) { this.c = c; sp = c.getSharedPreferences("instalador", Context.MODE_PRIVATE); bus = new Buscador(c, this); }

    // ---------------- avisos a la pantalla ----------------
    static JSONObject o(Object... kv) { JSONObject j = new JSONObject(); try { for (int i = 0; i + 1 < kv.length; i += 2) j.put(String.valueOf(kv[i]), kv[i + 1] == null ? JSONObject.NULL : kv[i + 1]); } catch (JSONException e) {} return j; }
    void di(String t, Object... kv) { JSONObject j = o(kv); if ("avance".equals(t) || "instalado".equals(t) || "inicio".equals(t) || "volvio".equals(t) || "hecho".equals(t) || "falla".equals(t) || "deshecho".equals(t)) ultimo = o("t", t, "d", j); Salida s = salida; if (s != null) s.evento(t, j); }
    JSONObject ultimo() { return ultimo; }
    void olvidaUltimo() { ultimo = null; }
    @Override public void vio(String tipo, String nombre, String modelo, String ip, int puerto) { di("tele", "tipo", tipo, "nombre", nombre, "modelo", modelo, "ip", ip, "puerto", puerto); }
    @Override public void seFue(String tipo, String nombre) { di("perdida", "tipo", tipo, "nombre", nombre); }
    /** mensaje para personas; el detalle tecnico va aparte por si hace falta */
    private void falla(String donde, Exception e) { String m = String.valueOf(e.getMessage()); String causa = e instanceof Instalador.NoSirve ? ((Instalador.NoSirve) e).causa : e instanceof Adb.FaltaPermiso ? "permiso" : e instanceof Adb.FaltaVincular ? "vincular" : e instanceof Vinculo.CodigoMal ? "codigo" : "red"; android.util.Log.w("Orion", donde + ": " + e); di("falla", "donde", donde, "causa", causa, "texto", e instanceof Instalador.NoSirve ? m : "", "detalle", e.getClass().getSimpleName() + ": " + m); }
    private abstract class Tarea implements Runnable { final String donde; final int t = turno; Tarea(String d) { donde = d; } abstract void hace() throws Exception; public void run() { if (t != turno) return; try { hace(); } catch (Exception e) { if (t == turno) { falla(donde, e); suelta(); } } } }
    void cancela() { turno++; }

    // ---------------- llave propia de este celular ----------------
    private Llave llave() throws Exception { if (llave != null) return llave; File f = new File(c.getFilesDir(), "llave.bin"); if (f.exists()) try { return llave = Llave.de(lee(new FileInputStream(f))); } catch (Exception e) { f.delete(); } Llave k = Llave.nueva(); FileOutputStream s = new FileOutputStream(f); s.write(k.guarda()); s.close(); return llave = k; }
    void prepara() { obra.execute(new Runnable() { public void run() { try { llave(); } catch (Exception e) { android.util.Log.w("Orion", "llave: " + e); } } }); }
    static byte[] lee(InputStream i) throws IOException { try { java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream(); byte[] q = new byte[8192]; int n; while ((n = i.read(q)) > 0) b.write(q, 0, n); return b.toByteArray(); } finally { i.close(); } }

    // ---------------- conectar ----------------
    void vincula(final String ip, final int puerto, final String codigo) { obra.execute(new Tarea("vincular") { void hace() throws Exception { Vinculo.vincula(ip, puerto, codigo, llave(), NOMBRE); sp.edit().putString("ip", ip).apply(); di("vinculo", "ok", true, "ip", ip); } }); }
    /** puerto 0: hay que averiguar por que puerta atiende hoy la depuracion inalambrica */
    void conecta(final String ip, final int puerto) { obra.execute(new Tarea("conectar") { void hace() throws Exception {
        di("conexion", "estado", "va"); if (adb != null) { adb.close(); adb = null; ins = null; } Adb a = null; Adb.Aviso av = new Adb.Aviso() { public void pidePermiso() { di("conexion", "estado", "permiso"); } };
        if (puerto > 0) a = Adb.conecta(ip, puerto, llave(), NOMBRE, 90000, av);
        else a = averigua(ip, av);
        if (t != turno) { a.close(); return; } adb = a; Motor.this.ip = ip; ins = new Instalador(a); sp.edit().putString("ip", ip).apply(); di("conexion", "estado", "ok", "ip", ip); } }); }
    /** prueba la puerta de siempre y despues las altas, que es donde la depuracion inalambrica elige una distinta cada vez */
    private Adb averigua(String ip, Adb.Aviso av) throws Exception {
        Exception u = null; List<Integer> lentas = new ArrayList<>(); if (Buscador.abierto(ip, 5555, 1500)) try { return Adb.conecta(ip, 5555, llave(), NOMBRE, 90000, av); } catch (Adb.FaltaPermiso e) { throw e; } catch (Exception e) { u = e; }
        for (int p : Buscador.puertas(ip)) try { return Adb.prueba(ip, p, llave(), NOMBRE, 90000, av, 5000); } catch (Adb.FaltaVincular e) { throw e; } catch (Adb.FaltaPermiso e) { throw e; } catch (java.net.SocketTimeoutException e) { lentas.add(p); if (u == null) u = e; } catch (Exception e) { if (u == null) u = e; }
        for (int p : lentas) try { return Adb.prueba(ip, p, llave(), NOMBRE, 90000, av, 25000); } catch (Adb.FaltaVincular e) { throw e; } catch (Exception e) { u = e; } throw u != null ? u : new IOException("la tele no atiende");
    }
    boolean conectada() { return adb != null && adb.vivo(); }
    void corta() { obra.execute(new Runnable() { public void run() { if (adb != null) adb.close(); adb = null; ins = null; } }); }

    // ---------------- revisar ----------------
    private Instalador ins() throws IOException { if (ins == null || adb == null || !adb.vivo()) throw new IOException("se corto la conexion con la tele"); return ins; }
    void revisa(final boolean igual) { obra.execute(new Tarea("revisar") { void hace() throws Exception {
        Instalador i = ins(); i.forzada = igual; Instalador.Tele t = i.mira(); clave = huella(i.serie() + "|" + t.modelo); JSONObject g = guardado(clave), r = o("nombre", t.nombre(), "android", t.version, "sdk", t.sdk, "libres", t.libres, "memoria", t.memoria, "fire", t.fire, "abi", t.abi, "orion", t.orion, "arcanum", t.arcanum, "nueva", version("orion"), "puedeArcanum", t.abi.contains("arm"), "hayRespaldo", g != null, "esInicio", t.inicio.startsWith(Instalador.B), "pesa", (mide("orion") >> 20), "pesaArc", (mide("arcanum") >> 20), "hacen", Instalador.falta(mide("orion")), "fam", i.familia());
        try { i.sirve(mide("orion")); r.put("ok", true); } catch (Instalador.NoSirve e) { r.put("ok", false); r.put("causa", e.causa); r.put("texto", e.getMessage()); }
        if (r.getBoolean("ok")) { // el estado original se anota una sola vez: si ya habia respaldo, manda el primero
            recuerda(i, g); r.put("inicioOriginal", nombreInicio(i.t.antes.get("inicio"))); }
        di("revision", "r", r); } }); }
    /** anota como estaba la tele, sin pisar lo que ya se habia anotado antes: lo que falta (porque esta version toca algo mas) se suma */
    private void recuerda(Instalador i, JSONObject g) throws Exception { Map<String, String> m = i.anota(); if (g != null) pega(g, m); else if (!i.t.orion.isEmpty() || i.t.inicio.startsWith(Instalador.B)) { /* la preparo otro celular: manda lo que quedo anotado en la propia tele */ Map<String, String> q = i.respaldoEnTele(); if (q != null) m.putAll(q); else if (i.t.inicio.startsWith(Instalador.B)) m.put("inicio", i.inicioDeFabrica()); } guarda(i); }
    private static void pega(JSONObject g, Map<String, String> m) { JSONObject a = g.optJSONObject("antes"); if (a == null) return; Iterator<String> k = a.keys(); while (k.hasNext()) { String q = k.next(); m.put(q, a.optString(q)); } }
    static String nombreInicio(String i) { if (i == null) return ""; if (i.startsWith("com.google.android.apps.tv.launcherx")) return "Google TV"; if (i.startsWith("com.google.android.tvlauncher") || i.startsWith("com.google.android.leanbacklauncher")) return "Android TV"; if (i.startsWith("com.amazon")) return "Fire TV"; int j = i.indexOf('/'); return j > 0 ? i.substring(0, j) : i; }
    static String huella(String s) { try { byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8")); StringBuilder b = new StringBuilder(); for (int i = 0; i < 6; i++) b.append(String.format("%02x", d[i])); return b.toString(); } catch (Exception e) { return Integer.toHexString(s.hashCode()); } }

    // ---------------- respaldo ----------------
    private File archivo(String k) { File d = new File(c.getFilesDir(), "respaldos"); d.mkdirs(); return new File(d, k + ".json"); }
    private JSONObject guardado(String k) { try { File f = archivo(k); return f.exists() ? new JSONObject(new String(lee(new FileInputStream(f)), "UTF-8")) : null; } catch (Exception e) { return null; } }
    private void guarda(Instalador i) throws Exception {
        String f = new SimpleDateFormat("d/M/yyyy HH:mm", Locale.US).format(new Date()); JSONObject g = guardado(clave), a = new JSONObject(); for (Map.Entry<String, String> e : i.t.antes.entrySet()) a.put(e.getKey(), e.getValue()); if (g == null) g = o("fecha", f); g.put("clave", clave); g.put("nombre", i.t.nombre()); g.put("android", i.t.version); g.put("sdk", i.t.sdk); g.put("ip", ip); g.put("antes", a); g.put("texto", i.respaldo(g.optString("fecha", f)));
        File x = archivo(clave), n = new File(x.getPath() + ".n"); FileOutputStream s = new FileOutputStream(n); s.write(g.toString().getBytes("UTF-8")); s.getFD().sync(); s.close(); if (!n.renameTo(x)) throw new IOException("no se pudo guardar el respaldo"); i.dejaRespaldo(g.getString("texto"));
    }
    JSONArray teles() { JSONArray r = new JSONArray(); File[] l = new File(c.getFilesDir(), "respaldos").listFiles(); if (l != null) for (File f : l) if (f.getName().endsWith(".json")) try { JSONObject g = new JSONObject(new String(lee(new FileInputStream(f)), "UTF-8")); r.put(o("clave", g.optString("clave"), "nombre", g.optString("nombre"), "android", g.optString("android"), "fecha", g.optString("fecha"), "ip", g.optString("ip"), "puesta", g.optBoolean("puesta"), "sdk", g.optInt("sdk"), "inicio", nombreInicio(g.optJSONObject("antes") == null ? "" : g.optJSONObject("antes").optString("inicio")))); } catch (Exception e) {} return r; }
    String textoRespaldo(String k) { JSONObject g = guardado(k.isEmpty() ? clave : k); return g == null ? "" : g.optString("texto"); }
    private void marca(boolean puesta) { try { JSONObject g = guardado(clave); if (g == null) return; g.put("puesta", puesta); FileOutputStream s = new FileOutputStream(archivo(clave)); s.write(g.toString().getBytes("UTF-8")); s.close(); } catch (Exception e) {} }

    // ---------------- instalar ----------------
    @Override public InputStream abre(String q) throws IOException { return c.getAssets().openFd("apk/" + q + ".apk").createInputStream(); }
    @Override public long mide(String q) { try { AssetFileDescriptor a = c.getAssets().openFd("apk/" + q + ".apk"); long n = a.getLength(); a.close(); return n; } catch (IOException e) { return 0; } }
    static String version(String q) { return "orion".equals(q) ? "8.6" : "2.0.5"; }
    private void toma() { try { PowerManager p = (PowerManager) c.getSystemService(Context.POWER_SERVICE); wl = p.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "orion:obra"); wl.acquire(20 * 60000L); wf = ((WifiManager) c.getSystemService(Context.WIFI_SERVICE)).createWifiLock(Build.VERSION.SDK_INT >= 29 ? WifiManager.WIFI_MODE_FULL_LOW_LATENCY : WifiManager.WIFI_MODE_FULL_HIGH_PERF, "orion"); wf.acquire(); Obra.empieza(); Intent i = new Intent(c, Obra.class); if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i); else c.startService(i); } catch (Exception e) { android.util.Log.w("Orion", "toma: " + e); } }
    private void suelta() { try { if (wl != null && wl.isHeld()) wl.release(); if (wf != null && wf.isHeld()) wf.release(); } catch (Exception e) {} wl = null; wf = null; Obra.para(c); }
    private void avance(String paso, int pct, String texto) { di("avance", "paso", paso, "pct", pct, "texto", texto); Obra.dice(c, texto, pct); }
    void instala(final boolean arcanum) { toma(); obra.execute(new Tarea("instalar") { void hace() throws Exception {
        final Instalador i = ins(); final long a = mide("orion"), b = arcanum ? mide("arcanum") : 0; final int corte = (int) (4 + 84 * a / Math.max(1, a + b)); Instalador.Oyente oy = new Instalador.Oyente() { public void va(String p, int n, String x) { avance(p, n, x); } };
        avance("copia", 2, "Preparando la tele"); i.copia("orion", Motor.this, oy, 4, corte, "Copiando OrionOS"); if (b > 0) { avance("arcanum", corte, "Copiando ARCANUM"); i.copia("arcanum", Motor.this, new Instalador.Oyente() { public void va(String p, int n, String x) { avance("arcanum", n, x); } }, corte, 88, "Copiando ARCANUM"); }
        avance("permisos", 92, "Dando los permisos"); i.permisos(); avance("inicio", 98, "Preparando el botón Inicio"); i.comprueba(); Thread.sleep(500); avance("listo", 100, "Listo para probar"); di("instalado", "arcanum", b > 0); suelta(); } }); }

    // ---------------- la prueba de 60 segundos ----------------
    void prueba(final int seg) { confirmo = false; toma(); obra.execute(new Tarea("probar") { void hace() throws Exception {
        Instalador i = ins(); i.cuidador(seg + 90); if (!i.conPermisos()) i.permisos(); boolean normal = i.comoInicio(); if (!normal) i.despierta(); i.desdeAhora(seg); long t0 = System.currentTimeMillis(); di("inicio", "modo", normal ? "normal" : "boton", "seg", seg); if (normal) i.aprietaInicio(); boolean visto = false;
        boolean aviso = false; long tope = t0 + (seg + 120) * 1000L; // la tele cuenta sola; aca se espera a que diga que volvio, aunque ande lenta
        while (t == turno && !confirmo && System.currentTimeMillis() < tope) { Thread.sleep(900); if (confirmo) break; if (System.currentTimeMillis() - t0 > (seg - 4) * 1000L && i.volvioSola()) { aviso = true; break; } if (!visto && i.enPantalla().startsWith(Instalador.B)) { visto = true; di("visto", "si", true); } }
        if (t == turno && !confirmo) { if (!aviso) i.deshaceSolo(); di("volvio", "texto", ""); suelta(); return; }
        if (confirmo) { confirmo = false; if (i.confirma()) { marca(true); di("hecho", "modo", normal ? "normal" : "boton"); } else di("volvio", "texto", ""); } if (t == turno) suelta(); } }); }
    private volatile boolean confirmo;
    void confirma() { confirmo = true; }
    void deshace(final boolean arcanum) { confirmo = false; cancela(); toma(); obra.execute(new Tarea("deshacer") { void hace() throws Exception { Instalador i = ins(); if (i.t.antes.isEmpty()) { i.mira(); clave = huella(i.serie() + "|" + i.t.modelo); JSONObject g = guardado(clave); Map<String, String> q = g == null ? i.respaldoEnTele() : null; i.anota(); if (g != null) pega(g, i.t.antes); else if (q != null) i.t.antes.putAll(q); else i.t.antes.put("inicio", i.inicioDeFabrica()); } List<String> mal = i.deshace(arcanum); marca(false); di("deshecho", "ok", mal.isEmpty(), "mal", new JSONArray(mal), "inicio", nombreInicio(i.t.antes.get("inicio")), "arcanum", !arcanum && i.hayArcanum()); suelta(); } }); }
    /** poner al dia o reparar una tele que ya lo tiene */
    void repara(final boolean copia) { toma(); obra.execute(new Tarea("reparar") { void hace() throws Exception { Instalador i = ins(); avance("copia", 2, "Preparando la tele"); i.mira(); clave = huella(i.serie() + "|" + i.t.modelo); recuerda(i, guardado(clave)); if (copia) i.copia("orion", Motor.this, new Instalador.Oyente() { public void va(String p, int n, String x) { avance("copia", n, x); } }, 4, 88, "Copiando OrionOS"); avance("permisos", 92, "Dando los permisos"); i.permisos(); boolean n = i.comoInicio(); i.abreOrion(); i.despeja(); marca(true); di("reparado", "modo", n ? "normal" : "boton", "protector", i.conProtector()); suelta(); } }); }
    /** primero se fija que la tele conteste, y despues que la puerta haya quedado cerrada de verdad */
    void apagaDepuracion() { obra.execute(new Runnable() { public void run() {
        boolean ok = false, dicho = false; try { Instalador i = ins(); int p = adb.puerto(); i.apagaDepuracion(); dicho = true; adb.close(); for (int k = 0; k < 8 && !ok; k++) { Thread.sleep(800); ok = !Adb.contesta(ip, p, 4000); } } catch (Exception e) { android.util.Log.w("Orion", "apagar la depuracion: " + e); }
        if (adb != null) adb.close(); adb = null; ins = null; di("apagada", "ok", ok, "causa", ok ? "" : dicho ? "abierta" : "red"); } }); }
}
