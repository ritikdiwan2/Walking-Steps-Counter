package com.example.data

import kotlinx.coroutines.flow.Flow

class DailyStepsRepository(private val dailyStepsDao: DailyStepsDao) {
    val allDailySteps: Flow<List<DailySteps>> = dailyStepsDao.getAllDailySteps()

    fun getLatestDays(limit: Int): Flow<List<DailySteps>> = dailyStepsDao.getLatestDays(limit)

    suspend fun getDailyStepsForDate(date: String): DailySteps? {
        return dailyStepsDao.getDailyStepsForDate(date)
    }

    suspend fun insertOrUpdate(dailySteps: DailySteps) {
        dailyStepsDao.insertOrUpdate(dailySteps)
    }
}
