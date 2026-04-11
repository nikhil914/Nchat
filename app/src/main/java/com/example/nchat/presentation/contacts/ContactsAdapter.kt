package com.example.nchat.presentation.contacts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.nchat.R
import com.example.nchat.databinding.ItemContactBinding
import com.example.nchat.domain.model.Contact
import com.example.nchat.domain.model.DeliveryStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ContactsAdapter(
    private val onContactClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactsAdapter.ContactViewHolder>(ContactDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ContactViewHolder(
        private val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onContactClick(getItem(position))
                }
            }
        }

        fun bind(contact: Contact) {
            // Name
            binding.tvContactName.text = contact.displayName
            binding.tvContactName.setTypeface(
                null,
                if (contact.unreadCount > 0) android.graphics.Typeface.BOLD
                else android.graphics.Typeface.NORMAL
            )

            // Avatar
            if (contact.avatarUrl != null) {
                binding.ivAvatar.load(contact.avatarUrl) {
                    transformations(CircleCropTransformation())
                    placeholder(R.drawable.bg_avatar_placeholder)
                }
                binding.tvAvatarInitials.visibility = View.GONE
            } else {
                binding.ivAvatar.setImageDrawable(null)
                binding.tvAvatarInitials.visibility = View.VISIBLE
                binding.tvAvatarInitials.text = getInitials(contact.displayName)
            }

            // Online dot
            binding.viewOnlineDot.isVisible = contact.isOnline

            // Last message
            if (contact.isTyping) {
                binding.tvLastMessage.text = itemView.context.getString(R.string.typing_indicator)
                binding.tvLastMessage.setTextColor(
                    itemView.context.getColor(R.color.typingGreen)
                )
                binding.ivDeliveryStatus.visibility = View.GONE
            } else {
                binding.tvLastMessage.text = contact.lastMessage ?: ""
                binding.tvLastMessage.setTextColor(
                    itemView.context.getColor(R.color.textSecondary)
                )

                // Delivery status ticks (only for sent messages)
                if (contact.lastMessageDeliveryStatus != null) {
                    binding.ivDeliveryStatus.visibility = View.VISIBLE
                    val tickRes = when (contact.lastMessageDeliveryStatus) {
                        DeliveryStatus.SENT -> R.drawable.ic_tick_single
                        DeliveryStatus.DELIVERED -> R.drawable.ic_tick_double
                        DeliveryStatus.READ -> R.drawable.ic_tick_double_blue
                        DeliveryStatus.FAILED -> R.drawable.ic_tick_single // TODO: red X icon
                        else -> null
                    }
                    tickRes?.let { binding.ivDeliveryStatus.setImageResource(it) }
                        ?: run { binding.ivDeliveryStatus.visibility = View.GONE }
                } else {
                    binding.ivDeliveryStatus.visibility = View.GONE
                }
            }

            // Timestamp
            contact.lastMessageTimestamp?.let {
                binding.tvTimestamp.text = formatTimestamp(it)
                binding.tvTimestamp.visibility = View.VISIBLE
                binding.tvTimestamp.setTextColor(
                    if (contact.unreadCount > 0)
                        itemView.context.getColor(R.color.colorAccent)
                    else
                        itemView.context.getColor(R.color.textTimestamp)
                )
            } ?: run {
                binding.tvTimestamp.visibility = View.GONE
            }

            // Unread badge
            if (contact.unreadCount > 0) {
                binding.tvUnreadCount.visibility = View.VISIBLE
                binding.tvUnreadCount.text = if (contact.unreadCount > 99) "99+"
                else contact.unreadCount.toString()
            } else {
                binding.tvUnreadCount.visibility = View.GONE
            }
        }

        private fun getInitials(name: String): String {
            val parts = name.trim().split(" ")
            return when {
                parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
                parts.isNotEmpty() -> parts[0].take(2).uppercase()
                else -> "?"
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val now = Calendar.getInstance()
            val msgTime = Calendar.getInstance().apply { timeInMillis = timestamp }

            return when {
                isSameDay(now, msgTime) -> SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
                isYesterday(now, msgTime) -> "Yesterday"
                isSameWeek(now, msgTime) -> SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestamp))
                else -> SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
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

        private fun isSameWeek(now: Calendar, other: Calendar): Boolean {
            return now.get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
                    now.get(Calendar.WEEK_OF_YEAR) == other.get(Calendar.WEEK_OF_YEAR)
        }
    }

    class ContactDiffCallback : DiffUtil.ItemCallback<Contact>() {
        override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean {
            return oldItem.contactId == newItem.contactId
        }

        override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean {
            return oldItem == newItem
        }
    }
}
