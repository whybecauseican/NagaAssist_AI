package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_conversations")
data class ChatConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val isBookmarked: Boolean = false,
    val lastSummary: String? = null,
    val language: String,
    val isActive: Boolean = false
)


