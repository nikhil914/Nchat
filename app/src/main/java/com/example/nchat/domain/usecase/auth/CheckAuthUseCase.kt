package com.example.nchat.domain.usecase.auth

import com.example.nchat.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case to check if user is currently authenticated.
 * Used on app launch to decide Login vs Main screen.
 */
class CheckAuthUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return authRepository.isLoggedIn()
    }
}
