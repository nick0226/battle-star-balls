package com.game.application.domain.repository

import com.game.application.domain.model.GameStats
import kotlinx.coroutines.flow.Flow

interface GameStatsRepository {
    fun getGameStats(): Flow<GameStats?>
    suspend fun saveGameResult(score: Int)
    suspend fun initializeStatsIfNeeded()
} 