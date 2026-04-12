package com.example.nchat.presentation.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nchat.R
import com.example.nchat.databinding.ItemDateSeparatorBinding
import com.example.nchat.databinding.ItemMessageTextReceivedBinding
import com.example.nchat.databinding.ItemMessageTextSentBinding
import com.example.nchat.domain.model.DeliveryStatus
import com.example.nchat.domain.model.Message
import com.example.nchat.domain.model.MessageType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Sealed class for chat list items (messages + date separators).
 */
sealed class ChatItem {
    data class MessageItem(val message: Message) : ChatItem()
    data class DateSeparator(val dateText: String, val timestamp: Long) : ChatItem()
}

class MessageAdapter(
    private val onMessageLongClick: (Message) -> Unit = {},
    private val onReplyClick: (Message) -> Unit = {}
) : ListAdapter<ChatItem, RecyclerView.ViewHolder>(ChatItemDiffCallback()) {

    companion object {
        private const val TYPE_TEXT_SENT = 0
        private const val TYPE_TEXT_RECEIVED = 1
        private const val TYPE_DATE_SEPARATOR = 10
        // TODO: Add more view types for IMAGE, AUDIO, VIDEO, VOICE_NOTE, LOCATION, FILE
    }

    override fun getItemViewType(position: Int): Int {
        return when (val item = getItem(position)) {
            is ChatItem.DateSeparator -> TYPE_DATE_SEPARATOR
            is ChatItem.MessageItem -> {
                when {
                    item.message.messageType == MessageType.TEXT && !item.message.isIncoming -> TYPE_TEXT_SENT
                    item.message.messageType == MessageType.TEXT && item.message.isIncoming -> TYPE_TEXT_RECEIVED
                    // Default to text for unimplemented types
                    !item.message.isIncoming -> TYPE_TEXT_SENT
                    else -> TYPE_TEXT_RECEIVED
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_TEXT_SENT -> SentTextViewHolder(
                ItemMessageTextSentBinding.inflate(inflater, parent, false)
            )
            TYPE_TEXT_RECEIVED -> ReceivedTextViewHolder(
                ItemMessageTextReceivedBinding.inflate(inflater, parent, false)
            )
            TYPE_DATE_SEPARATOR -> DateSeparatorViewHolder(
                ItemDateSeparatorBinding.inflate(inflater, parent, false)
            )
            else -> SentTextViewHolder(
                ItemMessageTextSentBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is ChatItem.MessageItem -> {
                when (holder) {
                    is SentTextViewHolder -> holder.bind(item.message)
                    is ReceivedTextViewHolder -> holder.bind(item.message)
                }
            }
            is ChatItem.DateSeparator -> {
                (holder as DateSeparatorViewHolder).bind(item.dateText)
            }
        }
    }

    /**
     * Convert a flat list of Messages into ChatItems with date separators inserted.
     */
    fun submitMessages(messages: List<Message>) {
        val items = mutableListOf<ChatItem>()
        var lastDate = ""

        for (message in messages) {
            val dateText = formatDateSeparator(message.timestamp)
            if (dateText != lastDate) {
                items.add(ChatItem.DateSeparator(dateText, message.timestamp))
                lastDate = dateText
            }
            items.add(ChatItem.MessageItem(message))
        }

        submitList(items)
    }

    private fun formatDateSeparator(timestamp: Long): String {
        val now = Calendar.getInstance()
        val msgTime = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(now, msgTime) -> "TODAY"
            isYesterday(now, msgTime) -> "YESTERDAY"
            else -> SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
                .format(Date(timestamp)).uppercase()
        }
    }

    private fun isSameDay(c1: Calendar, c2: Calendar): Boolean {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, other: Calendar): Boolean {
        val yesterday = now.clone() as Calendar
        yesterday.add(Calendar.DAY_OF_YEAR, -1)
        return isSameDay(yesterday, other)
    }

    private fun formatTime(timestamp: Long): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
    }

    // ── View Holders ──────────────────────────────────────────────

    inner class SentTextViewHolder(
        private val binding: ItemMessageTextSentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.bubbleContainer.setOnLongClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val item = getItem(pos) as? ChatItem.MessageItem
                    item?.let { onMessageLongClick(it.message) }
                }
                true
            }
        }

        fun bind(message: Message) {
            // Content
            if (message.isDeleted) {
                binding.tvMessageContent.text = itemView.context.getString(R.string.message_deleted)
                binding.tvMessageContent.setTextColor(
                    itemView.context.getColor(R.color.textSecondary)
                )
                binding.tvMessageContent.setTypeface(null, android.graphics.Typeface.ITALIC)
            } else {
                binding.tvMessageContent.text = message.content ?: ""
                binding.tvMessageContent.setTextColor(
                    itemView.context.getColor(R.color.textPrimary)
                )
                binding.tvMessageContent.setTypeface(null, android.graphics.Typeface.NORMAL)

                // Check emoji-only (large display)
                val isEmojiOnly = isEmojiOnly(message.content)
                binding.tvMessageContent.textSize = if (isEmojiOnly) 32f else 16f
                if (isEmojiOnly) {
                    binding.bubbleContainer.background = null
                }
            }

            // Timestamp
            binding.tvTimestamp.text = formatTime(message.timestamp)

            // Delivery status
            val tickRes = when (message.deliveryStatus) {
                DeliveryStatus.PENDING, DeliveryStatus.SENDING -> R.drawable.ic_tick_single
                DeliveryStatus.SENT -> R.drawable.ic_tick_single
                DeliveryStatus.DELIVERED -> R.drawable.ic_tick_double
                DeliveryStatus.READ -> R.drawable.ic_tick_double_blue
                DeliveryStatus.FAILED -> R.drawable.ic_tick_single // TODO: error icon
            }
            binding.ivDeliveryStatus.setImageResource(tickRes)

            // Quoted message
            if (message.quotedMessageId != null) {
                binding.layoutQuotedMessage.isVisible = true
                binding.tvQuotedSender.text = message.quotedMessageSenderName ?: "You"
                binding.tvQuotedContent.text = message.quotedMessageContent ?: ""
            } else {
                binding.layoutQuotedMessage.isVisible = false
            }
        }
    }

    inner class ReceivedTextViewHolder(
        private val binding: ItemMessageTextReceivedBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.bubbleContainer.setOnLongClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val item = getItem(pos) as? ChatItem.MessageItem
                    item?.let { onMessageLongClick(it.message) }
                }
                true
            }
        }

        fun bind(message: Message) {
            if (message.isDeleted) {
                binding.tvMessageContent.text = itemView.context.getString(R.string.message_deleted)
                binding.tvMessageContent.setTextColor(
                    itemView.context.getColor(R.color.textSecondary)
                )
                binding.tvMessageContent.setTypeface(null, android.graphics.Typeface.ITALIC)
            } else {
                binding.tvMessageContent.text = message.content ?: ""
                binding.tvMessageContent.setTextColor(
                    itemView.context.getColor(R.color.textPrimary)
                )
                binding.tvMessageContent.setTypeface(null, android.graphics.Typeface.NORMAL)

                val isEmojiOnly = isEmojiOnly(message.content)
                binding.tvMessageContent.textSize = if (isEmojiOnly) 32f else 16f
                if (isEmojiOnly) {
                    binding.bubbleContainer.background = null
                }
            }

            binding.tvTimestamp.text = formatTime(message.timestamp)

            // Quoted message
            if (message.quotedMessageId != null) {
                binding.layoutQuotedMessage.isVisible = true
                binding.tvQuotedSender.text = message.quotedMessageSenderName ?: ""
                binding.tvQuotedContent.text = message.quotedMessageContent ?: ""
            } else {
                binding.layoutQuotedMessage.isVisible = false
            }
        }
    }

    inner class DateSeparatorViewHolder(
        private val binding: ItemDateSeparatorBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(dateText: String) {
            binding.tvDate.text = dateText
        }
    }

    private fun isEmojiOnly(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        if (text.length > 6) return false
        // Simple heuristic — check if text is mostly emoji codepoints
        return text.codePoints().allMatch { cp ->
            Character.isWhitespace(cp) ||
                    (cp in 0x1F600..0x1F64F) || // Emoticons
                    (cp in 0x1F300..0x1F5FF) || // Misc Symbols
                    (cp in 0x1F680..0x1F6FF) || // Transport
                    (cp in 0x1F900..0x1F9FF) || // Supplemental
                    (cp in 0x2600..0x26FF) ||   // Misc Symbols
                    (cp in 0x2700..0x27BF) ||   // Dingbats
                    (cp in 0xFE00..0xFE0F) ||   // Variation Selectors
                    (cp in 0x200D..0x200D)       // Zero Width Joiner
        }
    }

    class ChatItemDiffCallback : DiffUtil.ItemCallback<ChatItem>() {
        override fun areItemsTheSame(oldItem: ChatItem, newItem: ChatItem): Boolean {
            return when {
                oldItem is ChatItem.MessageItem && newItem is ChatItem.MessageItem ->
                    oldItem.message.messageId == newItem.message.messageId
                oldItem is ChatItem.DateSeparator && newItem is ChatItem.DateSeparator ->
                    oldItem.timestamp == newItem.timestamp
                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: ChatItem, newItem: ChatItem): Boolean {
            return oldItem == newItem
        }
    }
}
