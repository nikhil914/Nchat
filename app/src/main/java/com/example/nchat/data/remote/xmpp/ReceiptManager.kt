package com.example.nchat.data.remote.xmpp

import android.util.Log
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.data.local.dao.MessageDao
import com.example.nchat.domain.model.DeliveryStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.jivesoftware.smack.StanzaListener
import org.jivesoftware.smack.filter.StanzaFilter
import org.jivesoftware.smack.packet.ExtensionElement
import org.jivesoftware.smack.packet.StandardExtensionElement
import org.jivesoftware.smack.packet.Message as SmackMessage
import org.jivesoftware.smack.packet.XmlEnvironment
import org.jivesoftware.smackx.receipts.DeliveryReceiptManager
import org.jivesoftware.smackx.receipts.ReceiptReceivedListener
import org.jxmpp.jid.impl.JidCreate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Full WhatsApp-style receipt system:
 *
 * PENDING   → clock icon    — saved locally, not yet sent via XMPP
 * SENT      → single ✓      — XMPP stanza sent (server accepted)
 * DELIVERED → double ✓✓     — XEP-0184 delivery receipt from recipient device
 * READ      → blue ✓✓       — XEP-0333 Chat Marker <displayed> from recipient
 */
@Singleton
class ReceiptManager @Inject constructor(
    private val xmppManager: XmppManager,
    private val messageDao: MessageDao,
    private val contactDao: ContactDao
) {
    companion object {
        private const val TAG = "ReceiptManager"
        private const val XMLNS_CHAT_MARKERS = "urn:xmpp:chat-markers:0"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun initialize() {
        try {
            val connection = xmppManager.getConnection()
            setupDeliveryReceipts(connection)
            setupChatMarkers(connection)
            Log.d(TAG, "ReceiptManager initialized (XEP-0184 + XEP-0333)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ReceiptManager", e)
        }
    }

    // ═══════════════════════════════════════════════════════════
    // XEP-0184: Delivery Receipts  (SENT → DELIVERED)
    // ═══════════════════════════════════════════════════════════

    private fun setupDeliveryReceipts(connection: org.jivesoftware.smack.XMPPConnection) {
        val drm = DeliveryReceiptManager.getInstanceFor(connection)
        drm.autoAddDeliveryReceiptRequests()
        drm.autoReceiptMode = DeliveryReceiptManager.AutoReceiptMode.always

        drm.addReceiptReceivedListener(ReceiptReceivedListener { fromJid, _, receiptId, _ ->
            scope.launch {
                Log.d(TAG, "◆ XEP-0184 receipt: stanzaId=$receiptId from=$fromJid")

                // receiptId = the stanza ID of OUR original sent message
                // This should match our messageId since we set stanzaId = messageId
                val rows = messageDao.updateDeliveryStatus(receiptId, DeliveryStatus.DELIVERED.name)
                Log.d(TAG, "  → Updated $rows message(s) to DELIVERED")

                // Also update the contact list tick
                updateContactDeliveryStatus(fromJid.asBareJid().toString(), DeliveryStatus.DELIVERED)
            }
        })
    }

    // ═══════════════════════════════════════════════════════════
    // XEP-0333: Chat Markers  (DELIVERED → READ)
    // ═══════════════════════════════════════════════════════════

    private fun setupChatMarkers(connection: org.jivesoftware.smack.XMPPConnection) {
        // Listen for ALL incoming message stanzas, then filter for <displayed>
        connection.addAsyncStanzaListener(
            StanzaListener { stanza ->
                if (stanza is SmackMessage) {
                    processChatMarker(stanza)
                }
            },
            StanzaFilter { stanza ->
                // Accept any chat message — we'll check for marker inside
                stanza is SmackMessage && stanza.type == SmackMessage.Type.chat
            }
        )
    }

    /**
     * Check if a message contains a <displayed> chat marker and process it.
     */
    private fun processChatMarker(message: SmackMessage) {
        // Skip messages with a body (those are real chat messages, not markers)
        if (!message.body.isNullOrBlank()) return

        scope.launch {
            try {
                // Find <displayed> extension in the message
                val originalMsgId = extractDisplayedId(message) ?: return@launch
                val fromJid = message.from?.asBareJid()?.toString() ?: return@launch

                Log.d(TAG, "◆ XEP-0333 read marker: refId=$originalMsgId from=$fromJid")

                // The originalMsgId is the stanza ID of the message WE sent.
                // We used our messageId as stanza ID, so this matches.
                val rows = messageDao.updateDeliveryStatus(
                    originalMsgId, DeliveryStatus.READ.name
                )
                Log.d(TAG, "  → Updated $rows message(s) to READ")

                updateContactDeliveryStatus(fromJid, DeliveryStatus.READ)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing chat marker", e)
            }
        }
    }

    /**
     * Extract the reference message ID from a <displayed> element.
     * Handles both:
     * - Our own DisplayedMarker class (direct field access)
     * - StandardExtensionElement from other XMPP clients (getAttribute)
     */
    private fun extractDisplayedId(message: SmackMessage): String? {
        for (ext in message.extensions) {
            if (ext.elementName == "displayed" && ext.namespace == XMLNS_CHAT_MARKERS) {
                // Our own class
                if (ext is DisplayedMarker) {
                    return ext.refId
                }
                // Smack parses unknown extensions as StandardExtensionElement
                if (ext is StandardExtensionElement) {
                    return ext.getAttributeValue("id")
                }
                // Fallback: try toString / regex
                val str = ext.toString()
                val regex = """id=["\']([^"\']+)["\']""".toRegex()
                return regex.find(str)?.groupValues?.get(1)
            }
        }
        return null
    }

    // ═══════════════════════════════════════════════════════════
    // Outgoing: Send read receipt when WE read THEIR messages
    // ═══════════════════════════════════════════════════════════

    /**
     * Send XEP-0333 <displayed> marker back to the message sender.
     * This makes THEIR client show blue ✓✓ for the messages we read.
     *
     * The stanza has NO body — so it won't appear as a chat message.
     */
    fun sendReadReceipt(messageId: String, senderJid: String) {
        scope.launch {
            try {
                // Mark as read in our local DB
                messageDao.updateDeliveryStatus(messageId, DeliveryStatus.READ.name)

                // Send <displayed> marker to the original sender
                val connection = xmppManager.getConnection()
                val jid = JidCreate.entityBareFrom(senderJid)

                val markerStanza = connection.stanzaFactory
                    .buildMessageStanza()
                    .to(jid)
                    .ofType(SmackMessage.Type.chat)
                    .addExtension(DisplayedMarker(messageId))
                    .build()
                // Intentionally NO body — this is a marker-only stanza

                connection.sendStanza(markerStanza)
                Log.d(TAG, "◆ Sent <displayed> marker for $messageId to $senderJid")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send read receipt for $messageId", e)
            }
        }
    }

    // ═══════════════════════════════════════════════════════════
    // Helpers
    // ═══════════════════════════════════════════════════════════

    private suspend fun updateContactDeliveryStatus(bareJid: String, status: DeliveryStatus) {
        try {
            val contact = contactDao.getContactByJid(bareJid) ?: return
            if (contact.lastMessageDeliveryStatus != null) {
                contactDao.updateLastMessage(
                    contactId = contact.contactId,
                    message = contact.lastMessage,
                    timestamp = contact.lastMessageTimestamp ?: System.currentTimeMillis(),
                    messageType = contact.lastMessageType,
                    deliveryStatus = status.name
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update contact delivery status", e)
        }
    }

    /**
     * XEP-0333 Chat Marker extension element:
     * <displayed xmlns="urn:xmpp:chat-markers:0" id="original-message-stanza-id"/>
     */
    class DisplayedMarker(val refId: String) : ExtensionElement {
        override fun getElementName(): String = "displayed"
        override fun getNamespace(): String = XMLNS_CHAT_MARKERS
        override fun toXML(enclosingNamespace: XmlEnvironment?): CharSequence {
            return "<displayed xmlns=\"$XMLNS_CHAT_MARKERS\" id=\"$refId\"/>"
        }
    }
}
