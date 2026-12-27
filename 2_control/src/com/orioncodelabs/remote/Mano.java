package com.orioncodelabs.remote;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.RemoteViews;

import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Orion a mano: vive fuera de la app para hablarle sin salir de un juego. Una esfera flotante, una barra en notificaciones o las teclas de
 * volumen (subir y bajar rapido) abren el microfono; una pastilla muestra que esta escuchando y la orden sale sola hacia la TV.
 * El microfono se usa unicamente mientras la pastilla dice que escucha.
 */
public final class Mano extends Service implements Oido.Salida {
    static final String HABLAR = "com.orioncodelabs.remote.HABLAR"; private static final int ID = 33, ID_AVISO = 34; private static final String CANAL = "orion", CANAL_Q = "orion_q";
    static volatile Mano yo; static volatile boolean lista; private static volatile boolean enApp;
    private final Handler ui = new Handler(Looper.getMainLooper()); private JSONObject cfg = new JSONObject(); private WindowManager wm; private Oido oido; private ExecutorService red; private volatile Enlace en; private volatile String fallaRed; private int[] col = {0xFF78A6FF, 0xFFCFDEFF, 0xFF07132C, 0xFF050813}; private float[][] tintes; private float dp;

    // ---------------- desde afuera ----------------
    static SharedPreferences sp(Context c) { return Enlace.sp(c); }
    static JSONObject cfg(Context c) { try { return new JSONObject(sp(c).getString("mano_cfg", "{}")); } catch (Exception e) { return new JSONObject(); } }
    static boolean algo(JSONObject c) { return c.optBoolean("flota") || c.optBoolean("barra") || c.optBoolean("teclas"); }
    static boolean mic(Context c) { return c.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED; }
    static boolean corre() { return yo != null; }
    /** al cerrarse el servicio pueden quedar pedidos en el aire: se descartan en vez de romper la app */
    private void aparte(Runnable r) { try { red.execute(r); } catch (java.util.concurrent.RejectedExecutionException ignored) { } }
    /** la app guardo una configuracion nueva */
    static void poner(Context c, String j) { sp(c).edit().putString("mano_cfg", j).apply(); final Mano m = yo; if (m != null) m.ui.post(new Runnable() { public void run() { m.aplica(); } }); else if (algo(cfg(c)) && mic(c)) manda(c, null); }
    static boolean manda(Context c, String accion) { try { Intent i = new Intent(c, Mano.class); if (accion != null) i.setAction(accion); c.startForegroundService(i); return true; } catch (Exception e) { android.util.Log.w("Orion", "mano: " + e); return false; } }
    /** con la app en pantalla la esfera flotante se guarda: ahi esta la del menu */
    static void enApp(boolean v) { enApp = v; final Mano m = yo; if (m != null) m.ui.post(new Runnable() { public void run() { m.muestraBola(); } }); }

