package com.game.application.data.repository

import com.game.application.data.local.database.dao.UserDao
import com.game.application.data.local.database.entities.UserEntity
import com.game.application.data.local.preferences.UserPreferences
import com.game.application.domain.model.User
import com.game.application.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.security.MessageDigest
import java.util.*

class UserRepositoryImpl(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) : UserRepository {
    
    override suspend fun registerUser(email: String, nickname: String, password: String): Result<User> {
        return try {
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                Result.failure(Exception("User with this email already exists"))
            } else {
                val passwordHash = hashPassword(password)
                val userEntity = UserEntity(
                    email = email,
                    nickname = nickname,
                    passwordHash = passwordHash,
                    isAnonymous = false
                )
                userDao.insertUser(userEntity)
                userPreferences.saveLoginState(email, false)
                Result.success(userEntity.toDomainModel())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val passwordHash = hashPassword(password)
            val userEntity = userDao.loginUser(email, passwordHash)
            if (userEntity != null) {
                userPreferences.saveLoginState(email, userEntity.isAnonymous)
                Result.success(userEntity.toDomainModel())
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun loginAnonymously(): Result<User> {
        return try {
            val anonymousEmail = generateAnonymousEmail()
            val anonymousUser = UserEntity(
                email = anonymousEmail,
                nickname = "Anonymous",
                passwordHash = "",
                isAnonymous = true
            )
            userDao.insertUser(anonymousUser)
            userPreferences.saveLoginState(anonymousEmail, true)
            Result.success(anonymousUser.toDomainModel())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun logout() {
        userPreferences.clearLoginState()
    }
    
    override val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn
    
    override val currentUser: Flow<User?> = combine(
        userPreferences.userEmail,
        userPreferences.isAnonymous
    ) { email, isAnonymous ->
        if (email.isNotEmpty()) {
            val userEntity = userDao.getUserByEmail(email)
            userEntity?.toDomainModel()
        } else {
            null
        }
    }
    
    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(password.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
    
    private fun UserEntity.toDomainModel() = User(
        email = email,
        nickname = nickname,
        isAnonymous = isAnonymous
    )

    private fun generateAnonymousEmail(): String {
        val shortId = UUID.randomUUID().toString().substring(0, 8)
        return "anonymous_$shortId"
    }
} 