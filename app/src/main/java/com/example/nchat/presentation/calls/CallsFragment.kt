package com.example.nchat.presentation.calls

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.nchat.R
import dagger.hilt.android.AndroidEntryPoint

/**
 * Calls tab — stub fragment showing "Coming Soon" placeholder.
 *
 * // TODO:WEBRTC - Implement WebRTC calling:
 * // 1. Call history list (RecyclerView with incoming/outgoing/missed calls)
 * // 2. Caller sends XMPP call invitation stanza (Jingle XEP-0166)
 * // 3. Callee receives invite → show incoming call screen
 * // 4. WebRTC peer connection established via signaling server
 * // 5. ICE candidates exchanged via XMPP (Jingle ICE-UDP XEP-0176)
 * // 6. STUN/TURN servers for NAT traversal
 * // 7. Video call support (toggle camera)
 * // 8. Call history logging to Room DB
 * // Suggested library: org.webrtc:google-webrtc or Jitsi Meet SDK
 */
@AndroidEntryPoint
class CallsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(resources.getColor(android.R.color.white, null))
        }

        // Phone icon placeholder
        val iconView = TextView(requireContext()).apply {
            text = "📞"
            textSize = 64f
            gravity = android.view.Gravity.CENTER
        }

        val titleView = TextView(requireContext()).apply {
            text = getString(R.string.calls_coming_soon)
            setTextColor(resources.getColor(R.color.textPrimary, null))
            textSize = 22f
            gravity = android.view.Gravity.CENTER
            setPadding(0, 24, 0, 8)
        }

        val subtitleView = TextView(requireContext()).apply {
            text = getString(R.string.calls_coming_soon_subtitle)
            setTextColor(resources.getColor(R.color.textSecondary, null))
            textSize = 16f
            gravity = android.view.Gravity.CENTER
        }

        layout.addView(iconView)
        layout.addView(titleView)
        layout.addView(subtitleView)

        return layout
    }
}
