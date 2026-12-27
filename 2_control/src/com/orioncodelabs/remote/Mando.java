package com.orioncodelabs.remote;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;

/** El mando de ARCANUM: la pagina la sirve el juego desde la TV (puerto 8733). Pantalla completa, acostada y con vibracion. */
public class Mando extends Activity {
    WebView web; TextView aviso; String ip; volatile boolean vivo = true; long atras; final Handler ui = new Handler(Looper.getMainLooper());

    /** solo direcciones privadas, escritas con numeros */
    static boolean casa(String ip) { try { return ip != null && ip.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}") && InetAddress.getByName(ip).isSiteLocalAddress(); } catch (Exception e) { return false; } }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); if (android.os.Build.VERSION.SDK_INT >= 33) MainActivity.Atras.pone(this, new Runnable() { public void run() { volver(); } });
        ip = getIntent().getStringExtra("ip"); if (!casa(ip)) { finish(); return; }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        FrameLayout f = new FrameLayout(this); f.setBackgroundColor(0xFF0B0910);
        web = new WebView(this); web.setBackgroundColor(0xFF0B0910); web.setOverScrollMode(View.OVER_SCROLL_NEVER); web.setVisibility(View.INVISIBLE); web.setHapticFeedbackEnabled(false); web.setLongClickable(false);
        WebSettings s = web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setTextZoom(100); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.addJavascriptInterface(new Puente(), "Orion");
        web.setWebViewClient(new WebViewClient() {
            boolean mal;
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return !String.valueOf(r.getUrl()).startsWith("http://" + ip + ":8733/"); }
            @Override public void onPageStarted(WebView v, String u, android.graphics.Bitmap i) { mal = false; }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) { if (r.isForMainFrame()) { mal = true; v.setVisibility(View.INVISIBLE); aviso.setVisibility(View.VISIBLE); ui.postDelayed(new Runnable() { public void run() { espera(); } }, 900); } }
            /** si Android cierra esta vista para liberar memoria, se rehace la pantalla del mando en vez de cerrarse la app */
            @Override public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) { Falla.anota(Mando.this, "La pantalla del mando se cerró y se rehizo"); vivo = false; try { ((android.view.ViewGroup) v.getParent()).removeView(v); v.destroy(); } catch (Exception ignored) { } if (web == v) web = null; ui.post(new Runnable() { public void run() { if (!isFinishing()) recreate(); } }); return true; }
            @Override public void onPageFinished(WebView v, String u) { if (!mal) { v.setVisibility(View.VISIBLE); aviso.setVisibility(View.GONE); } }
        });
        f.addView(web, new FrameLayout.LayoutParams(-1, -1));
        aviso = new TextView(this); aviso.setTextColor(Color.parseColor("#FFE2A0")); aviso.setTextSize(19); aviso.setGravity(Gravity.CENTER); aviso.setText("ARCANUM\n\nAbriendo el juego en la TV…"); f.addView(aviso, new FrameLayout.LayoutParams(-1, -1));
        setContentView(f); completa(); espera();
    }
    /** prueba la puerta del juego hasta que la TV termine de abrirlo */
    void espera() {
        new Thread(new Runnable() { public void run() {
            long t0 = System.currentTimeMillis(); boolean avise = false;
            while (vivo) {
                try (Socket k = new Socket()) { k.connect(new InetSocketAddress(ip, 8733), 900); ui.post(new Runnable() { public void run() { if (vivo && web != null) web.loadUrl("http://" + ip + ":8733/"); } }); return; } catch (Exception e) { }
                if (!avise && System.currentTimeMillis() - t0 > 25000) { avise = true; ui.post(new Runnable() { public void run() { aviso.setText("ARCANUM\n\nLa TV todavía no abrió el juego.\nAbrilo desde el launcher: esta pantalla se conecta sola."); } }); }
                try { Thread.sleep(700); } catch (InterruptedException e) { return; }
            }
        } }, "mando").start();
    }
    void completa() { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE); }
    @Override public void onWindowFocusChanged(boolean c) { super.onWindowFocusChanged(c); if (c) completa(); }
    @Override public void onBackPressed() { volver(); }
    private void volver() { if (System.currentTimeMillis() - atras < 2200) { finish(); return; } atras = System.currentTimeMillis(); Toast.makeText(this, "Tocá otra vez para salir del mando", Toast.LENGTH_SHORT).show(); }
    @Override protected void onPause() { super.onPause(); if (web != null) web.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); completa(); }
    @Override protected void onDestroy() { vivo = false; if (web != null) { web.loadUrl("about:blank"); web.destroy(); } super.onDestroy(); }

    class Puente {
        @JavascriptInterface public void vibra(int ms) {
            try { Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE); int m = Math.max(8, Math.min(600, ms)); if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(m, m > 90 ? 255 : m > 30 ? 190 : 110)); else v.vibrate(m); } catch (Exception ignored) { }
        }
    }
}
