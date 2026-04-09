package com.example.nchat.data.repository

import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.mapper.ContactMapper
import com.example.nchat.data.remote.api.ContactApiService
import com.example.nchat.domain.model.Contact
import com.example.nchat.domain.model.PresenceStatus
import com.example.nchat.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val contactDao: ContactDao,
    private val contactApiService: ContactApiService
) : ContactRepository {

    override fun getAllContacts(): Flow<List<Contact>> {
        return contactDao.getAllContacts().map { entities ->
            entities.map { ContactMapper.toDomain(it) }
        }
    }

    override suspend fun syncContacts(): Result<Unit> {
        return try {
            val response = contactApiService.getContacts()
            if (response.isSuccessful) {
                val contacts = response.body()?.contacts ?: emptyList()

                // Convert DTOs to entities, preserving local-only data
                for (dto in contacts) {
                    val existing = contactDao.getContactById(dto.contactId)
                    val entity = ContactMapper.dtoToEntity(dto).copy(
                        lastMessage = existing?.lastMessage,
                        lastMessageTimestamp = existing?.lastMessageTimestamp,
                        lastMessageType = existing?.lastMessageType,
                        lastMessageDeliveryStatus = existing?.lastMessageDeliveryStatus,
                        unreadCount = existing?.unreadCount ?: 0,
                        isOnline = existing?.isOnline ?: false,
                        presenceStatus = existing?.presenceStatus ?: PresenceStatus.OFFLINE.name,
                        lastSeen = existing?.lastSeen,
                        isMuted = existing?.isMuted ?: false,
                        isPinned = existing?.isPinned ?: false
                    )
                    contactDao.insertContact(entity)
                }

                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to sync contacts: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getContactByJid(jid: String): Contact? {
        return contactDao.getContactByJid(jid)?.let { ContactMapper.toDomain(it) }
    }

    override suspend fun getContactById(contactId: String): Contact? {
        return contactDao.getContactById(contactId)?.let { ContactMapper.toDomain(it) }
    }

    override suspend fun updatePresence(jid: String, status: PresenceStatus, lastSeen: Long?) {
        val isOnline = status == PresenceStatus.ONLINE || status == PresenceStatus.AWAY
        contactDao.updatePresence(jid, isOnline, status.name, lastSeen)
    }

    override suspend fun updateTypingState(jid: String, isTyping: Boolean) {
        contactDao.updateTypingState(jid, isTyping)
    }

    override suspend fun updateLastMessage(
        contactId: String,
        message: String?,
        timestamp: Long,
        messageType: String?,
        deliveryStatus: String?
    ) {
        contactDao.updateLastMessage(contactId, message, timestamp, messageType, deliveryStatus)
    }

    override suspend fun incrementUnreadCount(contactId: String) {
        contactDao.incrementUnreadCount(contactId)
    }

    override suspend fun resetUnreadCount(contactId: String) {
        contactDao.resetUnreadCount(contactId)
    }

    override fun searchContacts(query: String): Flow<List<Contact>> {
        return contactDao.searchContacts(query).map { entities ->
            entities.map { ContactMapper.toDomain(it) }
        }
    }
}
