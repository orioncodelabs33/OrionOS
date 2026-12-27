package com.orioncodelabs.boot;

import android.app.ActivityManager;
import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Build;
import android.os.Debug;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;
import android.os.SystemClock;
import android.view.Display;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.Locale;

/** Estado del televisor. Lo que el sistema no deja leer vuelve con un fallback claro. */
final class Sys {
    static final String[] THERMAL = {"Normal", "Leve", "Moderado", "Severo", "Crítico", "Emergencia", "Apagado"};
    static BluetoothA2dp a2dp;

    static JSONObject thermal(Context c) {
        JSONObject o = new JSONObject();
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            int st = Build.VERSION.SDK_INT >= 29 ? pm.getCurrentThermalStatus() : 0;
            o.put("estado", st);
            o.put("nombre", THERMAL[Math.max(0, Math.min(6, st))]);
            if (Build.VERSION.SDK_INT >= 30) { float hr = pm.getThermalHeadroom(10); if (!Float.isNaN(hr)) o.put("margen", hr); }
            float best = -1; String type = "";
            File[] zones = new File("/sys/class/thermal").listFiles();
            if (zones != null) for (File z : zones) {
                if (!z.getName().startsWith("thermal_zone")) continue;
                try (BufferedReader br = new BufferedReader(new FileReader(new File(z, "temp")))) {
                    float v = Float.parseFloat(br.readLine().trim());
                    if (v > 1000) v /= 1000f;
                    if (v > 15 && v < 120 && v > best) {
                        best = v;
                        try (BufferedReader tb = new BufferedReader(new FileReader(new File(z, "type")))) { type = tb.readLine(); } catch (Exception ignored) { }
                    }
                } catch (Exception ignored) { }
            }
            if (best > 0) { o.put("temp", best); o.put("sensor", type); }
        } catch (Exception ignored) { }
        return o;
    }

    static JSONObject mem(Context c) {
        JSONObject o = new JSONObject();
        try {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(mi);
            o.put("libre", mi.availMem); o.put("total", mi.totalMem); o.put("umbral", mi.threshold); o.put("baja", mi.lowMemory);
            o.put("alerta", mi.lowMemory || mi.availMem < mi.threshold * 1.25 || mi.availMem < 150L * 1048576);
            o.put("orion", Debug.getPss() * 1024L);
        } catch (Exception ignored) { }
        return o;
    }

    static long[] storage() {
        try { StatFs fs = new StatFs(Environment.getDataDirectory().getPath()); return new long[]{fs.getTotalBytes(), fs.getAvailableBytes()}; }
        catch (Exception e) { return new long[]{1, 0}; }
    }

    static JSONArray inputs(Context c) {
        JSONArray a = new JSONArray();
        try {
            TvInputManager tim = (TvInputManager) c.getSystemService(Context.TV_INPUT_SERVICE);
            List<TvInputInfo> list = tim.getTvInputList();
            for (TvInputInfo i : list) {
                if (i.getType() != TvInputInfo.TYPE_HDMI) continue;
                JSONObject o = new JSONObject();
                String id = i.getId();
                o.put("id", id);
                CharSequence lab = i.loadLabel(c);
                o.put("nombre", lab == null ? id : lab.toString());
                o.put("hijo", i.getParentId() != null);
                int st = tim.getInputState(id);
                o.put("estado", st == TvInputManager.INPUT_STATE_CONNECTED ? "Conectado" : st == TvInputManager.INPUT_STATE_CONNECTED_STANDBY ? "En reposo" : "Sin señal");
                o.put("conectado", st != TvInputManager.INPUT_STATE_DISCONNECTED);
                o.put("pc", id.equals(Orion.pcInput()));
                a.put(o);
            }
        } catch (Exception e) { Orion.log("entradas: " + e.getMessage()); }
        return a;
    }

    static void initBt(Context c) {
        try {
            BluetoothAdapter ad = ((BluetoothManager) c.getSystemService(Context.BLUETOOTH_SERVICE)).getAdapter();
            if (ad != null) ad.getProfileProxy(c, new BluetoothProfile.ServiceListener() {
                public void onServiceConnected(int p, BluetoothProfile prox) { if (p == BluetoothProfile.A2DP) a2dp = (BluetoothA2dp) prox; }
                public void onServiceDisconnected(int p) { a2dp = null; }
            }, BluetoothProfile.A2DP);
        } catch (Exception ignored) { }
    }

    static JSONObject bluetooth(Context c) {
        JSONObject o = new JSONObject();
        JSONArray a = new JSONArray();
        try {
            BluetoothManager bm = (BluetoothManager) c.getSystemService(Context.BLUETOOTH_SERVICE);
            BluetoothAdapter ad = bm.getAdapter();
            o.put("activo", ad != null && ad.isEnabled());
            if (ad != null && ad.isEnabled()) {
                List<BluetoothDevice> gatt = bm.getConnectedDevices(BluetoothProfile.GATT);
                List<BluetoothDevice> audio = a2dp != null ? a2dp.getConnectedDevices() : null;
                for (BluetoothDevice d : ad.getBondedDevices()) {
                    JSONObject x = new JSONObject();
                    String n = d.getName();
                    x.put("nombre", n == null ? d.getAddress() : n);
                    BluetoothClass bc = d.getBluetoothClass();
                    int major = bc == null ? 0 : bc.getMajorDeviceClass();
                    x.put("tipo", major == BluetoothClass.Device.Major.AUDIO_VIDEO ? "audio" : major == BluetoothClass.Device.Major.PERIPHERAL ? "control" : major == BluetoothClass.Device.Major.PHONE ? "celular" : "otro");
                    x.put("conectado", (gatt != null && gatt.contains(d)) || (audio != null && audio.contains(d)));
                    a.put(x);
                }
            }
            o.put("permiso", true);
        } catch (SecurityException se) { try { o.put("permiso", false); } catch (Exception ignored) { } }
        catch (Exception ignored) { }
        try { o.put("equipos", a); } catch (Exception ignored) { }
        return o;
    }

    static JSONObject audio(Context c) {
        JSONObject o = new JSONObject();
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            int v = am.getStreamVolume(AudioManager.STREAM_MUSIC), max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            o.put("volumen", max == 0 ? 0 : Math.round(100f * v / max));
            o.put("mute", am.isStreamMute(AudioManager.STREAM_MUSIC));
            o.put("fijo", am.isVolumeFixed());
            String out = "Parlantes de la TV";
            for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
                int t = d.getType();
                if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) { out = "Bluetooth · " + d.getProductName(); break; }
                if (t == AudioDeviceInfo.TYPE_HDMI_ARC || (Build.VERSION.SDK_INT >= 30 && t == AudioDeviceInfo.TYPE_HDMI_EARC)) out = "Barra de sonido (ARC)";
            }
            o.put("salida", out);
        } catch (Exception ignored) { }
        return o;
    }

    static JSONObject device(Context c) {
        JSONObject o = new JSONObject();
        try {
            o.put("modelo", Build.MANUFACTURER + " " + Build.MODEL);
            o.put("android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
            o.put("chip", Build.VERSION.SDK_INT >= 31 ? Build.SOC_MANUFACTURER + " " + Build.SOC_MODEL : Build.HARDWARE);
            Display d = ((DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE)).getDisplay(Display.DEFAULT_DISPLAY);
            Display.Mode m = d.getMode();
            o.put("pantalla", m.getPhysicalWidth() + "×" + m.getPhysicalHeight() + " · " + Math.round(m.getRefreshRate()) + " Hz");
            StringBuilder hdr = new StringBuilder();
            Display.HdrCapabilities hc = d.getHdrCapabilities();
            if (hc != null) for (int t : hc.getSupportedHdrTypes()) hdr.append(hdr.length() > 0 ? ", " : "").append(t == 1 ? "Dolby Vision" : t == 2 ? "HDR10" : t == 3 ? "HLG" : t == 4 ? "HDR10+" : "HDR");
            o.put("hdr", hdr.length() == 0 ? "No" : hdr.toString());
            long up = SystemClock.elapsedRealtime() / 60000L;
            o.put("encendida", up >= 1440 ? (up / 1440) + " d " + (up % 1440) / 60 + " h" : (up / 60) + " h " + (up % 60) + " min");
        } catch (Exception ignored) { }
        return o;
    }

    static String gb(long b) { return String.format(Locale.ROOT, "%.1f", b / 1073741824f).replace('.', ','); }
}
