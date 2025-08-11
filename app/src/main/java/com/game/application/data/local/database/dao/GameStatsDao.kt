package com.game.application.data.local.database.dao

import androidx.room.*
import com.game.application.data.local.database.entities.GameStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameStatsDao {
    
    @Query("SELECT * FROM game_stats WHERE id = 1")
    fun getGameStats(): Flow<GameStatsEntity?>
    
    @Query("SELECT * FROM game_stats WHERE id = 1")
    suspend fun getGameStatsSync(): GameStatsEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: GameStatsEntity)
    
    @Query("UPDATE game_stats SET bestScore = :score WHERE id = 1 AND bestScore < :score")
    suspend fun updateBestScore(score: Int)
    
    @Query("UPDATE game_stats SET totalGames = totalGames + 1, totalScore = totalScore + :score, lastPlayedAt = :timestamp WHERE id = 1")
    suspend fun updateGameCompleted(score: Int, timestamp: Long)
} 