package com.example.app_sports_1110.utils

import android.content.Context
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.model.WorkoutRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.random.Random

object SampleDataGenerator {
    
    suspend fun generateSampleData(context: Context, userId: Int) = withContext(Dispatchers.IO) {
        try {
            val workoutDao = DatabaseProvider.getDatabase(context).workoutDao()
            
            // 生成过去30天的示例数据
            val calendar = Calendar.getInstance()
            val sampleWorkouts = mutableListOf<WorkoutRecord>()
            
            // 运动类型列表
            val workoutTypes = listOf("跑步", "游泳", "骑行", "健身", "瑜伽", "篮球", "足球")
            
            for (i in 0 until 30) {
                calendar.timeInMillis = System.currentTimeMillis() - (i * 24 * 60 * 60 * 1000L)
                
                // 随机决定是否生成当天的数据（70%概率生成）
                if (Random.nextInt(0, 100) > 30) {
                    val workoutType = workoutTypes[Random.nextInt(workoutTypes.size)]
                    val duration = when (workoutType) {
                        "跑步" -> Random.nextInt(30, 91)
                        "游泳" -> Random.nextInt(45, 121)
                        "骑行" -> Random.nextInt(60, 181)
                        "健身" -> Random.nextInt(60, 121)
                        "瑜伽" -> Random.nextInt(30, 91)
                        "篮球" -> Random.nextInt(60, 121)
                        "足球" -> Random.nextInt(90, 151)
                        else -> Random.nextInt(30, 91)
                    }
                    
                    val distance = when (workoutType) {
                        "跑步" -> Random.nextFloat() * 12f + 3f
                        "游泳" -> Random.nextFloat() * 2.5f + 0.5f
                        "骑行" -> Random.nextFloat() * 35f + 15f
                        "健身" -> 0f
                        "瑜伽" -> 0f
                        "篮球" -> 0f
                        "足球" -> 0f
                        else -> 0f
                    }
                    
                    val calories = when (workoutType) {
                        "跑步" -> Random.nextInt(300, 801)
                        "游泳" -> Random.nextInt(400, 1001)
                        "骑行" -> Random.nextInt(400, 1201)
                        "健身" -> Random.nextInt(300, 701)
                        "瑜伽" -> Random.nextInt(150, 401)
                        "篮球" -> Random.nextInt(400, 901)
                        "足球" -> Random.nextInt(500, 1101)
                        else -> Random.nextInt(200, 601)
                    }
                    
                    val notesList = when (workoutType) {
                        "跑步" -> listOf("晨跑很舒服", "夜跑放松", "配速不错", "天气很好")
                        "游泳" -> listOf("自由泳练习", "蛙泳技术提升", "长距离游泳", "游泳后很放松")
                        "骑行" -> listOf("环湖骑行", "山地骑行", "公路训练", "休闲骑行")
                        "健身" -> listOf("胸肌训练", "腿部训练", "核心力量", "全身训练")
                        "瑜伽" -> listOf("流瑜伽练习", "阴瑜伽放松", "力量瑜伽", "冥想瑜伽")
                        "篮球" -> listOf("和朋友打球", "投篮练习", "比赛训练", "三分球练习")
                        "足球" -> listOf("友谊赛", "射门练习", "团队配合", "体能训练")
                        else -> listOf("运动很愉快", "坚持锻炼", "健康生活", "运动打卡")
                    }
                    val notes = notesList[Random.nextInt(notesList.size)]
                    
                    val workout = WorkoutRecord(
                        userId = userId,
                        workoutType = workoutType,
                        duration = duration,
                        distance = distance,
                        calories = calories,
                        date = calendar.timeInMillis,
                        notes = notes
                    )
                    
                    sampleWorkouts.add(workout)
                }
            }
            
            // 批量插入示例数据
            sampleWorkouts.forEach { workout ->
                workoutDao.insertWorkout(workout)
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    // 生成特定类型的示例数据
    suspend fun generateSpecificWorkout(
        context: Context,
        userId: Int,
        workoutType: String,
        duration: Int,
        distance: Float = 0f,
        calories: Int = 0,
        notes: String = ""
    ) = withContext(Dispatchers.IO) {
        try {
            val workoutDao = DatabaseProvider.getDatabase(context).workoutDao()
            
            val workout = WorkoutRecord(
                userId = userId,
                workoutType = workoutType,
                duration = duration,
                distance = distance,
                calories = calories,
                date = System.currentTimeMillis(),
                notes = if (notes.isBlank()) "示例数据：$workoutType 运动" else notes
            )
            
            workoutDao.insertWorkout(workout)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    // 清除所有示例数据
    suspend fun clearSampleData(context: Context, userId: Int) = withContext(Dispatchers.IO) {
        try {
            val workoutDao = DatabaseProvider.getDatabase(context).workoutDao()
            workoutDao.deleteAllWorkoutsByUser(userId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}