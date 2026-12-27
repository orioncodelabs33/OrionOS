package com.orioncodelabs.instalador;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Encuentra la tele en el Wi-Fi de la casa: escucha lo que ella misma anuncia y, si el router tapa esos avisos, prueba puerta por puerta. */
final class Buscador {
    interface Oyente { void vio(String tipo, String nombre, String modelo, String ip, int puerto); void seFue(String tipo, String nombre); }
    private static final String[][] TIPOS = {{"_adb-tls-pairing._tcp", "vincular"}, {"_adb-tls-connect._tcp", "conectar"}, {"_adb._tcp", "vieja"}, {"_androidtvremote2._tcp", "tv"}, {"_googlecast._tcp", "cast"}, {"_amzn-wplay._tcp", "fire"}};
    private final Context c; private final Oyente o; private final Handler h = new Handler(Looper.getMainLooper()); private NsdManager nm; private WifiManager.MulticastLock lock; private final List<NsdManager.DiscoveryListener> oidos = new ArrayList<>(); private final ArrayDeque<Object[]> cola = new ArrayDeque<>(); private boolean resuelve; private volatile boolean anda; private int vuelta;
    Buscador(Context c, Oyente o) { this.c = c.getApplicationContext(); this.o = o; }
    boolean anda() { return anda; }

    void busca() {
        if (anda) return; anda = true; final int v = ++vuelta; nm = (NsdManager) c.getSystemService(Context.NSD_SERVICE);
        try { lock = ((WifiManager) c.getSystemService(Context.WIFI_SERVICE)).createMulticastLock("orion"); lock.setReferenceCounted(false); lock.acquire(); } catch (Exception e) { lock = null; }
        for (final String[] t : TIPOS) { NsdManager.DiscoveryListener d = new NsdManager.DiscoveryListener() {
            public void onServiceFound(final NsdServiceInfo s) { h.post(new Runnable() { public void run() { if (anda && v == vuelta) { cola.add(new Object[]{s, t[1], 0}); sigue(); } } }); }
            public void onServiceLost(final NsdServiceInfo s) { o.seFue(t[1], s.getServiceName()); }
            public void onDiscoveryStarted(String x) {} public void onDiscoveryStopped(String x) {} public void onStartDiscoveryFailed(String x, int e) {} public void onStopDiscoveryFailed(String x, int e) {} };
            try { nm.discoverServices(t[0], NsdManager.PROTOCOL_DNS_SD, d); oidos.add(d); } catch (Exception e) { /* este tipo no se puede escuchar: queda la busqueda puerta por puerta */ } }
        h.postDelayed(new Runnable() { public void run() { if (anda && v == vuelta) { barre(v); h.postDelayed(this, 14000); } } }, 1800); marcas(v);
    }
    void para() { if (!anda) return; anda = false; vuelta++; for (NsdManager.DiscoveryListener d : oidos) try { nm.stopServiceDiscovery(d); } catch (Exception e) {} oidos.clear(); cola.clear(); resuelve = false; if (lock != null) try { lock.release(); } catch (Exception e) {} lock = null; }
    /** los avisos se leen de a uno: varios celulares se traban si se les pide todo junto */
    private void sigue() {
        if (resuelve || cola.isEmpty() || !anda) return; resuelve = true; final Object[] q = cola.poll(); final String tipo = (String) q[1]; final int n = (Integer) q[2], v = vuelta; final boolean[] ya = {false};
        final Runnable fin = new Runnable() { public void run() { if (ya[0]) return; ya[0] = true; if (v != vuelta) return; resuelve = false; sigue(); } };
        try { nm.resolveService((NsdServiceInfo) q[0], new NsdManager.ResolveListener() {
            public void onResolveFailed(NsdServiceInfo s, final int e) { h.postDelayed(new Runnable() { public void run() { if (!ya[0] && n < 4 && v == vuelta) cola.add(new Object[]{q[0], tipo, n + 1}); fin.run(); } }, 350); }
            public void onServiceResolved(final NsdServiceInfo s) { h.post(new Runnable() { public void run() { if (v == vuelta) cuenta(tipo, s); fin.run(); } }); } }); } catch (Exception e) { h.post(fin); return; }
        h.postDelayed(fin, 5000);
    }
    private void cuenta(String tipo, NsdServiceInfo s) {
        InetAddress a = s.getHost(); if (!(a instanceof Inet4Address) || mias().contains(a.getHostAddress())) return; Map<String, byte[]> m = s.getAttributes(); String n = texto(m, "fn"), md = texto(m, "md"); if (n.isEmpty()) n = texto(m, "n"); if (n.isEmpty() && "tv".equals(tipo)) n = s.getServiceName();
        o.vio(tipo, n.isEmpty() ? "" : n, md, a.getHostAddress(), s.getPort());
    }
    private static String texto(Map<String, byte[]> m, String k) { byte[] b = m == null ? null : m.get(k); try { return b == null ? "" : new String(b, "UTF-8"); } catch (Exception e) { return ""; } }

