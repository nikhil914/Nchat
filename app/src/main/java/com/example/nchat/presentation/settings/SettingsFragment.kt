package com.example.nchat.presentation.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.nchat.R
import com.example.nchat.data.local.prefs.TokenManager
import com.example.nchat.data.remote.xmpp.XmppManager
import com.example.nchat.presentation.auth.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    @Inject
    lateinit var tokenManager: TokenManager

    @Inject
    lateinit var xmppManager: XmppManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(resources.getColor(android.R.color.white, null))
            setPadding(48, 48, 48, 48)
        }

        // Profile section
        val profileTitle = TextView(requireContext()).apply {
            text = getString(R.string.settings_profile)
            textSize = 22f
            setTextColor(resources.getColor(R.color.textPrimary, null))
            setPadding(0, 0, 0, 16)
        }

        val userName = TextView(requireContext()).apply {
            text = tokenManager.getDisplayName() ?: tokenManager.getUserId() ?: "User"
            textSize = 18f
            setTextColor(resources.getColor(R.color.textPrimary, null))
            setPadding(0, 0, 0, 8)
        }

        val userJid = TextView(requireContext()).apply {
            text = tokenManager.getXmppJid() ?: ""
            textSize = 14f
            setTextColor(resources.getColor(R.color.textSecondary, null))
            setPadding(0, 0, 0, 48)
        }

        // About
        val aboutText = TextView(requireContext()).apply {
            text = getString(R.string.settings_about)
            textSize = 16f
            setTextColor(resources.getColor(R.color.textSecondary, null))
            setPadding(0, 0, 0, 8)
        }

        val versionText = TextView(requireContext()).apply {
            text = getString(R.string.settings_version, "1.0")
            textSize = 14f
            setTextColor(resources.getColor(R.color.textTimestamp, null))
            setPadding(0, 0, 0, 48)
        }

        // Logout button
        val logoutButton = MaterialButton(requireContext()).apply {
            text = getString(R.string.settings_logout)
            setBackgroundColor(resources.getColor(R.color.messageFailed, null))
            setTextColor(resources.getColor(R.color.textWhite, null))
            setOnClickListener { showLogoutConfirmation() }
        }

        layout.addView(profileTitle)
        layout.addView(userName)
        layout.addView(userJid)
        layout.addView(aboutText)
        layout.addView(versionText)
        layout.addView(logoutButton)

        return layout
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.settings_logout))
            .setMessage(getString(R.string.settings_logout_confirm))
            .setPositiveButton(getString(R.string.settings_logout)) { _, _ ->
                performLogout()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun performLogout() {
        xmppManager.disconnect()
        tokenManager.clearAll()

        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }
}
