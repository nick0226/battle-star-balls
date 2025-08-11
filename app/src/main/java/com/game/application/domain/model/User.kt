package com.game.application.domain.model

data class User(
    val email: String,
    val nickname: String,
    val isAnonymous: Boolean = false
) 