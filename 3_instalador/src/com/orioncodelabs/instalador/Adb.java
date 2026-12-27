package com.orioncodelabs.instalador;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/** Canal con la tele: el mismo idioma que usa la depuracion de Android, hablado directo desde el celular. */
final class Adb implements java.io.Closeable {
    static final class FaltaPermiso extends IOException { FaltaPermiso() { super("la tele no dio permiso"); } }
    static final class FaltaVincular extends IOException { FaltaVincular() { super("falta vincular con el codigo"); } }
    interface Aviso { void pidePermiso(); }
    interface Avance { void va(long hechos, long total); }
    /** de a 64 KB entra de una vez en el tubo de la tele, y cada trozo tiene una sola respuesta. Con trozos mas grandes Android 14 contesta de mas y se le puede llenar la memoria: ahi hace falta medir cuanto guardo, como hace sube() */
    private static final int TROZO = 64 * 1024; private static final long MB = 1 << 20;
    private static final int CNXN = 0x4e584e43, AUTH = 0x48545541, OPEN = 0x4e45504f, OKAY = 0x59414b4f, CLSE = 0x45534c43, WRTE = 0x45545257, STLS = 0x534c5453;
    private Socket sk; private DataInputStream in; private OutputStream out; private int max = 4096, sig = 1; private volatile boolean vivo; private volatile IOException falla; String cartel = "";
    private final ConcurrentHashMap<Integer, Canal> canales = new ConcurrentHashMap<>();

