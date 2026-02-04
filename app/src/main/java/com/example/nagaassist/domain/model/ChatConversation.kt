package com.example.nagaassist.domain.model

data class ChatConversation(
    val id: Long,
    val title: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val isBookmarked: Boolean,
    val lastSummary: String?,
    val language: String,
    val isActive: Boolean
)


