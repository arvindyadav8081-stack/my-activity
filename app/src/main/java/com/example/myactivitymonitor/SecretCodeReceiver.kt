package com.example.myactivitymonitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fires when the code *#*#7246#*#* is dialed in the Phone app's dialer
 * (see android_secret_code host="7246" in AndroidManifest.xml).
 * Since MainActivity has no LAUNCHER icon, this is the only way to open it.
 */
class SecretCodeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val launch = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(launch)
    }
}
