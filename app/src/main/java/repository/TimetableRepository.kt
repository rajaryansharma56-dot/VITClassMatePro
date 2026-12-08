
package com.rajaryan.classmatepro.repository

import android.content.Context

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.rajaryan.classmatepro.data.model.ClassSchedule

object TimetableRepository {

    // Shared Saturday day-order selection
    var selectedSaturdayOrder by mutableStateOf("Monday")

    // Complete weekly timetable
    val weeklySchedule = listOf(

        // MONDAY

        ClassSchedule(
            "Digital Electronics", "Monday",
            "08:00 AM", "08:50 AM",
            "ETH", "A1+TA1", "TT414"
        ),

        ClassSchedule(
            "Analog Electronics", "Monday",
            "09:00 AM", "09:50 AM",
            "ETH", "F1+TF1", "TT413"
        ),

        ClassSchedule(
            "Chemistry for Electrical and Electronics Engineering",
            "Monday", "10:00 AM", "10:50 AM",
            "ETH", "D1+TD1", "TT404"
        ),

        ClassSchedule(
            "Technical English Communication", "Monday",
            "11:00 AM", "11:50 AM",
            "ETH", "B1+TB1", "MB224"
        ),

        ClassSchedule(
            "Linear Algebra", "Monday",
            "12:00 PM", "12:50 PM",
            "ETH", "G1+TG1", "TT413"
        ),

        ClassSchedule(
            "Chemistry for Electrical and Electronics Engineering",
            "Monday", "02:00 PM", "03:40 PM",
            "ELA", "L31+L32", "SMVG027"
        ),

        // TUESDAY

        ClassSchedule(
            "Technical English Communication", "Tuesday",
            "08:00 AM", "08:50 AM",
            "ETH", "B1+TB1", "MB224"
        ),

        ClassSchedule(
            "Linear Algebra", "Tuesday",
            "09:00 AM", "09:50 AM",
            "ETH", "G1+TG1", "TT413"
        ),

        ClassSchedule(
            "Signals and Systems", "Tuesday",
            "11:00 AM", "11:50 AM",
            "TH", "C1+TC1+TCC1", "TT414"
        ),

        // WEDNESDAY

        ClassSchedule(
            "Signals and Systems", "Wednesday",
            "08:00 AM", "08:50 AM",
            "TH", "C1+TC1+TCC1", "TT414"
        ),

        ClassSchedule(
            "Digital Electronics", "Wednesday",
            "09:00 AM", "09:50 AM",
            "ETH", "A1+TA1", "TT414"
        ),

        ClassSchedule(
            "Analog Electronics", "Wednesday",
            "10:00 AM", "10:50 AM",
            "ETH", "F1+TF1", "TT413"
        ),

        ClassSchedule(
            "Technical English Communication", "Wednesday",
            "03:51 PM", "05:30 PM",
            "ELA", "L45+L46", "TT306"
        ),

        // THURSDAY

        ClassSchedule(
            "Chemistry for Electrical and Electronics Engineering",
            "Thursday", "08:00 AM", "08:50 AM",
            "ETH", "D1+TD1", "TT404"
        ),

        ClassSchedule(
            "Technical English Communication", "Thursday",
            "09:00 AM", "09:50 AM",
            "ETH", "B1+TB1", "MB224"
        ),

        ClassSchedule(
            "Linear Algebra", "Thursday",
            "10:00 AM", "10:50 AM",
            "ETH", "G1+TG1", "TT413"
        ),

        ClassSchedule(
            "Signals and Systems", "Thursday",
            "12:00 PM", "12:50 PM",
            "TH", "C1+TC1+TCC1", "TT414"
        ),

        ClassSchedule(
            "Digital Electronics", "Thursday",
            "02:00 PM", "03:40 PM",
            "ELA", "L49+L50", "TT128"
        ),

        ClassSchedule(
            "Analog Electronics", "Thursday",
            "03:51 PM", "05:30 PM",
            "ELA", "L51+L52", "TT129"
        ),

        // FRIDAY

        ClassSchedule(
            "Signals and Systems", "Friday",
            "09:00 AM", "09:50 AM",
            "TH", "C1+TC1+TCC1", "TT414"
        ),

        ClassSchedule(
            "Digital Electronics", "Friday",
            "10:00 AM", "10:50 AM",
            "ETH", "A1+TA1", "TT414"
        ),

        ClassSchedule(
            "Analog Electronics", "Friday",
            "11:00 AM", "11:50 AM",
            "ETH", "F1+TF1", "TT413"
        ),

        ClassSchedule(
            "Chemistry for Electrical and Electronics Engineering",
            "Friday", "12:00 PM", "12:50 PM",
            "ETH", "D1+TD1", "TT404"
        ),

        ClassSchedule(
            "Linear Algebra", "Friday",
            "05:40 PM", "07:20 PM",
            "ELA", "L59+L60", "PRP119"
        )
    )

    // Get classes for any weekday

    fun getClassesForDay(day: String): List<ClassSchedule> {
        return weeklySchedule.filter {
            it.dayOfWeek.equals(day, ignoreCase = true)
        }
    }

    // Get Saturday classes based on selected VIT day order

    fun getSaturdayClasses(
        selectedDayOrder: String
    ): List<ClassSchedule> {
        return getClassesForDay(selectedDayOrder)
    }

    // Load saved Saturday day order
    fun loadSelectedSaturdayOrder(context: Context) {
        val preferences = context.getSharedPreferences(
            "timetable_preferences",
            Context.MODE_PRIVATE
        )

        val savedOrder = preferences.getString(
            "selected_saturday_order",
            "Monday"
        ) ?: "Monday"

        selectedSaturdayOrder = if (
            savedOrder in listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
        ) savedOrder else "Monday"
    }

    // Save Saturday day order
    fun updateSelectedSaturdayOrder(context: Context, order: String) {
        if (order !in listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")) {
            return
        }

        selectedSaturdayOrder = order

        context.getSharedPreferences(
            "timetable_preferences",
            Context.MODE_PRIVATE
        ).edit()
            .putString("selected_saturday_order", order)
            .apply()
    }
}


