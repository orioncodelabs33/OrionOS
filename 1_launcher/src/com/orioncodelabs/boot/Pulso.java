package com.orioncodelabs.boot;

import android.view.Choreographer;
import android.view.View;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Un solo reloj para todo lo que se mueve en el inicio, atado al refresco de la pantalla: cada dos refrescos sale un cuadro (30 por segundo, parejos).
 * Las esferas se dibujan un refresco antes que el resto, asi todo llega junto y la pantalla se arma una sola vez.
 */
final class Pulso implements Choreographer.FrameCallback {
    private static final CopyOnWriteArrayList<View> vs = new CopyOnWriteArrayList<>(); private static final Pulso yo = new Pulso(); private static boolean corre; static volatile boolean pausa; private int v;
    @Override public void doFrame(long ns) {
        if (vs.isEmpty() || pausa) { corre = false; return; } boolean par = (++v & 1) == 0;
        for (View x : vs) if (x instanceof Orbe) { if (!par) ((Orbe) x).tic(); } else if (par) x.invalidate();
        Choreographer.getInstance().postFrameCallback(this);
    }
    /** mientras se ve la animacion de entrada nada mas se mueve */
    static void pausa(boolean si) { pausa = si; if (!si) { arranca(); for (View x : vs) if (x instanceof Orbe) ((Orbe) x).tic(); } }
    static void poner(View x) { if (!vs.contains(x)) vs.add(x); arranca(); }
    private static void arranca() { if (!corre && !pausa && !vs.isEmpty()) { corre = true; Choreographer.getInstance().postFrameCallback(yo); } }
    static void sacar(View x) { vs.remove(x); }
}
