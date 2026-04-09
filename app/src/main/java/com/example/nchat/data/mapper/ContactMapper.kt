package com.example.nchat.data.mapper

import com.example.nchat.data.local.entity.ContactEntity
import com.example.nchat.data.remote.dto.ContactDto
import com.example.nchat.domain.model.Contact
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.MessageType
import com.example.nchat.domain.model.PresenceStatus

object ContactMapper {

    fun toDomain(entity: ContactEntity): Contact {
        return Contact(
            contactId = entity.contactId,
            displayName = entity.displayName,
            avatarUrl = entity.avatarUrl,
            jid = entity.jid,
            lastSeen = entity.lastSeen,
            isOnline = entity.isOnline,
            presenceStatus = try {
                PresenceStatus.valueOf(entity.presenceStatus)
            } catch (e: Exception) {
                PresenceStatus.OFFLINE
            },
            lastMessage = entity.lastMessage,
            lastMessageTimestamp = entity.lastMessageTimestamp,
            lastMessageType = entity.lastMessageType?.let {
                try { MessageType.valueOf(it) } catch (e: Exception) { null }
            },
            lastMessageDeliveryStatus = entity.lastMessageDeliveryStatus?.let {
                try { DeliveryStatus.valueOf(it) } catch (e: Exception) { null }
            },
            unreadCount = entity.unreadCount,
            isTyping = entity.isTyping,
            isMuted = entity.isMuted,
            isPinned = entity.isPinned
        )
    }

    fun toEntity(contact: Contact): ContactEntity {
        return ContactEntity(
            contactId = contact.contactId,
            displayName = contact.displayName,
            avatarUrl = contact.avatarUrl,
            jid = contact.jid,
            phoneNumber = null,
            lastSeen = contact.lastSeen,
            isOnline = contact.isOnline,
            presenceStatus = contact.presenceStatus.name,
            lastMessage = contact.lastMessage,
            lastMessageTimestamp = contact.lastMessageTimestamp,
            lastMessageType = contact.lastMessageType?.name,
            lastMessageDeliveryStatus = contact.lastMessageDeliveryStatus?.name,
            unreadCount = contact.unreadCount,
            isTyping = contact.isTyping,
            isMuted = contact.isMuted,
            isPinned = contact.isPinned
        )
    }

    fun dtoToEntity(dto: ContactDto): ContactEntity {
        return ContactEntity(
            contactId = dto.contactId,
            displayName = dto.displayName,
            avatarUrl = dto.avatarUrl,
            jid = dto.jid,
            phoneNumber = dto.phoneNumber,
            lastSeen = null,
            isOnline = false,
            presenceStatus = PresenceStatus.OFFLINE.name,
            lastMessage = null,
            lastMessageTimestamp = null,
            lastMessageType = null,
            lastMessageDeliveryStatus = null,
            unreadCount = 0,
            isTyping = false,
            isMuted = false,
            isPinned = false
        )
    }
}
