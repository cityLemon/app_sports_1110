package com.example.app_sports_1110.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.app_sports_1110.model.User
import com.example.app_sports_1110.model.WorkoutRecord
import com.example.app_sports_1110.model.ExerciseGoal
import com.example.app_sports_1110.model.ExercisePlan

@Database(
    entities = [User::class, WorkoutRecord::class, ExerciseGoal::class, ExercisePlan::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun exerciseGoalDao(): ExerciseGoalDao
    abstract fun exercisePlanDao(): ExercisePlanDao
    
    companion object {
        const val DATABASE_NAME = "sports_app_database"
    }
}