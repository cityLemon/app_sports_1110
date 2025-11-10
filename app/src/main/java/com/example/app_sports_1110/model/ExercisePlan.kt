package com.example.app_sports_1110.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_plans")
data class ExercisePlan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val planName: String, // 计划名称
    val workoutType: String, // 运动类型
    val targetDuration: Int, // 目标时长（分钟）
    val targetDistance: Float, // 目标距离（公里）
    val targetCalories: Int, // 目标卡路里
    val frequency: String, // 频率（如："3次/周"）
    val difficulty: String, // 难度（"初级", "中级", "高级"）
    val description: String, // 详细描述
    val isActive: Boolean = true,
    val createdDate: Long = System.currentTimeMillis()
)