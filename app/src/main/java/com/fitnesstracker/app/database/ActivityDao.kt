package com.fitnesstracker.app.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Insert
    suspend fun insert(activity: ActivityEntity)

    @Query("SELECT * FROM activities WHERE date = :date ORDER BY createdAt DESC")
    fun getActivitiesByDate(date: String): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities ORDER BY date DESC, createdAt DESC")
    fun getAllActivities(): Flow<List<ActivityEntity>>

    @Query("""
        SELECT date, SUM(calories) as calories, SUM(duration) as duration, COUNT(*) as count
        FROM activities 
        WHERE date >= :startDate AND date <= :endDate 
        GROUP BY date 
        ORDER BY date ASC
    """)
    fun getWeeklyActivityStats(startDate: String, endDate: String): Flow<List<WeeklyActivityStat>>

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteById(id: Int)
}

data class WeeklyActivityStat(
    val date: String,
    val calories: Double,
    val duration: Int,
    val count: Int
)
