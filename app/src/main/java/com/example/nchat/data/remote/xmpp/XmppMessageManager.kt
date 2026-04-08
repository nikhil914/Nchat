package com.example.nchat.data.remote.xmpp

import android.util.Log
import com.example.nchat.data.local.dao.MessageDao
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.local.entity.ContactEntity
import com.example.nchat.data.mapper.MessageMapper
import com.example.nchat.domain.crypto.CryptoProvider
import com.example.nchat.domain.crypto.EncryptedPayload
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import com.example.nchat.domain.model.MessageType
import com.example.nchat.domain.model.PresenceStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.jivesoftware.smack.chat2.Chat
import org.jivesoftware.smack.chat2.ChatManager
import org.jivesoftware.smack.chat2.IncomingChatMessageListener
import org.jivesoftware.smack.packet.Message as SmackMessage
import org.jxmpp.jid.EntityBareJid
import org.jxmpp.jid.impl.JidCreate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages sending and receiving XMPP messages.
 * All message content flows through CryptoProvider for future E2E encryption.
 */
@Singleton
class XmppMessageManager @Inject constructor(
    private val xmppManager: XmppManager,
    private val cryptoProvider: CryptoProvider,
    private val messageDao: MessageDao,
    private val contactDao: ContactDao
) {
    companion object {
        private const val TAG = "XmppMessageManager"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var chatManager: ChatManager? = null

    private val _incomingMessages = MutableSharedFlow<Message>()
    val incomingMessages: SharedFlow<Message> = _incomingMessages.asSharedFlow()

    /**
     * Initialize chat manager and start listening for incoming messages.
     */
    fun initialize() {
        try {
            val connection = xmppManager.getConnection()
            chatManager = ChatManager.getInstanceFor(connection)

            chatManager?.addIncomingListener(IncomingChatMessageListener { from, message, _ ->
                handleIncomingMessage(from, message)
            })

            Log.d(TAG, "XmppMessageManager initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize message manager", e)
        }
    }

    /**
     * Send a text message via XMPP.
     */
    suspend fun sendMessage(recipientJid: String, content: String, messageId: String): Result<Unit> {
        return try {
            val connection = xmppManager.getConnection()
            val cm = ChatManager.getInstanceFor(connection)
            val jid: EntityBareJid = JidCreate.entityBareFrom(recipientJid)
            val chat = cm.chatWith(jid)

            // Use our messageId as stanza ID so XEP-0184/0333 receipts match back
            val smackMessage = connection.stanzaFactory
                .buildMessageStanza()
                .to(jid)
                .setBody(content)
                .ofType(SmackMessage.Type.chat)
                .build()

            // Set stanza ID for receipt matching
            smackMessage.stanzaId = messageId

            chat.send(smackMessage)

            // Update status to SENT
            messageDao.updateDeliveryStatus(messageId, DeliveryStatus.SENT.name)

            // Also update the contact's last message for the chat list
            val contact = contactDao.getContactByJid(recipientJid)
            val chatId = contact?.contactId ?: recipientJid
            contactDao.updateLastMessage(
                contactId = chatId,
                message = content,
                timestamp = System.currentTimeMillis(),
                messageType = MessageType.TEXT.name,
                deliveryStatus = DeliveryStatus.SENT.name
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send message", e)
            messageDao.updateDeliveryStatus(messageId, DeliveryStatus.FAILED.name)
            Result.failure(e)
        }
    }

    /**
     * Handle incoming XMPP message stanza.
     * BUG FIX: Use asBareJid() — `from` includes resource (user@domain/resource)
     * but ContactDao stores bare JID (user@domain).
     */
    private fun handleIncomingMessage(from: EntityBareJid, smackMessage: SmackMessage) {
        scope.launch {
            try {
                val body = smackMessage.body
                // Filter out null, empty, and blank bodies (e.g. read receipt stanzas)
                if (body.isNullOrBlank()) return@launch
                // CRITICAL: Use bare JID for contact lookup (strip /resource)
                val senderBareJid = from.asBareJid().toString()

                // Decrypt (NoOp for now)
                val decrypted = cryptoProvider.decryptMessage(
                    EncryptedPayload(content = body, isEncrypted = false),
                    senderBareJid
                )

                // Look up contact by bare JID
                var contact = contactDao.getContactByJid(senderBareJid)

                // BUG FIX: If contact doesn't exist, auto-create it so the message shows up
                if (contact == null) {
                    val displayName = senderBareJid.substringBefore("@")
                        .replaceFirstChar { it.uppercase() }
                    val newContact = ContactEntity(
                        contactId = senderBareJid.substringBefore("@"),
                        displayName = displayName,
                        avatarUrl = null,
                        jid = senderBareJid,
                        phoneNumber = null,
                        lastSeen = null,
                        isOnline = true,
                        presenceStatus = PresenceStatus.ONLINE.name,
                        lastMessage = null,
                        lastMessageTimestamp = null,
                        lastMessageType = null,
                        lastMessageDeliveryStatus = null,
                        unreadCount = 0,
                        isTyping = false,
                        isMuted = false,
                        isPinned = false,
                        isBlocked = false
                    )
                    contactDao.insertContact(newContact)
                    contact = newContact
                    Log.d(TAG, "Auto-created contact for $senderBareJid")
                }

                val chatId = contact.contactId

                val message = Message(
                    messageId = smackMessage.stanzaId ?: UUID.randomUUID().toString(),
                    chatId = chatId,
                    senderId = senderBareJid,
                    recipientId = "me",
                    content = decrypted,
                    messageType = MessageType.TEXT,
                    deliveryStatus = DeliveryStatus.DELIVERED,
                    isIncoming = true,
                    timestamp = System.currentTimeMillis()
                )

                // Insert into Room DB
                messageDao.insertMessage(MessageMapper.toEntity(message))

                // Update contact's last message (this updates the chat list)
                contactDao.updateLastMessage(
                    contactId = chatId,
                    message = decrypted,
                    timestamp = message.timestamp,
                    messageType = MessageType.TEXT.name,
                    deliveryStatus = null  // incoming — no delivery status for us
                )

                // Increment unread count
                contactDao.incrementUnreadCount(chatId)

                // Emit for observers
                _incomingMessages.emit(message)

                Log.d(TAG, "Received message from $senderBareJid: ${decrypted.take(50)}")
            } catch (e: Exception) {
                Log.e(TAG, "Error handling incoming message", e)
            }
        }
    }
}
