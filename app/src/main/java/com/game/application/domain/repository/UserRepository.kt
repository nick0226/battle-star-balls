package com.game.application.domain.repository

import com.game.application.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    
    suspend fun registerUser(email: String, nickname: String, password: String): Result<User>
    
    suspend fun loginUser(email: String, password: String): Result<User>
    
    suspend fun loginAnonymously(): Result<User>
    
    suspend fun logout()
    
    val isLoggedIn: Flow<Boolean>
    
    val currentUser: Flow<User?>
} 