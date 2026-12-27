package com.orioncodelabs.instalador;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Para teles sin depuracion: el celular le ofrece OrionOS por el Wi-Fi de la casa. Entrega ese unico archivo y solo mientras la pantalla esta abierta. */
final class Reparto {
    interface Oyente { void va(String que, int pct); }
    static final String ARCHIVO = "apk/orion.apk", TIPO = "application/vnd.android.package-archive"; private final AssetManager am; private final Oyente o; private final ExecutorService ex = Executors.newCachedThreadPool(); private ServerSocket ss; private volatile boolean abierto;
    Reparto(AssetManager am, Oyente o) { this.am = am; this.o = o; }

    synchronized int abre() {
        if (ss != null) return ss.getLocalPort(); for (int p : new int[]{8080, 8000, 8888, 9000, 8181}) try { ServerSocket s = new ServerSocket(); s.setReuseAddress(true); s.bind(new InetSocketAddress(p), 8); ss = s; break; } catch (IOException e) { }
        if (ss == null) return 0; abierto = true; final ServerSocket s = ss; ex.execute(new Runnable() { public void run() { while (abierto) try { final Socket k = s.accept(); ex.execute(new Runnable() { public void run() { atiende(k); } }); } catch (IOException e) { return; } } }); return s.getLocalPort();
    }
    synchronized void cierra() { abierto = false; if (ss != null) try { ss.close(); } catch (IOException e) { } ss = null; }

    private void atiende(Socket k) {
        try {
            k.setSoTimeout(15000); BufferedReader in = new BufferedReader(new InputStreamReader(k.getInputStream(), "US-ASCII"), 2048); OutputStream sale = k.getOutputStream(); String l = in.readLine(), x; long de = 0; boolean parte = false; int n = 0; if (l == null) return;
            while ((x = in.readLine()) != null && !x.isEmpty() && n++ < 60) { String b = x.toLowerCase(Locale.ROOT); if (b.startsWith("range:") && b.contains("bytes=")) try { String q = b.substring(b.indexOf("bytes=") + 6).trim(); int g = q.indexOf('-'); if (g > 0) { de = Long.parseLong(q.substring(0, g)); parte = true; } } catch (NumberFormatException e) { } }
            String[] q = l.split(" "); boolean cab = q[0].equals("HEAD"); if (q.length < 2 || !cab && !q[0].equals("GET") || q[1].startsWith("/favicon")) { sale.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".getBytes("US-ASCII")); return; }
            AssetFileDescriptor a = am.openFd(ARCHIVO); long t = a.getLength(); if (de < 0 || de >= t) { de = 0; parte = false; }
            sale.write(((parte ? "HTTP/1.1 206 Partial Content\r\nContent-Range: bytes " + de + "-" + (t - 1) + "/" + t + "\r\n" : "HTTP/1.1 200 OK\r\n") + "Content-Type: " + TIPO + "\r\nContent-Disposition: attachment; filename=\"OrionOS.apk\"\r\nAccept-Ranges: bytes\r\nContent-Length: " + (t - de) + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n").getBytes("US-ASCII"));
            if (cab) { a.close(); return; } InputStream e = a.createInputStream(); long s = de; while (s > 0) { long y = e.skip(s); if (y <= 0) break; s -= y; } byte[] b = new byte[65536]; long h = de; int c, u = -1; try { while (abierto && (c = e.read(b)) > 0) { sale.write(b, 0, c); h += c; int g = (int) (h * 100 / t); if (g != u) { u = g; o.va("baja", g); } } } finally { e.close(); } if (h >= t) o.va("listo", 100);
        } catch (IOException e) { if (abierto) o.va("corte", 0); } finally { try { k.close(); } catch (IOException e) { } }
    }
}
