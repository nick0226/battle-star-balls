package com.game.application.domain.usecase

import com.game.application.domain.model.User
import com.game.application.domain.repository.UserRepository

class RegisterUseCase(private val userRepository: UserRepository) {
    
    suspend operator fun invoke(
        email: String,
        nickname: String,
        password: String,
        confirmPassword: String
    ): Result<User> {
        
        when {
            email.isBlank() -> return Result.failure(Exception("Email cannot be empty"))
            nickname.isBlank() -> return Result.failure(Exception("Nickname cannot be empty"))
            password.isBlank() -> return Result.failure(Exception("Password cannot be empty"))
            password != confirmPassword -> return Result.failure(Exception("Passwords do not match"))
            password.length < 6 -> return Result.failure(Exception("Password must be at least 6 characters"))
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> 
                return Result.failure(Exception("Invalid email format"))
        }
        
        return userRepository.registerUser(email, nickname, password)
    }
} 