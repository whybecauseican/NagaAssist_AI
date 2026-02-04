package com.example.nagaassist.domain.usecase

import com.example.nagaassist.data.local.AnalyticsDao
import com.example.nagaassist.domain.repository.AnalyticsRepository

class AnalyticsUseCase(
    private val analyticsRepository: AnalyticsRepository
) {
    suspend fun trackServiceSearch(serviceName: String) {
        val timestamp = System.currentTimeMillis()
        val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        analyticsRepository.insertAnalytics(serviceName, "search", timestamp, hourOfDay)
    }
    
    suspend fun trackChatInquiry(serviceName: String) {
        val timestamp = System.currentTimeMillis()
        val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        analyticsRepository.insertAnalytics(serviceName, "chat", timestamp, hourOfDay)
    }
    
    suspend fun trackProgramView(programName: String) {
        val timestamp = System.currentTimeMillis()
        val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        analyticsRepository.insertAnalytics(programName, "program_view", timestamp, hourOfDay)
    }
    
    suspend fun getMostSearchedServices(limit: Int = 10): List<AnalyticsDao.ServiceCount> {
        return analyticsRepository.getMostSearchedServices(limit)
    }
    
    suspend fun getPeakInquiryTimes(): List<AnalyticsDao.HourCount> {
        return analyticsRepository.getPeakInquiryTimes()
    }
    
    suspend fun getInquiryTypeStats(): List<AnalyticsDao.InquiryTypeCount> {
        return analyticsRepository.getInquiryTypeStats()
    }
    
    suspend fun cleanupOldAnalytics(daysToKeep: Int = 90) {
        val cutoffTimestamp = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
        analyticsRepository.deleteOldAnalytics(cutoffTimestamp)
    }
}

