package com.game.application.data.repository

import com.game.application.data.local.database.dao.GameStatsDao
import com.game.application.data.local.database.entities.GameStatsEntity
import com.game.application.domain.model.GameStats
import com.game.application.domain.repository.GameStatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameStatsRepositoryImpl(
    private val gameStatsDao: GameStatsDao
) : GameStatsRepository {

    override fun getGameStats(): Flow<GameStats?> {
        return gameStatsDao.getGameStats().map { entity ->
            entity?.let {
                GameStats(
                    bestScore = it.bestScore,
                    totalGames = it.totalGames,
                    totalScore = it.totalScore,
                    averageScore = if (it.totalGames > 0) it.totalScore.toFloat() / it.totalGames else 0f,
                    lastPlayedAt = it.lastPlayedAt
                )
            }
        }
    }

    override suspend fun saveGameResult(score: Int) {
        val currentStats = gameStatsDao.getGameStatsSync()
        
        if (currentStats == null) {
            gameStatsDao.insertOrUpdateStats(
                GameStatsEntity(
                    bestScore = score,
                    totalGames = 1,
                    totalScore = score,
                    lastPlayedAt = System.currentTimeMillis()
                )
            )
        } else {
            val newBestScore = maxOf(currentStats.bestScore, score)
            gameStatsDao.insertOrUpdateStats(
                currentStats.copy(
                    bestScore = newBestScore,
                    totalGames = currentStats.totalGames + 1,
                    totalScore = currentStats.totalScore + score,
                    lastPlayedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun initializeStatsIfNeeded() {
        val stats = gameStatsDao.getGameStatsSync()
        if (stats == null) {
            gameStatsDao.insertOrUpdateStats(GameStatsEntity())
        }
    }
} 