package com.example.nchat.domain.usecase.message

import com.example.nchat.domain.model.Message
import com.example.nchat.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing messages in a chat.
 */
class GetMessagesUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {
    operator fun invoke(chatId: String): Flow<List<Message>> {
        return messageRepository.getMessagesForChat(chatId)
    }
}
