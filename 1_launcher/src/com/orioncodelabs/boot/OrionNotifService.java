package com.orioncodelabs.boot;

import android.service.notification.NotificationListenerService;

/** Solo existe para que el sistema le de a OrionOS acceso a las sesiones multimedia (Reproduciendo ahora). No lee notificaciones. */
public class OrionNotifService extends NotificationListenerService {
    @Override public void onListenerConnected() { Orion.init(this); Media.start(this); }
}
