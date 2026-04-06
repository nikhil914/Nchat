package com.example.nchat.domain.usecase.message

import com.example.nchat.domain.repository.ContactRepository
import com.example.nchat.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * Use case for marking all messages in a chat as read.
 * Updates both message delivery status and resets contact unread count.
 */
class MarkMessageReadUseCase @Inject constructor(
    private val messageRepository: MessageRepository,
    private val contactRepository: ContactRepository
) {
    suspend operator fun invoke(chatId: String) {
        messageRepository.markChatAsRead(chatId)
        contactRepository.resetUnreadCount(chatId)
    }
}
