
package com.rajaryan.classmatepro.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajaryan.classmatepro.data.model.ClassSchedule
import com.rajaryan.classmatepro.repository.TimetableRepository
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF14213D)
private val Gold = Color(0xFFFCA311)
private val LightBackground = Color(0xFFF5F7FB)
private val SecondaryText = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenTimetable: () -> Unit,
    onOpenReminders: () -> Unit
) {

    // LIVE CLOCK

    var currentTimeMillis by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val calendar = Calendar.getInstance().apply {
        timeInMillis = currentTimeMillis
    }

    val today = SimpleDateFormat(
        "EEEE",
        Locale.ENGLISH
    ).format(Date(currentTimeMillis))

    val todayDate = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale.getDefault()
    ).format(Date(currentTimeMillis))

    val currentMinutes =
        calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                calendar.get(Calendar.MINUTE)

    // DYNAMIC GREETING

    val greeting = when (calendar.get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning!"
        in 12..16 -> "Good afternoon!"
        in 17..20 -> "Good evening!"
        else -> "Hello!"
    }

    // TODAY'S CLASSES

    val todayClasses = if (today == "Saturday") {

        TimetableRepository.getSaturdayClasses(
            TimetableRepository.selectedSaturdayOrder
        )

    } else {

        TimetableRepository.getClassesForDay(today)
    }.sortedBy {
        timeToMinutes(it.startTime)
    }

    // FIND NEXT CLASS

    val nextClass = todayClasses.firstOrNull {
        timeToMinutes(it.endTime) > currentMinutes
    }

    val isClassOngoing = nextClass != null &&
            currentMinutes >= timeToMinutes(nextClass.startTime) &&
            currentMinutes < timeToMinutes(nextClass.endTime)

    Scaffold(
        containerColor = LightBackground,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "VIT ClassMate Pro",
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )
                },

                actions = {
                    Text(
                        "🔔",
                        modifier = Modifier.padding(end = 20.dp),
                        fontSize = 22.sp
                    )
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),

            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // WELCOME SECTION

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Navy,
                        RoundedCornerShape(22.dp)
                    )
                    .padding(22.dp)
            ) {

                Text(
                    "YOUR PERSONAL ACADEMIC ASSISTANT",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    greeting,
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Stay organized. Stay ahead.",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    todayDate,
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // NEXT CLASS SECTION

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                SectionTitle("Upcoming Class")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            when {
                                isClassOngoing -> "CURRENTLY IN PROGRESS"
                                nextClass != null -> "NEXT ON YOUR SCHEDULE"
                                else -> "DAILY SCHEDULE"
                            },
                            color = Gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (nextClass != null) {

                            Text(
                                nextClass.subjectName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "${nextClass.startTime} - ${nextClass.endTime}",
                                fontSize = 15.sp,
                                color = Gold,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            HorizontalDivider(
                                color = Color(0xFFEEEEEE)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "Room: ${nextClass.roomNumber}",
                                fontSize = 13.sp,
                                color = SecondaryText
                            )

                            Text(
                                "Type: ${nextClass.classType}",
                                fontSize = 13.sp,
                                color = SecondaryText
                            )

                            Text(
                                "Slot: ${nextClass.slotCode}",
                                fontSize = 13.sp,
                                color = SecondaryText
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                if (isClassOngoing) {
                                    "Your class is currently running."
                                } else {
                                    "Get ready for your next class!"
                                },
                                color = Navy,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )

                        } else {

                            Text(
                                if (todayClasses.isEmpty()) {
                                    "No classes scheduled"
                                } else {
                                    "All classes finished!"
                                },
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                if (todayClasses.isEmpty()) {
                                    "Enjoy your free day!"
                                } else {
                                    "You've completed today's schedule. Great work!"
                                },
                                color = SecondaryText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // ACADEMIC TOOLS

            SectionTitle("Your Academic Tools")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                DashboardCard(
                    emoji = "📅",
                    title = "My Timetable",
                    subtitle = "Weekly schedule",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenTimetable
                )

                DashboardCard(
                    emoji = "🔔",
                    title = "Reminders",
                    subtitle = "Class alerts",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenReminders
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                DashboardCard(
                    emoji = "📚",
                    title = "My Subjects",
                    subtitle = "Course details",
                    modifier = Modifier.weight(1f)
                )

                DashboardCard(
                    emoji = "\u2699",
                    title = "Settings",
                    subtitle = "Preferences",
                    modifier = Modifier.weight(1f)
                )
            }

            // TODAY'S TIMETABLE

            SectionTitle("Today's Timetable")

            Text(
                if (today == "Saturday") {
                    "Saturday - ${TimetableRepository.selectedSaturdayOrder} Order"
                } else {
                    "$today Classes"
                },
                fontSize = 14.sp,
                color = SecondaryText
            )

            if (todayClasses.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Text(
                        "No classes scheduled for today.",
                        modifier = Modifier.padding(20.dp),
                        color = SecondaryText
                    )
                }

            } else {

                todayClasses.forEach { classItem ->
                    TodayClassCard(classItem)
                }
            }

            // FULL TIMETABLE BUTTON

            OutlinedButton(
                onClick = onOpenTimetable,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    "View Full Timetable",
                    color = Navy
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// TIME CONVERSION

private fun timeToMinutes(time: String): Int {

    val formatter = SimpleDateFormat(
        "hh:mm a",
        Locale.US
    ).apply {
        isLenient = false
    }

    val parsedTime = formatter.parse(time)
        ?: return Int.MAX_VALUE

    val timeCalendar = Calendar.getInstance().apply {
        this.time = parsedTime
    }

    return timeCalendar.get(Calendar.HOUR_OF_DAY) * 60 +
            timeCalendar.get(Calendar.MINUTE)
}

// SECTION TITLE

@Composable
private fun SectionTitle(title: String) {

    Text(
        title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Navy
    )
}

// TODAY'S CLASS CARD

@Composable
private fun TodayClassCard(
    classItem: ClassSchedule
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                classItem.subjectName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Text(
                "${classItem.startTime} - ${classItem.endTime}",
                color = Gold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(
                color = Color(0xFFEEEEEE)
            )

            Text(
                "Room: ${classItem.roomNumber} | ${classItem.classType}",
                color = SecondaryText,
                fontSize = 12.sp
            )

            Text(
                "Slot: ${classItem.slotCode}",
                color = SecondaryText,
                fontSize = 12.sp
            )
        }
    }
}

// DASHBOARD TOOL CARD

@Composable
private fun DashboardCard(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {

    Card(
        modifier = modifier.clickable(
            enabled = onClick != null
        ) {
            onClick?.invoke()
        },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Text(
                emoji,
                fontSize = 27.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                subtitle,
                fontSize = 11.sp,
                color = SecondaryText
            )
        }
    }
}





