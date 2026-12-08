
package com.rajaryan.classmatepro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.content.ContextCompat
import com.rajaryan.classmatepro.notifications.NotificationHelper
import com.rajaryan.classmatepro.repository.TimetableRepository
import com.rajaryan.classmatepro.screens.HomeScreen
import com.rajaryan.classmatepro.screens.TimetableScreen
import com.rajaryan.classmatepro.screens.RemindersScreen
import com.rajaryan.classmatepro.ui.theme.VITClassMateProTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        TimetableRepository.loadSelectedSaturdayOrder(this)

        val notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannel()

        setContent {
            VITClassMateProTheme {

                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        val permission =
                            Manifest.permission.POST_NOTIFICATIONS

                        if (
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                permission
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            permissionLauncher.launch(permission)
                        }
                    }
                }

                var currentScreen by rememberSaveable {
                    mutableStateOf("home")
                }

                BackHandler(
                    enabled = currentScreen != "home"
                ) {
                    currentScreen = "home"
                }

                when (currentScreen) {

                    "home" -> {
                        HomeScreen(
                            onOpenTimetable = {
                                currentScreen = "timetable"
                            },
                            onOpenReminders = {
                                currentScreen = "reminders"
                            }
                        )
                    }

                    "timetable" -> {
                        TimetableScreen()
                    }

                    "reminders" -> {
                        RemindersScreen()
                    }
                }
            }
        }
    }
}


