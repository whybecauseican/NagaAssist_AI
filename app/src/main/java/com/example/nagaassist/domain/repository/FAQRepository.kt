package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.FAQ
import kotlinx.coroutines.flow.Flow

interface FAQRepository {
    fun getAllFAQs(): Flow<List<FAQ>>
    suspend fun getFAQById(id: Long): FAQ?
    fun getFAQsByLanguage(language: String): Flow<List<FAQ>>
    fun getFAQsByCategory(category: String): Flow<List<FAQ>>
    fun searchFAQs(searchQuery: String): Flow<List<FAQ>>
    suspend fun insertFAQ(faq: FAQ): Long
    suspend fun insertFAQs(faqs: List<FAQ>)
    suspend fun updateFAQ(faq: FAQ)
}

