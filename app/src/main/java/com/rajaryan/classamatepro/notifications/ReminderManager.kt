package com.rajaryan.classmatepro.notifications

import com.rajaryan.classmatepro.repository.TimetableRepository

class ReminderManager(
    private val alarmScheduler: AlarmScheduler
) {

    fun scheduleAllClassReminders(): Int {

        var scheduledCount = 0

        // Schedule Monday to Friday
        TimetableRepository.weeklySchedule.forEachIndexed {
            index, classSchedule ->

            val notificationId =
                getDayId(classSchedule.dayOfWeek) + index

            val scheduled = alarmScheduler.scheduleClassReminder(
                subjectName = classSchedule.subjectName,
                dayOfWeek = classSchedule.dayOfWeek,
                startTime = classSchedule.startTime,
                roomNumber = classSchedule.roomNumber,
                notificationId = notificationId
            )

            if (scheduled) {
                scheduledCount++
            }
        }

        // Schedule Saturday using the selected VIT day order
        val saturdayClasses =
            TimetableRepository.getSaturdayClasses(
                TimetableRepository.selectedSaturdayOrder
            )

        saturdayClasses.forEachIndexed { index, classSchedule ->

            val notificationId = 7000 + index

            val scheduled = alarmScheduler.scheduleClassReminder(
                subjectName = classSchedule.subjectName,
                dayOfWeek = "Saturday",
                startTime = classSchedule.startTime,
                roomNumber = classSchedule.roomNumber,
                notificationId = notificationId
            )

            if (scheduled) {
                scheduledCount++
            }
        }

        return scheduledCount
    }

    private fun getDayId(day: String): Int {
        return when (day.lowercase()) {
            "monday" -> 1000
            "tuesday" -> 2000
            "wednesday" -> 3000
            "thursday" -> 4000
            "friday" -> 5000
            else -> 6000
        }
    }
}
