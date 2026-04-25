package com.example.thesissense.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.R
import com.example.thesissense.databinding.ItemAiMessageBinding
import com.example.thesissense.databinding.ItemUserMessageBinding
import com.example.thesissense.model.ChatMessageModel

class ChatAdapter(private val messages: ArrayList<ChatMessageModel>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val USER = 1
    private val AI = 2

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) USER else AI
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == USER) {
            val view = ItemUserMessageBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            UserViewHolder(view)
        } else {
            val view = ItemAiMessageBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            AIViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        if (holder is UserViewHolder) holder.bind(msg)
        else if (holder is AIViewHolder) holder.bind(msg)
    }

    override fun getItemCount(): Int = messages.size

    class UserViewHolder(private val binding: ItemUserMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessageModel) {
            binding.tvUserMessage.text = message.message
        }
    }

    class AIViewHolder(private val binding: ItemAiMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessageModel) {
            binding.tvAiMessage.text = message.message
        }
    }
}
