package com.example.nchat.domain.usecase.auth

import com.example.nchat.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case for logout.
 * Clears local token and disconnects XMPP.
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.logout()
    }
}
