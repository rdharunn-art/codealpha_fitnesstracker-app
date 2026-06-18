package com.fitnesstracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitnesstracker.app.database.AppDatabase
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(database: AppDatabase) {
    val allActivities by database.activityDao().getAllActivities()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val grouped = allActivities.groupBy { it.date }
    val dates = grouped.keys.sortedDescending()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Activity History", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (dates.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No activities yet", fontSize = 16.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        Text("Start logging your workouts!", fontSize = 13.sp, color = Color.LightGray)
                    }
                }
            } else {
                dates.forEach { date ->
                    val dayActivities = grouped[date]!!
                    val totalCals = dayActivities.sumOf { it.calories }.toInt()
                    val totalMins = dayActivities.sumOf { it.duration }

                    val formattedDate = try {
                        val d = LocalDate.parse(date)
                        val today = LocalDate.now()
                        val yesterday = today.minusDays(1)
                        when (d) {
                            today -> "Today"
                            yesterday -> "Yesterday"
                            else -> d.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"))
                        }
                    } catch (e: Exception) { date }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formattedDate, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("$totalMins min | $totalCals cal", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                    }

                    dayActivities.forEach { activity ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(46.dp),
                                    shape = MaterialTheme.shapes.extraLarge,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            when (activity.type) {
                                                "Running" -> "🏃"
                                                "Walking" -> "🚶"
                                                "Cycling" -> "🚴"
                                                "Swimming" -> "🏊"
                                                "Yoga" -> "🧘"
                                                "Weightlifting" -> "🏋️"
                                                "Cardio" -> "💪"
                                                else -> "🏅"
                                            },
                                            fontSize = 22.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(activity.type, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${activity.duration} min | ${activity.calories.toInt()} cal",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            database.activityDao().deleteById(activity.id)
                                            snackbarHostState.showSnackbar("Activity deleted")
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFE53935))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
