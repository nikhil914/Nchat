package com.example.nchat.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.nchat.data.local.dao.MessageDao
import com.example.nchat.data.mapper.MessageMapper
import com.example.nchat.data.remote.xmpp.XmppMessageManager
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import com.example.nchat.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao,
    private val xmppMessageManager: XmppMessageManager
) : MessageRepository {

    override fun getMessagesForChat(chatId: String): Flow<List<Message>> {
        return messageDao.getMessagesForChat(chatId).map { entities ->
            entities.map { MessageMapper.toDomain(it) }
        }
    }

    override fun getPagedMessagesForChat(chatId: String): Flow<PagingData<Message>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false,
                prefetchDistance = 10
            ),
            pagingSourceFactory = { messageDao.getPagedMessagesForChat(chatId) }
        ).flow.map { pagingData ->
            pagingData.map { MessageMapper.toDomain(it) }
        }
    }

    override suspend fun sendMessage(message: Message): Result<Unit> {
        // Update status to SENDING
        messageDao.updateDeliveryStatus(message.messageId, DeliveryStatus.SENDING.name)

        // Send via XMPP
        return xmppMessageManager.sendMessage(
            recipientJid = message.recipientId,
            content = message.content ?: "",
            messageId = message.messageId
        )
    }

    override suspend fun insertMessage(message: Message) {
        messageDao.insertMessage(MessageMapper.toEntity(message))
    }

    override suspend fun updateDeliveryStatus(messageId: String, status: DeliveryStatus) {
        messageDao.updateDeliveryStatus(messageId, status.name)
    }

    override suspend fun deleteMessage(messageId: String) {
        messageDao.deleteMessage(messageId)
    }

    override suspend fun starMessage(messageId: String, isStarred: Boolean) {
        messageDao.starMessage(messageId, isStarred)
    }

    override fun getUnreadCount(chatId: String): Flow<Int> {
        return messageDao.getUnreadCount(chatId)
    }

    override suspend fun markChatAsRead(chatId: String) {
        messageDao.markChatAsRead(chatId)
    }

    override suspend fun searchMessages(query: String): List<Message> {
        return messageDao.searchMessages(query).map { MessageMapper.toDomain(it) }
    }

    override suspend fun getMessageById(messageId: String): Message? {
        return messageDao.getMessageById(messageId)?.let { MessageMapper.toDomain(it) }
    }

    override suspend fun fetchMessageHistory(
        chatId: String,
        beforeTimestamp: Long,
        limit: Int
    ): List<Message> {
        // TODO: Implement XEP-0313 MAM (Message Archive Management) for server history
        // For now, load from local Room DB
        return messageDao.getMessagesBefore(chatId, beforeTimestamp, limit)
            .map { MessageMapper.toDomain(it) }
    }
}
