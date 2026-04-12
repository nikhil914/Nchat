package com.example.nchat.presentation.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.data.remote.xmpp.ChatStateManager
import com.example.nchat.data.remote.xmpp.PresenceManager
import com.example.nchat.data.remote.xmpp.ReceiptManager
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import com.example.nchat.domain.model.MessageType
import com.example.nchat.domain.model.PresenceStatus
import com.example.nchat.domain.usecase.message.GetMessagesUseCase
import com.example.nchat.domain.usecase.message.MarkMessageReadUseCase
import com.example.nchat.domain.usecase.message.SendMessageUseCase
import com.example.nchat.presentation.common.UiState
import com.example.nchat.presentation.common.extensions.toLastSeenString
import com.example.nchat.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val markMessageReadUseCase: MarkMessageReadUseCase,
    private val tokenManager: TokenManager,
    private val contactDao: ContactDao,
    private val presenceManager: PresenceManager,
    private val chatStateManager: ChatStateManager,
    private val receiptManager: ReceiptManager
) : ViewModel() {

    private val _messages = MutableStateFlow<UiState<List<Message>>>(UiState.Loading)
    val messages: StateFlow<UiState<List<Message>>> = _messages.asStateFlow()

    private val _replyingTo = MutableStateFlow<Message?>(null)
    val replyingTo: StateFlow<Message?> = _replyingTo.asStateFlow()

    /** User status text: "online", "typing...", "last seen 2 hours ago" */
    private val _statusText = MutableStateFlow("")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    /** True when contact is online (green dot) */
    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private var chatId: String = ""
    private var recipientJid: String = ""
    private var typingJob: Job? = null

    fun initChat(contactId: String, contactJid: String) {
        chatId = contactId
        recipientJid = contactJid
        observeMessages()
        markAsRead()
        loadContactStatus()
        observePresence()
        observeTypingState()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            getMessagesUseCase(chatId)
                .catch { e ->
                    _messages.value = UiState.Error(e.message ?: "Failed to load messages", e)
                }
                .collect { messageList ->
                    _messages.value = UiState.Success(messageList)
                }
        }
    }

    /**
     * Load initial contact status from DB.
     */
    private fun loadContactStatus() {
        viewModelScope.launch {
            val contact = contactDao.getContactById(chatId)
            if (contact != null) {
                _isOnline.value = contact.isOnline
                _statusText.value = when {
                    contact.isTyping -> "typing..."
                    contact.isOnline -> "online"
                    contact.lastSeen != null -> contact.lastSeen.toLastSeenString()
                    else -> "offline"
                }
            }
        }
    }

    /**
     * Observe real-time presence updates for this contact.
     */
    private fun observePresence() {
        viewModelScope.launch {
            presenceManager.presenceUpdates.collect { update ->
                // Only react to updates for THIS contact
                if (update.jid == recipientJid) {
                    _isOnline.value = update.isOnline
                    _statusText.value = when {
                        update.isOnline -> when (update.status) {
                            PresenceStatus.AWAY -> "away"
                            PresenceStatus.DO_NOT_DISTURB -> "do not disturb"
                            else -> "online"
                        }
                        update.lastSeen != null -> update.lastSeen.toLastSeenString()
                        else -> "offline"
                    }
                }
            }
        }
    }

    /**
     * Observe real-time typing indicator for this contact.
     */
    private fun observeTypingState() {
        viewModelScope.launch {
            chatStateManager.chatStateUpdates.collect { update ->
                if (update.jid == recipientJid) {
                    when (update.state) {
                        com.example.nchat.domain.model.ChatState.COMPOSING -> {
                            _statusText.value = "typing..."
                        }
                        com.example.nchat.domain.model.ChatState.PAUSED -> {
                            // Revert to online/offline status
                            _statusText.value = if (_isOnline.value) "online" else "offline"
                        }
                        else -> {
                            _statusText.value = if (_isOnline.value) "online" else "offline"
                        }
                    }
                }
            }
        }
    }

    fun sendTextMessage(text: String) {
        if (text.isBlank()) return

        val currentUserId = tokenManager.getUserId() ?: "me"
        val replyTo = _replyingTo.value

        val message = Message(
            messageId = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = currentUserId,
            recipientId = recipientJid,
            content = text,
            messageType = MessageType.TEXT,
            deliveryStatus = DeliveryStatus.PENDING,
            isIncoming = false,
            timestamp = System.currentTimeMillis(),
            quotedMessageId = replyTo?.messageId,
            quotedMessageContent = replyTo?.content,
            quotedMessageSenderName = if (replyTo?.isIncoming == true) null else "You"
        )

        viewModelScope.launch {
            sendMessageUseCase(message)
        }

        _replyingTo.value = null
    }

    fun setReplyingTo(message: Message?) {
        _replyingTo.value = message
    }

    /**
     * Mark all messages in this chat as read + send XEP-0333 read receipts.
     */
    fun markAsRead() {
        viewModelScope.launch {
            // 1. Mark all incoming messages as READ in local DB
            markMessageReadUseCase(chatId)

            // 2. Reset unread badge on the contact
            contactDao.resetUnreadCount(chatId)

            // 3. Send XEP-0333 <displayed> markers for incoming messages
            //    Query DB directly (not StateFlow — it might be stale)
            val currentMessages = (_messages.value as? UiState.Success)?.data ?: return@launch
            val unreadIncoming = currentMessages.filter {
                it.isIncoming && it.deliveryStatus != DeliveryStatus.READ
            }
            Log.d("ChatVM", "Sending read receipts for ${unreadIncoming.size} messages")
            unreadIncoming.forEach { msg ->
                // msg.messageId = stanza ID of the original message from sender
                // recipientJid = JID of the contact (i.e. the original SENDER)
                receiptManager.sendReadReceipt(msg.messageId, recipientJid)
            }
        }
    }

    /**
     * Called when user is typing — sends XEP-0085 composing state.
     * Debounces: sends "paused" after 3 seconds of no typing.
     */
    fun onUserTyping() {
        if (!Constants.DEMO_MODE) {
            chatStateManager.sendComposing(recipientJid)

            // Cancel previous paused timer
            typingJob?.cancel()
            typingJob = viewModelScope.launch {
                delay(3000)
                chatStateManager.sendPaused(recipientJid)
            }
        }
    }

    fun onChatOpened() {
        if (!Constants.DEMO_MODE) {
            chatStateManager.sendActive(recipientJid)
        }
    }

    fun onChatClosed() {
        typingJob?.cancel()
        if (!Constants.DEMO_MODE) {
            chatStateManager.sendPaused(recipientJid)
        }
    }
}
