package com.game.application.presentation.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.game.application.domain.model.User
import com.game.application.domain.model.GameStats
import com.game.application.domain.repository.UserRepository
import com.game.application.domain.repository.GameStatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class MainUiState(
    val user: User? = null,
    val gameStats: GameStats? = null,
    val isLoading: Boolean = true
)

class MainViewModel(
    private val userRepository: UserRepository,
    private val gameStatsRepository: GameStatsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            combine(
                userRepository.currentUser,
                gameStatsRepository.getGameStats()
            ) { user, gameStats ->
                MainUiState(
                    user = user,
                    gameStats = gameStats,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
        }
    }
} 