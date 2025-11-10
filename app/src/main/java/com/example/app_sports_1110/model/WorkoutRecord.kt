package com.example.app_sports_1110.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_records")
data class WorkoutRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val workoutType: String, // 跑步、骑行、健身等
    val duration: Int, // 分钟
    val distance: Float, // 公里
    val calories: Int, // 卡路里
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)