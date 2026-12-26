package com.local.biolock

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AppWatchService : AccessibilityService() {

    companion object {
        var unlockedPackage: String? = null
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        // Ignore the fingerprint prompt screen itself
        if (pkg == packageName && event.className?.toString() == LockActivity::class.java.name) return

        // Ignore system overlays (keyboard, volume bar, biometric dialog) so they don't reset your unlock
        if (pkg == "com.android.systemui" || pkg == "android" || pkg.contains("inputmethod")) return

        val prefs = getSharedPreferences("biolock_prefs", Context.MODE_PRIVATE)
        val lockedApps = prefs.getStringSet("locked_apps", emptySet()) ?: emptySet()

        if (pkg == packageName || lockedApps.contains(pkg)) {
            if (unlockedPackage != pkg) {
                val intent = Intent(this, LockActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra("TARGET_PKG", pkg)
                }
                startActivity(intent)
            }
        } else {
            // Only reset when you genuinely switch to a different unlocked app or home launcher
            unlockedPackage = null
        }
    }

    override fun onInterrupt() {}
}
