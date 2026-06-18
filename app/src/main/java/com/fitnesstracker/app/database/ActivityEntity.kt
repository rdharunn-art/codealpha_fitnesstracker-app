package com.fitnesstracker.app.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: String,
    val duration: Int,
    val calories: Double,
    val date: String,
    val createdAt: Long = System.currentTimeMillis()
)
