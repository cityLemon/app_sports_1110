package com.example.app_sports_1110.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_goals")
data class ExerciseGoal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val goalType: String, // "weekly", "monthly", "daily"
    val targetDuration: Int, // 目标时长（分钟）
    val targetDistance: Float, // 目标距离（公里）
    val targetCalories: Int, // 目标卡路里
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long? = null,
    val isActive: Boolean = true
)