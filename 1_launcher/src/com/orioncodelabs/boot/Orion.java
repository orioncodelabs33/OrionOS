package com.orioncodelabs.boot;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.tv.TvContract;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/** Nucleo de OrionOS: estado compartido entre el launcher, el servicio y OrionLink (mismo proceso). */
public final class Orion {
    public static final String VERSION = "8.6";
    static Context app;
    static SharedPreferences prefs;
    static Handler main;
    static JSONObject cfg = new JSONObject();
    static long cfgStamp = -1;

    static volatile String fgPkg = "";
    static volatile boolean cine, launcherVisible;
    static volatile long sleepAt;      // SystemClock.elapsedRealtime() del apagado, 0 = sin temporizador
    static volatile String sharedClip = "";
    static final Map<String, Long> unlocked = new HashMap<>();
    static final LinkedList<String> logs = new LinkedList<>();

    interface Listener { void onOrion(String what, Object data); }
    static final List<Listener> listeners = new CopyOnWriteArrayList<>();

    /** la memoria donde vive launcher.json se abre un momento despues que el resto; antes de eso no se puede leer nada propio */
    static boolean disco(Context c) { try { return android.os.Environment.MEDIA_MOUNTED.equals(android.os.Environment.getExternalStorageState()) && c.getExternalFilesDir(null) != null; } catch (Exception e) { return false; } }
    static synchronized void init(Context c) {
        if (app != null) return;
        app = c.getApplicationContext(); Guardia.init(app);
        prefs = app.getSharedPreferences("orion", Context.MODE_PRIVATE);
        main = new Handler(Looper.getMainLooper());
        sharedClip = prefs.getString("clip", "");
        cfg();
        log("OrionOS " + VERSION + " iniciado");
        Cerebro.init(c);
    }

    // ---------------- eventos y log ----------------
    static void emit(final String what, final Object data) {
        if (main == null) return;
        main.post(new Runnable() { public void run() { for (Listener l : listeners) { try { l.onOrion(what, data); } catch (Exception ignored) { } } } });
    }

