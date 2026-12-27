package com.orioncodelabs.boot;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.net.TrafficStats;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Telemetria de red. Todo se llama desde hilos de fondo. */
final class Net {
    static volatile String ip = "", gateway = "";
    static volatile int prefix = 24;

    static JSONObject wifi(Context c) {
        JSONObject o = new JSONObject();
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            NetworkCapabilities nc = n == null ? null : cm.getNetworkCapabilities(n);
            LinkProperties lp = n == null ? null : cm.getLinkProperties(n);
            o.put("conectado", n != null);
            if (nc != null) {
                o.put("tipo", nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ? "Ethernet" : nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ? "Wi-Fi" : "Otra");
                o.put("internet", nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED));
                o.put("bajada_kbps", nc.getLinkDownstreamBandwidthKbps());
            }
            if (lp != null) {
                for (LinkAddress la : lp.getLinkAddresses()) if (la.getAddress() instanceof Inet4Address) { ip = la.getAddress().getHostAddress(); prefix = la.getPrefixLength(); }
                for (RouteInfo ri : lp.getRoutes()) if (ri.isDefaultRoute() && ri.getGateway() instanceof Inet4Address) gateway = ri.getGateway().getHostAddress();
                JSONArray dns = new JSONArray();
                for (InetAddress d : lp.getDnsServers()) dns.put(d.getHostAddress());
                o.put("dns", dns);
                o.put("dns_privado", Comp.V >= 28 && lp.isPrivateDnsActive());
                o.put("dns_nombre", Comp.V < 28 || lp.getPrivateDnsServerName() == null ? "" : lp.getPrivateDnsServerName());
                o.put("interfaz", lp.getInterfaceName());
            }
            o.put("ip", ip); o.put("prefijo", prefix); o.put("gateway", gateway);
            WifiManager wm = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            WifiInfo wi = wm.getConnectionInfo();
            if (wi != null && wi.getNetworkId() != -1 || (wi != null && wi.getRssi() > -127)) {
                String ssid = wi.getSSID();
                if (ssid != null) ssid = ssid.replace("\"", "");
                if (ssid == null || ssid.contains("unknown ssid") || ssid.isEmpty()) ssid = "";
                o.put("ssid", ssid);
                String bssid = wi.getBSSID();
                o.put("bssid", bssid == null || bssid.startsWith("02:00:00") ? "" : bssid);
                int rssi = wi.getRssi();
                o.put("rssi", rssi);
                o.put("calidad", Math.max(0, Math.min(100, 2 * (rssi + 100))));
                o.put("nivel", Build.VERSION.SDK_INT >= 30 ? wm.calculateSignalLevel(rssi) : WifiManager.calculateSignalLevel(rssi, 5));
                o.put("nivel_max", Build.VERSION.SDK_INT >= 30 ? wm.getMaxSignalLevel() : 4);
                o.put("enlace", wi.getLinkSpeed());
                o.put("tx", Build.VERSION.SDK_INT >= 29 ? wi.getTxLinkSpeedMbps() : wi.getLinkSpeed());
                o.put("rx", Build.VERSION.SDK_INT >= 29 ? wi.getRxLinkSpeedMbps() : wi.getLinkSpeed());
                int f = wi.getFrequency();
                o.put("frecuencia", f);
                o.put("banda", f >= 5925 ? "6 GHz" : f >= 4900 ? "5 GHz" : f > 0 ? "2,4 GHz" : "");
                o.put("canal", channel(f));
                if (Build.VERSION.SDK_INT >= 30) {
                    int s = wi.getWifiStandard();
                    o.put("estandar", s == 4 ? "Wi-Fi 4" : s == 5 ? "Wi-Fi 5" : s == 6 ? "Wi-Fi 6" : s == 7 ? "Wi-Fi 6E" : s == 8 ? "Wi-Fi 7" : "802.11");
                }
            }
            try {
                List<ScanResult> sr = wm.getScanResults();
                int b24 = 0, b5 = 0, same = 0;
                int myCh = o.optInt("canal");
                for (ScanResult s : sr) { if (s.frequency < 4900) b24++; else b5++; if (channel(s.frequency) == myCh) same++; }
                o.put("cercanas", sr.size()); o.put("cercanas_24", b24); o.put("cercanas_5", b5); o.put("mismo_canal", Math.max(0, same - 1));
            } catch (SecurityException ignored) { o.put("cercanas", -1); }
        } catch (Exception e) { Orion.log("wifi: " + e.getMessage()); }
        return o;
    }

    static int channel(int f) {
        if (f == 2484) return 14;
        if (f >= 2412 && f <= 2472) return (f - 2407) / 5;
        if (f >= 5000 && f <= 5900) return (f - 5000) / 5;
        if (f >= 5955) return (f - 5950) / 5;
        return 0;
    }

    static long[] traffic() { return new long[]{TrafficStats.getTotalRxBytes(), TrafficStats.getTotalTxBytes()}; }

    /** ping real con el binario del sistema; si no se puede, mide un connect TCP */
    static float ping(String host) {
        if (host == null || host.isEmpty()) return -1;
        Process p = null;
        try {
            p = Runtime.getRuntime().exec(new String[]{"/system/bin/ping", "-c", "1", "-W", "1", host});
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String l;
            while ((l = br.readLine()) != null) {
                int i = l.indexOf("time=");
                if (i >= 0) { String v = l.substring(i + 5).split(" ")[0]; return Float.parseFloat(v); }
            }
        } catch (Exception ignored) {
        } finally { if (p != null) p.destroy(); }
        long t = System.nanoTime();
        try (Socket s = new Socket()) { s.connect(new InetSocketAddress(host, 53), 800); return (System.nanoTime() - t) / 1e6f; }
        catch (java.net.ConnectException ce) { return (System.nanoTime() - t) / 1e6f; }
        catch (Exception e) { return -1; }
    }

    static boolean port(String host, int port, int timeout) {
        try (Socket s = new Socket()) { s.connect(new InetSocketAddress(host, port), timeout); return true; } catch (Exception e) { return false; }
    }

    static final Map<String, Object> cache = new HashMap<>();
}
