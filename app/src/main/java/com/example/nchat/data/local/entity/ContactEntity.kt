package com.example.nchat.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for contacts / chat list entries.
 */
@Entity(
    tableName = "contacts",
    indices = [
        Index(value = ["jid"], unique = true),
        Index(value = ["lastMessageTimestamp"])
    ]
)
data class ContactEntity(
    @PrimaryKey
    val contactId: String,
    val displayName: String,
    val avatarUrl: String?,
    val jid: String,
    val phoneNumber: String? = null,
    val lastSeen: Long?,
    val isOnline: Boolean = false,
    val presenceStatus: String = "OFFLINE",  // PresenceStatus enum name
    val lastMessage: String?,
    val lastMessageTimestamp: Long?,
    val lastMessageType: String?,            // MessageType enum name
    val lastMessageDeliveryStatus: String?,  // DeliveryStatus enum name
    val unreadCount: Int = 0,
    val isTyping: Boolean = false,
    val isMuted: Boolean = false,
    val isPinned: Boolean = false,
    val isBlocked: Boolean = false
)
