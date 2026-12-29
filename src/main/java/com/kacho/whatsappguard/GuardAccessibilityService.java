package com.kacho.whatsappguard;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

public class GuardAccessibilityService extends AccessibilityService {

    private static final String TARGET_PKG = "com.whatsapp";
    private static final String STORE_PKG = "com.android.vending";
    private static final int REQUIRED_TAPS = 7;
    private static final long MAX_TAP_GAP_MS = 450L;

    private int tapCount = 0;
    private long lastTapTime = 0L;
    private static boolean gateOpen = false;
    private static long gateExpiresAt = 0L;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();

        if (!TARGET_PKG.equals(pkg) && !STORE_PKG.equals(pkg)) {
            return;
        }

        long now = SystemClock.elapsedRealtime();
        if (gateOpen && now < gateExpiresAt) {
            return;
        }
        gateOpen = false;

        if (TARGET_PKG.equals(pkg)) {
            if (now - lastTapTime <= MAX_TAP_GAP_MS) {
                tapCount++;
            } else {
                tapCount = 1;
            }
            lastTapTime = now;

            if (tapCount >= REQUIRED_TAPS) {
                tapCount = 0;
                Intent faceIntent = new Intent(this, FaceGateActivity.class);
                faceIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(faceIntent);
            } else {
                performGlobalAction(GLOBAL_ACTION_HOME);
            }
        }
    }

    public static void grantTemporaryAccess(long durationMs) {
        gateOpen = true;
        gateExpiresAt = SystemClock.elapsedRealtime() + durationMs;
    }

    @Override
    public void onInterrupt() {
    }
}
