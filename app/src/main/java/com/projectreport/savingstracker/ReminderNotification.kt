package com.projectreport.savingstracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** The daily reminder notification: "Time to save". */
object ReminderNotification {

    private const val CHANNEL_ID = "daily_reminder"
    private const val NOTIFICATION_ID = 1

    /** Shows the reminder for the active challenge. Tapping it opens Home. */
    fun show(context: Context, goalName: String, streak: Int) {
        // On Android 13+ the user must allow notifications; without that, nothing can be shown
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        createChannel(context)

        val text = if (streak == 0) {
            "Tap a cell for $goalName to start your streak."
        } else {
            "Tap a cell for $goalName to keep your $streak-day streak."
        }

        // Opens Home when the notification is tapped
        val openHome = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Time to save")
            .setContentText(text)
            .setContentIntent(openHome)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    /**
     * Android 8+ groups notifications into channels that users can switch off one by one
     * in the app's settings. Creating a channel that already exists does nothing.
     */
    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "A daily nudge to save, on days you haven't saved yet"
            }
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
