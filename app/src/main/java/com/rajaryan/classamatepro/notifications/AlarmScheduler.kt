package com.rajaryan.classmatepro.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class AlarmScheduler(private val context: Context) {

    companion object {
        private const val REMINDER_MINUTES = 15
        private const val REQUEST_CODE_BASE = 2000
    }

    fun scheduleClassReminder(
        subjectName: String,
        dayOfWeek: String,
        startTime: String,
        roomNumber: String,
        notificationId: Int,
        nextWeek: Boolean = false
    ): Boolean {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            return false
        }

        val triggerTime = getNextClassTime(
            dayOfWeek,
            startTime,
            nextWeek
        ) ?: return false

        val reminderTime = triggerTime -
                REMINDER_MINUTES * 60 * 1000L

        if (reminderTime <= System.currentTimeMillis()) {
            return false
        }

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        ).apply {
            putExtra("subjectName", subjectName)
            putExtra("startTime", startTime)
            putExtra("dayOfWeek", dayOfWeek)
            putExtra("roomNumber", roomNumber)
            putExtra("notificationId", notificationId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminderTime,
            pendingIntent
        )

        return true
    }

    fun cancelClassReminder(notificationId: Int) {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + notificationId,
            intent,
            PendingIntent.FLAG_NO_CREATE or
                    PendingIntent.FLAG_IMMUTABLE
        )

        pendingIntent?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    private fun getNextClassTime(
        dayOfWeek: String,
        startTime: String,
        nextWeek: Boolean
    ): Long? {

        val timeParts = startTime
            .uppercase()
            .split(" ")

        if (timeParts.size != 2) return null

        val hourMinute = timeParts[0].split(":")
        if (hourMinute.size != 2) return null

        val hour = hourMinute[0].toIntOrNull() ?: return null
        val minute = hourMinute[1].toIntOrNull() ?: return null

        val calendar = Calendar.getInstance()

        val targetDay = when (dayOfWeek.lowercase()) {
            "sunday" -> Calendar.SUNDAY
            "monday" -> Calendar.MONDAY
            "tuesday" -> Calendar.TUESDAY
            "wednesday" -> Calendar.WEDNESDAY
            "thursday" -> Calendar.THURSDAY
            "friday" -> Calendar.FRIDAY
            "saturday" -> Calendar.SATURDAY
            else -> return null
        }

        var hour24 = hour

        when (timeParts[1]) {
            "AM" -> {
                if (hour == 12) hour24 = 0
            }
            "PM" -> {
                if (hour != 12) hour24 += 12
            }
            else -> return null
        }

        calendar.set(Calendar.HOUR_OF_DAY, hour24)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)

        var daysUntil = (
            targetDay - currentDay + 7
        ) % 7

        calendar.add(Calendar.DAY_OF_YEAR, daysUntil)

        if (nextWeek) {
            calendar.add(Calendar.DAY_OF_YEAR, 7)
        } else if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 7)
        }

        return calendar.timeInMillis
    }
}


