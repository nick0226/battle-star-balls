package com.game.application.domain.usecase

import com.game.application.domain.model.User
import com.game.application.domain.repository.UserRepository

class LoginUseCase(private val userRepository: UserRepository) {
    
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Email and password cannot be empty"))
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(Exception("Invalid email format"))
        }
        
        return userRepository.loginUser(email, password)
    }
} 