package com.orioncodelabs.boot;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Al encender, si el servicio de OrionOS no esta activo: trae el launcher al frente (el launcher reproduce la intro una vez por arranque). */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        if (OrionAccessService.self != null || LauncherActivity.viva != null) return; // ya esta en marcha: no interrumpir lo que se este mirando
        Intent home = new Intent(context, LauncherActivity.class);
        home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        try { context.startActivity(home); } catch (Exception ignored) { }
    }
}
