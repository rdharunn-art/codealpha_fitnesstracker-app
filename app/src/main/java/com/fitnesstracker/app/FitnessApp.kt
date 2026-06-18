package com.fitnesstracker.app

import android.app.Application
import com.fitnesstracker.app.database.AppDatabase

class FitnessApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
