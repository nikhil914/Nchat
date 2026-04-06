package com.example.nchat.domain.repository

import androidx.paging.PagingData
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import kotlinx.coroutines.flow.Flow

/**
 * Message repository interface.
 */
interface MessageRepository {
    fun getMessagesForChat(chatId: String): Flow<List<Message>>
    fun getPagedMessagesForChat(chatId: String): Flow<PagingData<Message>>
    suspend fun sendMessage(message: Message): Result<Unit>
    suspend fun insertMessage(message: Message)
    suspend fun updateDeliveryStatus(messageId: String, status: DeliveryStatus)
    suspend fun deleteMessage(messageId: String)
    suspend fun starMessage(messageId: String, isStarred: Boolean)
    fun getUnreadCount(chatId: String): Flow<Int>
    suspend fun markChatAsRead(chatId: String)
    suspend fun searchMessages(query: String): List<Message>
    suspend fun getMessageById(messageId: String): Message?
    suspend fun fetchMessageHistory(chatId: String, beforeTimestamp: Long, limit: Int): List<Message>
}
