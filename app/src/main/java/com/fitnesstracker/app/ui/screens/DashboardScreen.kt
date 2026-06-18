package com.fitnesstracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitnesstracker.app.database.ActivityEntity
import com.fitnesstracker.app.database.AppDatabase
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(database: AppDatabase) {
    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    val weekRange = getWeekRange()

    val activities by database.activityDao().getActivitiesByDate(today)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val todaySteps by database.stepsDao().getStepsByDate(today)
        .collectAsStateWithLifecycle(initialValue = 0)
    val weeklyActivityStats by database.activityDao()
        .getWeeklyActivityStats(weekRange.first, weekRange.second)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val weeklyStepsStats by database.stepsDao()
        .getWeeklySteps(weekRange.first, weekRange.second)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val totalCal = activities.sumOf { it.calories }.toInt()
    val totalDur = activities.sumOf { it.duration }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Today's Progress",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProgressBarItem("Steps", todaySteps, 10000, Color(0xFF4A90D9))
                    Spacer(Modifier.height(12.dp))
                    ProgressBarItem("Calories Burned", totalCal, 500, Color(0xFFE53935))
                    Spacer(Modifier.height(12.dp))
                    ProgressBarItem("Workout Minutes", totalDur, 60, Color(0xFF43A047))
                }
            }

            Text(
                "Weekly Calories",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (weeklyActivityStats.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No data this week", color = Color.Gray)
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        weeklyActivityStats.forEach { stat ->
                            val date = LocalDate.parse(stat.date).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(date, fontSize = 13.sp, color = Color.Gray)
                                Text("${stat.calories.toInt()} cal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            LinearProgressIndicator(
                                progress = { (stat.calories / 500.0).toFloat().coerceAtMost(1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = Color(0xFFE53935),
                                trackColor = Color(0xFFE8EDF2),
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            Text(
                "Weekly Steps",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (weeklyStepsStats.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No data this week", color = Color.Gray)
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        weeklyStepsStats.forEach { stat ->
                            val date = LocalDate.parse(stat.date).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(date, fontSize = 13.sp, color = Color.Gray)
                                Text("${stat.totalSteps} steps", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            LinearProgressIndicator(
                                progress = { (stat.totalSteps / 10000.0).toFloat().coerceAtMost(1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = Color(0xFF4A90D9),
                                trackColor = Color(0xFFE8EDF2),
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            Text(
                "Today's Activities",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (activities.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No activities logged today", fontSize = 15.sp, color = Color.Gray)
                        Text("Tap + to add your first workout", fontSize = 13.sp, color = Color.LightGray)
                    }
                }
            } else {
                activities.forEach { activity ->
                    ActivityCardItem(activity)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProgressBarItem(label: String, current: Int, goal: Int, color: Color) {
    val pct = (current.toFloat() / goal.toFloat()).coerceAtMost(1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("$current / $goal", fontSize = 14.sp, color = Color.Gray)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { pct },
            modifier = Modifier.fillMaxWidth().height(12.dp),
            color = color,
            trackColor = Color(0xFFE8EDF2),
        )
        Text(
            "${(pct * 100).toInt()}%",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Composable
fun ActivityCardItem(activity: ActivityEntity) {
    val emoji = when (activity.type) {
        "Running" -> "\uD83C\uDFC3"
        "Walking" -> "\uD83D\uDEB6"
        "Cycling" -> "\uD83D\uDEB4"
        "Swimming" -> "\uD83C\uDFCA"
        "Yoga" -> "\uD83E\uDDD8"
        "Weightlifting" -> "\uD83C\uDFCB"
        "Cardio" -> "\uD83D\uDCAA"
        else -> "\uD83C\uDFC5"
    }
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
                    Text(emoji, fontSize = 22.sp)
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
        }
    }
}

fun getWeekRange(): Pair<String, String> {
    val today = LocalDate.now()
    val dayOfWeek = today.dayOfWeek.value
    val diff = if (dayOfWeek == 7) 6 else dayOfWeek - 1
    val monday = today.minusDays(diff.toLong())
    val sunday = monday.plusDays(6)
    return Pair(monday.format(DateTimeFormatter.ISO_LOCAL_DATE), sunday.format(DateTimeFormatter.ISO_LOCAL_DATE))
}
