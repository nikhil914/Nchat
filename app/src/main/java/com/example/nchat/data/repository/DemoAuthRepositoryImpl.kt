package com.example.nchat.data.repository

import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.local.dao.UserDao
import com.example.nchat.data.local.entity.ContactEntity
import com.example.nchat.data.local.entity.UserEntity
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.domain.model.PresenceStatus
import com.example.nchat.domain.model.User
import com.example.nchat.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Demo/offline auth repository. Accepts any credentials and seeds demo data.
 * Replace with AuthRepositoryImpl when a real server is available.
 */
@Singleton
class DemoAuthRepositoryImpl @Inject constructor(
    private val tokenManager: TokenManager,
    private val userDao: UserDao,
    private val contactDao: ContactDao
) : AuthRepository {

    override suspend fun login(userId: String, password: String): Result<User> {
        return try {
            // Accept any non-empty credentials
            val jid = "$userId@nchat.local"
            val displayName = userId.replaceFirstChar { it.uppercase() }

            // Save credentials locally
            tokenManager.saveToken("demo-token-${System.currentTimeMillis()}")
            tokenManager.saveUserId(userId)
            tokenManager.saveXmppCredentials(jid, password)
            tokenManager.saveDisplayName(displayName)

            // Save user to DB
            userDao.insertUser(
                UserEntity(
                    userId = userId,
                    displayName = displayName,
                    avatarUrl = null,
                    jid = jid,
                    statusMessage = "Hey there! I am using NChat",
                    phoneNumber = null
                )
            )

            // Seed demo contacts
            seedDemoContacts()

            Result.success(
                User(
                    userId = userId,
                    displayName = displayName,
                    avatarUrl = null,
                    jid = jid
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedDemoContacts() {
        val demoContacts = listOf(
            ContactEntity(
                contactId = "alice",
                displayName = "Alice Johnson",
                avatarUrl = null,
                jid = "alice@nchat.local",
                phoneNumber = "+1 234 567 8901",
                isOnline = true,
                presenceStatus = PresenceStatus.ONLINE.name,
                lastSeen = System.currentTimeMillis(),
                lastMessage = "Hey! How's the project going?",
                lastMessageTimestamp = System.currentTimeMillis() - 300_000,
                lastMessageType = "TEXT",
                lastMessageDeliveryStatus = "READ",
                unreadCount = 0,
                isTyping = false,
                isMuted = false,
                isPinned = true,
                isBlocked = false
            ),
            ContactEntity(
                contactId = "bob",
                displayName = "Bob Smith",
                avatarUrl = null,
                jid = "bob@nchat.local",
                phoneNumber = "+1 345 678 9012",
                isOnline = false,
                presenceStatus = PresenceStatus.OFFLINE.name,
                lastSeen = System.currentTimeMillis() - 3600_000,
                lastMessage = "Sure, let me check and get back to you",
                lastMessageTimestamp = System.currentTimeMillis() - 1800_000,
                lastMessageType = "TEXT",
                lastMessageDeliveryStatus = "DELIVERED",
                unreadCount = 2,
                isTyping = false,
                isMuted = false,
                isPinned = false,
                isBlocked = false
            ),
            ContactEntity(
                contactId = "charlie",
                displayName = "Charlie Brown",
                avatarUrl = null,
                jid = "charlie@nchat.local",
                phoneNumber = "+1 456 789 0123",
                isOnline = true,
                presenceStatus = PresenceStatus.AWAY.name,
                lastSeen = System.currentTimeMillis() - 600_000,
                lastMessage = "📷 Photo",
                lastMessageTimestamp = System.currentTimeMillis() - 7200_000,
                lastMessageType = "IMAGE",
                lastMessageDeliveryStatus = "SENT",
                unreadCount = 0,
                isTyping = false,
                isMuted = false,
                isPinned = false,
                isBlocked = false
            ),
            ContactEntity(
                contactId = "diana",
                displayName = "Diana Prince",
                avatarUrl = null,
                jid = "diana@nchat.local",
                phoneNumber = "+1 567 890 1234",
                isOnline = true,
                presenceStatus = PresenceStatus.ONLINE.name,
                lastSeen = System.currentTimeMillis(),
                lastMessage = "Can we discuss the design later today?",
                lastMessageTimestamp = System.currentTimeMillis() - 900_000,
                lastMessageType = "TEXT",
                lastMessageDeliveryStatus = "READ",
                unreadCount = 1,
                isTyping = false,
                isMuted = false,
                isPinned = true,
                isBlocked = false
            ),
            ContactEntity(
                contactId = "evan",
                displayName = "Evan Williams",
                avatarUrl = null,
                jid = "evan@nchat.local",
                phoneNumber = "+1 678 901 2345",
                isOnline = false,
                presenceStatus = PresenceStatus.OFFLINE.name,
                lastSeen = System.currentTimeMillis() - 86400_000,
                lastMessage = "Happy birthday! 🎂🎉",
                lastMessageTimestamp = System.currentTimeMillis() - 86400_000,
                lastMessageType = "TEXT",
                lastMessageDeliveryStatus = "READ",
                unreadCount = 0,
                isTyping = false,
                isMuted = true,
                isPinned = false,
                isBlocked = false
            ),
            ContactEntity(
                contactId = "fiona",
                displayName = "Fiona Garcia",
                avatarUrl = null,
                jid = "fiona@nchat.local",
                phoneNumber = "+1 789 012 3456",
                isOnline = false,
                presenceStatus = PresenceStatus.OFFLINE.name,
                lastSeen = System.currentTimeMillis() - 172800_000,
                lastMessage = "🎤 Voice message",
                lastMessageTimestamp = System.currentTimeMillis() - 172800_000,
                lastMessageType = "VOICE_NOTE",
                lastMessageDeliveryStatus = "DELIVERED",
                unreadCount = 0,
                isTyping = false,
                isMuted = false,
                isPinned = false,
                isBlocked = false
            )
        )

        for (contact in demoContacts) {
            contactDao.insertContact(contact)
        }
    }

    override suspend fun logout(): Result<Unit> {
        tokenManager.clearAll()
        userDao.deleteAll()
        return Result.success(Unit)
    }

    override suspend fun refreshToken(): Result<String> {
        return Result.success("demo-token-refreshed")
    }

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    override fun getCurrentUserId(): String? = tokenManager.getUserId()
    override fun getXmppJid(): String? = tokenManager.getXmppJid()
    override fun getXmppPassword(): String? = tokenManager.getXmppPassword()
}
