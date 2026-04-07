package com.example.nchat.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.nchat.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp DESC")
    fun getPagedMessagesForChat(chatId: String): PagingSource<Int, MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET deliveryStatus = :status WHERE messageId = :messageId")
    suspend fun updateDeliveryStatus(messageId: String, status: String)

    /** Match by stanza ID for XEP-0184 delivery receipts. Returns rows affected. */
    @Query("UPDATE messages SET deliveryStatus = :status WHERE messageId = :stanzaId")
    suspend fun updateDeliveryStatusByStanzaId(stanzaId: String, status: String): Int

    @Query("UPDATE messages SET isDeleted = 1, content = null WHERE messageId = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Query("UPDATE messages SET isStarred = :isStarred WHERE messageId = :messageId")
    suspend fun starMessage(messageId: String, isStarred: Boolean)

    @Query("SELECT COUNT(*) FROM messages WHERE chatId = :chatId AND isIncoming = 1 AND deliveryStatus != 'READ'")
    fun getUnreadCount(chatId: String): Flow<Int>

    @Query("UPDATE messages SET deliveryStatus = 'READ' WHERE chatId = :chatId AND isIncoming = 1 AND deliveryStatus != 'READ'")
    suspend fun markChatAsRead(chatId: String)

    @Query("SELECT * FROM messages WHERE content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    suspend fun searchMessages(query: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE messageId = :messageId")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE chatId = :chatId AND timestamp < :beforeTimestamp ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getMessagesBefore(chatId: String, beforeTimestamp: Long, limit: Int): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE isStarred = 1 ORDER BY timestamp DESC")
    fun getStarredMessages(): Flow<List<MessageEntity>>

    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun deleteAllMessagesInChat(chatId: String)
}
