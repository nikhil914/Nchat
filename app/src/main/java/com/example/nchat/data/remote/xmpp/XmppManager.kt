package com.example.nchat.data.remote.xmpp

import android.util.Log
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.jivesoftware.smack.ConnectionConfiguration
import org.jivesoftware.smack.ConnectionListener
import org.jivesoftware.smack.ReconnectionManager
import org.jivesoftware.smack.XMPPConnection
import org.jivesoftware.smack.tcp.XMPPTCPConnection
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration
import org.jxmpp.jid.impl.JidCreate
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

/**
 * Central XMPP connection manager. Handles connect/disconnect/reconnect lifecycle.
 */
@Singleton
class XmppManager @Inject constructor(
    private val tokenManager: TokenManager
) {
    companion object {
        private const val TAG = "XmppManager"
    }

    private var connection: XMPPTCPConnection? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    enum class ConnectionState {
        DISCONNECTED, CONNECTING, CONNECTED, AUTHENTICATED, ERROR
    }

    /**
     * Connect and authenticate with XMPP server.
     */
    suspend fun connect(): Result<Unit> {
        val jid = tokenManager.getXmppJid() ?: return Result.failure(
            IllegalStateException("No XMPP credentials stored")
        )
        val password = tokenManager.getXmppPassword() ?: return Result.failure(
            IllegalStateException("No XMPP password stored")
        )

        return try {
            _connectionState.value = ConnectionState.CONNECTING

            val config = XMPPTCPConnectionConfiguration.builder()
                .setXmppDomain(Constants.XMPP_DOMAIN)
                .setHost(Constants.XMPP_HOST)
                .setPort(Constants.XMPP_PORT)
                .setUsernameAndPassword(
                    JidCreate.entityBareFrom(jid).localpartOrNull?.toString() ?: jid,
                    password
                )
                .setCompressionEnabled(true)
                .setSendPresence(true)
                .setSecurityMode(ConnectionConfiguration.SecurityMode.disabled)
                .build()

            val conn = XMPPTCPConnection(config)

            conn.addConnectionListener(object : ConnectionListener {
                override fun connected(connection: XMPPConnection?) {
                    Log.d(TAG, "Connected to XMPP server")
                    _connectionState.value = ConnectionState.CONNECTED
                }

                override fun authenticated(connection: XMPPConnection?, resumed: Boolean) {
                    Log.d(TAG, "Authenticated with XMPP server (resumed=$resumed)")
                    _connectionState.value = ConnectionState.AUTHENTICATED
                }

                override fun connectionClosed() {
                    Log.d(TAG, "XMPP connection closed")
                    _connectionState.value = ConnectionState.DISCONNECTED
                }

                override fun connectionClosedOnError(e: Exception?) {
                    Log.e(TAG, "XMPP connection closed on error", e)
                    _connectionState.value = ConnectionState.ERROR
                }
            })

            // Enable reconnection
            ReconnectionManager.getInstanceFor(conn).apply {
                enableAutomaticReconnection()
                setReconnectionPolicy(ReconnectionManager.ReconnectionPolicy.RANDOM_INCREASING_DELAY)
            }

            conn.connect()
            conn.login()
            connection = conn

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to connect to XMPP", e)
            _connectionState.value = ConnectionState.ERROR
            Result.failure(e)
        }
    }

    /**
     * Disconnect from XMPP server.
     */
    fun disconnect() {
        try {
            connection?.disconnect()
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting", e)
        } finally {
            connection = null
            _connectionState.value = ConnectionState.DISCONNECTED
        }
    }

    /**
     * Get the current XMPP connection. Throws if not connected.
     */
    fun getConnection(): XMPPTCPConnection {
        return connection ?: throw IllegalStateException("XMPP not connected")
    }

    /**
     * Check if currently connected and authenticated.
     */
    fun isConnected(): Boolean {
        return connection?.isConnected == true && connection?.isAuthenticated == true
    }

    /**
     * Reconnect with exponential backoff.
     */
    fun reconnectWithBackoff() {
        scope.launch {
            var delayMs = 1000L
            val maxDelay = 60000L
            var attempts = 0
            val maxAttempts = 10

            while (!isConnected() && attempts < maxAttempts) {
                attempts++
                Log.d(TAG, "Reconnection attempt $attempts, delay=${delayMs}ms")
                delay(delayMs)

                val result = connect()
                if (result.isSuccess) {
                    Log.d(TAG, "Reconnected successfully")
                    return@launch
                }

                delayMs = (delayMs * 2).coerceAtMost(maxDelay)
            }
        }
    }
}
