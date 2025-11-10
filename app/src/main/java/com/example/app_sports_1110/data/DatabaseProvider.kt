package com.example.app_sports_1110.data

import android.content.Context
import androidx.room.Room
import com.example.app_sports_1110.database.AppDatabase

object DatabaseProvider {
    
    @Volatile
    private var INSTANCE: AppDatabase? = null
    
    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                AppDatabase.DATABASE_NAME
            )
            .fallbackToDestructiveMigration() // 允许破坏性迁移
            .build()
            INSTANCE = instance
            instance
        }
    }
}