    /** direcciones propias, para no confundir este celular con una tele */
    static Set<String> mias() { Set<String> s = new HashSet<>(); try { for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) for (InetAddress a : Collections.list(n.getInetAddresses())) s.add(a.getHostAddress()); } catch (Exception e) {} return s; }
    /** direccion y tamaño de la red del Wi-Fi; vacio si no hay */
    static String[] red() {
        String[] r = {"", "24"}; try { for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) { String q = n.getName(); if (!n.isUp() || n.isLoopback() || !(q.startsWith("wlan") || q.startsWith("eth") || q.startsWith("ap") || q.startsWith("swlan"))) continue; for (InterfaceAddress i : n.getInterfaceAddresses()) if (i.getAddress() instanceof Inet4Address && (r[0].isEmpty() || q.startsWith("wlan"))) { r[0] = i.getAddress().getHostAddress(); r[1] = String.valueOf(i.getNetworkPrefixLength()); } } } catch (Exception e) {} return r;
    }
    private final Marcas.Oyente om = new Marcas.Oyente() { public void vio(String t, String n, String m, String ip, int p) { if (anda && !mias().contains(ip)) o.vio(t, n, m, ip, p); } };
    /** las teles que no son Android tambien interesan: si la persona tiene una de esas, hay que decirselo antes de empezar */
    private void marcas(final int v) {
        new Thread(new Runnable() { public void run() {
            final Marcas.Sigue s = new Marcas.Sigue() { public boolean sigue() { return anda && v == vuelta; } };
            for (int n = 0; n < 5 && s.sigue(); n++) { final String ip = red()[0]; if (!ip.isEmpty()) { new Thread(new Runnable() { public void run() { Marcas.escucha(ip, om, s); } }, "aviso").start();
                final String base = ip.substring(0, ip.lastIndexOf('.') + 1); final Set<String> yo = mias(); ExecutorService e = Executors.newFixedThreadPool(48); for (int i = 1; i < 255; i++) { final String d = base + i; if (!yo.contains(d)) e.execute(new Runnable() { public void run() { if (s.sigue()) Marcas.mira(d, om); } }); } e.shutdown(); try { e.awaitTermination(40, java.util.concurrent.TimeUnit.SECONDS); } catch (InterruptedException x) { return; } }
                try { Thread.sleep(n * 4000 + 1500); } catch (InterruptedException x) { return; } }
        } }, "marcas").start();
    }
    private void barre(final int v) {
        new Thread(new Runnable() { public void run() {
            String ip = red()[0]; if (ip.isEmpty()) return; final String base = ip.substring(0, ip.lastIndexOf('.') + 1); ExecutorService e = Executors.newFixedThreadPool(40); final Set<String> yo = mias();
            for (int i = 1; i < 255; i++) { final String d = base + i; if (yo.contains(d)) continue; e.execute(new Runnable() { public void run() { if (v != vuelta) return; if (abierto(d, 5555, 420)) o.vio("vieja", "", "", d, 5555); if (abierto(d, 6466, 420)) o.vio("tv", "", "", d, 6466); } }); } e.shutdown();
        } }, "barre").start();
    }
    static boolean abierto(String ip, int p, int ms) { Socket s = new Socket(); try { s.connect(new InetSocketAddress(ip, p), ms); return true; } catch (Exception e) { return false; } finally { try { s.close(); } catch (Exception e) {} } }

    /** las puertas altas que una tele tiene abiertas: la depuracion inalambrica elige una distinta cada vez, casi siempre arriba de la 32768.
     *  Primero mide con unas pocas cuanto tarda en contestar "cerrada", y con eso decide cuantas prueba juntas y cuanto espera */
    static List<Integer> puertas(String ip) {
        final int DE = 32768, HASTA = 60999, ANTES = 30000, N = HASTA - ANTES + 1; List<Integer> r = new ArrayList<>(); Selector s = null; try { s = Selector.open(); int i = 0, vivas = 0, juntas = 48, espera = 2500, cerradas = 0, mudas = 0; long suma = 0, tope = System.currentTimeMillis() + 120000, ult = 0; boolean midio = false;
            while ((i < N || vivas > 0) && System.currentTimeMillis() < tope) {
                while (i < N && vivas < juntas && (midio || i < 48)) { int p = DE + i; if (p > HASTA) p = ANTES + (p - HASTA - 1); i++; SocketChannel k = null; try { k = SocketChannel.open(); k.configureBlocking(false); if (k.connect(new InetSocketAddress(ip, p))) { r.add(p); k.close(); } else { k.register(s, SelectionKey.OP_CONNECT, new long[]{p, System.currentTimeMillis()}); vivas++; } } catch (Exception e) { if (k != null) try { k.close(); } catch (Exception x) {} if (vivas == 0) Thread.sleep(2); } }
                s.select(40); long t = System.currentTimeMillis(); for (SelectionKey k : s.selectedKeys()) { SocketChannel q = (SocketChannel) k.channel(); long[] d = (long[]) k.attachment(); try { if (q.finishConnect()) r.add((int) d[0]); } catch (Exception e) {} cerradas++; suma += t - d[1]; k.cancel(); try { q.close(); } catch (Exception e) {} vivas--; } s.selectedKeys().clear();
                if (t - ult > 120) { ult = t; for (SelectionKey k : s.keys()) if (k.isValid() && t - ((long[]) k.attachment())[1] > espera) { k.cancel(); try { k.channel().close(); } catch (Exception e) {} vivas--; mudas++; } }
                if (!midio && i >= 48 && vivas <= 4) { midio = true; long m = cerradas > 0 ? suma / cerradas : 0; if (mudas > cerradas) { juntas = 400; espera = 500; } else { juntas = m < 150 ? 300 : m < 500 ? 120 : 48; espera = (int) Math.max(600, Math.min(4000, m * 6)); } }
            } } catch (Exception e) {} finally { if (s != null) try { for (SelectionKey k : s.keys()) k.channel().close(); s.close(); } catch (Exception e) {} } return r;
    }
}
