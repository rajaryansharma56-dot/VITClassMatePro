
package com.rajaryan.classmatepro.data.model

data class ClassSchedule(
    val subjectName: String,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val classType: String,
    val slotCode: String,
    val roomNumber: String
)
