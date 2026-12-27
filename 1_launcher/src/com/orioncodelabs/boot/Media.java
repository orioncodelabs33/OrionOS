package com.orioncodelabs.boot;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;

import java.util.List;

/** "Reproduciendo ahora": lee las sesiones multimedia activas (requiere el acceso a notificaciones de OrionOS). */
final class Media {
    static volatile boolean available;
    static MediaController current;
    static String title = "", artist = "", appName = "", pkg = "";
    static boolean playing; static volatile long pedido, dura;
    /** posicion real en este momento (la sesion la informa solo cuando cambia) */
    static long posicion() { try { PlaybackState s = current.getPlaybackState(); long p = s.getPosition(); if (s.getState() == PlaybackState.STATE_PLAYING) p += (long) ((android.os.SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime()) * s.getPlaybackSpeed()); return Math.max(0, p); } catch (Exception e) { return 0; } }
    static long duracion() { try { return current.getMetadata().getLong(MediaMetadata.METADATA_KEY_DURATION); } catch (Exception e) { return 0; } }
    static Bitmap art;
    private static MediaSessionManager msm;
    private static final MediaController.Callback cb = new MediaController.Callback() {
        public void onPlaybackStateChanged(PlaybackState s) { read(); }
        public void onMetadataChanged(MediaMetadata m) { read(); }
        public void onSessionDestroyed() { pick(null); }
    };
    private static final MediaSessionManager.OnActiveSessionsChangedListener al = new MediaSessionManager.OnActiveSessionsChangedListener() {
        public void onActiveSessionsChanged(List<MediaController> list) { pick(list); }
    };

    static void start(Context c) {
        if (available) return;
        try {
            msm = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            msm.addOnActiveSessionsChangedListener(al, Orion.notifComponent(), new Handler(Looper.getMainLooper()));
            available = true;
            pick(msm.getActiveSessions(Orion.notifComponent()));
        } catch (SecurityException se) { available = false; }
        catch (Exception e) { available = false; }
    }

    static void pick(List<MediaController> list) {
        if (current != null) try { current.unregisterCallback(cb); } catch (Exception ignored) { }
        current = null;
        if (list == null && msm != null) try { list = msm.getActiveSessions(Orion.notifComponent()); } catch (Exception ignored) { }
        if (list != null) {
            for (MediaController m : list) { PlaybackState s = m.getPlaybackState(); if (s != null && s.getState() == PlaybackState.STATE_PLAYING) { current = m; break; } }
            if (current == null && !list.isEmpty()) current = list.get(0);
        }
        if (current != null) current.registerCallback(cb, new Handler(Looper.getMainLooper()));
        read();
    }

    static void read() {
        title = ""; artist = ""; appName = ""; pkg = ""; playing = false; art = null; dura = 0;
        if (current != null) {
            pkg = current.getPackageName();
            try { PackageManager pm = Orion.app.getPackageManager(); appName = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString(); } catch (Exception e) { appName = pkg; }
            MediaMetadata md = current.getMetadata();
            if (md != null) {
                dura = md.getLong(MediaMetadata.METADATA_KEY_DURATION);
                title = nz(md.getString(MediaMetadata.METADATA_KEY_TITLE));
                if (title.isEmpty()) title = nz(md.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE));
                artist = nz(md.getString(MediaMetadata.METADATA_KEY_ARTIST));
                if (artist.isEmpty()) artist = nz(md.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE));
                Bitmap b = md.getBitmap(MediaMetadata.METADATA_KEY_ART);
                if (b == null) b = md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
                if (b == null) b = md.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
                if (b != null) try { art = Bitmap.createScaledBitmap(b, 120, Math.max(1, 120 * b.getHeight() / Math.max(1, b.getWidth())), true); } catch (Exception ignored) { }
            }
            PlaybackState s = current.getPlaybackState();
            playing = s != null && s.getState() == PlaybackState.STATE_PLAYING;
        }
        Historial.mirar(); Orion.emit("media", null);
    }

    static void cmd(String a) {
        if (current == null) return;
        MediaController.TransportControls t = current.getTransportControls();
        switch (a) {
            case "play": t.play(); break;
            case "pause": t.pause(); break;
            case "next": t.skipToNext(); break;
            case "prev": t.skipToPrevious(); break;
            default: if (playing) t.pause(); else t.play();
        }
    }
    static String nz(String s) { return s == null ? "" : s.trim(); }
}
