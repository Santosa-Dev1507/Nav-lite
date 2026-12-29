package com.navlite.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.navlite.R
import com.navlite.model.NavigationData

object WatchNotificationHelper {
    const val CHANNEL_ID = "navlite_navigation"
    const val NOTIFICATION_ID = 5101

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(CHANNEL_ID, "Petunjuk navigasi", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Petunjuk arah Google Maps untuk smartwatch"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun build(context: Context, data: NavigationData): Notification {
        ensureChannel(context)
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("${data.arrow}  ${data.instruction}")
            .setContentText(data.distance ?: "Petunjuk navigasi")
            .setStyle(NotificationCompat.BigTextStyle().bigText(data.notificationText()))
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setOngoing(!data.isDestination)
            .setAutoCancel(false)
            .build()
    }

    fun post(context: Context, data: NavigationData) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, build(context, data))
    }

    fun clear(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
    }
}
