package com.example.nchat.presentation.calls

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Call Activity — stub for WebRTC voice/video calls.
 *
 * // TODO:WEBRTC - Full implementation plan:
 * //
 * // Suggested library: org.webrtc:google-webrtc or Jitsi Meet SDK
 * //
 * // Flow:
 * //   1. Caller sends XMPP call invitation stanza (Jingle XEP-0166)
 * //   2. Callee receives invite → show incoming call screen with ringtone
 * //   3. Accept/Reject buttons on incoming call screen
 * //   4. WebRTC peer connection established via signaling server
 * //   5. ICE candidates exchanged via XMPP (Jingle ICE-UDP XEP-0176)
 * //   6. STUN/TURN servers for NAT traversal (configure ICE servers)
 * //   7. Audio call UI: large avatar, call duration timer, mute/speaker/end buttons
 * //   8. Video call UI: remote video (full screen), local video (PIP), toggle camera
 * //
 * // Call Manager interface:
 * //   - initiateCall(recipientJid: String, isVideo: Boolean)
 * //   - acceptCall(callId: String)
 * //   - rejectCall(callId: String)
 * //   - endCall(callId: String)
 * //   - toggleMute()
 * //   - toggleSpeaker()
 * //   - toggleCamera() // for video calls
 * //
 * // TODO:WEBRTC - Add call history logging to Room DB:
 * //   - CallEntity: callId, callerJid, calleeJid, type (voice/video),
 * //     direction (incoming/outgoing), status (missed/answered/rejected), duration, timestamp
 * //   - CallDao: insertCall, getAllCalls, getCallsForContact, deleteCall
 */
@AndroidEntryPoint
class CallActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TODO:WEBRTC - Implement call UI
        // For now, just finish — calls are not implemented yet
        finish()
    }
}
