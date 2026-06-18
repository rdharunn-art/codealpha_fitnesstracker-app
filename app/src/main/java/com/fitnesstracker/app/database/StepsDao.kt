package com.fitnesstracker.app.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StepsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(steps: StepsEntity)

    @Query("SELECT COALESCE(count, 0) FROM steps WHERE date = :date")
    fun getStepsByDate(date: String): Flow<Int>

    @Query("""
        SELECT date, SUM(count) as totalSteps
        FROM steps 
        WHERE date >= :startDate AND date <= :endDate 
        GROUP BY date 
        ORDER BY date ASC
    """)
    fun getWeeklySteps(startDate: String, endDate: String): Flow<List<WeeklyStepsStat>>
}

data class WeeklyStepsStat(
    val date: String,
    val totalSteps: Int
)
