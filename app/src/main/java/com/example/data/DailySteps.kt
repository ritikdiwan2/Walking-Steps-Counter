package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_steps")
data class DailySteps(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val steps: Int,
    val goal: Int
)
