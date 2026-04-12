package com.example.nchat.presentation.chat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nchat.R
import com.example.nchat.databinding.ActivityChatBinding
import com.example.nchat.presentation.common.UiState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChatActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CONTACT_ID = "contact_id"
        const val EXTRA_CONTACT_NAME = "contact_name"
        const val EXTRA_CONTACT_JID = "contact_jid"
        const val EXTRA_CONTACT_AVATAR = "contact_avatar"
    }

    private lateinit var binding: ActivityChatBinding
    private val viewModel: ChatViewModel by viewModels()
    private lateinit var messageAdapter: MessageAdapter

    private lateinit var contactId: String
    private lateinit var contactName: String
    private lateinit var contactJid: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        contactId = intent.getStringExtra(EXTRA_CONTACT_ID) ?: run { finish(); return }
        contactName = intent.getStringExtra(EXTRA_CONTACT_NAME) ?: "Unknown"
        contactJid = intent.getStringExtra(EXTRA_CONTACT_JID) ?: run { finish(); return }

        setupToolbar()
        setupRecyclerView()
        setupInputBar()
        setupReplyPreview()

        viewModel.initChat(contactId, contactJid)
        viewModel.onChatOpened()
        observeState()
        observeStatus()
    }

    private fun setupToolbar() {
        binding.tvContactName.text = contactName

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter(
            onMessageLongClick = { message ->
                // TODO: Show context menu
            },
            onReplyClick = { message ->
                viewModel.setReplyingTo(message)
            }
        )

        val layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }

        binding.rvMessages.apply {
            this.layoutManager = layoutManager
            adapter = messageAdapter
        }
    }

    private fun setupInputBar() {
        binding.etMessage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val hasText = !s.isNullOrBlank()
                updateSendMicButton(hasText)
                if (hasText) viewModel.onUserTyping()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnSendMic.setOnClickListener {
            val text = binding.etMessage.text?.toString()?.trim() ?: ""
            if (text.isNotBlank()) {
                viewModel.sendTextMessage(text)
                binding.etMessage.text?.clear()
            }
        }

        binding.btnAttach.setOnClickListener { /* TODO: media picker */ }
        binding.btnCamera.setOnClickListener { /* TODO: camera */ }
    }

    private fun updateSendMicButton(hasText: Boolean) {
        if (hasText) {
            binding.btnSendMic.setImageResource(R.drawable.ic_send)
        } else {
            binding.btnSendMic.setImageResource(R.drawable.ic_mic)
        }
    }

    private fun setupReplyPreview() {
        binding.btnCloseReply.setOnClickListener {
            viewModel.setReplyingTo(null)
        }

        lifecycleScope.launch {
            viewModel.replyingTo.collect { message ->
                if (message != null) {
                    binding.layoutReplyPreview.isVisible = true
                    binding.tvReplyName.text = if (message.isIncoming) contactName else "You"
                    binding.tvReplyContent.text = message.content ?: ""
                    binding.etMessage.requestFocus()
                } else {
                    binding.layoutReplyPreview.isVisible = false
                }
            }
        }
    }

    /**
     * Observe real-time user status: online/offline/typing/last seen
     */
    private fun observeStatus() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.statusText.collect { status ->
                    binding.tvStatus.text = status

                    // Style "typing..." differently
                    if (status == "typing...") {
                        binding.tvStatus.setTextColor(
                            resources.getColor(R.color.colorAccent, theme)
                        )
                    } else {
                        binding.tvStatus.setTextColor(
                            resources.getColor(android.R.color.white, theme).let {
                                // Semi-transparent white for non-typing status
                                (it and 0x00FFFFFF) or 0xB0000000.toInt()
                            }
                        )
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isOnline.collect { online ->
                    // Could add a green dot indicator here
                }
            }
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.messages.collect { state ->
                    when (state) {
                        is UiState.Loading -> { /* shimmer */ }
                        is UiState.Success -> {
                            val messages = state.data
                            messageAdapter.submitMessages(messages)

                            if (messages.isNotEmpty()) {
                                binding.rvMessages.post {
                                    binding.rvMessages.scrollToPosition(
                                        messageAdapter.itemCount - 1
                                    )
                                }
                            }

                            // Mark as read whenever new messages arrive
                            viewModel.markAsRead()
                        }
                        is UiState.Error -> { /* error */ }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Mark as read when returning to chat
        viewModel.markAsRead()
    }

    override fun onDestroy() {
        viewModel.onChatClosed()
        super.onDestroy()
    }
}
