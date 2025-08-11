package com.game.application.domain.usecase

import com.game.application.domain.model.User
import com.game.application.domain.repository.UserRepository

class LoginAnonymouslyUseCase(private val userRepository: UserRepository) {
    
    suspend operator fun invoke(): Result<User> {
        return userRepository.loginAnonymously()
    }
} 