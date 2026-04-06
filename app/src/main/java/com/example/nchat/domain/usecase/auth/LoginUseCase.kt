package com.example.nchat.domain.usecase.auth

import com.example.nchat.domain.model.User
import com.example.nchat.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case for user login.
 * Calls REST API to authenticate, stores token, returns user info.
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(userId: String, password: String): Result<User> {
        if (userId.isBlank()) return Result.failure(IllegalArgumentException("User ID cannot be empty"))
        if (password.isBlank()) return Result.failure(IllegalArgumentException("Password cannot be empty"))
        return authRepository.login(userId, password)
    }
}
