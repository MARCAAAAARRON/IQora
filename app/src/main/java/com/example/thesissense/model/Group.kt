package com.example.thesissense.model

data class Group(
    val id: String = "",
    val name: String = "",
    val joinCode: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
