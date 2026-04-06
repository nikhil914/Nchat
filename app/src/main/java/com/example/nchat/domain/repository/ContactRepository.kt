package com.example.nchat.domain.repository

import com.example.nchat.domain.model.Contact
import com.example.nchat.domain.model.PresenceStatus
import kotlinx.coroutines.flow.Flow

/**
 * Contact repository interface.
 */
interface ContactRepository {
    fun getAllContacts(): Flow<List<Contact>>
    suspend fun syncContacts(): Result<Unit>
    suspend fun getContactByJid(jid: String): Contact?
    suspend fun getContactById(contactId: String): Contact?
    suspend fun updatePresence(jid: String, status: PresenceStatus, lastSeen: Long?)
    suspend fun updateTypingState(jid: String, isTyping: Boolean)
    suspend fun updateLastMessage(
        contactId: String,
        message: String?,
        timestamp: Long,
        messageType: String?,
        deliveryStatus: String?
    )
    suspend fun incrementUnreadCount(contactId: String)
    suspend fun resetUnreadCount(contactId: String)
    fun searchContacts(query: String): Flow<List<Contact>>
}
