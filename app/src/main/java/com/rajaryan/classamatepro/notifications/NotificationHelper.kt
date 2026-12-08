
package com.rajaryan.classmatepro.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "class_reminders"
        const val CHANNEL_NAME = "Class Reminders"
        const val CHANNEL_DESCRIPTION =
            "Notifications for upcoming VIT classes"
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun showClassNotification(
        subjectName: String,
        startTime: String,
        roomNumber: String,
        notificationId: Int
    ) {

        // Check Android 13+ notification permission
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        // Ensure notification channel exists
        createNotificationChannel()

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Upcoming Class: $subjectName")
            .setContentText(
                "Starts at $startTime | Room: $roomNumber"
            )
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "Subject: $subjectName\n" +
                                "Start Time: $startTime\n" +
                                "Room: $roomNumber"
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            notificationId,
            notification
        )
    }
}
