package com.fitnesstracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fitnesstracker.app.ui.navigation.AppNavigation
import com.fitnesstracker.app.ui.theme.FitnessTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FitnessApp
        setContent {
            FitnessTrackerTheme {
                AppNavigation(database = app.database)
            }
        }
    }
}
