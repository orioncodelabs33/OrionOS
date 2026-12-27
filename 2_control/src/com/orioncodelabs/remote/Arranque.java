package com.orioncodelabs.remote;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Al prender el celular o actualizar la app, deja a Orion listo si estaba encendido. */
public class Arranque extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) { if (!Mano.algo(Mano.cfg(c)) || !Mano.mic(c)) return; if (Build.VERSION.SDK_INT >= 30 || !Mano.manda(c, null)) Mano.avisaReactivar(c); }
}
