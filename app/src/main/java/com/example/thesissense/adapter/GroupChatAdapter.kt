package com.example.thesissense.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.thesissense.R
import com.example.thesissense.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GroupChatAdapter(private val currentUserId: String) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val messages = mutableListOf<ChatMessage>()

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    fun submitList(newMessages: List<ChatMessage>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_SENT) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message_sent, parent, false)
            SentMessageViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message_received, parent, false)
            ReceivedMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is SentMessageViewHolder) {
            holder.bind(message)
        } else if (holder is ReceivedMessageViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    inner class SentMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        private val ivSenderAvatar: ImageView = itemView.findViewById(R.id.ivSenderAvatar)

        fun bind(message: ChatMessage) {
            tvMessage.text = message.text
            tvTimestamp.text = formatTime(message.timestamp)
            loadAvatar(message.senderProfileImage, ivSenderAvatar)
        }
    }

    inner class ReceivedMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSenderName: TextView = itemView.findViewById(R.id.tvSenderName)
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        private val ivSenderAvatar: ImageView = itemView.findViewById(R.id.ivSenderAvatar)

        fun bind(message: ChatMessage) {
            tvSenderName.text = message.senderName
            tvMessage.text = message.text
            tvTimestamp.text = formatTime(message.timestamp)
            loadAvatar(message.senderProfileImage, ivSenderAvatar)
        }
    }

    private fun loadAvatar(avatarId: String?, imageView: ImageView) {
        imageView.clearColorFilter()
        if (avatarId.isNullOrEmpty()) {
            imageView.setImageResource(R.drawable.ic_person)
            return
        }

        if (avatarId.startsWith("http")) {
            Glide.with(imageView.context)
                .load(avatarId)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .circleCrop()
                .into(imageView)
        } else {
            val avatarDrawable = when (avatarId) {
                "avatar1" -> R.drawable.avatar_1
                "avatar2" -> R.drawable.avatar_2
                "avatar3" -> R.drawable.avatar_3
                "avatar4" -> R.drawable.avatar_4
                "avatar5" -> R.drawable.avatar_5
                "avatar6" -> R.drawable.avatar_6
                "avatar7" -> R.drawable.avatar_7
                "avatar8" -> R.drawable.avatar_8
                "avatar9" -> R.drawable.avatar_9
                "avatar10" -> R.drawable.avatar_10
                "avatar11" -> R.drawable.avatar_11
                "avatar12" -> R.drawable.avatar_12
                else -> R.drawable.ic_person
            }
            imageView.setImageResource(avatarDrawable)
        }
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
