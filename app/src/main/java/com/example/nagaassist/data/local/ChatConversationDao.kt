package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatConversationDao {

    @Query("SELECT * FROM chat_conversations ORDER BY updatedAt DESC")
    fun getAllConversations(): Flow<List<ChatConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE id = :id LIMIT 1")
    suspend fun getConversationById(id: Long): ChatConversationEntity?

    @Query("SELECT * FROM chat_conversations WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveConversation(): ChatConversationEntity?

    @Insert
    suspend fun insertConversation(conversation: ChatConversationEntity): Long

    @Update
    suspend fun updateConversation(conversation: ChatConversationEntity)

    @Query("UPDATE chat_conversations SET isActive = 0")
    suspend fun clearActiveConversation()

    @Query("DELETE FROM chat_conversations WHERE id = :id")
    suspend fun deleteConversation(id: Long)

    @Query("DELETE FROM chat_conversations")
    suspend fun deleteAllConversations()
}


