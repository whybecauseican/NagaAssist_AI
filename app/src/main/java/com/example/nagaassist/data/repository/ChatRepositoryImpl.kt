package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.ChatConversationDao
import com.example.nagaassist.data.local.ChatConversationEntity
import com.example.nagaassist.data.local.ChatMessageDao
import com.example.nagaassist.data.local.ChatMessageEntity
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.domain.model.ChatConversation
import com.example.nagaassist.domain.model.ChatMessage
import com.example.nagaassist.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ChatRepositoryImpl(
    private val conversationDao: ChatConversationDao,
    private val messageDao: ChatMessageDao
) : ChatRepository {

    override fun getAllConversations(): Flow<List<ChatConversation>> {
        return conversationDao.getAllConversations().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getConversationWithMessages(
        conversationId: Long
    ): Pair<ChatConversation, List<ChatMessage>>? {
        val conversation = conversationDao.getConversationById(conversationId) ?: return null
        val messages = messageDao
            .getMessagesForConversation(conversationId)
            .first()
            .map { it.toDomain() }
        return conversation.toDomain() to messages
    }

    override suspend fun getActiveConversation(): Pair<ChatConversation, List<ChatMessage>>? {
        val conversation = conversationDao.getActiveConversation() ?: return null
        val messages = messageDao
            .getMessagesForConversation(conversation.id)
            .first()
            .map { it.toDomain() }
        return conversation.toDomain() to messages
    }

    override suspend fun createConversation(
        language: String,
        initialTitle: String?
    ): ChatConversation {
        val now = System.currentTimeMillis()
        conversationDao.clearActiveConversation()
        val id = conversationDao.insertConversation(
            ChatConversationEntity(
                title = initialTitle,
                createdAt = now,
                updatedAt = now,
                isBookmarked = false,
                lastSummary = null,
                language = language,
                isActive = true
            )
        )
        val entity = conversationDao.getConversationById(id)
            ?: throw IllegalStateException("Failed to create conversation")
        return entity.toDomain()
    }

    override suspend fun appendMessages(
        conversationId: Long,
        messages: List<ChatMessage>
    ) {
        if (messages.isEmpty()) return
        val entities = messages.map {
            ChatMessageEntity(
                conversationId = conversationId,
                content = it.content,
                isUser = it.isUser,
                timestamp = it.timestamp
            )
        }
        messageDao.insertMessages(entities)
        val conversation = conversationDao.getConversationById(conversationId) ?: return

        // If the conversation has no title yet, try to derive one from the
        // first user message across the whole history (more robust than just
        // using this batch of messages).
        if (conversation.title == null) {
            val allMessages = messageDao
                .getMessagesForConversation(conversationId)
                .first()
                .map { it.toDomain() }

            val firstUserMessage = allMessages.firstOrNull { it.isUser } ?: allMessages.firstOrNull()
            val derivedTitle = firstUserMessage
                ?.content
                ?.lineSequence()
                ?.firstOrNull()
                ?.take(60)

            if (!derivedTitle.isNullOrBlank()) {
                conversationDao.updateConversation(
                    conversation.copy(
                        title = derivedTitle
                    )
                )
            }
        }

        conversationDao.updateConversation(
            conversation.copy(updatedAt = System.currentTimeMillis())
        )
    }

    override suspend fun updateConversation(conversation: ChatConversation) {
        conversationDao.updateConversation(conversation.toData())
    }

    override suspend fun toggleBookmark(conversationId: Long): ChatConversation? {
        val entity = conversationDao.getConversationById(conversationId) ?: return null
        val updated = entity.copy(isBookmarked = !entity.isBookmarked)
        conversationDao.updateConversation(updated)
        return updated.toDomain()
    }

    override suspend fun deleteConversation(conversationId: Long) {
        messageDao.deleteMessagesForConversation(conversationId)
        conversationDao.deleteConversation(conversationId)
    }

    override suspend fun deleteAllConversations() {
        conversationDao.deleteAllConversations()
    }
}


