package com.game.application.presentation.screens.game

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.game.application.domain.repository.GameStatsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val gameStatsRepository: GameStatsRepository
) : ViewModel() {
    
    private val _gameState = MutableStateFlow(
        GameState(ship = Ship(position = Offset(0f, 0f)))
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    private var gameJob: Job? = null
    private var shootJob: Job? = null
    private var targetJob: Job? = null
    
    private val gameSpeed = 16L
    private val shootInterval = 400L
    private val targetSpawnInterval = 2000L
    
    private val shipSpeed = 8f
    private val rocketSpeed = 15f
    private val targetSpeed = 2.5f
    
    init {
        viewModelScope.launch {
            gameStatsRepository.initializeStatsIfNeeded()
        }
    }
    
    fun initializeGame(screenWidth: Float, screenHeight: Float) {
        val shipStartX = screenWidth / 2f
        val shipStartY = screenHeight - 120f
        
        _gameState.value = _gameState.value.copy(
            ship = Ship(position = Offset(shipStartX, shipStartY)),
            screenWidth = screenWidth,
            screenHeight = screenHeight,
            isPlaying = false,
            gameOver = false,
            score = 0,
            rockets = emptyList(),
            targets = emptyList()
        )
    }
    
    fun startGame() {
        if (_gameState.value.isPlaying) return
        
        _gameState.value = _gameState.value.copy(isPlaying = true, gameOver = false)
        
        startGameLoop()
        startAutoShooting()
        startTargetSpawning()
    }
    
    fun pauseGame() {
        _gameState.value = _gameState.value.copy(isPaused = !_gameState.value.isPaused)
    }
    
    fun restartGame() {
        stopGame()
        resetGame()
        val currentState = _gameState.value
        initializeGame(currentState.screenWidth, currentState.screenHeight)
        startGame()
    }
    
    private fun stopGame() {
        gameJob?.cancel()
        shootJob?.cancel()
        targetJob?.cancel()
        _gameState.value = _gameState.value.copy(isPlaying = false)
    }
    
    private fun resetGame() {
        _gameState.value = _gameState.value.copy(
            rockets = emptyList(),
            targets = emptyList(),
            score = 0,
            gameOver = false,
            gameOverReason = GameOverReason.NONE,
            isPlaying = false,
            isPaused = false
        )
    }
    
    fun resetGameState() {
        stopGame()
        resetGame()
    }
    
    fun moveShip(direction: Float) {
        if (!_gameState.value.isPlaying || _gameState.value.isPaused) return
        
        val currentState = _gameState.value
        val newX = (currentState.ship.position.x + direction * shipSpeed)
            .coerceIn(0f, currentState.screenWidth - currentState.ship.size)
        
        _gameState.value = currentState.copy(
            ship = currentState.ship.copy(
                position = Offset(newX, currentState.ship.position.y)
            )
        )
    }
    
    private fun startGameLoop() {
        gameJob = viewModelScope.launch {
            while (_gameState.value.isPlaying) {
                if (!_gameState.value.isPaused) {
                    updateGame()
                }
                delay(gameSpeed)
            }
        }
    }
    
    private fun startAutoShooting() {
        shootJob = viewModelScope.launch {
            while (_gameState.value.isPlaying) {
                if (!_gameState.value.isPaused) {
                    shoot()
                }
                delay(shootInterval)
            }
        }
    }
    
    private fun startTargetSpawning() {
        targetJob = viewModelScope.launch {
            while (_gameState.value.isPlaying) {
                if (!_gameState.value.isPaused) {
                    spawnTarget()
                }
                delay(targetSpawnInterval)
            }
        }
    }
    
    private fun shoot() {
        val currentState = _gameState.value
        val rocket = Rocket(
            position = Offset(
                currentState.ship.position.x + currentState.ship.size / 2f - 10f,
                currentState.ship.position.y
            )
        )
        
        _gameState.value = currentState.copy(
            rockets = currentState.rockets + rocket
        )
    }
    
    private fun spawnTarget() {
        val currentState = _gameState.value
        val colors = TargetColor.values()
        val targetX = Random.nextFloat() * (currentState.screenWidth - 60f)
        
        val target = Target(
            position = Offset(targetX, -60f),
            color = colors.random()
        )
        
        _gameState.value = currentState.copy(
            targets = currentState.targets + target
        )
    }
    
    private fun updateGame() {
        val currentState = _gameState.value

        val updatedRockets = currentState.rockets
            .map { rocket ->
                rocket.copy(
                    position = Offset(
                        rocket.position.x,
                        rocket.position.y - rocketSpeed
                    )
                )
            }
            .filter { it.position.y > -it.size }

        val updatedTargets = currentState.targets
            .map { target ->
                target.copy(
                    position = Offset(
                        target.position.x,
                        target.position.y + targetSpeed
                    )
                )
            }
            .filter { it.position.y < currentState.screenHeight + it.size }

        val (finalRockets, finalTargets, scoreIncrease) = checkCollisions(updatedRockets, updatedTargets)

        val targetsReachedBottom = finalTargets.any { target ->
            target.position.y + target.size >= currentState.screenHeight - 150f
        }
        
        val shipCollision = finalTargets.any { target ->
            isColliding(
                target.position, target.size,
                currentState.ship.position, currentState.ship.size
            )
        }
        
        val gameOver = targetsReachedBottom || shipCollision
        val gameOverReason = when {
            shipCollision -> GameOverReason.SHIP_COLLISION
            targetsReachedBottom -> GameOverReason.TARGET_REACHED_BOTTOM
            else -> GameOverReason.NONE
        }
        
        _gameState.value = currentState.copy(
            rockets = finalRockets,
            targets = finalTargets,
            score = currentState.score + scoreIncrease,
            gameOver = gameOver,
            gameOverReason = gameOverReason,
            isPlaying = !gameOver
        )
        
        if (gameOver) {
            stopGame()
            viewModelScope.launch {
                gameStatsRepository.saveGameResult(currentState.score + scoreIncrease)
            }
        }
    }
    
    private fun checkCollisions(
        rockets: List<Rocket>,
        targets: List<Target>
    ): Triple<List<Rocket>, List<Target>, Int> {
        var scoreIncrease = 0
        val destroyedRockets = mutableSetOf<Rocket>()
        val updatedTargets = targets.toMutableList()
        
        rockets.forEach { rocket ->
            updatedTargets.forEachIndexed { index, target ->
                if (target.isDestroyed) return@forEachIndexed
                
                if (isColliding(rocket.position, rocket.size, target.position, target.size)) {
                    destroyedRockets.add(rocket)

                    val newHealth = target.health - 1
                    
                    if (newHealth <= 0) {
                        updatedTargets[index] = target.copy(health = 0, isDestroyed = true)
                        scoreIncrease += 20
                    } else {
                        updatedTargets[index] = target.copy(health = newHealth)
                        scoreIncrease += 5
                    }
                }
            }
        }
        
        return Triple(
            rockets.filterNot { it in destroyedRockets },
            updatedTargets.filterNot { it.isDestroyed },
            scoreIncrease
        )
    }
    
    private fun isColliding(
        pos1: Offset, size1: Float,
        pos2: Offset, size2: Float
    ): Boolean {
        val distance = kotlin.math.sqrt(
            (pos1.x - pos2.x) * (pos1.x - pos2.x) + 
            (pos1.y - pos2.y) * (pos1.y - pos2.y)
        )
        return distance < (size1 + size2) / 2f
    }
    
    override fun onCleared() {
        super.onCleared()
        stopGame()
    }
} 