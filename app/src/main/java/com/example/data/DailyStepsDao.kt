package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyStepsDao {
    @Query("SELECT * FROM daily_steps ORDER BY date ASC")
    fun getAllDailySteps(): Flow<List<DailySteps>>

    @Query("SELECT * FROM daily_steps WHERE date = :date")
    suspend fun getDailyStepsForDate(date: String): DailySteps?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(dailySteps: DailySteps)

    @Query("SELECT * FROM daily_steps ORDER BY date DESC LIMIT :limit")
    fun getLatestDays(limit: Int): Flow<List<DailySteps>>
}
