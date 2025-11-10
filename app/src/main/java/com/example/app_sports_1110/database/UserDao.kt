package com.example.app_sports_1110.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.app_sports_1110.model.User

@Dao
interface UserDao {
    
    @Insert
    suspend fun insertUser(user: User): Long
    
    @Query("SELECT * FROM user WHERE username = :username AND password = :password")
    suspend fun getUser(username: String, password: String): User?
    
    @Query("SELECT * FROM user WHERE username = :username")
    suspend fun getUserByUsername(username: String): User?
    
    @Query("SELECT * FROM user WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?
}