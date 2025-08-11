package com.game.application.presentation.screens.game

import androidx.compose.ui.geometry.Offset

data class Ship(
    val position: Offset,
    val size: Float = 100f
)

data class Rocket(
    val position: Offset,
    val size: Float = 30f,
    val isDestroyed: Boolean = false
)

data class Target(
    val position: Offset,
    val size: Float = 60f,
    val color: TargetColor,
    val health: Int = 2,
    val maxHealth: Int = 2,
    val isDestroyed: Boolean = false
)

enum class TargetColor {
    BLUE, GREEN, ORANGE, PURPLE, RED, YELLOW
}

enum class GameOverReason {
    SHIP_COLLISION, TARGET_REACHED_BOTTOM, NONE
}

data class GameState(
    val ship: Ship,
    val rockets: List<Rocket> = emptyList(),
    val targets: List<Target> = emptyList(),
    val score: Int = 0,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val gameOver: Boolean = false,
    val gameOverReason: GameOverReason = GameOverReason.NONE,
    val screenWidth: Float = 0f,
    val screenHeight: Float = 0f
) 