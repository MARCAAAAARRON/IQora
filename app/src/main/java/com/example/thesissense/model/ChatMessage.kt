package com.example.thesissense.model

data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderProfileImage: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
