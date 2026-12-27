package com.orioncodelabs.boot;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Descubrimiento de equipos en la red local, sin nube:
 * barrido ICMP/TCP del /24, mDNS (NSD), SSDP/UPnP y nombres NetBIOS de PCs Windows.
 * Android 10+ no deja leer la tabla ARP ni MACs: se identifica por IP y nombre.
 */
final class Lan {
    static final class Dev {
        String ip, name = "", kind = "otro", detail = "";
        final Set<String> svcs = new HashSet<>();
        long first, last;
        boolean online, isNew;
    }
    static final Map<String, Dev> devs = new ConcurrentHashMap<>();
    static volatile boolean scanning;
    static volatile long lastScan;
    static final String[] SVC = {"_googlecast._tcp", "_airplay._tcp", "_companion-link._tcp", "_spotify-connect._tcp", "_ipp._tcp", "_printer._tcp",
            "_smb._tcp", "_workstation._tcp", "_androidtvremote2._tcp", "_adb-tls-connect._tcp", "_hap._tcp", "_http._tcp", "_raop._tcp", "_orionos._tcp"};

    static List<Dev> list() {
        List<Dev> l = new ArrayList<>(devs.values());
        Collections.sort(l, new Comparator<Dev>() { public int compare(Dev a, Dev b) {
            if (a.online != b.online) return a.online ? -1 : 1;
            if (a.isNew != b.isNew) return a.isNew ? -1 : 1;
            return lastOctet(a.ip) - lastOctet(b.ip);
        }});
        return l;
    }
    static int lastOctet(String ip) { try { return Integer.parseInt(ip.substring(ip.lastIndexOf('.') + 1)); } catch (Exception e) { return 999; } }
    static int online() { int n = 0; for (Dev d : devs.values()) if (d.online) n++; return n; }

    static void scan(final Context c) {
        if (scanning) return;
        scanning = true;
        new Thread(new Runnable() { public void run() {
            try { doScan(c); } catch (Throwable t) { Orion.log("escaneo LAN: " + t.getMessage()); }
            scanning = false;
            lastScan = System.currentTimeMillis();
            Orion.emit("lan", null);
        }}, "orion-lan").start();
        Orion.emit("lan_start", null);
    }

