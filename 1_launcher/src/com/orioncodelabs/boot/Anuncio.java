package com.orioncodelabs.boot;

import android.graphics.Bitmap;

/**
 * YouTube en la TV no deja leer sus botones, pero siempre dibuja "Saltar anuncio" igual y en el mismo lugar, con el foco puesto.
 * Mira ese pedacito de la pantalla: si esta el boton, pulsa OK. Si no esta, no toca nada (OK pausaria el video).
 */
final class Anuncio {
    private static volatile int turno; private static volatile long ultimo;
    /** 2 = boton listo, 1 = cuenta regresiva, 0 = no hay anuncio que se pueda omitir */
    static int estado(Bitmap b) {
        if (b == null) return 0; float k = b.getWidth() / 1280f; int n = 0, claro = 0, t = 0, letra = 0, g = 0, gris = 0, fuera = 0, na = 0;
        int L = 1184; while (L > 950 && blanco(p(b, L - 2, 634, k)) && blanco(p(b, L - 2, 662, k))) L -= 2; boolean largo = 1186 - L >= 70 && 1186 - L <= 230; // "Saltar" es mas corto que "Saltar anuncio": el borde izquierdo cambia
        for (int y : new int[]{629, 632, 634, 662, 664, 667}) for (int x = L + 8; x < 1186; x += 4) { n++; if (blanco(p(b, x, y, k))) claro++; }
        for (int y = 640; y < 658; y += 2) for (int x = L; x < 1186; x += 2) { t++; if (luz(p(b, x, y, k)) < 90) letra++; }
        for (int y = 634; y < 664; y += 3) for (int x = 1190; x < 1218; x += 3) if ((x - 1204) * (x - 1204) + (y - 648) * (y - 648) < 324) { int c = p(b, x, y, k), l = luz(c); g++; if (l > 60 && l < 150 && dif(c) < 18) gris++; }
        for (int x = L; x < 1190; x += 8) if (luz(p(b, x, 612, k)) > 222 && luz(p(b, x, 684, k)) > 222) fuera++;
        if (largo && claro > n * .9f && letra > t * .06f && letra < t * .5f && gris > g * .5f && fuera < 8) return 2;
        for (int y = 622; y < 674; y++) for (int x = 1178; x < 1230; x++) { int c = p(b, x, y, k), r = c >> 16 & 255, v = c >> 8 & 255, a = c & 255; if (r > 215 && v > 130 && v < 205 && a < 110) na++; }
        return na >= 12 && na < 900 ? 1 : 0;
    }
    private static int p(Bitmap b, int x, int y, float k) { return b.getPixel(Math.min(b.getWidth() - 1, Math.round(x * k)), Math.min(b.getHeight() - 1, Math.round(y * k))); }
    private static boolean blanco(int c) { return luz(c) > 215 && dif(c) < 24; }
    private static int luz(int c) { return ((c >> 16 & 255) * 77 + (c >> 8 & 255) * 150 + (c & 255) * 29) >> 8; }
    private static int dif(int c) { int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255; return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)); }
    private static boolean yt() { return Orion.fgPkg != null && Orion.fgPkg.startsWith("com.google.android.youtube.tv"); }

    /** mira y, si el boton esta, lo pulsa. Devuelve el estado que vio */
    static int probar() {
        if (!yt()) return OrionAccessService.skipAd(false) ? 2 : 0;
        int e = estado(Ojos.captura()); if (e == 2 && System.currentTimeMillis() - ultimo > 1500) { ultimo = System.currentTimeMillis(); OrionAccessService.key("ok"); Orion.log("anuncio: omitido"); } return e;
    }
    /** pedido de la persona: lo omite ya o se queda esperando el boton hasta un minuto */
    static Cerebro.R pedir() {
        if (!Lienzo.obras.isEmpty()) { Lienzo.corre(false); Cerebro.esperar(350); Orion.main.postDelayed(new Runnable() { public void run() { Lienzo.corre(true); } }, 25000); } // un dibujo encima taparia el boton
        int e = 0; for (int i = 0; i < 3 && e == 0; i++) { e = probar(); if (e == 0) Cerebro.esperar(900); }
        if (e == 2) { Cerebro.esperar(1300); if (estado(yt() ? Ojos.captura() : null) == 2) probar(); vigilar(20000); return new Cerebro.R("anuncio"); }
        if (e == 1) { vigilar(60000); return Cerebro.R.di2("anuncio_espera", "Todavía no se puede omitir. Lo salto apenas aparezca el botón."); }
        vigilar(12000); return Cerebro.R.di2("anuncio_no", "No veo ningún anuncio para omitir en este momento.");
    }
    /** sigue mirando un rato por si aparece el boton o viene un segundo anuncio */
    static void vigilar(final long ms) { final int yo = ++turno; final long fin = System.currentTimeMillis() + ms; new Thread(new Runnable() { public void run() { while (yo == turno && System.currentTimeMillis() < fin && yt()) { Cerebro.esperar(1600); if (yo == turno && probar() == 2) Cerebro.esperar(1500); } } }, "anuncio").start(); }

    private static volatile boolean corre;
    /** con "omitir anuncios" activado mira solo mientras YouTube esta reproduciendo */
    static void automatico() {
        if (corre || !Orion.flag("autoskip", false) || !yt()) return; corre = true;
        new Thread(new Runnable() { public void run() { try { while (Orion.flag("autoskip", false) && yt() && OrionAccessService.self != null) { if (Media.playing || Media.current == null) probar(); Cerebro.esperar(2600); } } finally { corre = false; } } }, "anuncio-auto").start();
    }
}
