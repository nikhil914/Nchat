package com.example.nchat.data.remote.xmpp

import android.util.Log
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.domain.model.ChatState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.jivesoftware.smackx.chatstates.ChatStateListener
import org.jivesoftware.smackx.chatstates.ChatStateManager as SmackChatStateManager
import org.jivesoftware.smack.chat2.Chat
import org.jivesoftware.smack.chat2.ChatManager
import org.jxmpp.jid.impl.JidCreate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages chat state notifications (XEP-0085).
 * Sends typing indicators and listens for remote typing state changes.
 */
@Singleton
class ChatStateManager @Inject constructor(
    private val xmppManager: XmppManager,
    private val contactDao: ContactDao
) {
    companion object {
        private const val TAG = "ChatStateManager"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    data class ChatStateUpdate(
        val jid: String,
        val state: ChatState
    )

    private val _chatStateUpdates = MutableSharedFlow<ChatStateUpdate>()
    val chatStateUpdates: SharedFlow<ChatStateUpdate> = _chatStateUpdates.asSharedFlow()

    /**
     * Initialize chat state listener.
     */
    fun initialize() {
        try {
            val connection = xmppManager.getConnection()
            val chatManager = ChatManager.getInstanceFor(connection)

            // Listen for incoming chat state changes
            chatManager.addIncomingListener { from, message, _ ->
                // Chat state extension is parsed automatically by Smack
                val extensions = message.extensions
                for (ext in extensions) {
                    if (ext.namespace == "http://jabber.org/protocol/chatstates") {
                        val state = when (ext.elementName) {
                            "composing" -> ChatState.COMPOSING
                            "paused" -> ChatState.PAUSED
                            "active" -> ChatState.ACTIVE
                            "inactive" -> ChatState.INACTIVE
                            "gone" -> ChatState.GONE
                            else -> null
                        }
                        state?.let {
                            handleChatStateChange(from.toString(), it)
                        }
                    }
                }
            }

            Log.d(TAG, "ChatStateManager initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ChatStateManager", e)
        }
    }

    private fun handleChatStateChange(jid: String, state: ChatState) {
        scope.launch {
            val isTyping = state == ChatState.COMPOSING
            contactDao.updateTypingState(jid, isTyping)
            _chatStateUpdates.emit(ChatStateUpdate(jid, state))
            Log.d(TAG, "Chat state from $jid: $state")
        }
    }

    /**
     * Send composing state to a contact.
     */
    fun sendComposing(recipientJid: String) {
        sendChatState(recipientJid, org.jivesoftware.smackx.chatstates.ChatState.composing)
    }

    /**
     * Send paused (stopped typing) state to a contact.
     */
    fun sendPaused(recipientJid: String) {
        sendChatState(recipientJid, org.jivesoftware.smackx.chatstates.ChatState.paused)
    }

    /**
     * Send active state to a contact.
     */
    fun sendActive(recipientJid: String) {
        sendChatState(recipientJid, org.jivesoftware.smackx.chatstates.ChatState.active)
    }

    private fun sendChatState(recipientJid: String, state: org.jivesoftware.smackx.chatstates.ChatState) {
        try {
            val connection = xmppManager.getConnection()
            val chatManager = ChatManager.getInstanceFor(connection)
            val jid = JidCreate.entityBareFrom(recipientJid)
            val chat = chatManager.chatWith(jid)

            val csm = SmackChatStateManager.getInstance(connection)
            csm.setCurrentState(state, chat)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send chat state", e)
        }
    }
}
