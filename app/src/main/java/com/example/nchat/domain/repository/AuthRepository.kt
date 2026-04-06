package com.example.nchat.domain.repository

import com.example.nchat.domain.model.User

/**
 * Authentication repository interface.
 */
interface AuthRepository {
    suspend fun login(userId: String, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun refreshToken(): Result<String>
    fun isLoggedIn(): Boolean
    fun getCurrentUserId(): String?
    fun getXmppJid(): String?
    fun getXmppPassword(): String?
}
