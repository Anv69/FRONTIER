package com.frontier.guardian;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashSet;
import java.util.Set;

public class FrontierAccessibilityService extends AccessibilityService {
    private long lastAction = 0;
    private static final Set<String> SAFE = new HashSet<>();
    static {
        SAFE.add("com.android.systemui"); SAFE.add("com.android.settings"); SAFE.add("com.android.permissioncontroller");
        SAFE.add("com.google.android.permissioncontroller"); SAFE.add("com.android.dialer"); SAFE.add("com.android.phone");
        SAFE.add("com.google.android.dialer"); SAFE.add("com.android.incallui"); SAFE.add("com.android.emergency");
        SAFE.add("com.google.android.apps.nexuslauncher"); SAFE.add("com.android.launcher3");
        SAFE.add("com.sec.android.app.launcher"); SAFE.add("com.miui.home"); SAFE.add("com.oppo.launcher");
        SAFE.add("com.coloros.launcher"); SAFE.add("com.vivo.launcher"); SAFE.add("com.oneplus.launcher");
        SAFE.add("com.huawei.android.launcher"); SAFE.add("com.motorola.launcher3"); SAFE.add("com.asus.launcher");
        SAFE.add("com.frontier.guardian");
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        SharedPreferences prefs = getSharedPreferences("frontier_guardian", MODE_PRIVATE);
        if (!prefs.getBoolean("active", false)) return;
        CharSequence pkgSeq = event.getPackageName(); if (pkgSeq == null) return;
        String pkg = pkgSeq.toString(); if (SAFE.contains(pkg)) return;
        Set<String> selected = prefs.getStringSet("blocked_packages", new HashSet<>());
        boolean allowMode = prefs.getBoolean("allow_mode", false);
        if (allowMode ? selected.contains(pkg) : !selected.contains(pkg)) return;
        long now = SystemClock.elapsedRealtime(); if (now - lastAction < 1800) return; lastAction = now;
        performGlobalAction(GLOBAL_ACTION_HOME);
        try {
            Intent i = new Intent(this, BlockedActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            i.putExtra("blocked_package", pkg); startActivity(i);
        } catch (Exception ignored) { }
    }
    @Override public void onInterrupt() { }
}
