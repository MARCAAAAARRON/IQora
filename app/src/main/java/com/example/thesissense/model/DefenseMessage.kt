package com.example.thesissense.model

data class DefenseMessage(
    val type: MessageType,
    val content: String,
    val rating: Rating? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageType {
    QUESTION,      // AI asking question
    USER_ANSWER,   // User's answer
    AI_FEEDBACK    // AI rating and feedback
}

data class Rating(
    val score: Int,        // 1-10
    val feedback: String,  // Detailed feedback
    val strengths: String, // What was good
    val improvements: String // What to improve
)
