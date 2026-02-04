package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.ChatConversation
import com.example.nagaassist.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun getAllConversations(): Flow<List<ChatConversation>>

    suspend fun getConversationWithMessages(
        conversationId: Long
    ): Pair<ChatConversation, List<ChatMessage>>?

    suspend fun getActiveConversation(): Pair<ChatConversation, List<ChatMessage>>?

    suspend fun createConversation(
        language: String,
        initialTitle: String? = null
    ): ChatConversation

    suspend fun appendMessages(
        conversationId: Long,
        messages: List<ChatMessage>
    )

    suspend fun updateConversation(conversation: ChatConversation)

    suspend fun toggleBookmark(conversationId: Long): ChatConversation?

    suspend fun deleteConversation(conversationId: Long)

    suspend fun deleteAllConversations()
}


