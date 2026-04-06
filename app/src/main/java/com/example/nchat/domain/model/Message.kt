package com.example.nchat.domain.model

/**
 * Domain model for a chat message.
 */
data class Message(
    val messageId: String,
    val chatId: String,
    val senderId: String,
    val recipientId: String,
    val content: String?,
    val messageType: MessageType,
    val mediaLocalPath: String? = null,
    val mediaRemoteUrl: String? = null,
    val mediaThumbPath: String? = null,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val locationAddress: String? = null,
    val duration: Long? = null,
    val fileSize: Long? = null,
    val fileName: String? = null,
    val deliveryStatus: DeliveryStatus,
    val isIncoming: Boolean,
    val timestamp: Long,
    val isDeleted: Boolean = false,
    val quotedMessageId: String? = null,
    val quotedMessageContent: String? = null,
    val quotedMessageSenderName: String? = null,
    val reactions: Map<String, List<String>>? = null,
    val isStarred: Boolean = false
)
