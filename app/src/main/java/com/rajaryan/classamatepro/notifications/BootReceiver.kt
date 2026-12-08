package com.rajaryan.classmatepro.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rajaryan.classmatepro.repository.TimetableRepository

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

            TimetableRepository.loadSelectedSaturdayOrder(context)

            val alarmScheduler = AlarmScheduler(context)

            val reminderManager = ReminderManager(
                alarmScheduler
            )

            reminderManager.scheduleAllClassReminders()
        }
    }
}

