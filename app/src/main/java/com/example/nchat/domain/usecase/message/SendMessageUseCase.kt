package com.example.nchat.domain.usecase.message

import com.example.nchat.domain.crypto.CryptoProvider
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import com.example.nchat.domain.repository.ContactRepository
import com.example.nchat.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * Use case for sending a text message via XMPP.
 * Message goes through CryptoProvider before being sent.
 */
class SendMessageUseCase @Inject constructor(
    private val messageRepository: MessageRepository,
    private val contactRepository: ContactRepository,
    private val cryptoProvider: CryptoProvider
) {
    suspend operator fun invoke(message: Message): Result<Unit> {
        // 1. Insert with PENDING status (optimistic update)
        val pendingMessage = message.copy(deliveryStatus = DeliveryStatus.PENDING)
        messageRepository.insertMessage(pendingMessage)

        // 2. Update contact's last message
        contactRepository.updateLastMessage(
            contactId = message.chatId,
            message = message.content ?: getMediaLabel(message),
            timestamp = message.timestamp,
            messageType = message.messageType.name,
            deliveryStatus = DeliveryStatus.PENDING.name
        )

        // 3. Encrypt message content (NoOp for now)
        // TODO:ENCRYPTION - This will use real encryption once SignalCryptoProvider is active
        val contentToSend = if (message.content != null) {
            val encrypted = cryptoProvider.encryptMessage(message.content, message.recipientId)
            encrypted.content
        } else {
            message.content
        }

        // 4. Send via repository (which delegates to XMPP)
        val sendMessage = message.copy(
            content = contentToSend,
            deliveryStatus = DeliveryStatus.SENDING
        )
        return messageRepository.sendMessage(sendMessage)
    }

    private fun getMediaLabel(message: Message): String {
        return when (message.messageType) {
            com.example.nchat.domain.model.MessageType.IMAGE -> "📷 Photo"
            com.example.nchat.domain.model.MessageType.VIDEO -> "🎬 Video"
            com.example.nchat.domain.model.MessageType.AUDIO -> "🎵 Audio"
            com.example.nchat.domain.model.MessageType.VOICE_NOTE -> "🎤 Voice message"
            com.example.nchat.domain.model.MessageType.LOCATION -> "📍 Location"
            com.example.nchat.domain.model.MessageType.FILE -> "📄 ${message.fileName ?: "Document"}"
            else -> ""
        }
    }
}
