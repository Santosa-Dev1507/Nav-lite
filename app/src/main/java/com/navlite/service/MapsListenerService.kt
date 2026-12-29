package com.navlite.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.navlite.notification.WatchNotificationHelper
import com.navlite.parser.NavigationParser

class MapsListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        getSharedPreferences("navlite", MODE_PRIVATE).edit().putBoolean("listener_connected", true).apply()
    }

    override fun onListenerDisconnected() {
        getSharedPreferences("navlite", MODE_PRIVATE).edit().putBoolean("listener_connected", false).apply()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != GOOGLE_MAPS_PACKAGE) return
        val extras = sbn.notification.extras ?: return
        val parts = mutableListOf<String>()
        listOf(
            android.app.Notification.EXTRA_TITLE,
            android.app.Notification.EXTRA_TEXT,
            android.app.Notification.EXTRA_BIG_TEXT,
            android.app.Notification.EXTRA_SUB_TEXT,
            android.app.Notification.EXTRA_SUMMARY_TEXT,
            android.app.Notification.EXTRA_INFO_TEXT
        ).forEach { key -> extras.getCharSequence(key)?.toString()?.let(parts::add) }
        extras.getCharSequenceArray(android.app.Notification.EXTRA_TEXT_LINES)?.forEach { parts.add(it.toString()) }

        val parsed = NavigationParser.parse(parts) ?: return
        val fingerprint = "${parsed.instruction}|${parsed.distance}|${parsed.road}"
        val prefs = getSharedPreferences("navlite", MODE_PRIVATE)
        if (prefs.getString("last_fingerprint", null) != fingerprint || parsed.isDestination) {
            WatchNotificationHelper.post(this, parsed)
            prefs.edit()
                .putString("last_fingerprint", fingerprint)
                .putString("last_instruction", parsed.instruction)
                .putString("last_distance", parsed.distance ?: "")
                .putString("last_road", parsed.road ?: "")
                .putLong("last_update", System.currentTimeMillis())
                .putBoolean("last_seen", true)
                .apply()
        }
        if (parsed.isDestination) prefs.edit().putString("last_fingerprint", null).apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == GOOGLE_MAPS_PACKAGE) {
            // Maps may replace its notification during a route update. Clear only the
            // current mirrored card; a subsequent Maps update will post it again.
            WatchNotificationHelper.clear(this)
            getSharedPreferences("navlite", MODE_PRIVATE).edit()
                .putString("last_instruction", "Belum ada navigasi")
                .putString("last_distance", "")
                .putString("last_road", "")
                .putBoolean("last_seen", false)
                .apply()
        }
    }

    companion object { private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps" }
}
