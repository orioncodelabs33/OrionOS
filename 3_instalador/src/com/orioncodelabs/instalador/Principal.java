package com.orioncodelabs.instalador;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;

/** Instalador de OrionOS: una sola pantalla. Abajo corren las animaciones con voz; arriba, los textos y los botones. */
public class Principal extends Activity implements Motor.Salida, Clip.Oyente {
    static final String CASA = "https://instalador.orion/"; private FrameLayout marco; private WebView web; private Clip clip; private Motor m; private final Handler h = new Handler(Looper.getMainLooper()); private boolean lista, seguia; private int[] bordes = {0, 0, 0, 0}; private int tec; private ConnectivityManager cm; private ConnectivityManager.NetworkCallback nc;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); m = Motor.yo(this); m.prepara(); if (Build.VERSION.SDK_INT >= 33) Atras.pone(this, new Runnable() { public void run() { volver(); } });
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false); else getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        getWindow().setStatusBarColor(0); getWindow().setNavigationBarColor(0); if (Build.VERSION.SDK_INT >= 29) { getWindow().setNavigationBarContrastEnforced(false); getWindow().setStatusBarContrastEnforced(false); }
        marco = new FrameLayout(this); marco.setBackgroundColor(0xFF050813); setContentView(marco); clip = new Clip(this, this); FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(16, 16); marco.addView(clip.v, p);
        marco.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { public WindowInsets onApplyWindowInsets(View v, WindowInsets w) {
            int t, a, l, r, k; if (Build.VERSION.SDK_INT >= 30) { Insets s = w.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()), i = w.getInsets(WindowInsets.Type.ime()); t = s.top; a = s.bottom; l = s.left; r = s.right; k = i.bottom; } else { t = w.getSystemWindowInsetTop(); a = Math.min(w.getSystemWindowInsetBottom(), w.getStableInsetBottom()); l = w.getSystemWindowInsetLeft(); r = w.getSystemWindowInsetRight(); k = w.getSystemWindowInsetBottom() > w.getStableInsetBottom() + 60 ? w.getSystemWindowInsetBottom() : 0; }
            bordes = new int[]{t, a, l, r}; tec = k; mandaBordes(); return w; } });
        cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE); nc = new ConnectivityManager.NetworkCallback() { @Override public void onAvailable(Network n) { red(); } @Override public void onLost(Network n) { red(); } @Override public void onCapabilitiesChanged(Network n, NetworkCapabilities q) { red(); } }; try { cm.registerDefaultNetworkCallback(nc); } catch (Exception e) { nc = null; }
        arma();
    }
    private void arma() {
        if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) WebView.setWebContentsDebuggingEnabled(true); web = new WebView(this); web.setBackgroundColor(0); web.setOverScrollMode(View.OVER_SCROLL_NEVER); web.setVerticalScrollBarEnabled(false); WebSettings s = web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMediaPlaybackRequiresUserGesture(false); s.setTextZoom(100); if (Build.VERSION.SDK_INT >= 29) s.setForceDark(WebSettings.FORCE_DARK_OFF);
        web.addJavascriptInterface(new Puente(), "App"); web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest q) { String u = q.getUrl().toString(); if (!u.startsWith(CASA)) return new WebResourceResponse("text/plain", "utf-8", 403, "No", null, null); String r = q.getUrl().getPath().substring(1); if (r.isEmpty()) r = "index.html"; try { InputStream i = getAssets().open("web/" + r); return new WebResourceResponse(tipo(r), r.endsWith("html") || r.endsWith("js") || r.endsWith("css") ? "utf-8" : null, i); } catch (Exception e) { return new WebResourceResponse("text/plain", "utf-8", 404, "No esta", null, null); } }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest q) { return !q.getUrl().toString().startsWith(CASA); }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) { marco.removeView(v); v.destroy(); web = null; lista = false; clip.saca(); h.postDelayed(new Runnable() { public void run() { if (!isFinishing()) arma(); } }, 300); return true; } });
        marco.addView(web, new FrameLayout.LayoutParams(-1, -1)); web.loadUrl(CASA);
    }
    private static String tipo(String r) { return r.endsWith(".html") ? "text/html" : r.endsWith(".js") ? "application/javascript" : r.endsWith(".css") ? "text/css" : r.endsWith(".woff2") ? "font/woff2" : r.endsWith(".webp") ? "image/webp" : r.endsWith(".jpg") ? "image/jpeg" : r.endsWith(".png") ? "image/png" : r.endsWith(".svg") ? "image/svg+xml" : r.endsWith(".mp4") ? "video/mp4" : r.endsWith(".mp3") ? "audio/mpeg" : "application/octet-stream"; }
    private void js(final String q) { h.post(new Runnable() { public void run() { if (web != null && lista) web.evaluateJavascript(q, null); } }); }
    @Override public void evento(String t, JSONObject o) { js("window.app&&app(" + JSONObject.quote(t) + "," + o + ")"); }
    @Override public void clip(String n, int ms, int d, String q) { evento("clip", Motor.o("n", n, "ms", ms, "d", d, "que", q)); }
    @Override public void voz(String n, String q, int ms) { evento("voz", Motor.o("n", n, "que", q, "ms", ms)); }
    private void mandaBordes() { float d = getResources().getDisplayMetrics().density; js("window.bordes&&bordes(" + bordes[0] / d + "," + bordes[1] / d + "," + bordes[2] / d + "," + bordes[3] / d + "," + tec / d + ")"); }
    private JSONObject estadoRed() { boolean w = false, v = false; try { for (Network n : cm.getAllNetworks()) { NetworkCapabilities q = cm.getNetworkCapabilities(n); if (q == null) continue; if (q.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || q.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) w = true; if (q.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) v = true; } } catch (Exception e) {} String ip = Buscador.red()[0]; return Motor.o("wifi", w || !ip.isEmpty(), "vpn", v, "ip", ip); }
    private void red() { evento("red", estadoRed()); }

    @Override protected void onStart() { super.onStart(); m.salida = this; if (seguia) { clip.sigue(); seguia = false; } if (web != null) web.onResume(); js("window.vuelve&&vuelve()"); red(); }
    @Override protected void onStop() { super.onStop(); seguia = clip.anda(); clip.pausa(); m.bus.para(); if (web != null) web.onPause(); }
    @Override protected void onDestroy() { noReparte(); if (m.salida == this) m.salida = null; if (nc != null) try { cm.unregisterNetworkCallback(nc); } catch (Exception e) {} clip.cierra(); if (web != null) { marco.removeView(web); web.destroy(); web = null; } super.onDestroy(); }
    private void volver() { if (web == null || !lista) { finish(); return; } web.evaluateJavascript("window.atras?atras():false", new android.webkit.ValueCallback<String>() { public void onReceiveValue(String v) { if (!"true".equals(v)) moveTaskToBack(true); } }); }
    @Override public void onBackPressed() { volver(); }

    /** el control es otra aplicacion, que se baja aparte desde la tele. Aca solo se mira si esta, para poder abrirla */
    private static final String CONTROL = "com.orioncodelabs.remote";
    /** version instalada de una app, o 0 si no esta */
    private long codigo(String p) { try { android.content.pm.PackageInfo i = getPackageManager().getPackageInfo(p, 0); return Build.VERSION.SDK_INT >= 28 ? i.getLongVersionCode() : i.versionCode; } catch (PackageManager.NameNotFoundException e) { return 0; } }

    // ---------------- las llaves de Orion ----------------
    /** los unicos tres sitios que esta app sabe abrir: los dos de las llaves y la pagina oficial del control. Van en el navegador de la persona, que ya tiene su cuenta; esta app no ve nada de lo que pasa ahi */
    private static String direccion(String q) { return "google".equals(q) ? "https://aistudio.google.com/apikey" : "groq".equals(q) ? "https://console.groq.com/keys" : "control".equals(q) ? "https://orioncodelabs33.github.io/OrionOS/remote/" : null; }
    private void abreSitio(String q) {
        Bundle b = new Bundle(); b.putBinder("android.support.customtabs.extra.SESSION", null); Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(direccion(q))); // como pestaña encima de la app: con la cruz se vuelve aca
        try { startActivity(new Intent(i).putExtras(b).putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", 0xFF0B1226).putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 1)); } catch (Exception e) { try { startActivity(i); } catch (Exception x) { evento("sitio", Motor.o("q", q)); } }
    }
    /** cuando se copio algo por ultima vez. Que se copio no se lee: eso es de la persona */
    private Object copiado() { try { long t = ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).getPrimaryClipDescription().getTimestamp(); return t > 0 ? (Object) t : JSONObject.NULL; } catch (Exception e) { return JSONObject.NULL; } }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f && web != null) evento("foco", Motor.o("copia", copiado())); }

    // ---------------- caminos para teles sin depuracion ----------------
    private Reparto rep; private static final int GUARDA = 41;
    private synchronized int reparte() { if (rep == null) rep = new Reparto(getAssets(), new Reparto.Oyente() { public void va(String q, int p) { evento("reparto", Motor.o("que", q, "pct", p)); } }); return rep.abre(); }
    private synchronized void noReparte() { if (rep != null) rep.cierra(); }
    /** deja OrionOS.apk donde la persona elija: un pendrive enchufado al celular o una carpeta */
    private void guardaApk() { try { startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(Reparto.TIPO).putExtra(Intent.EXTRA_TITLE, "OrionOS.apk"), GUARDA); } catch (Exception e) { evento("guardado", Motor.o("que", "falla")); } }
    @Override protected void onActivityResult(int q, int r, Intent i) {
        super.onActivityResult(q, r, i); if (q != GUARDA) return; final Uri u = r == RESULT_OK && i != null ? i.getData() : null; if (u == null) { evento("guardado", Motor.o("que", "nada")); return; }
        new Thread(new Runnable() { public void run() { try { long n = m.mide("orion"), h = 0; int c, v = -1; byte[] b = new byte[262144]; InputStream e = getAssets().open(Reparto.ARCHIVO); OutputStream s = getContentResolver().openOutputStream(u, "w"); try { while ((c = e.read(b)) > 0) { s.write(b, 0, c); h += c; int g = (int) (h * 100 / n); if (g != v) { v = g; evento("guardado", Motor.o("que", "va", "pct", g)); } } s.flush(); } finally { e.close(); s.close(); }
            evento("guardado", Motor.o("que", h == n ? "listo" : "falla")); } catch (Exception e) { android.util.Log.w("Orion", "guardar: " + e); evento("guardado", Motor.o("que", "falla")); } } }).start();
    }

    /** lo unico que la pantalla web puede pedir */
    private final class Puente {
        @JavascriptInterface public String estado() { JSONObject o = estadoRed(); try { o.put("teles", m.teles()); o.put("version", getPackageManager().getPackageInfo(getPackageName(), 0).versionName); o.put("sdk", Build.VERSION.SDK_INT); long c = codigo(CONTROL); o.put("remote", c > 0); o.put("remoteV", c); o.put("ultimo", m.ultimo()); o.put("conectada", m.conectada()); o.put("ip0", m.sp.getString("ip", "")); o.put("arcanum", m.mide("arcanum") > 0); } catch (Exception e) {} return o.toString(); }
        @JavascriptInterface public void lista() { h.post(new Runnable() { public void run() { lista = true; mandaBordes(); } }); }
        @JavascriptInterface public String lee(String k) { return m.sp.getString("w_" + k, ""); }
        @JavascriptInterface public void guarda(String k, String v) { m.sp.edit().putString("w_" + k, v).apply(); }
        @JavascriptInterface public void busca() { h.post(new Runnable() { public void run() { m.bus.busca(); } }); }
        @JavascriptInterface public void para() { h.post(new Runnable() { public void run() { m.bus.para(); } }); }
        @JavascriptInterface public void vincula(String ip, int p, String c) { m.vincula(ip, p, c); }
        @JavascriptInterface public void conecta(String ip, int p) { m.conecta(ip, p); }
        @JavascriptInterface public void corta() { m.cancela(); m.corta(); }
        @JavascriptInterface public void revisa(boolean igual) { m.revisa(igual); }
        @JavascriptInterface public void instala(boolean a) { m.instala(a); }
        @JavascriptInterface public void prueba(int s) { m.prueba(s); }
        @JavascriptInterface public void confirma() { m.confirma(); }
        @JavascriptInterface public void deshace(boolean a) { m.deshace(a); }
        @JavascriptInterface public void repara(boolean c) { m.repara(c); }
        @JavascriptInterface public void apagaDepuracion() { m.apagaDepuracion(); }
        @JavascriptInterface public void olvida() { m.olvidaUltimo(); }
        @JavascriptInterface public int reparte() { return Principal.this.reparte(); }
        @JavascriptInterface public void noReparte() { Principal.this.noReparte(); }
        @JavascriptInterface public void guardaApk() { h.post(new Runnable() { public void run() { Principal.this.guardaApk(); } }); }
        @JavascriptInterface public String licencias() { try { return new String(Motor.lee(getAssets().open("licencias.txt")), "UTF-8"); } catch (Exception e) { return ""; } }
        @JavascriptInterface public String respaldo(String k) { return m.textoRespaldo(k); }
        @JavascriptInterface public void comparte(final String t) { h.post(new Runnable() { public void run() { try { startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, "Respaldo de la tele").putExtra(Intent.EXTRA_TEXT, t), "Guardar el respaldo")); } catch (Exception e) {} } }); }
        @JavascriptInterface public void wifi() { h.post(new Runnable() { public void run() { try { startActivity(new Intent(Build.VERSION.SDK_INT >= 29 ? Settings.Panel.ACTION_WIFI : Settings.ACTION_WIFI_SETTINGS)); } catch (Exception e) { try { startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)); } catch (Exception x) {} } } }); }
        @JavascriptInterface public void abreRemote() { h.post(new Runnable() { public void run() { Intent i = getPackageManager().getLaunchIntentForPackage(CONTROL); if (i != null) startActivity(i); } }); }
        /** abre el control derecho en las llaves de Orion, o en Orion si es una version anterior */
        @JavascriptInterface public void abreOrion(final String q) { h.post(new Runnable() { public void run() { Intent i = getPackageManager().getLaunchIntentForPackage(CONTROL); if (i != null) startActivity(i.putExtra("ir", "llaves".equals(q) ? "llaves" : "orion")); } }); }
        @JavascriptInterface public boolean sitio(final String q) { if (direccion(q) == null) return false; h.post(new Runnable() { public void run() { abreSitio(q); } }); return true; }
        @JavascriptInterface public void prendida(final boolean s) { h.post(new Runnable() { public void run() { if (s) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } }); }
        /** lugar del video en puntos de la pantalla web */
        @JavascriptInterface public void clip(final String n, final float x, final float y, final float w, final float a) { h.post(new Runnable() { public void run() { float d = getResources().getDisplayMetrics().density; clip.lugar(Math.round(x * d), Math.round(y * d), Math.round(w * d), Math.round(a * d)); if (n.length() > 0) clip.pone(n); } }); }
        @JavascriptInterface public void clipPausa() { h.post(new Runnable() { public void run() { clip.pausa(); } }); }
        @JavascriptInterface public void clipSigue() { h.post(new Runnable() { public void run() { clip.sigue(); } }); }
        @JavascriptInterface public void clipVe(final int ms) { h.post(new Runnable() { public void run() { clip.ve(ms); } }); }
        @JavascriptInterface public void clipSaca() { h.post(new Runnable() { public void run() { clip.saca(); } }); }
        @JavascriptInterface public void sonido(final boolean s) { h.post(new Runnable() { public void run() { clip.sonido(s); } }); }
        @JavascriptInterface public void voz(final String n) { h.post(new Runnable() { public void run() { clip.di(n); } }); }
        @JavascriptInterface public void calla() { h.post(new Runnable() { public void run() { clip.calla(); } }); }
        @JavascriptInterface public void toca(String t) { try { Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE); if (Build.VERSION.SDK_INT >= 29) v.vibrate(VibrationEffect.createPredefined("roce".equals(t) ? VibrationEffect.EFFECT_TICK : "fuerte".equals(t) ? VibrationEffect.EFFECT_HEAVY_CLICK : "doble".equals(t) ? VibrationEffect.EFFECT_DOUBLE_CLICK : VibrationEffect.EFFECT_CLICK)); else v.vibrate(VibrationEffect.createOneShot("roce".equals(t) ? 7 : 14, VibrationEffect.DEFAULT_AMPLITUDE)); } catch (Exception e) {} }
    }
}
