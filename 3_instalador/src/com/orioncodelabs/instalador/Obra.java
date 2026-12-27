package com.orioncodelabs.instalador;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

/** Mantiene la instalacion viva si la persona cambia de aplicacion o se apaga la pantalla. */
public class Obra extends Service {
    private static volatile Obra viva; private static volatile String texto = "Preparando la tele"; private static volatile int pct; private static volatile boolean basta;
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public int onStartCommand(Intent i, int f, int id) {
        viva = this; Notification n = aviso(this); if (Build.VERSION.SDK_INT >= 29) startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE); else startForeground(7, n); if (basta) cierra(); return START_NOT_STICKY;
    }
    private void cierra() { if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE); stopSelf(); viva = null; }
    private static Notification aviso(Context c) {
        NotificationManager m = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE); m.createNotificationChannel(new NotificationChannel("obra", "Instalación en la tele", NotificationManager.IMPORTANCE_LOW)); PendingIntent p = PendingIntent.getActivity(c, 0, new Intent(c, Principal.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(c, "obra").setSmallIcon(R.drawable.aviso).setContentTitle("OrionOS").setContentText(texto).setOngoing(true).setOnlyAlertOnce(true).setProgress(100, pct, pct <= 0).setContentIntent(p).setColor(0xFF78A6FF).build();
    }
    static void dice(Context c, String t, int p) { if (t.equals(texto) && Math.abs(p - pct) < 3) return; texto = t; pct = p; if (viva != null) try { ((NotificationManager) c.getSystemService(NOTIFICATION_SERVICE)).notify(7, aviso(c)); } catch (Exception e) {} }
    static void empieza() { basta = false; texto = "Preparando la tele"; pct = 0; }
    static void para(Context c) { basta = true; final Obra o = viva; if (o != null) new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() { public void run() { o.cierra(); } }); }
}
