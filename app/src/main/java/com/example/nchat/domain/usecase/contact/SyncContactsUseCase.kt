package com.example.nchat.domain.usecase.contact

import com.example.nchat.domain.repository.ContactRepository
import javax.inject.Inject

/**
 * Use case for syncing contacts with the server.
 * Fetches updated contact list from REST API, diffs with local Room DB.
 */
class SyncContactsUseCase @Inject constructor(
    private val contactRepository: ContactRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return contactRepository.syncContacts()
    }
}