    private static void doScan(Context c) throws Exception {
        Net.wifi(c);
        final String me = Net.ip, gw = Net.gateway;
        if (me.isEmpty()) return;
        final String base = me.substring(0, me.lastIndexOf('.') + 1);
        final Set<String> alive = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
        final Map<String, String> names = new ConcurrentHashMap<>(), details = new ConcurrentHashMap<>();
        final Map<String, Set<String>> svcs = new ConcurrentHashMap<>();
        Orion.log("escaneo LAN " + base + "0/24");
        // 0) ARP si el sistema lo permite
        try (BufferedReader br = new BufferedReader(new FileReader("/proc/net/arp"))) {
            String l; br.readLine();
            while ((l = br.readLine()) != null) { String[] p = l.trim().split("\\s+"); if (p.length > 3 && !"00:00:00:00:00:00".equals(p[3])) alive.add(p[0]); }
        } catch (Exception ignored) { }
        // 1) mDNS en paralelo
        final NsdManager nsd = (NsdManager) c.getSystemService(Context.NSD_SERVICE);
        final List<NsdManager.DiscoveryListener> ls = new ArrayList<>();
        final LinkedList<NsdServiceInfo> found = new LinkedList<>();
        for (final String type : SVC) {
            NsdManager.DiscoveryListener l = new NsdManager.DiscoveryListener() {
                public void onStartDiscoveryFailed(String s, int e) { }
                public void onStopDiscoveryFailed(String s, int e) { }
                public void onDiscoveryStarted(String s) { }
                public void onDiscoveryStopped(String s) { }
                public void onServiceFound(NsdServiceInfo si) { synchronized (found) { found.add(si); } }
                public void onServiceLost(NsdServiceInfo si) { }
            };
            try { nsd.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, l); ls.add(l); } catch (Exception ignored) { }
        }
        // 2) barrido
        ExecutorService ex = Executors.newFixedThreadPool(32);
        for (int i = 1; i < 255; i++) {
            final String ip = base + i;
            if (ip.equals(me)) continue;
            ex.execute(new Runnable() { public void run() { if (probe(ip)) alive.add(ip); } });
        }
        // 3) SSDP mientras tanto
        ssdp(alive, names, details);
        ex.shutdown();
        ex.awaitTermination(25, TimeUnit.SECONDS);
        for (NsdManager.DiscoveryListener l : ls) try { nsd.stopServiceDiscovery(l); } catch (Exception ignored) { }
        // 4) resolver mDNS de a uno
        List<NsdServiceInfo> todo;
        synchronized (found) { todo = new ArrayList<>(found); }
        Set<String> seenNames = new HashSet<>();
        for (NsdServiceInfo si : todo) {
            String key = si.getServiceName() + si.getServiceType();
            if (!seenNames.add(key) || seenNames.size() > 40) continue;
            NsdServiceInfo r = resolve(nsd, si);
            if (r == null || r.getHost() == null) continue;
            String ip = r.getHost().getHostAddress();
            if (ip == null || !ip.startsWith(base)) continue;
            alive.add(ip);
            String t = si.getServiceType().replace(".", "").replace("_tcp", "").replace("_", "");
            Set<String> s = svcs.get(ip); if (s == null) { s = new HashSet<>(); svcs.put(ip, s); } s.add(t);
            String nm = si.getServiceName();
            if (nm != null && !nm.isEmpty() && (!names.containsKey(ip) || t.equals("googlecast") || t.equals("companion-link"))) names.put(ip, clean(nm));
        }
        // 5) NetBIOS para los que siguen sin nombre
        for (String ip : alive) if (!names.containsKey(ip)) { String n = netbios(ip); if (n != null) { names.put(ip, n); Set<String> s = svcs.get(ip); if (s == null) { s = new HashSet<>(); svcs.put(ip, s); } s.add("netbios"); } }
        // 6) actualizar lista y alertas
        JSONObject known = loadKnown(c);
        boolean firstRun = known.length() == 0;
        long now = System.currentTimeMillis();
        for (Dev d : devs.values()) d.online = false;
        alive.add(me);
        for (String ip : alive) {
            Dev d = devs.get(ip);
            if (d == null) { d = new Dev(); d.ip = ip; d.first = now; devs.put(ip, d); }
            d.online = true; d.last = now;
            if (names.containsKey(ip)) d.name = names.get(ip);
            if (details.containsKey(ip)) d.detail = details.get(ip);
            if (svcs.containsKey(ip)) d.svcs.addAll(svcs.get(ip));
            d.kind = kind(d, ip.equals(gw), ip.equals(me));
            if (ip.equals(me)) d.name = "Esta TV";
            if (ip.equals(gw) && d.name.isEmpty()) d.name = "Router";
            String key = d.name.isEmpty() || ip.equals(me) ? "ip:" + ip : "n:" + d.name;
            if (!known.has(key)) {
                try { known.put(key, Orion.obj("ip", ip, "primera", now, "nombre", d.name)); } catch (Exception ignored) { }
                if (!firstRun && !ip.equals(me)) { d.isNew = true; Orion.log("NUEVO en la red: " + (d.name.isEmpty() ? ip : d.name + " (" + ip + ")")); Orion.emit("lan_new", (d.name.isEmpty() ? "Equipo nuevo" : d.name) + " · " + ip); }
            }
        }
        saveKnown(c, known);
        Orion.log("escaneo listo: " + online() + " equipos en línea");
    }

    static boolean probe(String ip) {
        try { if (InetAddress.getByName(ip).isReachable(350)) return true; } catch (Exception ignored) { }
        for (int port : new int[]{80, 445, 62078, 8009}) {
            try (Socket s = new Socket()) { s.connect(new InetSocketAddress(ip, port), 220); return true; }
            catch (java.net.ConnectException ce) { return true; }   // rechazo = hay alguien
            catch (Exception ignored) { }
        }
        return false;
    }

    private static NsdServiceInfo resolve(NsdManager nsd, NsdServiceInfo si) {
        final NsdServiceInfo[] out = new NsdServiceInfo[1];
        final Object lock = new Object();
        try {
            nsd.resolveService(si, new NsdManager.ResolveListener() {
                public void onResolveFailed(NsdServiceInfo s, int e) { synchronized (lock) { lock.notifyAll(); } }
                public void onServiceResolved(NsdServiceInfo s) { synchronized (lock) { out[0] = s; lock.notifyAll(); } }
            });
            synchronized (lock) { if (out[0] == null) lock.wait(1500); }
        } catch (Exception ignored) { }
        return out[0];
    }

    private static void ssdp(Set<String> alive, Map<String, String> names, Map<String, String> details) {
        List<String[]> locs = new ArrayList<>();
        try (DatagramSocket ds = new DatagramSocket()) {
            ds.setSoTimeout(500);
            byte[] q = ("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: ssdp:all\r\n\r\n").getBytes();
            ds.send(new DatagramPacket(q, q.length, InetAddress.getByName("239.255.255.250"), 1900));
            long end = System.currentTimeMillis() + 3000;
            byte[] buf = new byte[2048];
            Set<String> seen = new HashSet<>();
            while (System.currentTimeMillis() < end) {
                DatagramPacket p = new DatagramPacket(buf, buf.length);
                try { ds.receive(p); } catch (SocketTimeoutException te) { continue; }
                String ip = p.getAddress().getHostAddress();
                alive.add(ip);
                String r = new String(p.getData(), 0, p.getLength());
                String server = header(r, "SERVER"), loc = header(r, "LOCATION");
                if (server != null && !details.containsKey(ip)) details.put(ip, server.length() > 60 ? server.substring(0, 60) : server);
                if (loc != null && seen.add(ip)) locs.add(new String[]{ip, loc});
            }
        } catch (Exception ignored) { }
        int n = 0;
        for (String[] l : locs) {
            if (n++ > 8 || names.containsKey(l[0])) continue;
            try {
                HttpURLConnection h = (HttpURLConnection) new URL(l[1]).openConnection();
                h.setConnectTimeout(700); h.setReadTimeout(900);
                String xml = Orion.read(h.getInputStream());
                Matcher m = Pattern.compile("<friendlyName>([^<]{1,60})</friendlyName>").matcher(xml);
                if (m.find()) names.put(l[0], clean(m.group(1)));
                Matcher md = Pattern.compile("<modelName>([^<]{1,60})</modelName>").matcher(xml);
                if (md.find()) details.put(l[0], md.group(1));
            } catch (Exception ignored) { }
        }
    }
    static String header(String r, String h) {
        for (String l : r.split("\r\n")) { int i = l.indexOf(':'); if (i > 0 && l.substring(0, i).trim().equalsIgnoreCase(h)) return l.substring(i + 1).trim(); }
        return null;
    }

    /** consulta de estado NetBIOS (UDP 137): devuelve el nombre del equipo Windows */
    static String netbios(String ip) {
        try (DatagramSocket ds = new DatagramSocket()) {
            ds.setSoTimeout(400);
            byte[] q = new byte[50];
            q[0] = 0x4f; q[1] = 0x52; q[5] = 1;
            q[12] = 0x20; q[13] = 'C'; q[14] = 'K';
            for (int i = 15; i < 45; i++) q[i] = 'A';
            q[45] = 0; q[46] = 0; q[47] = 0x21; q[48] = 0; q[49] = 1;
            ds.send(new DatagramPacket(q, q.length, InetAddress.getByName(ip), 137));
            byte[] b = new byte[1024];
            DatagramPacket p = new DatagramPacket(b, b.length);
            ds.receive(p);
            int off = 56;
            int count = b[off] & 0xff;
            off++;
            for (int i = 0; i < count && off + 18 <= p.getLength(); i++, off += 18) {
                String nm = new String(b, off, 15, "US-ASCII").trim();
                int suffix = b[off + 15] & 0xff, flags = b[off + 16] & 0xff;
                if (suffix == 0 && (flags & 0x80) == 0 && !nm.isEmpty()) return nm;
            }
        } catch (Exception ignored) { }
        return null;
    }

    static String clean(String s) { return s.replace("\\032", " ").replaceAll("\\s+", " ").trim(); }

    static String kind(Dev d, boolean gw, boolean me) {
        String n = d.name.toLowerCase();
        if (me) return "tv";
        if (gw) return "router";
        if (d.svcs.contains("googlecast") || d.svcs.contains("androidtvremote2")) return "cast";
        if (d.svcs.contains("airplay") || d.svcs.contains("companion-link") || d.svcs.contains("raop") || n.contains("iphone") || n.contains("ipad") || n.contains("macbook")) return "apple";
        if (d.svcs.contains("ipp") || d.svcs.contains("printer") || n.contains("printer") || n.contains("impresora")) return "printer";
        if (d.svcs.contains("netbios") || d.svcs.contains("smb") || d.svcs.contains("workstation")) return "pc";
        if (n.contains("galaxy") || n.contains("android") || n.contains("redmi") || n.contains("xiaomi") || n.contains("moto") || n.contains("pixel") || d.svcs.contains("adb-tls-connect")) return "phone";
        if (d.detail.toLowerCase().contains("router") || d.detail.toLowerCase().contains("igd")) return "router";
        return "otro";
    }
    static String icon(String kind) {
        switch (kind) {
            case "tv": return "tv"; case "router": return "router"; case "cast": return "cast"; case "apple": case "phone": return "smartphone";
            case "printer": return "printer"; case "pc": return "laptop"; default: return "radio";
        }
    }
    static String kindName(String kind) {
        switch (kind) {
            case "tv": return "Televisor"; case "router": return "Router"; case "cast": return "Chromecast / TV"; case "apple": return "Apple";
            case "phone": return "Celular"; case "printer": return "Impresora"; case "pc": return "Computadora"; default: return "Equipo";
        }
    }

    static JSONObject loadKnown(Context c) {
        try { File f = new File(c.getFilesDir(), "lan_conocidos.json"); if (f.exists()) return new JSONObject(Orion.read(new FileInputStream(f))); } catch (Exception ignored) { }
        return new JSONObject();
    }
    static void saveKnown(Context c, JSONObject o) {
        try (FileOutputStream out = new FileOutputStream(new File(c.getFilesDir(), "lan_conocidos.json"))) { out.write(o.toString().getBytes("UTF-8")); } catch (Exception ignored) { }
    }
    @SuppressWarnings("unused") static InputStream none() { return null; }
}
