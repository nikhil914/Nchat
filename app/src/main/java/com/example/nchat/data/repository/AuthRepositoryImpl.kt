package com.example.nchat.data.repository

import com.example.nchat.data.local.dao.UserDao
import com.example.nchat.data.local.entity.UserEntity
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.data.remote.api.AuthApiService
import com.example.nchat.data.remote.dto.LoginRequest
import com.example.nchat.data.remote.xmpp.XmppManager
import com.example.nchat.domain.model.User
import com.example.nchat.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val tokenManager: TokenManager,
    private val xmppManager: XmppManager,
    private val userDao: UserDao
) : AuthRepository {

    override suspend fun login(userId: String, password: String): Result<User> {
        return try {
            val response = authApiService.login(LoginRequest(userId, password))
            if (response.isSuccessful) {
                val body = response.body() ?: return Result.failure(
                    Exception("Empty response body")
                )

                // Store credentials securely
                tokenManager.saveToken(body.token)
                tokenManager.saveUserId(body.userId)
                tokenManager.saveXmppCredentials(body.xmppJid, body.xmppPassword)
                body.displayName.let { tokenManager.saveDisplayName(it) }
                body.avatarUrl?.let { tokenManager.saveAvatarUrl(it) }

                // Save user to local DB
                val userEntity = UserEntity(
                    userId = body.userId,
                    displayName = body.displayName,
                    avatarUrl = body.avatarUrl,
                    jid = body.xmppJid,
                    statusMessage = "Hey there! I am using NChat",
                    phoneNumber = null
                )
                userDao.insertUser(userEntity)

                val user = User(
                    userId = body.userId,
                    displayName = body.displayName,
                    avatarUrl = body.avatarUrl,
                    jid = body.xmppJid
                )
                Result.success(user)
            } else {
                val code = response.code()
                val errorMsg = when (code) {
                    401 -> "Invalid credentials"
                    403 -> "Account suspended"
                    404 -> "User not found"
                    429 -> "Too many login attempts. Please try again later."
                    else -> "Login failed (code: $code)"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            // Disconnect XMPP
            xmppManager.disconnect()
            // Clear stored credentials
            tokenManager.clearAll()
            // Clear local user
            userDao.deleteAll()
            Result.success(Unit)
        } catch (e: Exception) {
            // Still clear local data even if server logout fails
            tokenManager.clearAll()
            Result.failure(e)
        }
    }

    override suspend fun refreshToken(): Result<String> {
        return try {
            val response = authApiService.refreshToken()
            if (response.isSuccessful) {
                val token = response.body()?.token ?: return Result.failure(
                    Exception("Empty token in refresh response")
                )
                tokenManager.saveToken(token)
                Result.success(token)
            } else {
                Result.failure(Exception("Token refresh failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    override fun getCurrentUserId(): String? = tokenManager.getUserId()
    override fun getXmppJid(): String? = tokenManager.getXmppJid()
    override fun getXmppPassword(): String? = tokenManager.getXmppPassword()
}
