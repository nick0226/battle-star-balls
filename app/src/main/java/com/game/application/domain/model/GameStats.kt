package com.game.application.domain.model

data class GameStats(
    val bestScore: Int,
    val totalGames: Int,
    val totalScore: Int,
    val averageScore: Float,
    val lastPlayedAt: Long
) 