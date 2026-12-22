package com.example.myactivitymonitor

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

/**
 * Watches which app comes to the foreground. If it is marked as a game
 * (Play Store "game" category) and auto-block is on, or it's in the
 * manually blocked list, sends the user straight back to the home screen.
 *
 * Needs to be turned on once by the phone's owner in
 * Settings > Accessibility > Device Report.
 */
class GameBlockerService : AccessibilityService() {

    private var homePackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        homePackage = resolveHomePackage()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == homePackage) return
        if (isBlocked(pkg)) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            Toast.makeText(applicationContext, "This app is blocked on this phone", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInterrupt() {}

    private fun resolveHomePackage(): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName
    }

    private fun isBlocked(pkg: String): Boolean {
        val prefs = getSharedPreferences(MainActivity.PREFS_BLOCKER, Context.MODE_PRIVATE)
        val manual = prefs.getStringSet(MainActivity.KEY_BLOCKED, emptySet()) ?: emptySet()
        if (pkg in manual) return true

        val autoGames = prefs.getBoolean(MainActivity.KEY_AUTO_GAMES, true)
        if (!autoGames) return false

        return try {
            val info = packageManager.getApplicationInfo(pkg, 0)
            info.category == ApplicationInfo.CATEGORY_GAME
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
}
