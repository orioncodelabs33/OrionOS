package com.orioncodelabs.remote;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** El boton de Orion en los ajustes rapidos. */
public class Azulejo extends TileService {
    @Override public void onTileAdded() { Mano.sp(this).edit().putBoolean("azulejo", true).apply(); }
    @Override public void onTileRemoved() { Mano.sp(this).edit().putBoolean("azulejo", false).apply(); }
    @Override public void onStartListening() { Tile t = getQsTile(); if (t == null) return; t.setState(Tile.STATE_ACTIVE); t.setLabel("Orión"); if (Build.VERSION.SDK_INT >= 29) t.setSubtitle("Hablarle a la TV"); t.updateTile(); }
    @SuppressLint("StartActivityAndCollapseDeprecated") @Override public void onClick() {
        Intent i = new Intent(this, Toque.class).setAction(Mano.HABLAR).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(PendingIntent.getActivity(this, 7, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)); else startActivityAndCollapse(i);
    }
}
