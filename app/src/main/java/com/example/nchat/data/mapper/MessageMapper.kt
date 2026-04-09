package com.example.nchat.data.mapper

import com.example.nchat.data.local.entity.MessageEntity
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import com.example.nchat.domain.model.MessageType

object MessageMapper {

    fun toDomain(entity: MessageEntity): Message {
        return Message(
            messageId = entity.messageId,
            chatId = entity.chatId,
            senderId = entity.senderId,
            recipientId = entity.recipientId,
            content = entity.content,
            messageType = MessageType.valueOf(entity.messageType),
            mediaLocalPath = entity.mediaLocalPath,
            mediaRemoteUrl = entity.mediaRemoteUrl,
            mediaThumbPath = entity.mediaThumbPath,
            locationLat = entity.locationLat,
            locationLng = entity.locationLng,
            locationAddress = entity.locationAddress,
            duration = entity.duration,
            fileSize = entity.fileSize,
            fileName = entity.fileName,
            deliveryStatus = DeliveryStatus.valueOf(entity.deliveryStatus),
            isIncoming = entity.isIncoming,
            timestamp = entity.timestamp,
            isDeleted = entity.isDeleted,
            quotedMessageId = entity.quotedMessageId,
            quotedMessageContent = entity.quotedMessageContent,
            quotedMessageSenderName = entity.quotedMessageSenderName,
            reactions = parseReactions(entity.reactions),
            isStarred = entity.isStarred
        )
    }

    fun toEntity(message: Message): MessageEntity {
        return MessageEntity(
            messageId = message.messageId,
            chatId = message.chatId,
            senderId = message.senderId,
            recipientId = message.recipientId,
            content = message.content,
            messageType = message.messageType.name,
            mediaLocalPath = message.mediaLocalPath,
            mediaRemoteUrl = message.mediaRemoteUrl,
            mediaThumbPath = message.mediaThumbPath,
            locationLat = message.locationLat,
            locationLng = message.locationLng,
            locationAddress = message.locationAddress,
            duration = message.duration,
            fileSize = message.fileSize,
            fileName = message.fileName,
            deliveryStatus = message.deliveryStatus.name,
            isIncoming = message.isIncoming,
            timestamp = message.timestamp,
            isDeleted = message.isDeleted,
            quotedMessageId = message.quotedMessageId,
            quotedMessageContent = message.quotedMessageContent,
            quotedMessageSenderName = message.quotedMessageSenderName,
            reactions = serializeReactions(message.reactions),
            isStarred = message.isStarred
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseReactions(json: String?): Map<String, List<String>>? {
        if (json.isNullOrBlank()) return null
        return try {
            val gson = com.google.gson.Gson()
            val type = com.google.gson.reflect.TypeToken.getParameterized(
                Map::class.java, String::class.java, List::class.java
            ).type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            null
        }
    }

    private fun serializeReactions(reactions: Map<String, List<String>>?): String? {
        if (reactions.isNullOrEmpty()) return null
        return com.google.gson.Gson().toJson(reactions)
    }
}