    // ---------------- vida del servicio ----------------
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public void onCreate() {
        super.onCreate(); Falla.cuida(this); yo = this; dp = getResources().getDisplayMetrics().density; wm = (WindowManager) getSystemService(WINDOW_SERVICE); red = Executors.newSingleThreadExecutor(); NotificationManager nm = getSystemService(NotificationManager.class); canales(nm); oido = new Oido(this, MainActivity.ia(this), ui, this);
        IntentFilter f = new IntentFilter(); f.addAction(Intent.ACTION_SCREEN_OFF); f.addAction(Intent.ACTION_SCREEN_ON); f.addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED); f.addAction("android.media.VOLUME_CHANGED_ACTION"); if (Build.VERSION.SDK_INT >= 33) registerReceiver(oyeSistema, f, Context.RECEIVER_EXPORTED); else registerReceiver(oyeSistema, f);
    }
    static void canales(NotificationManager nm) { NotificationChannel a = new NotificationChannel(CANAL, "Barra de Orión", NotificationManager.IMPORTANCE_LOW), b = new NotificationChannel(CANAL_Q, "Orión en segundo plano", NotificationManager.IMPORTANCE_MIN); a.setShowBadge(false); b.setShowBadge(false); a.setDescription("Los controles fijos para hablarle a Orión"); b.setDescription("Aviso de que Orión a mano está encendido"); nm.createNotificationChannel(a); nm.createNotificationChannel(b); }
    @Override public int onStartCommand(Intent i, int fl, int id) {
        cfg = cfg(this); colores(); if (!lista) try { if (!mic(this)) throw new SecurityException("sin microfono"); Notification n = noti(); if (Build.VERSION.SDK_INT >= 30) startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE); else startForeground(ID, n); lista = true; }
        catch (Exception e) { android.util.Log.w("Orion", "primer plano: " + e); avisaReactivar(this); try { if (Build.VERSION.SDK_INT >= 34) startForeground(ID, noti(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE); else if (Build.VERSION.SDK_INT >= 29) startForeground(ID, noti(), ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE); else startForeground(ID, noti()); } catch (Exception ignored) { } stopForeground(true); stopSelf(); return START_NOT_STICKY; }
        getSystemService(NotificationManager.class).cancel(ID_AVISO); String a = i == null || i.getAction() == null ? "" : i.getAction(); aplica(); if (a.equals(HABLAR)) escucha(); else if (a.equals("barra_fuera")) apaga("barra"); else if (a.startsWith("k:")) tecla(a.substring(2)); return START_STICKY;
    }
    /** despues de reiniciar el celular, Android pide un toque para volver a darle el microfono a una app */
    static void avisaReactivar(Context c) { try { NotificationManager nm = c.getSystemService(NotificationManager.class); canales(nm); Intent t = new Intent(c, Toque.class).setAction("volver").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); nm.notify(ID_AVISO, new Notification.Builder(c, CANAL).setSmallIcon(R.drawable.n_orion).setContentTitle("Orión está dormido").setContentText("Tocá para volver a tenerlo a mano").setAutoCancel(true).setContentIntent(PendingIntent.getActivity(c, 9, t, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).build()); } catch (Exception ignored) { } }
    @Override public void onDestroy() { yo = null; lista = false; ui.removeCallbacksAndMessages(null); try { unregisterReceiver(oyeSistema); } catch (Exception ignored) { } if (oido != null) oido.fin(); suelta(); sacaBola(); sacaCruz(); if (isla != null) { quita(isla); isla = null; } final Enlace e = en; en = null; aparte(new Runnable() { public void run() { if (e != null) e.cierra(); } }); red.shutdown(); super.onDestroy(); }
    @Override public void onConfigurationChanged(Configuration c) { super.onConfigurationChanged(c); ui.postDelayed(new Runnable() { public void run() { if (bola != null) { acomoda(false); } } }, 120); }

    private void colores() {
        String[] k = {"acento", "claro", "tinta", "fondo"}; for (int i = 0; i < 4; i++) try { col[i] = Color.parseColor(cfg.optString(k[i], "")); } catch (Exception ignored) { }
        try { JSONArray a = cfg.getJSONArray("tintes"); float[][] t = new float[4][3]; for (int i = 0; i < 4; i++) for (int j = 0; j < 3; j++) t[i][j] = (float) a.getJSONArray(i).getDouble(j); tintes = t; } catch (Exception ignored) { }
    }
    private void viste(Esfera e) { if (tintes != null) e.tintes(tintes); e.forma(cfg.optString("forma", "orion")); }
    private void aplica() { cfg = cfg(this); colores(); if (!algo(cfg) && isla == null) { lista = false; stopForeground(true); stopSelf(); return; } try { getSystemService(NotificationManager.class).notify(ID, noti()); } catch (Exception ignored) { } muestraBola(); vigilaVol(); }
    private void apaga(String k) { try { cfg = cfg(this); cfg.put(k, false); sp(this).edit().putString("mano_cfg", cfg.toString()).apply(); MainActivity.avisa("window.orionManoApago && orionManoApago('" + k + "')"); } catch (Exception ignored) { } aplica(); }

    // ---------------- barra de notificaciones ----------------
    private PendingIntent pi(String a, int n) { return PendingIntent.getForegroundService(this, n, new Intent(this, Mano.class).setAction(a), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT); }
    private Bitmap boton(int icono, int fondo, int tinta, int lado, float aire) { int n = Math.round(lado * dp); Bitmap b = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b); Paint p = new Paint(1); if (fondo != 0) { p.setColor(fondo); c.drawCircle(n / 2f, n / 2f, n / 2f, p); } Drawable d = getDrawable(icono); int m = Math.round(n * aire); d.setBounds(m, m, n - m, n - m); d.setTint(tinta); d.draw(c); return b; }
    private Notification noti() {
        boolean barra = cfg.optBoolean("barra"); PendingIntent abre = PendingIntent.getActivity(this, 1, new Intent(this, MainActivity.class).putExtra("ir", "orion").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b = new Notification.Builder(this, barra ? CANAL : CANAL_Q).setSmallIcon(R.drawable.n_orion).setColor(col[0]).setOngoing(true).setShowWhen(false).setContentIntent(abre).setContentTitle("Orión a mano").setCategory(Notification.CATEGORY_SERVICE).setVisibility(Notification.VISIBILITY_PUBLIC); if (Build.VERSION.SDK_INT >= 31) b.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        if (!barra) return b.setContentText(cfg.optBoolean("teclas") ? "Volumen arriba y abajo, rápido, para hablarle" : "Tocá la esfera para hablarle").build();
        RemoteViews ch = new RemoteViews(getPackageName(), R.layout.barra), gr = new RemoteViews(getPackageName(), R.layout.barra_grande); Bitmap mic = boton(R.drawable.n_mic, col[0], col[2], 46, .24f), or = null; try { or = BitmapFactory.decodeStream(getAssets().open("web/img/f_" + cfg.optString("forma", "orion") + ".webp")); } catch (Exception ignored) { }
        for (RemoteViews r : new RemoteViews[]{ch, gr}) { r.setImageViewBitmap(R.id.mic, mic); r.setOnClickPendingIntent(R.id.mic, pi(HABLAR, 2)); if (or != null) r.setImageViewBitmap(R.id.orbe, or); r.setTextColor(R.id.sub, Isla.mez(col[1], 0xFF8C96B4, .35f)); }
        int[] id = {R.id.k1, R.id.k2, R.id.k3, R.id.k4, R.id.k5, R.id.k6}, ic = {R.drawable.n_atras, R.drawable.n_inicio, R.drawable.n_pausa, R.drawable.n_mudo, R.drawable.n_menos, R.drawable.n_mas}; String[] k = {"back", "home", "playpause", "v0", "v-1", "v1"}; for (int i = 0; i < 6; i++) { gr.setImageViewBitmap(id[i], boton(ic[i], 0x1FFFFFFF, 0xFFF2F5FF, 40, .27f)); gr.setOnClickPendingIntent(id[i], pi("k:" + k[i], 20 + i)); } gr.setOnClickPendingIntent(R.id.fuera, pi("barra_fuera", 3));
        Notification n = b.setCustomContentView(ch).setCustomBigContentView(gr).build(); n.flags |= Notification.FLAG_NO_CLEAR; return n;
    }
    private void tecla(final String k) {
        vibra(false); aparte(new Runnable() { public void run() {
            try { conecta(); JSONObject m = k.startsWith("v") ? Enlace.o("t", "volume", "dir", Integer.parseInt(k.substring(1))) : Enlace.o("t", "key", "k", k); en.pide(m, 5000); cierraLuego(); } catch (final Exception e) { ui.post(new Runnable() { public void run() { if (isla == null) { muestraIsla(); if (isla != null) error(e.getMessage()); } } }); }
        } });
    }

    // ---------------- esfera flotante ----------------
    private FrameLayout bola; private volatile Esfera orbe; private WindowManager.LayoutParams bp; private View cruz; private boolean arrastra, enCruz; private ValueAnimatorPos mueve;
    private Point pantalla() { Point p = new Point(); wm.getDefaultDisplay().getRealSize(p); return p; }
    private int lado() { return Math.round(Math.max(40, Math.min(90, cfg.optInt("tam", 58))) * 1.28f * dp); }
    private void muestraBola() {
        boolean va = cfg.optBoolean("flota") && !enApp && Settings.canDrawOverlays(this); if (!va) { if (bola != null) { final View b = bola; bola = null; orbe = null; ui.removeCallbacks(duerme); b.animate().scaleX(.2f).scaleY(.2f).alpha(0).setDuration(200).withEndAction(new Runnable() { public void run() { quita(b); } }).start(); } return; }
        if (bola != null) { viste(orbe); bola.setBackground(new Bolita(col)); int l = lado(); if (bp.width != l) { bp.width = bp.height = l; acomoda(false); } despierta(); return; } armaBola();
    }
    @SuppressLint("ClickableViewAccessibility") private void armaBola() {
        final int l = lado(); bola = new FrameLayout(this); bola.setBackground(new Bolita(col)); bola.setContentDescription("Hablarle a Orión"); orbe = new Esfera(this, 1250, 2.9f, 1.02f); viste(orbe); bola.addView(orbe, new FrameLayout.LayoutParams(-1, -1));
        bp = new WindowManager.LayoutParams(l, l, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, PixelFormat.TRANSLUCENT); bp.gravity = Gravity.TOP | Gravity.LEFT; if (Build.VERSION.SDK_INT >= 28) bp.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30 ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; bp.setTitle("Orión"); acomoda(true);
        bola.setOnTouchListener(new View.OnTouchListener() {
            float x0, y0; int px, py; long t0; final int um = ViewConfiguration.get(Mano.this).getScaledTouchSlop();
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN: x0 = e.getRawX(); y0 = e.getRawY(); px = bp.x; py = bp.y; t0 = SystemClock.uptimeMillis(); arrastra = false; if (mueve != null) mueve.cancel(); despierta(); ui.removeCallbacks(duerme); v.animate().scaleX(.88f).scaleY(.88f).setDuration(110).start(); return true;
                    case MotionEvent.ACTION_MOVE: { float dx = e.getRawX() - x0, dy = e.getRawY() - y0; if (!arrastra && Math.hypot(dx, dy) < um * 1.3) return true; if (!arrastra) { arrastra = true; v.animate().scaleX(1.12f).scaleY(1.12f).setDuration(180).start(); ponCruz(); } bp.x = px + Math.round(dx); bp.y = py + Math.round(dy); iman(); pon(bola, bp); return true; }
                    case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL: v.animate().scaleX(1).scaleY(1).setDuration(480).setInterpolator(Isla.resorte(.55f, 12f)).start(); if (arrastra) { sacaCruz(); if (enCruz) { enCruz = false; vibra(true); apaga("flota"); } else pega(); } else if (e.getActionMasked() == MotionEvent.ACTION_UP) escucha(); luego(); return true;
                } return false;
            }
        });
        bola.setScaleX(.2f); bola.setScaleY(.2f); bola.setAlpha(0); try { wm.addView(bola, bp); } catch (Exception e) { bola = null; orbe = null; return; } bola.animate().scaleX(1).scaleY(1).alpha(1).setDuration(620).setInterpolator(Isla.resorte(.60f, 11f)).start(); luego();
    }
    /** la vuelve a su borde: recuerda el lado y la altura aunque gires la pantalla */
    private void acomoda(boolean primera) { Point p = pantalla(); int l = bp.width; boolean der = sp(this).getBoolean("mano_der", true); float f = sp(this).getFloat("mano_alt", .38f); bp.x = der ? p.x - l + Math.round(l * .05f) : -Math.round(l * .05f); bp.y = Math.max(Math.round(24 * dp), Math.min(p.y - l - Math.round(24 * dp), Math.round(f * p.y))); if (!primera && bola != null) pon(bola, bp); }
    private void pega() { Point p = pantalla(); boolean der = bp.x + bp.width / 2 > p.x / 2; sp(this).edit().putBoolean("mano_der", der).putFloat("mano_alt", Math.max(0, Math.min(1, bp.y / (float) p.y))).apply(); final int x0 = bp.x, y0 = bp.y; acomodaMide(der, p); mueve = new ValueAnimatorPos(x0, y0, bp.x, bp.y); bp.x = x0; bp.y = y0; mueve.start(); }
    private void acomodaMide(boolean der, Point p) { bp.x = der ? p.x - bp.width + Math.round(bp.width * .05f) : -Math.round(bp.width * .05f); bp.y = Math.max(Math.round(24 * dp), Math.min(p.y - bp.width - Math.round(24 * dp), bp.y)); }
    private final class ValueAnimatorPos { final android.animation.ValueAnimator a = android.animation.ValueAnimator.ofFloat(0, 1); ValueAnimatorPos(final int x0, final int y0, final int x1, final int y1) { a.setDuration(560); a.setInterpolator(Isla.resorte(.70f, 10f)); a.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() { public void onAnimationUpdate(android.animation.ValueAnimator v) { float k = (Float) v.getAnimatedValue(); if (bola == null) return; bp.x = Math.round(x0 + (x1 - x0) * k); bp.y = Math.round(y0 + (y1 - y0) * k); pon(bola, bp); } }); } void start() { a.start(); } void cancel() { a.cancel(); } }
    private void despierta() { if (bola == null) return; bola.animate().alpha(1).translationX(0).setDuration(160).start(); orbe.quieta(false); orbe.fps(isla != null || arrastra ? 45 : 30); }
    private final Runnable duerme = new Runnable() { public void run() { if (bola == null || isla != null || arrastra) return; bola.animate().alpha(Math.max(.2f, Math.min(1, cfg.optInt("alfa", 62) / 100f))).setDuration(700).start(); PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE); orbe.fps(20); orbe.quieta(cfg.optBoolean("quieta") || pm.isPowerSaveMode() || !pm.isInteractive()); } };
    private void luego() { ui.removeCallbacks(duerme); ui.postDelayed(duerme, 2600); }
    private void sacaBola() { if (bola != null) { quita(bola); bola = null; orbe = null; } }
    /** vidrio oscuro detras del polvo, para que se vea tambien sobre pantallas claras */
    private static final class Bolita extends Drawable { final Paint p = new Paint(1), q = new Paint(1); final int[] c; Bolita(int[] c) { this.c = c; q.setStyle(Paint.Style.STROKE); } @Override public void draw(Canvas k) { float w = getBounds().width(), r = w * .39f; p.setShader(new RadialGradient(w / 2, w * .42f, r * 1.25f, new int[]{(Isla.mez(c[3], c[0], .20f) & 0xFFFFFF) | 0xD8000000, (c[3] & 0xFFFFFF) | 0xE6000000}, null, Shader.TileMode.CLAMP)); k.drawCircle(w / 2, w / 2, r, p); q.setStrokeWidth(w * .016f); q.setColor((c[0] & 0xFFFFFF) | 0x8C000000); k.drawCircle(w / 2, w / 2, r, q); } @Override public void setAlpha(int a) { } @Override public void setColorFilter(android.graphics.ColorFilter f) { } @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; } }

    // arrastrar hasta la cruz la guarda
    private WindowManager.LayoutParams cp; private void ponCruz() {
        if (cruz != null) return; android.widget.ImageView v = new android.widget.ImageView(this); v.setImageResource(R.drawable.n_x); v.setColorFilter(0xFFFFFFFF); int a = Math.round(19 * dp); v.setPadding(a, a, a, a); android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(); g.setShape(android.graphics.drawable.GradientDrawable.OVAL); g.setColor(0xD90A0D18); g.setStroke(Math.round(1.5f * dp), 0x66FFFFFF); v.setBackground(g); cruz = v; int l = Math.round(62 * dp);
        cp = new WindowManager.LayoutParams(l, l, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT); cp.gravity = Gravity.TOP | Gravity.LEFT; Point p = pantalla(); cp.x = (p.x - l) / 2; cp.y = p.y - l - Math.round(54 * dp); cp.alpha = .8f; v.setAlpha(0); v.setScaleX(.4f); v.setScaleY(.4f); try { wm.addView(v, cp); v.animate().alpha(1).scaleX(1).scaleY(1).setDuration(380).setInterpolator(Isla.resorte(.6f, 11f)).start(); } catch (Exception e) { cruz = null; }
    }
    private void iman() { if (cruz == null) return; float cx = cp.x + cp.width / 2f, cy = cp.y + cp.height / 2f, bx = bp.x + bp.width / 2f, by = bp.y + bp.height / 2f; boolean d = Math.hypot(cx - bx, cy - by) < 78 * dp; if (d) { bp.x = Math.round(cx - bp.width / 2f); bp.y = Math.round(cy - bp.height / 2f); } if (d != enCruz) { enCruz = d; vibra(d); cruz.animate().scaleX(d ? 1.45f : 1).scaleY(d ? 1.45f : 1).setDuration(180).start(); bola.animate().scaleX(d ? .72f : 1.12f).scaleY(d ? .72f : 1.12f).setDuration(180).start(); } }
    private void sacaCruz() { final View v = cruz; cruz = null; if (v != null) v.animate().alpha(0).scaleX(.4f).scaleY(.4f).setDuration(150).withEndAction(new Runnable() { public void run() { quita(v); } }).start(); }
    private void pon(View v, WindowManager.LayoutParams p) { try { wm.updateViewLayout(v, p); } catch (Exception ignored) { } } private void quita(View v) { try { wm.removeViewImmediate(v); } catch (Exception ignored) { } }

    // ---------------- teclas de volumen y pantalla ----------------
    private static final int[] CUALES = {AudioManager.STREAM_MUSIC, AudioManager.STREAM_RING}; private final int[] vol = {-1, -1}; private long volT, volU; private int volD; private boolean prendida = true;
    /** subir y bajar rapido, en cualquier orden. Android demora medio segundo los avisos de volumen: por eso se mira directo, y solo con la pantalla prendida */
    private final Runnable vigila = new Runnable() { public void run() {
        if (!cfg.optBoolean("teclas") || !prendida) return; ui.postDelayed(this, 90); if (enApp && MainActivity.usaVolumen()) { vol[0] = vol[1] = -1; return; }
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE); for (int k = 0; k < 2; k++) { int v = -1; try { v = am.getStreamVolume(CUALES[k]); } catch (Exception ignored) { } int b = vol[k]; vol[k] = v; if (b >= 0 && v >= 0 && v != b) { cambioVol(Integer.signum(v - b)); return; } }
    } };
    private void vigilaVol() { ui.removeCallbacks(vigila); vol[0] = vol[1] = -1; volD = 0; if (cfg.optBoolean("teclas") && prendida) ui.post(vigila); }
    private void cambioVol(int d) { long t = SystemClock.uptimeMillis(); if (t - volU < 1100) return; if (d == -volD && t - volT < 750) { porVol(); return; } volD = d; volT = t; }
    private void porVol() { volD = 0; volU = SystemClock.uptimeMillis(); escucha(); }
    private final BroadcastReceiver oyeSistema = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) {
        String a = String.valueOf(i.getAction()); if (a.equals(Intent.ACTION_SCREEN_OFF)) { prendida = false; if (orbe != null) orbe.quieta(true); if (isla != null && !pide) cierraIsla(); return; } if (a.equals(Intent.ACTION_SCREEN_ON)) { prendida = true; vigilaVol(); despierta(); luego(); return; } if (a.equals(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)) { luego(); return; }
        if (!cfg.optBoolean("teclas") || enApp && MainActivity.usaVolumen() || SystemClock.uptimeMillis() - volU < 1100) return; int c0 = i.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1), v = i.getIntExtra("android.media.EXTRA_VOLUME_STREAM_VALUE", -1), p = i.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_VALUE", -1);
        for (int k = 0; k < 2; k++) if (CUALES[k] == c0 && vol[k] >= 0 && vol[k] == v && Math.abs(p - v) == 1 && SystemClock.uptimeMillis() - volT > 1400) porVol(); // las dos teclas casi juntas: subio y volvio antes de poder verlo
    } };

    // ---------------- escuchar y mandar ----------------
    private volatile Isla isla; private boolean oye; private volatile boolean pide; private long nvT; private String ultima = ""; private AudioFocusRequest foco;
    private void muestraIsla() {
        if (isla != null || !Settings.canDrawOverlays(this)) return; Point p = pantalla(); String lu = cfg.optString("lugar", "arriba"); final boolean ab = lu.equals("abajo"); isla = new Isla(this, col, Math.min(p.x, p.y), ab, new Isla.Toque() { public void toca() { if (oye) { vibra(false); oido.parar(); } else if (!pide) cierraIsla(); } public void cancela() { vibra(false); cierraIsla(); } public void responde(boolean si) { vibra(true); pideOrden(si ? "sí" : "no", si ? "Haciéndolo" : "Cancelando"); } }); viste(isla.orbe); isla.orbe.fps(45);
        WindowManager.LayoutParams w = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT); w.gravity = lu.equals("medio") ? Gravity.CENTER : (ab ? Gravity.BOTTOM : Gravity.TOP) | Gravity.CENTER_HORIZONTAL; w.y = lu.equals("medio") ? 0 : Math.round((ab ? 46 : p.x > p.y ? 4 : 34) * dp); w.setTitle("Orión escucha"); if (Build.VERSION.SDK_INT >= 28) w.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        try { wm.addView(isla, w); isla.entra(); } catch (Exception e) { isla = null; } despierta();
    }
    private final Runnable cierra = new Runnable() { public void run() { cierraIsla(); } };
    private void cierraIsla() { ui.removeCallbacks(cierra); if (oye) { oido.cerrar(); oye = false; avisaTv(false); } suelta(); final Isla i = isla; isla = null; pide = false; if (i != null) i.sale(new Runnable() { public void run() { quita(i); if (!algo(cfg) && isla == null) { lista = false; stopForeground(true); stopSelf(); } } }); if (orbe != null) { orbe.nivel(-1); orbe.estado(Esfera.REPOSO); } luego(); }
    private void enSeg(long ms) { ui.removeCallbacks(cierra); ui.postDelayed(cierra, ms); }
    private void est(int e) { if (isla != null) isla.orbe.estado(e); if (orbe != null) orbe.estado(e); }

    void escucha() {
        if (oye) { oido.parar(); return; } if (pide) return; if (!Settings.canDrawOverlays(this)) { try { startActivity(new Intent(this, MainActivity.class).putExtra("ir", "orion").putExtra("voz", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception ignored) { } return; }
        ui.removeCallbacks(cierra); muestraIsla(); if (isla == null) return; oye = true; isla.pone("Te escucho", null, true, true, false); est(Esfera.ESCUCHA); vibra(true); suena("tap", .30f); toma(); fallaRed = null;
        aparte(new Runnable() { public void run() { try { conecta(); en.pide(Enlace.o("t", "ia.escucha", "on", true), 4000); } catch (Exception e) { fallaRed = String.valueOf(e.getMessage()); } } }); AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE); oido.fuente = am.isMusicActive() ? MediaRecorder.AudioSource.VOICE_COMMUNICATION : MediaRecorder.AudioSource.VOICE_RECOGNITION; oido.escuchar(); // si el juego suena, se usa el microfono que cancela el eco del parlante
    }
    private synchronized void conecta() throws java.io.IOException { if (en == null || !en.viva) en = Enlace.abrir(this); en.uso = System.currentTimeMillis(); }
    private void cierraLuego() { ui.postDelayed(new Runnable() { public void run() { final Enlace e = en; if (e != null && !oye && !pide && System.currentTimeMillis() - e.uso > 24000 && !red.isShutdown()) { en = null; aparte(new Runnable() { public void run() { e.cierra(); } }); } } }, 25000); }
    private void avisaTv(final boolean on) { aparte(new Runnable() { public void run() { Enlace e = en; if (e != null && e.viva) try { e.pide(Enlace.o("t", "ia.escucha", "on", on), 3000); } catch (Exception ignored) { } } }); }

    @Override public void evento(final String tipo, final Object v) {
        if (tipo.equals("nivel")) { final float n = ((Number) v).floatValue(); final Isla is = isla; final Esfera ob = orbe; if (is != null) is.nivel(n); if (ob != null) ob.nivel(n); long t = SystemClock.uptimeMillis(); final Enlace e = en; if (e != null && e.viva && t - nvT > 100) { nvT = t; aparte(new Runnable() { public void run() { try { e.manda(Enlace.o("t", "ia.nivel", "v", (double) n)); } catch (Exception ignored) { } } }); } return; }
        ui.post(new Runnable() { public void run() {
            if (isla == null) return; switch (tipo) {
                case "entendiendo": oye = false; suelta(); isla.nivel(-1); if (orbe != null) orbe.nivel(-1); pide = true; isla.pone("Entendiendo", null, false, true, false); est(Esfera.PIENSA); break;
                case "parcial": isla.pone(String.valueOf(v), null, true, true, false); break;
                case "final": { oye = false; suelta(); if (orbe != null) orbe.nivel(-1); isla.nivel(-1); String s = String.valueOf(v).trim(); if (s.isEmpty()) error("No te entendí. Probá de nuevo."); else pideOrden(s, "Haciéndolo"); break; }
                case "error": oye = false; suelta(); avisaTv(false); error(String.valueOf(v)); break;
            }
        } });
    }
    @Override public void termino() { }

    private void pideOrden(final String t, String mientras) {
        pide = true; ultima = t; ui.removeCallbacks(cierra); if (isla != null) isla.pone(t.equals("sí") || t.equals("no") ? mientras : mayus(t), t.equals("sí") || t.equals("no") ? null : mientras, false, true, false); est(Esfera.PIENSA);
        aparte(new Runnable() { public void run() {
            try { conecta(); JSONObject r = en.pide(Enlace.o("t", "ia.orden", "texto", t), 110000); final JSONObject d = r.optJSONObject("data") == null ? new JSONObject() : r.optJSONObject("data"); final String x = d.optString("texto", "Listo"); final boolean ok = d.optBoolean("ok", true), cf = d.optBoolean("confirma"); if (!t.equals("sí") && !t.equals("no")) recuerda(t, x, !ok); cierraLuego();
                ui.post(new Runnable() { public void run() { pide = false; if (isla == null) return; if (cf) { isla.pone(x, null, false, false, true); est(Esfera.HABLA); vibra(true); enSeg(16000); } else if (!ok) error(x); else { isla.pone(x.isEmpty() ? "Listo" : x, null, false, false, false); est(Esfera.HABLA); isla.orbe.visto(); vibraDoble(); suena("ok", .35f); enSeg(Math.min(6500, 2300 + x.length() * 38)); } } });
            } catch (final Exception e) { ui.post(new Runnable() { public void run() { pide = false; if (isla != null) error(String.valueOf(e.getMessage())); } }); }
        } });
    }
    private void error(String m) { pide = false; if (isla == null) return; isla.pone(m, null, false, true, false); est(Esfera.REPOSO); vibra(true); suena("error", .3f); enSeg(4600); }
    private static String mayus(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
    /** lo pedido afuera tambien queda en el chat de la app */
    private void recuerda(String t, String r, boolean mal) { try { JSONArray a = new JSONArray(sp(this).getString("mano_hist", "[]")); a.put(new JSONObject().put("yo", mayus(t)).put("t", r).put("mal", mal)); while (a.length() > 20) a.remove(0); sp(this).edit().putString("mano_hist", a.toString()).apply(); } catch (Exception ignored) { } }

    // ---------------- sonido y tacto ----------------
    private void toma() { AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE); foco = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).build(); try { am.requestAudioFocus(foco); } catch (Exception ignored) { } }
    private void suelta() { if (foco != null) { try { ((AudioManager) getSystemService(AUDIO_SERVICE)).abandonAudioFocusRequest(foco); } catch (Exception ignored) { } foco = null; } }
    private void suena(String n, float v) { if (!cfg.optBoolean("sonido", true)) return; try { MediaPlayer p = new MediaPlayer(); p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build()); android.content.res.AssetFileDescriptor a = getAssets().openFd("web/sfx/" + n + ".mp3"); p.setDataSource(a.getFileDescriptor(), a.getStartOffset(), a.getLength()); a.close(); p.setVolume(v, v); p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer x) { x.release(); } }); p.prepare(); p.start(); } catch (Exception ignored) { } }
    private void vibra(boolean f) { if (cfg.optBoolean("vibra", true)) MainActivity.toca(this, f ? "fuerte" : "toque"); } private void vibraDoble() { if (cfg.optBoolean("vibra", true)) MainActivity.toca(this, "doble"); }
}
