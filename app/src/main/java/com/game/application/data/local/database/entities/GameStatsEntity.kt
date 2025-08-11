package com.game.application.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_stats")
data class GameStatsEntity(
    @PrimaryKey
    val id: Int = 1,
    val bestScore: Int = 0,
    val totalGames: Int = 0,
    val totalScore: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis()
) 