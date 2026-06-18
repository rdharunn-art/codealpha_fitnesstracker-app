package com.fitnesstracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnesstracker.app.database.ActivityEntity
import com.fitnesstracker.app.database.AppDatabase
import com.fitnesstracker.app.database.StepsEntity
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

val activityTypes = listOf(
    "Running", "Walking", "Cycling", "Swimming",
    "Yoga", "Weightlifting", "Cardio", "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityScreen(
    database: AppDatabase,
    onNavigateToDashboard: () -> Unit
) {
    var selectedType by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Activity", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToDashboard) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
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
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Exercise Type", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    Column {
                        activityTypes.chunked(2).forEach { rowTypes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTypes.forEach { type ->
                                    FilterChip(
                                        selected = selectedType == type,
                                        onClick = { selectedType = type },
                                        label = { Text(type) },
                                        modifier = Modifier.weight(1f),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                                if (rowTypes.size < 2) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Workout Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration (minutes)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories Burned") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (selectedType.isEmpty()) {
                                errorMsg = "Please select an exercise type"
                                showError = true
                                return@Button
                            }
                            val dur = duration.toIntOrNull()
                            if (dur == null || dur <= 0) {
                                errorMsg = "Please enter a valid duration"
                                showError = true
                                return@Button
                            }
                            val cal = calories.toDoubleOrNull()
                            if (cal == null || cal <= 0) {
                                errorMsg = "Please enter valid calories"
                                showError = true
                                return@Button
                            }
                            showError = false
                            scope.launch {
                                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                                database.activityDao().insert(
                                    ActivityEntity(
                                        type = selectedType,
                                        duration = dur,
                                        calories = cal,
                                        date = today
                                    )
                                )
                                snackbarHostState.showSnackbar("Activity logged!")
                                selectedType = ""
                                duration = ""
                                calories = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedType.isNotEmpty()
                    ) {
                        Text("Log Workout", modifier = Modifier.padding(vertical = 4.dp))
                    }

                    if (showError) {
                        Text(errorMsg, color = MaterialTheme.colorScheme.tertiary, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Log Steps", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    OutlinedTextField(
                        value = steps,
                        onValueChange = { steps = it },
                        label = { Text("Number of steps") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val s = steps.toIntOrNull()
                            if (s == null || s <= 0) {
                                errorMsg = "Please enter a valid step count"
                                showError = true
                                return@Button
                            }
                            showError = false
                            scope.launch {
                                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                                database.stepsDao().insert(StepsEntity(count = s, date = today))
                                snackbarHostState.showSnackbar("Steps logged!")
                                steps = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
                    ) {
                        Text("Log Steps", modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}
