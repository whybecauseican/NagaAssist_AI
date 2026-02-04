package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.FAQDao
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.domain.model.FAQ
import com.example.nagaassist.domain.repository.FAQRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FAQRepositoryImpl(
    private val faqDao: FAQDao
) : FAQRepository {
    
    override fun getAllFAQs(): Flow<List<FAQ>> {
        return faqDao.getAllFAQs().map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun getFAQById(id: Long): FAQ? {
        return faqDao.getFAQById(id)?.toDomain()
    }
    
    override fun getFAQsByLanguage(language: String): Flow<List<FAQ>> {
        return faqDao.getFAQsByLanguage(language)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override fun getFAQsByCategory(category: String): Flow<List<FAQ>> {
        return faqDao.getFAQsByCategory(category)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override fun searchFAQs(searchQuery: String): Flow<List<FAQ>> {
        return faqDao.searchFAQs(searchQuery)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun insertFAQ(faq: FAQ): Long {
        return faqDao.insertFAQ(faq.toData())
    }
    
    override suspend fun insertFAQs(faqs: List<FAQ>) {
        faqDao.insertFAQs(faqs.map { it.toData() })
    }
    
    override suspend fun updateFAQ(faq: FAQ) {
        faqDao.updateFAQ(faq.toData())
    }
}

