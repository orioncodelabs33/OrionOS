package com.orioncodelabs.remote;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.net.Uri;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.orioncodelabs.ia.Cifra;
import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.CopyOnWriteArrayList;

/** OriónOS Remote: la misma interfaz web, en una app. Descubre la TV por UDP + mDNS (todo en la red local). */
public class MainActivity extends Activity {
    WebView web;
    final Handler ui = new Handler(Looper.getMainLooper());
    SharedPreferences sp;
    WifiManager.MulticastLock lock;
    boolean connected;

    static final String VERSION = "8.2"; static MainActivity viva; private volatile android.content.ClipboardManager tablero; private Sonido sonido; private static Ia unica; private ValueCallback<Uri[]> fotos; private FrameLayout marco; private int[] bordes = {0, 0, 0, 0}; private int tec; private boolean lista; private String pidio = "";
    /** una sola IA para la app y para Orion a mano: comparten claves y consultas */
    static synchronized Ia ia(Context c) { if (unica == null) { final SharedPreferences k = c.getApplicationContext().getSharedPreferences("ia", MODE_PRIVATE); unica = new Ia(new Ia.Almacen() { public String leer(String a, String d) { return k.getString(a, d); } public void guardar(String a, String v) { k.edit().putString(a, v).apply(); } }); } return unica; }
    static String equipo() { String f = String.valueOf(Build.MANUFACTURER), m = String.valueOf(Build.MODEL); return m.toLowerCase().startsWith(f.toLowerCase()) ? m : f.substring(0, 1).toUpperCase() + f.substring(1) + " " + m; }
    static boolean usaVolumen() { MainActivity a = viva; return a != null && a.connected && "1".equals(a.sp.getString("volkeys", "1")); }
    static void avisa(String js) { MainActivity a = viva; if (a != null) a.js(js); }
    static void toca(Context c, String t) {
        try { Vibrator v = (Vibrator) c.getSystemService(VIBRATOR_SERVICE); if (Build.VERSION.SDK_INT >= 29) v.vibrate(VibrationEffect.createPredefined("roce".equals(t) ? VibrationEffect.EFFECT_TICK : "fuerte".equals(t) ? VibrationEffect.EFFECT_HEAVY_CLICK : "doble".equals(t) ? VibrationEffect.EFFECT_DOUBLE_CLICK : VibrationEffect.EFFECT_CLICK)); else v.vibrate(VibrationEffect.createOneShot("roce".equals(t) ? 7 : "fuerte".equals(t) ? 24 : 13, VibrationEffect.DEFAULT_AMPLITUDE)); } catch (Exception ignored) { }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); Falla.cuida(this); viva = this; if (Build.VERSION.SDK_INT >= 33) Atras.pone(this, new Runnable() { public void run() { volver(); } });
        sp = getSharedPreferences("orion_remote", MODE_PRIVATE);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false); else getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        getWindow().setStatusBarColor(0); getWindow().setNavigationBarColor(0); if (Build.VERSION.SDK_INT >= 29) { getWindow().setNavigationBarContrastEnforced(false); getWindow().setStatusBarContrastEnforced(false); }
        marco = new FrameLayout(this); marco.setBackgroundColor(0xFF050813); setContentView(marco);
        marco.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { public WindowInsets onApplyWindowInsets(View v, WindowInsets w) {
            int t, a, l, r, k; if (Build.VERSION.SDK_INT >= 30) { Insets s = w.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()), i = w.getInsets(WindowInsets.Type.ime()); t = s.top; a = Math.max(s.bottom, w.getInsets(WindowInsets.Type.mandatorySystemGestures()).bottom); if (w.getInsets(WindowInsets.Type.tappableElement()).bottom > 0) a += Math.round(6 * getResources().getDisplayMetrics().density); l = s.left; r = s.right; k = i.bottom; } else { t = w.getSystemWindowInsetTop(); a = Math.min(w.getSystemWindowInsetBottom(), w.getStableInsetBottom()); if (Build.VERSION.SDK_INT >= 29) a = Math.max(a, w.getMandatorySystemGestureInsets().bottom); l = w.getSystemWindowInsetLeft(); r = w.getSystemWindowInsetRight(); k = w.getSystemWindowInsetBottom() > w.getStableInsetBottom() + 60 ? w.getSystemWindowInsetBottom() : 0; }
            bordes = new int[]{t, k > 0 ? 0 : a, l, r}; tec = k; if (web == null) return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : w.consumeSystemWindowInsets(); FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) web.getLayoutParams(); if (p.bottomMargin != k || p.leftMargin != l || p.rightMargin != r) { p.bottomMargin = k; p.leftMargin = l; p.rightMargin = r; web.setLayoutParams(p); } mandaBordes(); return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : w.consumeSystemWindowInsets(); } });
        ia = ia(this); oido = new Oido(this, ia, ui, new Oido.Salida() { public void evento(String t, Object v) { js("window.orionVoz && window.orionVoz(" + JSONObject.quote(t) + "," + (v instanceof String ? JSONObject.quote((String) v) : String.valueOf(v)) + ")"); } public void termino() { js("window.orionHablo && window.orionHablo()"); } });
        tablero = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE); sonido = new Sonido(this); armaWeb(getIntent().hasExtra("ir"));
    }
    private long cayo; private int caidas; private boolean rehacer;
    /** si se cae seguido no insiste a ciegas: lo dice y espera un toque */
    private void avisaCaida() {
        rehacer = false; final TextView t = new TextView(this); t.setText("La pantalla de la app se cerró.\n\nTocá para abrirla de nuevo."); t.setTextColor(0xFFDCE6FF); t.setTextSize(18); t.setGravity(Gravity.CENTER); t.setPadding(80, 0, 80, 0);
        t.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { marco.removeView(t); caidas = 0; armaWeb(true); } }); marco.addView(t, new FrameLayout.LayoutParams(-1, -1));
    }
    private void armaWeb(boolean rapido) {
        lista = false; web = new WebView(this); web.setBackgroundColor(0xFF050813); FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(-1, -1); mp.bottomMargin = tec; mp.leftMargin = bordes[2]; mp.rightMargin = bordes[3]; marco.addView(web, mp);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setAllowFileAccess(false); s.setAllowContentAccess(true); s.setGeolocationEnabled(false); // la pagina vive en los recursos de la app: no lee archivos del celular
        web.setOverScrollMode(View.OVER_SCROLL_NEVER); web.setHapticFeedbackEnabled(false);
        web.setWebChromeClient(new WebChromeClient() { @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> f, FileChooserParams p) { if (fotos != null) fotos.onReceiveValue(null); fotos = f; try { startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 71); return true; } catch (Exception e) { fotos = null; return false; } } });
        // la app solo muestra su propia pagina: cualquier otro enlace se abre en el navegador
        web.setWebViewClient(new WebViewClient() { @Override public boolean shouldOverrideUrlLoading(WebView v, android.webkit.WebResourceRequest r) {
            String u = String.valueOf(r.getUrl()); if (u.startsWith("file:///android_asset/web/")) return false;
            if (u.startsWith("http")) try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception ignored) { } return true; }
            /** con un juego pesado abierto, Android puede cerrar la vista web para liberar memoria: se rehace al volver y Orion flotante sigue vivo */
            @Override public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) { boolean choco = Build.VERSION.SDK_INT < 26 || d.didCrash(); Falla.anota(MainActivity.this, choco ? "La pantalla de la app falló y se rehizo" : "Android cerró la pantalla de la app para liberar memoria y se rehizo"); connected = false; lista = false; marco.removeView(v); try { v.destroy(); } catch (Exception ignored) { } if (web == v) web = null; if (oido != null) { oido.cerrar(); oido.callar(); } long t = System.currentTimeMillis(); if (t - cayo > 120000) caidas = 0; cayo = t; if (++caidas > 2) avisaCaida(); else if (aLaVista) armaWeb(true); else rehacer = true; return true; }
            @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView v, android.webkit.WebResourceRequest q) { return q.getUrl().toString().startsWith(Fotos.CASA) ? Fotos.dar(MainActivity.this, q.getUrl()) : null; }
            @Override public void onPageFinished(WebView v, String u) { lista = true; mandaBordes(); mira(getIntent()); } });
        web.addJavascriptInterface(new Bridge(), "OrionApp");
        web.loadUrl("file:///android_asset/web/index.html?app=1" + (rapido ? "&rapido=1" : "") + (caidas > 0 ? "&sigue=1" : "")); // despues de una caida vuelve a la misma seccion
    }
    private void mandaBordes() { if (!lista) return; float d = getResources().getDisplayMetrics().density; js("window.orionBordes && (orionBordes(" + Math.round(bordes[0] / d) + "," + Math.round(bordes[1] / d) + "),orionTeclado(" + Math.round(tec / d) + "))"); }
    /** viene de la barra o de la esfera: va directo a Orion */
    private void mira(Intent i) { if (i == null || !i.hasExtra("ir")) return; String v = i.getStringExtra("ir"); boolean voz = i.getBooleanExtra("voz", false), hoja = i.getBooleanExtra("mano", false); i.removeExtra("ir"); i.removeExtra("voz"); i.removeExtra("mano"); if (v != null && v.matches("[a-z]{3,10}")) js("window.orionIr && orionIr('" + v + "')"); if (voz) ui.postDelayed(new Runnable() { public void run() { js("window.orionVozRapida && orionVozRapida()"); } }, 700); if (hoja) js("window.orionMano && orionMano()"); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); if (lista) mira(i); }
    @Override protected void onActivityResult(int c, int r, Intent d) { super.onActivityResult(c, r, d); if (c == 71 && fotos != null) { fotos.onReceiveValue(r == RESULT_OK && d != null && d.getData() != null ? new Uri[]{d.getData()} : null); fotos = null; } }
    private boolean aLaVista; @Override protected void onStart() { super.onStart(); aLaVista = true; Mano.enApp(true); if (rehacer && web == null) { rehacer = false; armaWeb(true); } }
    @Override protected void onStop() { super.onStop(); aLaVista = false; Mano.enApp(false); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); if (pidio.equals("encima")) { pidio = ""; permiso("encima", Settings.canDrawOverlays(this)); } if (lista) js("window.orionVuelve && orionVuelve()"); }
    void permiso(String q, boolean ok) { js("window.orionPermiso && orionPermiso('" + q + "'," + ok + ")"); }

    Oido oido; Ia ia;
    static final String CHARLA = "Sos Orión, una inteligencia artificial creada por OrionCodeLabs33. Hablás en español rioplatense, claro y amable. Contestás preguntas y dudas de cualquier tema. Sé preciso: si no sabés algo o puede haber cambiado, decilo. No tenés internet en vivo ni controlás la TV en este chat. Usá texto simple, con listas cortas si ayudan. Fecha de hoy: ";
    void js(final String s) { ui.post(new Runnable() { public void run() { if (web != null) web.evaluateJavascript(s, null); } }); }
    void resp(int id, boolean ok, String json) { js("window.orionIa && window.orionIa(" + id + "," + ok + "," + json + ")"); }
    @Override public void onRequestPermissionsResult(int c, String[] p, int[] r) { boolean ok = r.length > 0 && r[0] == 0; if (c == 33) { if (ok) oido.escuchar(); else oido.js("error", "Sin el permiso del micrófono no puedo escucharte"); } else if (c == 40) { if (!ok && !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) ajustesApp(); permiso("mic", ok); } else if (c == 41) permiso("avisos", ok); }
    /** si ya se nego dos veces, Android no vuelve a preguntar: se abre la pagina de permisos */
    private void ajustesApp() { try { startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))); } catch (Exception ignored) { } }
    boolean avisos() { return Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED; }

    class Bridge {
        // ---- microfono y voz ----
        @JavascriptInterface public void escuchar() { ui.post(new Runnable() { public void run() { if (!Mano.mic(MainActivity.this)) requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 33); else oido.escuchar(); } }); }
        @JavascriptInterface public void dejarEscuchar() { ui.post(new Runnable() { public void run() { oido.parar(); } }); }
        @JavascriptInterface public void hablar(final String t) { ui.post(new Runnable() { public void run() { oido.hablar(t); } }); }
        @JavascriptInterface public void callar() { ui.post(new Runnable() { public void run() { oido.callar(); } }); }
        // ---- IA propia del celular: el chat no pasa por la TV ----
        @JavascriptInterface public boolean iaLista() { return ia.lista(); }
        @JavascriptInterface public String iaEstado() { return ia.estado().toString(); }
        @JavascriptInterface public void iaClave(String p, String k) { if (com.orioncodelabs.ia.Prov.de(p) != null) ia.ponerClave(p, k); }
        /** llave universal: se fija sola de quien es; si hay dudas devuelve la lista para elegir */
        @JavascriptInterface public String iaAgregar(String k, String p, int lugar) { return ia.agregar(k, p, lugar).toString(); }
        @JavascriptInterface public void iaFecha(String p, String ts) { try { ia.ponerFecha(p, Long.parseLong(ts)); } catch (Exception ignored) { } }
        @JavascriptInterface public void iaPista(String t, String voz) { if (t != null && t.length() > 5) oido.pista = t; if (voz != null && voz.matches("[A-Za-z]{3,20}")) oido.voz = voz; }
        @JavascriptInterface public void cancelarEscucha() { ui.post(new Runnable() { public void run() { oido.cerrar(); } }); }
        @JavascriptInterface public void iaPrincipal(String p) { ia.ponerPrincipal(p); }
       
        @JavascriptInterface public void iaProbar(final int id, final String p) { new Thread(new Runnable() { public void run() { try { resp(id, true, new JSONObject().put("msg", ia.probar(p)).toString()); } catch (Exception e) { resp(id, false, JSONObject.quote(String.valueOf(e.getMessage()))); } } }).start(); }
        /** cifra una clave con el token de vinculacion para mandarla a la TV */
        @JavascriptInterface public String iaCerrar(String token, String p) { try { return Cifra.cerrar(token, ia.clave(p)); } catch (Exception e) { return ""; } }
        /** trae claves cifradas de la TV; "solo" dice cuales. La fecha viaja con la clave para que todos sepan cual es la ultima */
        @JavascriptInterface public int iaAbrir(String token, String json, String solo) { int n = 0; try { JSONObject o = new JSONObject(json), f = o.optJSONObject("ts"); java.util.List<String> cu = solo == null || solo.isEmpty() ? null : java.util.Arrays.asList(solo.split(",")); JSONArray or = o.optJSONArray("lista"); java.util.LinkedHashSet<String> ps = new java.util.LinkedHashSet<>(); if (or != null) for (int i = 0; i < or.length(); i++) ps.add(or.getString(i)); for (com.orioncodelabs.ia.Prov q : com.orioncodelabs.ia.Prov.TODOS) ps.add(q.id); for (String p : ps) if (o.has(p) && (cu == null || cu.contains(p))) { ia.ponerClave(p, Cifra.abrir(token, o.getString(p))); if (f != null && f.optLong(p) > 0) ia.ponerFecha(p, f.optLong(p)); if (ia.tiene(p)) n++; } } catch (Exception ignored) { } return n; }
        @JavascriptInterface public void charla(final int id, final String msgs) {
            new Thread(new Runnable() { public void run() {
                try {
                    JSONArray a = new JSONArray(msgs); java.util.List<String[]> l = new java.util.ArrayList<>(); for (int i = 0; i < a.length(); i++) l.add(new String[]{"assistant".equals(a.getJSONObject(i).optString("rol")) ? "assistant" : "user", a.getJSONObject(i).optString("texto")});
                    Ia.Respuesta r = ia.pedir(Ia.CHARLA, CHARLA + new java.text.SimpleDateFormat("EEEE d 'de' MMMM yyyy", new java.util.Locale("es", "AR")).format(new java.util.Date()), l, false, 1400);
                    resp(id, true, new JSONObject().put("texto", r.texto).put("prov", r.prov).put("modelo", r.modelo).toString());
                } catch (Exception e) { resp(id, false, JSONObject.quote(ia.ultimo.isEmpty() ? "Sin conexión a internet" : ia.ultimo)); }
            } }, "charla").start();
        }
        @JavascriptInterface public void toque(String t) { toca(MainActivity.this, t); }
        @JavascriptInterface public String equipo() { return MainActivity.equipo(); }
        /** lo ultimo que se copio: se lee solo cuando la persona toca Pegar en sus llaves */
        @JavascriptInterface public String pega() { try { android.content.ClipData d = tablero.getPrimaryClip(); CharSequence q = d == null || d.getItemCount() == 0 ? null : d.getItemAt(0).coerceToText(MainActivity.this); return q == null || q.length() > 400 ? "" : q.toString(); } catch (Exception e) { return ""; } }
        @JavascriptInterface public void copiar(final String t) { ui.post(new Runnable() { public void run() { ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("Orión", t)); } }); }
        @JavascriptInterface public void compartir(final String t) { ui.post(new Runnable() { public void run() { try { startActivity(android.content.Intent.createChooser(new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, t), "Compartir tu diseño")); } catch (Exception ignored) { } } }); }
        /** las fotos de las apps en alta calidad: contesta con orionFotos a medida que estan */
        @JavascriptInterface public void fotos(String l) { Fotos.pedir(MainActivity.this, l, new Fotos.Listo() { public void llegaron(JSONArray a) { js("window.orionFotos && orionFotos(" + a + ")"); } }); }
        // ---- Orion a mano ----
        @JavascriptInterface public String manoEstado() {
            boolean as = false; if (Build.VERSION.SDK_INT >= 29) try { as = ((android.app.role.RoleManager) getSystemService(ROLE_SERVICE)).isRoleHeld(android.app.role.RoleManager.ROLE_ASSISTANT); } catch (Exception ignored) { }
            return String.valueOf(Enlace.o("api", Build.VERSION.SDK_INT, "mic", Mano.mic(MainActivity.this), "avisos", avisos(), "encima", Settings.canDrawOverlays(MainActivity.this), "corre", Mano.corre(), "azulejo", sp.getBoolean("azulejo", false), "asistente", as)); }
        @JavascriptInterface public void manoPoner(final String j) { ui.post(new Runnable() { public void run() { Mano.poner(MainActivity.this, j); } }); }
        @JavascriptInterface public void manoPermiso(final String q) { ui.post(new Runnable() { public void run() {
            if ("mic".equals(q)) { if (Mano.mic(MainActivity.this)) permiso(q, true); else requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 40); }
            else if ("avisos".equals(q)) { if (avisos()) permiso(q, true); else requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 41); }
            else if ("encima".equals(q)) { if (Settings.canDrawOverlays(MainActivity.this)) { permiso(q, true); return; } pidio = q; try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); } catch (Exception e) { pidio = ""; permiso(q, false); } } } }); }
        /** la ficha de la app en los ajustes de Android, donde se permiten los ajustes restringidos */
        @JavascriptInterface public void manoInfo() { ui.post(new Runnable() { public void run() { try { startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))); } catch (Exception ignored) { } } }); }
        @JavascriptInterface public void manoProbar() { ui.post(new Runnable() { public void run() { Mano.manda(MainActivity.this, Mano.HABLAR); } }); }
        @JavascriptInterface public void manoAzulejo() { ui.post(new Runnable() { public void run() {
            if (Build.VERSION.SDK_INT >= 33) try { ((android.app.StatusBarManager) getSystemService(STATUS_BAR_SERVICE)).requestAddTileService(new android.content.ComponentName(MainActivity.this, Azulejo.class), "Orión", android.graphics.drawable.Icon.createWithResource(MainActivity.this, R.drawable.n_orion), getMainExecutor(), new java.util.function.Consumer<Integer>() { public void accept(Integer r) { if (r == 1 || r == 2) sp.edit().putBoolean("azulejo", true).apply(); js("window.orionAzulejo && orionAzulejo(" + (r == 1 || r == 2) + ")"); } }); return; } catch (Exception ignored) { }
            js("window.orionAzulejo && orionAzulejo(null)"); } }); }
        @JavascriptInterface public void manoAsistente() { ui.post(new Runnable() { public void run() { for (String a : new String[]{"android.settings.VOICE_INPUT_SETTINGS", Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, Settings.ACTION_SETTINGS}) try { startActivity(new Intent(a)); return; } catch (Exception ignored) { } } }); }
        /** lo que se le pidio a Orion fuera de la app, para sumarlo al chat */
        @JavascriptInterface public String manoHist() { String h = sp.getString("mano_hist", "[]"); if (h.length() > 2) sp.edit().remove("mano_hist").apply(); return h; }
        @JavascriptInterface public String getPref(String k) { return sp.getString(k, ""); }
        @JavascriptInterface public void setPref(String k, String v) { sp.edit().putString(k, v).apply(); }
        @JavascriptInterface public void setConnected(boolean c) { connected = c; ui.post(new Runnable() { public void run() { if (connected) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } }); }
        @JavascriptInterface public String appVersion() { return VERSION; }
        @JavascriptInterface public void suena(String n, float v) { Sonido x = sonido; if (x != null) x.toca(n, v); }
        /** franjas donde se arrastra con el dedo (el menu, el volumen): ahi el gesto de volver de Android no se mete */
        @JavascriptInterface public void franjas(final String j) { if (Build.VERSION.SDK_INT < 29) return; ui.post(new Runnable() { public void run() { if (web == null) return; try { JSONArray a = new JSONArray(j); float d = getResources().getDisplayMetrics().density; java.util.List<android.graphics.Rect> l = new java.util.ArrayList<>(); for (int i = 0; i < a.length() && i < 12; i++) { JSONArray q = a.getJSONArray(i); l.add(new android.graphics.Rect(Math.round((float) q.getDouble(0) * d), Math.round((float) q.getDouble(1) * d), Math.round((float) q.getDouble(2) * d), Math.round((float) q.getDouble(3) * d))); } web.setSystemGestureExclusionRects(l); } catch (Exception ignored) { } } }); }
        /** abre o cierra el teclado cuando la pagina lo pide */
        @JavascriptInterface public void teclado(final boolean si) { ui.post(new Runnable() { public void run() { if (web == null) return; android.view.inputmethod.InputMethodManager m = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE); if (si) { web.requestFocus(); m.showSoftInput(web, 0); } else m.hideSoftInputFromWindow(web.getWindowToken(), 0); } }); }
        @JavascriptInterface public String informe() { return Falla.informe(MainActivity.this); }
        @JavascriptInterface public void informeBorra() { Falla.borra(MainActivity.this); }
        @JavascriptInterface public void falla(String t) { if (t != null && !t.isEmpty()) Falla.anota(MainActivity.this, "Error en la pantalla\n" + (t.length() > 700 ? t.substring(0, 700) : t)); }
        /** abre el mando de ARCANUM a pantalla completa; solo acepta una direccion de la red de la casa */
        @JavascriptInterface public void jugar(final String ip) { if (Mando.casa(ip)) ui.post(new Runnable() { public void run() { startActivity(new android.content.Intent(MainActivity.this, Mando.class).putExtra("ip", ip)); } }); }
        @JavascriptInterface public void wake(final String mac) {
            new Thread(new Runnable() { public void run() {
                try {
                    String[] h = mac.split(":"); byte[] m = new byte[6];
                    for (int i = 0; i < 6; i++) m[i] = (byte) Integer.parseInt(h[i], 16);
                    byte[] pk = new byte[102]; for (int i = 0; i < 6; i++) pk[i] = (byte) 0xFF;
                    for (int i = 0; i < 16; i++) System.arraycopy(m, 0, pk, 6 + i * 6, 6);
                    try (DatagramSocket u = new DatagramSocket()) {
                        u.setBroadcast(true);
                        for (int r = 0; r < 3; r++) {
                            u.send(new DatagramPacket(pk, pk.length, InetAddress.getByName("255.255.255.255"), 9));
                            u.send(new DatagramPacket(pk, pk.length, InetAddress.getByName("255.255.255.255"), 7));
                            Thread.sleep(300);
                        }
                    }
                } catch (Exception ignored) { }
            } }).start();
        }
        @JavascriptInterface public void discover() { MainActivity.this.discover(); }
    }

    // ---------- descubrimiento ----------
    final CopyOnWriteArrayList<JSONObject> found = new CopyOnWriteArrayList<>();
    NsdManager nsd; NsdManager.DiscoveryListener dl;

    void add(JSONObject o) {
        String ip = o.optString("ip");
        for (JSONObject x : found) if (x.optString("ip").equals(ip)) return;
        found.add(o);
        push();
    }
    void push() {
        final JSONArray a = new JSONArray(); for (JSONObject x : found) a.put(x);
        js("window.orionDiscovered && window.orionDiscovered(" + a + ")");
    }
    void discover() {
        found.clear();
        try { WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE); if (lock == null) { lock = wm.createMulticastLock("orion"); lock.setReferenceCounted(false); } lock.acquire(); } catch (Exception ignored) { }
        new Thread(new Runnable() { public void run() {
            try (DatagramSocket u = new DatagramSocket()) {
                u.setBroadcast(true); u.setSoTimeout(700);
                byte[] q = "ORION_DISCOVER".getBytes();
                long end = System.currentTimeMillis() + 3500; long nextSend = 0;
                byte[] buf = new byte[1024];
                while (System.currentTimeMillis() < end) {
                    if (System.currentTimeMillis() >= nextSend) { u.send(new DatagramPacket(q, q.length, InetAddress.getByName("255.255.255.255"), 33334)); nextSend = System.currentTimeMillis() + 1000; }
                    try {
                        DatagramPacket p = new DatagramPacket(buf, buf.length); u.receive(p);
                        JSONObject o = new JSONObject(new String(p.getData(), 0, p.getLength()));
                        if ("orion".equals(o.optString("t"))) { if (o.optString("ip").isEmpty()) o.put("ip", p.getAddress().getHostAddress()); add(o); }
                    } catch (java.net.SocketTimeoutException ignored) { }
                }
            } catch (Exception ignored) { }
            if (found.isEmpty()) push();
        } }, "orion-udp").start();
        try {
            stopNsd();
            nsd = (NsdManager) getSystemService(NSD_SERVICE);
            dl = new NsdManager.DiscoveryListener() {
                public void onStartDiscoveryFailed(String t, int e) { }
                public void onStopDiscoveryFailed(String t, int e) { }
                public void onDiscoveryStarted(String t) { }
                public void onDiscoveryStopped(String t) { }
                public void onServiceLost(NsdServiceInfo i) { }
                public void onServiceFound(NsdServiceInfo i) {
                    try { nsd.resolveService(i, new NsdManager.ResolveListener() {
                        public void onResolveFailed(NsdServiceInfo x, int e) { }
                        public void onServiceResolved(NsdServiceInfo x) {
                            try { JSONObject o = new JSONObject(); o.put("nombre", x.getServiceName() == null || x.getServiceName().trim().isEmpty() ? "OriónOS" : x.getServiceName()); o.put("ip", x.getHost().getHostAddress()); o.put("puerto", x.getPort()); add(o); } catch (Exception ignored) { }
                        }
                    }); } catch (Exception ignored) { }
                }
            };
            nsd.discoverServices("_orionos._tcp", NsdManager.PROTOCOL_DNS_SD, dl);
            ui.postDelayed(new Runnable() { public void run() { stopNsd(); } }, 5000);
        } catch (Exception ignored) { }
    }
    void stopNsd() { try { if (nsd != null && dl != null) nsd.stopServiceDiscovery(dl); } catch (Exception ignored) { } dl = null; }

    // ---------- teclas ----------
    private long volT; private int volK;
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        if (web != null && (k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN) && connected && "1".equals(sp.getString("volkeys", "1"))) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) { long t = e.getEventTime(); if (k != volK && t - volT < 420) { volT = 0; volK = 0; js("window.orionVozRapida && orionVozRapida()"); return true; } volT = t; volK = k; } // las dos teclas seguidas: hablarle a Orion
            if (e.getAction() == KeyEvent.ACTION_DOWN) web.evaluateJavascript("window.orionHwVolume && window.orionHwVolume(" + (k == KeyEvent.KEYCODE_VOLUME_UP ? 1 : -1) + ")", null);
            return true;
        }
        return super.dispatchKeyEvent(e);
    }
    @Override public void onBackPressed() { volver(); }
    private int atrasN;
    /** desde Android 13 el gesto de volver llega por aca y no por onBackPressed */
    static final class Atras { static void pone(Activity a, final Runnable r) { a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, new android.window.OnBackInvokedCallback() { @Override public void onBackInvoked() { r.run(); } }); } }
    /** volver nunca cierra la app: si no queda nada para cerrar adentro, pasa a segundo plano y al abrirla sigue igual */
    private void volver() {
        if (web == null || !lista) { alFondo(); return; } final int yo = ++atrasN; final boolean[] ya = {false};
        web.evaluateJavascript("(function(){try{return window.orionBack&&orionBack()?1:0}catch(e){return 0}})()", new ValueCallback<String>() { public void onReceiveValue(String v) { ya[0] = true; if (!"1".equals(v)) alFondo(); } });
        ui.postDelayed(new Runnable() { public void run() { if (!ya[0] && yo == atrasN && aLaVista) alFondo(); } }, 1600);
    }
    private void alFondo() { try { if (moveTaskToBack(true)) return; } catch (Exception ignored) { } finish(); }
    @Override protected void onPause() { super.onPause(); if (oido != null) { if (oido.ocupado()) { oido.cerrar(); js("window.orionVoz && orionVoz('corta','')"); } oido.callar(); js("window.orionHablo && orionHablo()"); } } // lo que ya se dijo se termina de entender aunque la app quede atras
    /** la pagina se cierra de verdad junto con la pantalla: antes quedaba viva por atras, conectada y gastando memoria */
    private void sueltaWeb() { final WebView w = web; web = null; lista = false; connected = false; if (w == null) return; try { marco.removeView(w); w.stopLoading(); w.destroy(); } catch (Exception ignored) { } }
    @Override protected void onDestroy() { if (viva == this) viva = null; ui.removeCallbacksAndMessages(null); sueltaWeb(); if (sonido != null) sonido.fin(); if (fotos != null) { try { fotos.onReceiveValue(null); } catch (Exception ignored) { } fotos = null; } stopNsd(); if (oido != null) oido.fin(); try { if (lock != null && lock.isHeld()) lock.release(); } catch (Exception ignored) { } super.onDestroy(); }
}
