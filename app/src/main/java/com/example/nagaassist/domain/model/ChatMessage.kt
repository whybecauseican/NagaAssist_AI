package com.example.nagaassist.domain.model

data class ChatMessage(
    val id: String = "",
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

