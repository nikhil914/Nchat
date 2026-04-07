package com.example.nchat.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nchat.data.local.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Query("""
        SELECT * FROM contacts 
        ORDER BY isPinned DESC, lastMessageTimestamp DESC
    """)
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Query("UPDATE contacts SET isOnline = :isOnline, presenceStatus = :status, lastSeen = :lastSeen WHERE jid = :jid")
    suspend fun updatePresence(jid: String, isOnline: Boolean, status: String, lastSeen: Long?)

    @Query("UPDATE contacts SET isTyping = :isTyping WHERE jid = :jid")
    suspend fun updateTypingState(jid: String, isTyping: Boolean)

    @Query("""
        UPDATE contacts SET 
            lastMessage = :message, 
            lastMessageTimestamp = :timestamp,
            lastMessageType = :messageType,
            lastMessageDeliveryStatus = :deliveryStatus
        WHERE contactId = :contactId
    """)
    suspend fun updateLastMessage(
        contactId: String,
        message: String?,
        timestamp: Long,
        messageType: String?,
        deliveryStatus: String?
    )

    @Query("UPDATE contacts SET unreadCount = unreadCount + 1 WHERE contactId = :contactId")
    suspend fun incrementUnreadCount(contactId: String)

    @Query("UPDATE contacts SET unreadCount = 0 WHERE contactId = :contactId")
    suspend fun resetUnreadCount(contactId: String)

    @Query("SELECT * FROM contacts WHERE jid = :jid LIMIT 1")
    suspend fun getContactByJid(jid: String): ContactEntity?

    @Query("SELECT * FROM contacts WHERE contactId = :contactId LIMIT 1")
    suspend fun getContactById(contactId: String): ContactEntity?

    @Query("SELECT * FROM contacts WHERE displayName LIKE '%' || :query || '%' ORDER BY displayName ASC")
    fun searchContacts(query: String): Flow<List<ContactEntity>>

    @Query("DELETE FROM contacts WHERE contactId = :contactId")
    suspend fun deleteContact(contactId: String)

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun getContactCount(): Int
}
