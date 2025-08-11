package com.game.application.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.game.application.data.local.database.dao.UserDao
import com.game.application.data.local.database.dao.GameStatsDao
import com.game.application.data.local.database.entities.UserEntity
import com.game.application.data.local.database.entities.GameStatsEntity

@Database(
    entities = [UserEntity::class, GameStatsEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun gameStatsDao(): GameStatsDao
    
    companion object {
        private const val DATABASE_NAME = "game_app_database"
        
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                DATABASE_NAME
            ).fallbackToDestructiveMigration()
            .build()
        }
    }
} 