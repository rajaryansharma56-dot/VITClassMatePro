package com.rajaryan.classmatepro.screens

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajaryan.classmatepro.notifications.AlarmScheduler
import com.rajaryan.classmatepro.notifications.ReminderManager

@Composable
fun RemindersScreen() {

    val context = LocalContext.current

    var scheduledCount by remember {
        mutableStateOf<Int?>(null)
    }

    var status by remember {
        mutableStateOf("Your class reminders are ready to configure.")
    }

    val alarmManager = remember {
        context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager
    }

    val exactAlarmAllowed = remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FB))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Class Reminders",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14213D)
        )

        Text(
            "Never miss an upcoming VIT class.",
            color = Color(0xFF64748B),
            fontSize = 14.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    "15-Minute Class Alerts",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Receive a notification 15 minutes before your scheduled class.",
                    color = Color(0xFF64748B)
                )

                HorizontalDivider()

                Text("Weekly class scheduling")
                Text("Monday to Friday reminders")
                Text("Saturday VIT day-order support")
                Text("Automatic weekly rescheduling")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    "Alarm Permission",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (exactAlarmAllowed.value)
                        "Exact alarm permission is available."
                    else
                        "Allow exact alarms for reliable class alerts.",
                    color = Color(0xFF64748B)
                )

                if (!exactAlarmAllowed.value) {

                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Allow Exact Alarms")
                    }
                }
            }
        }

        Button(
            onClick = {

                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !alarmManager.canScheduleExactAlarms()
                ) {
                    exactAlarmAllowed.value = false
                    status = "Please allow exact alarms first."

                    context.startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                } else {

                    exactAlarmAllowed.value = true

                    val manager = ReminderManager(
                        AlarmScheduler(context)
                    )

                    val count = manager.scheduleAllClassReminders()

                    scheduledCount = count

                    status = if (count > 0) {
                        "$count class reminders scheduled successfully."
                    } else {
                        "No future reminders were scheduled. Check your timetable."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Schedule All Class Reminders")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    "Scheduling Status",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Text(status, color = Color(0xFF64748B))

                scheduledCount?.let {
                    Text(
                        "Scheduled: $it",
                        color = Color(0xFF14213D),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
