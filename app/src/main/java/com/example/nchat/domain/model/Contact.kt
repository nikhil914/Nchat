package com.example.nchat.domain.model

/**
 * Domain model for a contact / chat conversation entry.
 */
data class Contact(
    val contactId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val jid: String,
    val lastSeen: Long? = null,
    val isOnline: Boolean = false,
    val presenceStatus: PresenceStatus = PresenceStatus.OFFLINE,
    val lastMessage: String? = null,
    val lastMessageTimestamp: Long? = null,
    val lastMessageType: MessageType? = null,
    val lastMessageDeliveryStatus: DeliveryStatus? = null,
    val unreadCount: Int = 0,
    val isTyping: Boolean = false,
    val isMuted: Boolean = false,
    val isPinned: Boolean = false
)
