package com.orioncodelabs.instalador;

import android.app.Activity;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/** el gesto de volver en Android 13 o mas nuevo; aparte para que los viejos no carguen clases que no tienen */
final class Atras { static void pone(Activity a, final Runnable r) { a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, new OnBackInvokedCallback() { public void onBackInvoked() { r.run(); } }); } }
