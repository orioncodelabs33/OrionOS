package com.orioncodelabs.boot;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Restablece el PIN y el modo invitado. Solo lo puede enviar ADB (protegido con el permiso DUMP). */
public class ResetReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        Orion.init(c);
        Orion.setPin(null);
        Orion.prefs.edit().putBoolean("invitado", false).apply();
        Orion.log("PIN y modo invitado restablecidos por ADB");
        Orion.emit("modes", "reset");
        setResultCode(1);
    }
}
