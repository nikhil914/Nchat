package com.example.nchat.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for messages. Indexed on chatId and timestamp for efficient queries.
 */
@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["chatId", "timestamp"]),
        Index(value = ["chatId", "deliveryStatus"]),
        Index(value = ["senderId"]),
        Index(value = ["recipientId"])
    ]
)
data class MessageEntity(
    @PrimaryKey
    val messageId: String,
    val chatId: String,
    val senderId: String,
    val recipientId: String,
    val content: String?,
    val messageType: String,        // MessageType enum name
    val mediaLocalPath: String?,
    val mediaRemoteUrl: String?,
    val mediaThumbPath: String?,
    val locationLat: Double?,
    val locationLng: Double?,
    val locationAddress: String?,
    val duration: Long?,
    val fileSize: Long?,
    val fileName: String?,
    val deliveryStatus: String,     // DeliveryStatus enum name
    val isIncoming: Boolean,
    val timestamp: Long,
    val isDeleted: Boolean = false,
    val quotedMessageId: String?,
    val quotedMessageContent: String?,
    val quotedMessageSenderName: String?,
    val reactions: String?,         // JSON string: Map<String, List<String>>
    val isStarred: Boolean = false
)
