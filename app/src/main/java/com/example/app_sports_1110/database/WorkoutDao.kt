package com.example.app_sports_1110.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.app_sports_1110.model.WorkoutRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    
    @Insert
    suspend fun insertWorkout(workout: WorkoutRecord)
    
    @Update
    suspend fun updateWorkout(workout: WorkoutRecord)
    
    @Delete
    suspend fun deleteWorkout(workout: WorkoutRecord)
    
    @Query("SELECT * FROM workout_records WHERE userId = :userId ORDER BY date DESC")
    fun getWorkoutsByUser(userId: Int): Flow<List<WorkoutRecord>>
    
    @Query("SELECT * FROM workout_records WHERE userId = :userId AND workoutType = :type ORDER BY date DESC")
    fun getWorkoutsByType(userId: Int, type: String): Flow<List<WorkoutRecord>>
    
    @Query("SELECT * FROM workout_records WHERE id = :id")
    suspend fun getWorkoutById(id: Int): WorkoutRecord?
    
    @Query("SELECT SUM(duration) FROM workout_records WHERE userId = :userId")
    suspend fun getTotalDuration(userId: Int): Int?
    
    @Query("SELECT SUM(distance) FROM workout_records WHERE userId = :userId")
    suspend fun getTotalDistance(userId: Int): Float?
    
    @Query("SELECT SUM(calories) FROM workout_records WHERE userId = :userId")
    suspend fun getTotalCalories(userId: Int): Int?
    
    @Query("SELECT COUNT(*) FROM workout_records WHERE userId = :userId")
    suspend fun getWorkoutCount(userId: Int): Int?
    
    @Query("SELECT workoutType FROM workout_records WHERE userId = :userId")
    suspend fun getWorkoutTypesByUser(userId: Int): List<String>
    
    @Query("DELETE FROM workout_records WHERE userId = :userId")
    suspend fun deleteAllWorkoutsByUser(userId: Int)
}