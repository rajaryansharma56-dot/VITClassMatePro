
package com.rajaryan.classmatepro.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajaryan.classmatepro.repository.TimetableRepository

private val TimetableNavy = Color(0xFF14213D)
private val TimetableGold = Color(0xFFFCA311)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen() {

    val context = LocalContext.current

    var selectedDay by remember {
        mutableStateOf("Monday")
    }

    var selectedSaturdayOrder by remember {
        mutableStateOf(TimetableRepository.selectedSaturdayOrder)
    }

    val days = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday"
    )

    val displayedClasses = if (selectedDay == "Saturday") {
        TimetableRepository.getSaturdayClasses(
            selectedSaturdayOrder
        )
    } else {
        TimetableRepository.getClassesForDay(selectedDay)
    }

    Scaffold(
        containerColor = Color(0xFFF5F7FB),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Timetable",
                        fontWeight = FontWeight.Bold,
                        color = TimetableNavy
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                "Weekly Class Schedule",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = TimetableNavy
            )

            Text(
                "Select a day to view your classes.",
                color = Color.Gray,
                fontSize = 14.sp
            )

            // WEEKDAY SELECTOR

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                days.forEach { day ->

                    FilterChip(
                        selected = selectedDay == day,
                        onClick = {
                            selectedDay = day
                        },
                        label = {
                            Text(day.take(3))
                        }
                    )
                }
            }

            // SATURDAY DAY ORDER

            if (selectedDay == "Saturday") {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            "Saturday Day Order",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TimetableNavy
                        )

                        Text(
                            "Select the day order announced by VIT.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            listOf(
                                "Monday",
                                "Tuesday",
                                "Wednesday",
                                "Thursday",
                                "Friday"
                            ).forEach { order ->

                                FilterChip(
                                    selected = selectedSaturdayOrder == order,
                                    onClick = {
                                        selectedSaturdayOrder = order
                                        TimetableRepository.updateSelectedSaturdayOrder(context, order)
                                    },
                                    label = {
                                        Text("$order Order")
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // SELECTED DAY HEADING

            Text(
                if (selectedDay == "Saturday") {
                    "Saturday - $selectedSaturdayOrder Order"
                } else {
                    "$selectedDay Classes"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TimetableNavy
            )

            // CLASS LIST

            if (displayedClasses.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Text(
                        "No classes scheduled.",
                        modifier = Modifier.padding(20.dp),
                        color = Color.Gray
                    )
                }

            } else {

                displayedClasses.forEach { classItem ->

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
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {

                            Text(
                                classItem.subjectName,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TimetableNavy
                            )

                            Text(
                                "${classItem.startTime} - ${classItem.endTime}",
                                fontSize = 14.sp,
                                color = TimetableGold,
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider(
                                color = Color(0xFFEEEEEE)
                            )

                            Text(
                                "Type: ${classItem.classType}",
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )

                            Text(
                                "Slot: ${classItem.slotCode}",
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )

                            Text(
                                "Room: ${classItem.roomNumber}",
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}


