package com.rajaryan.classmatepro.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val subjectName = intent.getStringExtra("subjectName")
        val startTime = intent.getStringExtra("startTime")
        val dayOfWeek = intent.getStringExtra("dayOfWeek")
        val roomNumber = intent.getStringExtra("roomNumber") ?: "Not specified"
        val notificationId = intent.getIntExtra("notificationId", 1001)

        if (
            subjectName.isNullOrBlank() ||
            startTime.isNullOrBlank() ||
            dayOfWeek.isNullOrBlank()
        ) {
            return
        }

        NotificationHelper(context).showClassNotification(
            subjectName = subjectName,
            startTime = startTime,
            roomNumber = roomNumber,
            notificationId = notificationId
        )

        // Schedule the next weekly reminder
        AlarmScheduler(context).scheduleClassReminder(
            subjectName = subjectName,
            dayOfWeek = dayOfWeek,
            startTime = startTime,
            roomNumber = roomNumber,
            notificationId = notificationId,
            nextWeek = true
        )
    }
}