    static Adb conecta(String host, int port, Llave k, String nombre, int esperaPermiso, Aviso av) throws Exception {
        for (int n = 0; ; n++) try { return prueba(host, port, k, nombre, esperaPermiso, av, 25000); } catch (java.net.SocketTimeoutException e) { if (n > 0) throw e; }   // una tele muy ocupada puede no contestar a la primera
    }
    /** un solo intento; saluda = cuanto espero la primera respuesta, para no perder tiempo con puertas que son de otra cosa */
    static Adb prueba(String host, int port, Llave k, String nombre, int esperaPermiso, Aviso av, int saluda) throws Exception { Adb a = new Adb(); try { a.abre(host, port, k, nombre, esperaPermiso, av, saluda); return a; } catch (Exception e) { a.close(); throw e; } }
    private void abre(String host, int port, Llave k, String nombre, int espera, Aviso av, int saluda) throws Exception {
        sk = new Socket(); sk.connect(new InetSocketAddress(host, port), 6000); sk.setTcpNoDelay(true); sk.setSoTimeout(saluda); io();
        manda(CNXN, 0x01000001, 1024 * 1024, "host::features=shell_v2,cmd,stat_v2,ls_v2,fixed_push_mkdir,apex,abb,fixed_push_symlink_timestamp,abb_exec\0".getBytes("US-ASCII")); boolean firme = false, cifrado = false;
        for (;;) {
            int[] c = new int[6]; byte[] d; try { d = lee(c); } catch (java.net.SocketTimeoutException e) { if (firme) throw new FaltaPermiso(); throw e; } catch (IOException e) { if (cifrado) throw new FaltaVincular(); if (firme) throw new FaltaPermiso(); throw e; }
            sk.setSoTimeout(25000); if (c[0] == STLS) { manda(STLS, 0x01000000, 0, new byte[0]); try { sk = Vinculo.cifra(sk, host, port, k); } catch (javax.net.ssl.SSLException e) { throw new FaltaVincular(); } cifrado = true; io(); }
            else if (c[0] == AUTH && c[1] == 1) {
                if (!firme) { manda(AUTH, 2, 0, k.firma(d)); firme = true; }
                else { manda(AUTH, 3, 0, k.publica(nombre)); sk.setSoTimeout(espera); if (av != null) av.pidePermiso(); }
            } else if (c[0] == CNXN) { max = Math.min(1024 * 1024, Math.max(4096, c[2])); cartel = new String(d, "UTF-8"); break; }
        }
        sk.setSoTimeout(0); vivo = true; Thread t = new Thread(new Runnable() { public void run() { oye(); } }, "tele"); t.setDaemon(true); t.start();
    }
    private void io() throws IOException { in = new DataInputStream(new java.io.BufferedInputStream(sk.getInputStream(), 65536)); out = sk.getOutputStream(); }
    private synchronized void manda(int c, int a, int b, byte[] d) throws IOException { manda(c, a, b, d, 0, d.length); }
    private synchronized void manda(int c, int a, int b, byte[] d, int o, int n) throws IOException {
        int s = 0; for (int i = 0; i < n; i++) s += d[o + i] & 255; byte[] m = new byte[24 + n]; ByteBuffer.wrap(m).order(ByteOrder.LITTLE_ENDIAN).putInt(c).putInt(a).putInt(b).putInt(n).putInt(s).putInt(~c); System.arraycopy(d, o, m, 24, n); out.write(m); out.flush();
    }
    private byte[] lee(int[] c) throws IOException { byte[] h = new byte[24]; in.readFully(h); ByteBuffer b = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN); for (int i = 0; i < 6; i++) c[i] = b.getInt(); if (c[5] != ~c[0] || c[3] < 0 || c[3] > 4 * 1024 * 1024) throw new IOException("la tele contesto algo que no es depuracion"); byte[] d = new byte[c[3]]; in.readFully(d); return d; }
    private void oye() {
        try { int[] c = new int[6]; while (vivo) { byte[] d = lee(c); Canal k = canales.get(c[2]);
            if (c[0] == OKAY) { if (k != null) { k.su = c[1]; k.abierto = true; k.pase.release(); } }
            else if (c[0] == WRTE) { if (k != null) { k.cola.add(d); manda(OKAY, c[2], c[1], new byte[0]); } else manda(CLSE, 0, c[1], new byte[0]); }
            else if (c[0] == CLSE) { if (k != null) { canales.remove(c[2]); k.cerrado = true; k.cola.add(FIN); k.pase.release(8); if (k.su != 0) manda(CLSE, k.mi, k.su, new byte[0]); } } } }
        catch (IOException e) { falla = e; } finally { vivo = false; for (Canal k : canales.values()) { k.cerrado = true; k.cola.add(FIN); k.pase.release(8); } canales.clear(); }
    }
    boolean vivo() { return vivo; }
    int puerto() { return sk == null ? 0 : sk.getPort(); }
    /** si del otro lado hay una depuracion viva: contesta al saludo. No firma nada, asi que la tele no muestra ningun cartel */
    static boolean contesta(String h, int p, int ms) {
        Adb a = new Adb(); try { a.sk = new Socket(); a.sk.connect(new InetSocketAddress(h, p), ms); a.sk.setSoTimeout(ms); a.io(); a.manda(CNXN, 0x01000001, 1024 * 1024, "host::\0".getBytes("US-ASCII")); int[] c = new int[6]; a.lee(c); return c[0] == AUTH || c[0] == CNXN || c[0] == STLS; } catch (Exception e) { return false; } finally { a.close(); }
    }
    private static final byte[] FIN = new byte[0];
    private final class Canal { int mi, su; volatile boolean abierto, cerrado; final LinkedBlockingQueue<byte[]> cola = new LinkedBlockingQueue<>(); final Semaphore pase = new Semaphore(0); }

    /** corre una orden en la tele; si hay entrada, se la va mandando (asi viaja el APK). Devuelve lo que contesto. */
    String corre(String orden, InputStream e, long total, Avance av, int segundos) throws IOException {
        if (!vivo) throw new IOException("se corto la conexion con la tele", falla); Canal k = new Canal(); synchronized (this) { k.mi = sig++; } canales.put(k.mi, k); manda(OPEN, k.mi, 0, ("exec:" + orden + "\0").getBytes("UTF-8")); ByteArrayOutputStream o = new ByteArrayOutputStream(); long fin = System.currentTimeMillis() + segundos * 1000L;
        try {
            if (!k.pase.tryAcquire(20, TimeUnit.SECONDS)) throw new IOException("la tele no contesta"); if (!k.abierto) throw new IOException("la tele no acepto la orden");
            if (e != null) { byte[] b = new byte[Math.min(max, TROZO)]; long h = 0; int n; while (h < total && (n = e.read(b, 0, (int) Math.min(b.length, total - h))) > 0) { manda(WRTE, k.mi, k.su, b, 0, n); if (!k.pase.tryAcquire(60, TimeUnit.SECONDS)) throw new IOException("la tele dejo de recibir"); if (k.cerrado) break; h += n; if (av != null) av.va(h, total); } }
            for (;;) { long q = fin - System.currentTimeMillis(); if (q <= 0) throw new IOException("la tele tardo demasiado"); byte[] d = k.cola.poll(q, TimeUnit.MILLISECONDS); if (d == null) throw new IOException("la tele tardo demasiado"); if (d == FIN) break; o.write(d, 0, d.length); }
            if (falla != null) throw new IOException("se corto la conexion con la tele", falla); return o.toString("UTF-8");
        } catch (InterruptedException x) { throw new IOException("se cancelo"); } finally { if (!k.cerrado) try { canales.remove(k.mi); manda(CLSE, k.mi, k.su, new byte[0]); } catch (IOException x) {} }
    }
    /** cuantos bytes tiene ya guardados la tele */
    interface Medida { long van() throws IOException; }
    /** copia un archivo y no cierra hasta que la tele lo guardo entero (si se cierra antes, algunas pierden el final) */
    void sube(String orden, InputStream e, long total, Avance av, Medida m) throws IOException {
        if (!vivo) throw new IOException("se corto la conexion con la tele", falla); Canal k = new Canal(); synchronized (this) { k.mi = sig++; } canales.put(k.mi, k); manda(OPEN, k.mi, 0, ("exec:" + orden + "\0").getBytes("UTF-8"));
        try { if (!k.pase.tryAcquire(20, TimeUnit.SECONDS) || !k.abierto) throw new IOException("la tele no acepto la copia"); byte[] b = new byte[Math.min(max, 4 * TROZO)]; long h = 0, mira = 0; int n;
            while (h < total && (n = e.read(b, 0, (int) Math.min(b.length, total - h))) > 0) { manda(WRTE, k.mi, k.su, b, 0, n); if (!k.pase.tryAcquire(60, TimeUnit.SECONDS) || k.cerrado) throw new IOException("la tele dejo de recibir"); h += n; if (av != null) av.va(h, total);
                if (h - mira >= 4 * MB) { mira = h; alcanza(m, h - 12 * MB, k); } }   // nunca le adelanto mas de 12 MB: lo que no alcanzo a guardar lo tiene en la memoria
            alcanza(m, h, k); manda(CLSE, k.mi, k.su, new byte[0]); } catch (InterruptedException x) { throw new IOException("se cancelo"); } finally { canales.remove(k.mi); }
    }
    private static void alcanza(Medida m, long hasta, Canal k) throws IOException, InterruptedException {
        if (hasta <= 0) return; long v = -1, t = System.currentTimeMillis(); for (;;) { long x = m.van(); if (x >= hasta) return; if (k.cerrado) throw new IOException("la tele corto la copia en " + x); if (x != v) { v = x; t = System.currentTimeMillis(); } else if (System.currentTimeMillis() - t > 90000) throw new IOException("la tele dejo de guardar en " + x); Thread.sleep(300); }
    }
    String corre(String orden) throws IOException { return corre(orden, null, 0, null, 100).replace("\r", "").trim(); }
    @Override public void close() { vivo = false; try { if (sk != null) sk.close(); } catch (IOException e) {} }
}