    static void log(String s) {
        String line = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date()) + "  " + s;
        synchronized (logs) { logs.add(line); while (logs.size() > 120) logs.removeFirst(); }
        android.util.Log.i("OrionOS", s);
        emit("log", line);
    }

    static List<String> lastLogs(int n) {
        synchronized (logs) { int from = Math.max(0, logs.size() - n); return new LinkedList<>(logs.subList(from, logs.size())); }
    }

    // ---------------- preferencias / modos ----------------
    static boolean flag(String k, boolean def) { return prefs.getBoolean(k, def); }
    static void setFlag(String k, boolean v) { prefs.edit().putBoolean(k, v).apply(); log("ajuste " + k + " = " + v); emit("modes", k); }
    static String str(String k, String def) { return prefs.getString(k, def); }
    static void setStr(String k, String v) { prefs.edit().putString(k, v).apply(); emit("modes", k); }
    static int num(String k, int def) { return prefs.getInt(k, def); }
    static void setNum(String k, int v) { prefs.edit().putInt(k, v).apply(); emit("modes", k); }

    /** modo noche: "auto" (por horario de launcher.json), "on" u "off" */
    static boolean night() {
        String m = str("noche", "auto");
        if ("on".equals(m)) return true;
        if ("off".equals(m)) return false;
        JSONObject n = cfg.optJSONObject("noche");
        int from = hm(n != null ? n.optString("desde", "23:30") : "23:30"), to = hm(n != null ? n.optString("hasta", "07:00") : "07:00");
        Calendar c = Calendar.getInstance();
        int now = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        return from <= to ? (now >= from && now < to) : (now >= from || now < to);
    }
    static int hm(String s) { try { String[] p = s.split(":"); return Integer.parseInt(p[0].trim()) * 60 + Integer.parseInt(p[1].trim()); } catch (Exception e) { return 0; } }
    static boolean guest() { return flag("invitado", false); }
    static boolean dev() { return flag("dev", false); }

    static int sleepMinutesLeft() { return sleepAt == 0 ? 0 : (int) Math.max(0, (sleepAt - SystemClock.elapsedRealtime() + 59999) / 60000); }
    static void setSleepSilently() { /* al apagarse la pantalla el temporizador deja de tener sentido */ if (sleepAt != 0) { sleepAt = 0; emit("sleep", 0); } }
    static void setSleep(int minutes) {
        sleepAt = minutes <= 0 ? 0 : SystemClock.elapsedRealtime() + minutes * 60000L;
        log(minutes <= 0 ? "temporizador cancelado" : "temporizador: " + minutes + " min");
        if (minutes > 0) say("v_timer");
        emit("sleep", minutes);
    }

    // ---------------- configuracion (launcher.json) ----------------
    static File dir() { File d = app.getExternalFilesDir(null); return d != null ? d : app.getFilesDir(); }

    static synchronized JSONObject cfg() {
        File f = new File(dir(), "launcher.json");
        long st = f.exists() ? f.lastModified() : 0;
        if (st == cfgStamp && cfg.length() > 0) return cfg;
        String def = read(app.getResources().openRawResource(R.raw.default_launcher));
        String txt = null;
        try { if (f.exists()) txt = read(new FileInputStream(f)); } catch (Exception ignored) { }
        JSONObject out;
        try {
            JSONObject d = new JSONObject(def);
            if (txt == null) out = d;
            else {
                JSONObject u = new JSONObject(txt);
                if (!u.has("favoritos")) { // formato viejo (OrionOS 3): conservo lo personalizable
                    JSONArray dock = u.optJSONArray("dock");
                    if (dock != null) {
                        JSONArray fav = new JSONArray();
                        for (int i = 0; i < dock.length(); i++) {
                            JSONObject o = dock.optJSONObject(i);
                            if (o == null) continue;
                            String a = o.optString("accion");
                            if ("apps".equals(a) || "ajustes".equals(a) || "intro".equals(a)) continue;
                            fav.put(o);
                        }
                        d.put("favoritos", fav);
                    }
                    for (String k : new String[]{"operador", "clima", "ocultar"}) if (u.has(k)) d.put(k, u.get(k));
                    out = d;
                    txt = null;
                } else out = u;
            }
        } catch (Exception e) {
            log("launcher.json con error de formato: uso el de fabrica");
            try { out = new JSONObject(def); } catch (Exception e2) { out = new JSONObject(); }
        }
        if (txt == null) {
            try (FileOutputStream o = new FileOutputStream(f)) { o.write(out.toString(2).getBytes("UTF-8")); } catch (Exception ignored) { }
            st = f.exists() ? f.lastModified() : 0;
        }
        // cambios pedidos a Orion (color, apps del inicio): van encima de launcher.json mientras el archivo no cambie
        try {
            String pc = prefs.getString("ia_cfg", "");
            if (!pc.isEmpty()) { JSONObject o = new JSONObject(pc); if (o.optLong("_de") == st) { for (Iterator<String> it = o.keys(); it.hasNext(); ) { String k = it.next(); if (!k.startsWith("_")) out.put(k, o.get(k)); } } else prefs.edit().remove("ia_cfg").apply(); }
        } catch (Exception ignored) { }
        cfg = out;
        cfgStamp = st;
        return cfg;
    }

    static Set<String> set(String key, String[] def) {
        Set<String> s = new HashSet<>();
        JSONArray a = cfg.optJSONArray(key);
        if (a != null) for (int i = 0; i < a.length(); i++) s.add(a.optString(i));
        else for (String x : def) s.add(x);
        return s;
    }

    static final String[] CINE_DEF = {"com.netflix.ninja", "com.google.android.youtube.tv", "ar.com.flow.androidtv", "com.disney.disneyplus",
            "com.wbd.stream", "com.spotify.tv.android", "com.google.android.tv.inputplayer", "com.mediatek.wwtv.tvcenter", "com.google.android.youtube.tvkids"};
    static boolean isCinePkg(String p) { return set("apps_cine", CINE_DEF).contains(p); }
    static Set<String> guestApps() { return set("apps_invitado", new String[]{"com.google.android.youtube.tv", "com.netflix.ninja", "com.disney.disneyplus", "ar.com.flow.androidtv"}); }

    static String voiceFor(String pkg) {
        if (pkg == null) return null;
        switch (pkg) {
            case "com.netflix.ninja": return "v_netflix";
            case "com.google.android.youtube.tv": return "v_youtube";
            case "ar.com.flow.androidtv": return "v_flow";
            case "com.disney.disneyplus": return "v_disney";
            case "com.wbd.stream": return "v_hbo";
            case "com.spotify.tv.android": return "v_spotify";
            case "com.android.tv.settings": return "v_ajustes";
        }
        return null;
    }

    // ---------------- voz ----------------
    static MediaPlayer voice;
    static void say(String raw) {
        if (raw == null || !flag("voz", true) || app == null) return;
        int id = app.getResources().getIdentifier(raw, "raw", app.getPackageName());
        if (id == 0) return;
        try {
            if (voice != null) { voice.release(); voice = null; }
            final MediaPlayer mp = MediaPlayer.create(app, id);
            if (mp == null) return;
            float v = (float) cfg.optDouble("voz_volumen", 0.9);
            if (night()) v *= 0.5f;
            mp.setVolume(v, v);
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer m) { m.release(); if (voice == m) voice = null; } });
            voice = mp;
            mp.start();
        } catch (Exception ignored) { }
    }
    static String greetingVoice() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h >= 6 && h < 13 ? "saludo_dia" : h >= 13 && h < 20 ? "saludo_tarde" : "saludo_noche";
    }
    static String greeting() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h >= 6 && h < 13 ? "Buenos días" : h >= 13 && h < 20 ? "Buenas tardes" : "Buenas noches";
    }

    // ---------------- notas / misiones ----------------
    static synchronized JSONArray notes() {
        try { File f = new File(app.getFilesDir(), "notas.json"); if (f.exists()) return new JSONArray(read(new FileInputStream(f))); } catch (Exception ignored) { }
        return new JSONArray();
    }
    static synchronized void saveNotes(JSONArray a) {
        try (FileOutputStream o = new FileOutputStream(new File(app.getFilesDir(), "notas.json"))) { o.write(a.toString().getBytes("UTF-8")); } catch (Exception ignored) { }
        emit("notes", null);
    }
    static synchronized String addNote(String text, String kind, String from) {
        JSONArray a = notes();
        String id = Long.toString(System.currentTimeMillis(), 36);
        try {
            JSONObject n = new JSONObject();
            n.put("id", id); n.put("texto", text.length() > 400 ? text.substring(0, 400) : text);
            n.put("tipo", "mision".equals(kind) ? "mision" : "nota"); n.put("hecha", false);
            n.put("ts", System.currentTimeMillis()); n.put("de", from == null ? "celular" : from);
            a.put(n);
            while (a.length() > 30) a.remove(0);
        } catch (Exception ignored) { }
        saveNotes(a);
        log("nota nueva de " + from);
        return id;
    }
    static synchronized void delNote(String id) {
        JSONArray a = notes(), b = new JSONArray();
        for (int i = 0; i < a.length(); i++) { JSONObject n = a.optJSONObject(i); if (n != null && !id.equals(n.optString("id"))) b.put(n); }
        saveNotes(b);
    }
    static synchronized void toggleNote(String id) {
        JSONArray a = notes();
        for (int i = 0; i < a.length(); i++) { JSONObject n = a.optJSONObject(i); if (n != null && id.equals(n.optString("id"))) try { n.put("hecha", !n.optBoolean("hecha")); } catch (Exception ignored) { } }
        saveNotes(a);
    }

    static void setClip(String text) {
        sharedClip = text == null ? "" : text;
        prefs.edit().putString("clip", sharedClip).apply();
        try { ((ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("OrionLink", sharedClip)); } catch (Exception ignored) { }
        emit("clip", sharedClip);
    }

    // ---------------- PIN ----------------
    static boolean hasPin() { return prefs.contains("pin_hash"); }
    static String hash(String pin) {
        try {
            String salt = prefs.getString("pin_salt", null);
            if (salt == null) { byte[] b = new byte[16]; new SecureRandom().nextBytes(b); salt = hex(b); prefs.edit().putString("pin_salt", salt).apply(); }
            return hex(MessageDigest.getInstance("SHA-256").digest((salt + ":" + pin).getBytes("UTF-8")));
        } catch (Exception e) { return ""; }
    }
    static boolean checkPin(String pin) { return hasPin() && hash(pin).equals(prefs.getString("pin_hash", "")); }
    static void setPin(String pin) {
        if (pin == null) prefs.edit().remove("pin_hash").remove("pin_salt").putStringSet("bloqueadas", new HashSet<String>()).putBoolean("pin_encender", false).apply();
        else prefs.edit().putString("pin_hash", hash(pin)).apply();
        log(pin == null ? "PIN eliminado" : "PIN configurado");
        emit("modes", "pin");
    }
    static Set<String> locked() { return new HashSet<>(prefs.getStringSet("bloqueadas", new HashSet<String>())); }
    static boolean isLocked(String pkg) { return hasPin() && locked().contains(pkg); }
    static void setLocked(String pkg, boolean on) { Set<String> s = locked(); if (on) s.add(pkg); else s.remove(pkg); prefs.edit().putStringSet("bloqueadas", s).apply(); emit("modes", "lock"); }
    static boolean isUnlocked(String pkg) { Long t = unlocked.get(pkg); return t != null && SystemClock.elapsedRealtime() < t; }
    static void unlock(String pkg) { unlocked.put(pkg, SystemClock.elapsedRealtime() + 10 * 60000L); }

    // ---------------- acciones comunes (launcher, servicio y celular) ----------------
    static boolean openApp(Context c, String pkg) {
        PackageManager pm = c.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        if (i == null) return false;
        return start(c, i);
    }
    static boolean switchInput(Context c, String input) {
        if (input == null || input.isEmpty()) { log("esta TV no tiene esa entrada"); return false; }
        return start(c, new Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(input)));
    }
    static String pcInput() { return Tele.pc(); }
    static boolean start(Context c, Intent i) {
        try { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); c.startActivity(i); return true; }
        catch (ActivityNotFoundException e) { log("no se pudo abrir " + i); return false; }
        catch (Exception e) { log("error al abrir: " + e.getMessage()); return false; }
    }
    static void home(Context c, String extraKey, String extraVal) {
        if (Guardia.pausada(c)) return;
        Intent i = new Intent(c, LauncherActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        if (extraKey != null) i.putExtra(extraKey, extraVal);
        try { c.startActivity(i); } catch (Exception ignored) { }
    }
    static void volume(int dir) {
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        int flags = AudioManager.FLAG_SHOW_UI;
        if (dir == 0) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, flags);
        else am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, flags);
        emit("volume", null);
    }
    static void setVolumePct(int pct) {
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(max * Math.max(0, Math.min(100, pct)) / 100f), AudioManager.FLAG_SHOW_UI);
        emit("volume", null);
    }

    static JSONArray macros() { JSONArray a = cfg.optJSONArray("macros"); return a == null ? new JSONArray() : a; }

    /** atajos: lista de pasos simples definidos en launcher.json */
    static void runMacro(final Context c, String id) {
        JSONObject m = null;
        JSONArray a = macros();
        for (int i = 0; i < a.length(); i++) if (id.equals(a.optJSONObject(i).optString("id"))) m = a.optJSONObject(i);
        if (m == null) return;
        log("atajo: " + m.optString("titulo"));
        final JSONArray steps = m.optJSONArray("pasos");
        if (steps == null) return;
        long t = 0;
        for (int i = 0; i < steps.length(); i++) {
            final JSONObject s = steps.optJSONObject(i);
            if (s == null) continue;
            if ("esperar".equals(s.optString("accion"))) { t += s.optLong("ms", 500); continue; }
            main.postDelayed(new Runnable() { public void run() { step(c, s); } }, t);
            t += 150;
        }
    }
    static void step(Context c, JSONObject s) {
        String a = s.optString("accion");
        switch (a) {
            case "abrir": openApp(c, s.optString("paquete")); say(voiceFor(s.optString("paquete"))); break;
            case "pc": say("v_pc"); switchInput(c, pcInput()); break;
            case "entrada": switchInput(c, s.optString("entrada")); break;
            case "volumen": setVolumePct(s.optInt("nivel", 30)); break;
            case "temporizador": setSleep(s.optInt("min", 30)); break;
            case "noche": setStr("noche", s.optBoolean("on", true) ? "on" : "off"); if (s.optBoolean("on", true)) say("v_noche"); break;
            case "inicio": home(c, null, null); break;
            case "escritorio": home(c, "desk", String.valueOf(s.optInt("n", 1))); break;
            case "media": Media.cmd(s.optString("cmd", "toggle")); break;
        }
    }

    // ---------------- utilidades ----------------
    static String read(InputStream in) {
        try (InputStream i = in; ByteArrayOutputStream b = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192]; int n;
            while ((n = i.read(buf)) > 0) b.write(buf, 0, n);
            return b.toString("UTF-8");
        } catch (Exception e) { return "{}"; }
    }
    static String hex(byte[] b) { StringBuilder s = new StringBuilder(); for (byte x : b) s.append(String.format("%02x", x)); return s.toString(); }
    static String token() { byte[] b = new byte[12]; new SecureRandom().nextBytes(b); return hex(b); }
    static String ago(long ts) {
        long s = (System.currentTimeMillis() - ts) / 1000;
        if (s < 60) return "recién"; if (s < 3600) return "hace " + s / 60 + " min";
        if (s < 86400) return "hace " + s / 3600 + " h"; return "hace " + s / 86400 + " d";
    }
    static JSONObject obj(Object... kv) {
        JSONObject o = new JSONObject();
        for (int i = 0; i + 1 < kv.length; i += 2) try { o.put((String) kv[i], kv[i + 1]); } catch (Exception ignored) { }
        return o;
    }
    static Iterator<String> keys(JSONObject o) { return o.keys(); }
    static String setting(String k) { try { return Settings.Global.getString(app.getContentResolver(), k); } catch (Exception e) { return null; } }
    static ComponentName notifComponent() { return new ComponentName(app, OrionNotifService.class); }
    static Uri res(int id) { return Uri.parse("android.resource://" + app.getPackageName() + "/" + id); }
}
