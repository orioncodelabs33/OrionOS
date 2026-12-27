package com.orioncodelabs.boot;

import android.app.Instrumentation;
import android.view.KeyEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/** Flechas y OK desde el celular en teles con Android anterior al 13, que todavia no los traen de fabrica. */
final class Flechas {
    static boolean mueve(OrionAccessService s, final String k) {
        LauncherActivity l = LauncherActivity.viva; if (l != null && l.hasWindowFocus()) { propia("up".equals(k) ? KeyEvent.KEYCODE_DPAD_UP : "down".equals(k) ? KeyEvent.KEYCODE_DPAD_DOWN : "left".equals(k) ? KeyEvent.KEYCODE_DPAD_LEFT : "right".equals(k) ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_CENTER); return true; }
        try {
            AccessibilityNodeInfo r = s.getRootInActiveWindow(); if (r == null) return false; AccessibilityNodeInfo f = r.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if ("ok".equals(k)) { for (AccessibilityNodeInfo n = f; n != null; n = n.getParent()) if (n.isClickable()) return n.performAction(AccessibilityNodeInfo.ACTION_CLICK); return false; }
            if (f == null) { AccessibilityNodeInfo p = primero(r, 0); return p != null && p.performAction(AccessibilityNodeInfo.ACTION_FOCUS); }
            boolean sigue = "down".equals(k) || "right".equals(k); AccessibilityNodeInfo g = f.focusSearch("up".equals(k) ? View.FOCUS_UP : "down".equals(k) ? View.FOCUS_DOWN : "left".equals(k) ? View.FOCUS_LEFT : View.FOCUS_RIGHT);
            if (g != null && !g.equals(f) && g.performAction(AccessibilityNodeInfo.ACTION_FOCUS)) return true;
            for (AccessibilityNodeInfo p = f.getParent(); p != null; p = p.getParent()) if (p.isScrollable() && p.performAction(sigue ? AccessibilityNodeInfo.ACTION_SCROLL_FORWARD : AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) return true;
        } catch (Exception e) { Orion.log("flechas: " + e); }
        return false;
    }
    /** dentro de OrionOS la tecla entra como si fuera del control */
    private static void propia(final int c) { new Thread(new Runnable() { public void run() { try { new Instrumentation().sendKeyDownUpSync(c); } catch (Exception e) { Orion.log("flechas: " + e); } } }, "flecha").start(); }
    private static AccessibilityNodeInfo primero(AccessibilityNodeInfo n, int h) { if (n == null || h > 40) return null; if (n.isFocusable() && n.isVisibleToUser()) return n; for (int i = 0; i < n.getChildCount(); i++) { AccessibilityNodeInfo r = primero(n.getChild(i), h + 1); if (r != null) return r; } return null; }
}
