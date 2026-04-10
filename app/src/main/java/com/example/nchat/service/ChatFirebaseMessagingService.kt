package com.example.nchat.service

import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import com.example.nchat.R
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.data.remote.api.ContactApiService
import com.example.nchat.data.remote.dto.DeviceTokenRequest
import com.example.nchat.presentation.chat.ChatActivity
import com.example.nchat.utils.Constants
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Firebase Cloud Messaging service for push notifications when XMPP is disconnected.
 * Server bridges XMPP to FCM using XEP-0357 (Push Notifications).
 */
@AndroidEntryPoint
class ChatFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "ChatFCMService"
        private const val KEY_REPLY = "key_reply"
    }

    @Inject lateinit var tokenManager: TokenManager
    @Inject lateinit var contactApiService: ContactApiService

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        Log.d(TAG, "New FCM token: $token")
        tokenManager.saveFcmToken(token)

        // Register token with server (will fail in demo mode — that's OK)
        scope.launch {
            try {
                contactApiService.registerDeviceToken(DeviceTokenRequest(token))
                Log.d(TAG, "FCM token registered with server")
            } catch (e: Exception) {
                Log.w(TAG, "Failed to register FCM token (expected in demo mode)", e)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "FCM message received from: ${message.from}")

        val data = message.data
        val senderId = data["senderId"] ?: return
        val senderName = data["senderName"] ?: "Unknown"
        val messageContent = data["message"] ?: return
        val contactId = data["contactId"] ?: senderId
        val contactJid = data["contactJid"] ?: senderId

        showMessageNotification(contactId, contactJid, senderName, messageContent)
    }

    private fun showMessageNotification(
        contactId: String,
        contactJid: String,
        senderName: String,
        messageContent: String
    ) {
        val person = Person.Builder()
            .setName(senderName)
            .build()

        val messagingStyle = NotificationCompat.MessagingStyle(
            Person.Builder().setName("Me").build()
        )
            .setConversationTitle(senderName)
            .addMessage(messageContent, System.currentTimeMillis(), person)

        // Deep link intent to ChatActivity
        val chatIntent = Intent(this, ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_CONTACT_ID, contactId)
            putExtra(ChatActivity.EXTRA_CONTACT_NAME, senderName)
            putExtra(ChatActivity.EXTRA_CONTACT_JID, contactJid)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this, contactId.hashCode(), chatIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Inline reply action
        val remoteInput = RemoteInput.Builder(KEY_REPLY)
            .setLabel(getString(R.string.notification_reply))
            .build()

        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_send,
            getString(R.string.notification_reply),
            pendingIntent // TODO: Use a BroadcastReceiver for inline reply
        )
            .addRemoteInput(remoteInput)
            .build()

        // Mark as read action
        val markReadAction = NotificationCompat.Action.Builder(
            R.drawable.ic_tick_double_blue,
            getString(R.string.notification_mark_read),
            pendingIntent // TODO: Use a BroadcastReceiver for mark-as-read
        ).build()

        val notification = NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_chat)
            .setStyle(messagingStyle)
            .setContentIntent(pendingIntent)
            .addAction(replyAction)
            .addAction(markReadAction)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setGroup("messages")
            .build()

        try {
            NotificationManagerCompat.from(this).notify(
                Constants.NOTIFICATION_ID_MESSAGE_BASE + contactId.hashCode(),
                notification
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Notification permission not granted", e)
        }
    }
}
