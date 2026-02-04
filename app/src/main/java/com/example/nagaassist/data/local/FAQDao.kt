package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FAQDao {
    @Query("SELECT * FROM faqs")
    fun getAllFAQs(): Flow<List<FAQ>>
    
    @Query("SELECT * FROM faqs WHERE id = :id")
    suspend fun getFAQById(id: Long): FAQ?
    
    @Query("SELECT * FROM faqs WHERE language = :language")
    fun getFAQsByLanguage(language: String): Flow<List<FAQ>>
    
    @Query("SELECT * FROM faqs WHERE category = :category")
    fun getFAQsByCategory(category: String): Flow<List<FAQ>>
    
    @Query("SELECT * FROM faqs WHERE question LIKE '%' || :searchQuery || '%' OR answer LIKE '%' || :searchQuery || '%'")
    fun searchFAQs(searchQuery: String): Flow<List<FAQ>>
    
    @Insert
    suspend fun insertFAQ(faq: FAQ): Long
    
    @Insert
    suspend fun insertFAQs(faqs: List<FAQ>)
    
    @Update
    suspend fun updateFAQ(faq: FAQ)
    
    @Query("DELETE FROM faqs")
    suspend fun deleteAllFAQs()
}

