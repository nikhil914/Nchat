package com.example.nchat.data.remote.xmpp

import android.util.Log
import com.example.nchat.data.local.dao.ContactDao
import com.example.nchat.domain.model.PresenceStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.jivesoftware.smack.packet.Presence
import org.jivesoftware.smack.roster.Roster
import org.jivesoftware.smack.roster.RosterListener
import org.jxmpp.jid.BareJid
import org.jxmpp.jid.Jid
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages XMPP roster and presence updates.
 * Maps XMPP presence types to WhatsApp-style display.
 */
@Singleton
class PresenceManager @Inject constructor(
    private val xmppManager: XmppManager,
    private val contactDao: ContactDao
) {
    companion object {
        private const val TAG = "PresenceManager"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    data class PresenceUpdate(
        val jid: String,
        val status: PresenceStatus,
        val isOnline: Boolean,
        val lastSeen: Long?
    )

    private val _presenceUpdates = MutableSharedFlow<PresenceUpdate>()
    val presenceUpdates: SharedFlow<PresenceUpdate> = _presenceUpdates.asSharedFlow()

    /**
     * Initialize roster listener for presence changes.
     */
    fun initialize() {
        try {
            val connection = xmppManager.getConnection()
            val roster = Roster.getInstanceFor(connection)
            roster.subscriptionMode = Roster.SubscriptionMode.accept_all

            roster.addRosterListener(object : RosterListener {
                override fun entriesAdded(addresses: MutableCollection<Jid>?) {
                    Log.d(TAG, "Roster entries added: ${addresses?.size}")
                }

                override fun entriesUpdated(addresses: MutableCollection<Jid>?) {
                    Log.d(TAG, "Roster entries updated: ${addresses?.size}")
                }

                override fun entriesDeleted(addresses: MutableCollection<Jid>?) {
                    Log.d(TAG, "Roster entries deleted: ${addresses?.size}")
                }

                override fun presenceChanged(presence: Presence?) {
                    presence?.let { handlePresenceChange(it) }
                }
            })

            Log.d(TAG, "PresenceManager initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize presence manager", e)
        }
    }

    private fun handlePresenceChange(presence: Presence) {
        scope.launch {
            val jid = presence.from?.asBareJid()?.toString() ?: return@launch
            val now = System.currentTimeMillis()

            val (status, isOnline) = when {
                presence.type == Presence.Type.unavailable -> PresenceStatus.OFFLINE to false
                presence.mode == Presence.Mode.dnd -> PresenceStatus.DO_NOT_DISTURB to true
                presence.mode == Presence.Mode.away || presence.mode == Presence.Mode.xa -> PresenceStatus.AWAY to true
                else -> PresenceStatus.ONLINE to true
            }

            val lastSeen = if (!isOnline) now else null

            // Update Room DB
            contactDao.updatePresence(jid, isOnline, status.name, lastSeen)

            // Emit for observers
            _presenceUpdates.emit(PresenceUpdate(jid, status, isOnline, lastSeen))

            Log.d(TAG, "Presence changed: $jid → $status (online=$isOnline)")
        }
    }

    /**
     * Set the current user's presence status.
     */
    fun setMyPresence(status: PresenceStatus) {
        try {
            val connection = xmppManager.getConnection()
            val presence = when (status) {
                PresenceStatus.ONLINE -> connection.stanzaFactory.buildPresenceStanza()
                    .ofType(Presence.Type.available)
                    .setMode(Presence.Mode.available)
                    .build()
                PresenceStatus.AWAY -> connection.stanzaFactory.buildPresenceStanza()
                    .ofType(Presence.Type.available)
                    .setMode(Presence.Mode.away)
                    .build()
                PresenceStatus.DO_NOT_DISTURB -> connection.stanzaFactory.buildPresenceStanza()
                    .ofType(Presence.Type.available)
                    .setMode(Presence.Mode.dnd)
                    .build()
                PresenceStatus.OFFLINE -> connection.stanzaFactory.buildPresenceStanza()
                    .ofType(Presence.Type.unavailable)
                    .build()
            }
            connection.sendStanza(presence)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set presence", e)
        }
    }
}
