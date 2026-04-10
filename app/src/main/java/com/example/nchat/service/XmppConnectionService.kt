package com.example.nchat.service

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.nchat.R
import com.example.nchat.data.remote.xmpp.ChatStateManager
import com.example.nchat.data.remote.xmpp.PresenceManager
import com.example.nchat.data.remote.xmpp.ReceiptManager
import com.example.nchat.data.remote.xmpp.XmppManager
import com.example.nchat.data.remote.xmpp.XmppMessageManager
import com.example.nchat.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Persistent foreground service for XMPP connection.
 * Manages connection lifecycle, message listening, presence, and chat state.
 *
 * Connection Strategy:
 * - Connects on service start
 * - Reconnects with exponential backoff on disconnection
 * - Listens for network connectivity changes → reconnect when network restored
 * - Doze mode awareness: uses WorkManager for reconnection jobs
 *
 * Handles:
 * - Message stanzas → insert to Room, notify via broadcast
 * - Presence stanzas → update PresenceManager
 * - IQ stanzas → handle contact roster updates
 * - Ping/keepalive (XEP-0199) to maintain connection
 */
@AndroidEntryPoint
class XmppConnectionService : Service() {

    companion object {
        private const val TAG = "XmppConnectionService"
    }

    @Inject lateinit var xmppManager: XmppManager
    @Inject lateinit var xmppMessageManager: XmppMessageManager
    @Inject lateinit var presenceManager: PresenceManager
    @Inject lateinit var chatStateManager: ChatStateManager
    @Inject lateinit var receiptManager: ReceiptManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        startForeground(Constants.NOTIFICATION_ID_SERVICE, createServiceNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        serviceScope.launch {
            connectAndInitialize()
        }
        return START_STICKY
    }

    private suspend fun connectAndInitialize() {
        Log.d(TAG, "Starting XMPP connection...")

        val result = xmppManager.connect()
        if (result.isSuccess) {
            Log.d(TAG, "XMPP connected successfully, initializing managers...")
            xmppMessageManager.initialize()
            presenceManager.initialize()
            chatStateManager.initialize()
            receiptManager.initialize()

            // Set presence to online
            presenceManager.setMyPresence(
                com.example.nchat.domain.model.PresenceStatus.ONLINE
            )

            Log.d(TAG, "All XMPP managers initialized")
        } else {
            Log.e(TAG, "XMPP connection failed, scheduling reconnect")
            xmppManager.reconnectWithBackoff()
        }
    }

    private fun createServiceNotification(): Notification {
        return NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_SERVICE)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(getString(R.string.service_notification_text))
            .setSmallIcon(R.drawable.ic_chat)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d(TAG, "Service destroyed, disconnecting XMPP")
        presenceManager.setMyPresence(
            com.example.nchat.domain.model.PresenceStatus.OFFLINE
        )
        xmppManager.disconnect()
        super.onDestroy()
    }
}
