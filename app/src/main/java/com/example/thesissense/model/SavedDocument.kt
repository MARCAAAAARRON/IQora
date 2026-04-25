package com.example.thesissense.model

data class SavedDocument(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val type: String = "text",
    val filePath: String? = null,
    val downloadUrl: String? = null,
    val timestamp: Long = 0L,
    val status: String = "incomplete" // "incomplete", "in_progress", "completed"
)