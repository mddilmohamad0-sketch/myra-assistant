package com.myra.assistant.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.myra.assistant.databinding.ItemChatUserBinding
import com.myra.assistant.databinding.ItemChatMyraBinding

data class ChatMessage(val text: String, val isUser: Boolean, val timestamp: Long = System.currentTimeMillis())

class ChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val messages = mutableListOf<ChatMessage>()

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    override fun getItemCount() = messages.size
    override fun getItemViewType(position: Int) = if (messages[position].isUser) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            UserMessageViewHolder(ItemChatUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            MyraMessageViewHolder(ItemChatMyraBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is UserMessageViewHolder -> holder.bind(messages[position])
            is MyraMessageViewHolder -> holder.bind(messages[position])
        }
    }

    inner class UserMessageViewHolder(private val binding: ItemChatUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessage) { binding.userMessageText.text = message.text }
    }

    inner class MyraMessageViewHolder(private val binding: ItemChatMyraBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessage) { binding.myraMessageText.text = message.text }
    }
}