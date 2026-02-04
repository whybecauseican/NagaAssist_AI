package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.AnalyticsDao
import com.example.nagaassist.data.local.AnalyticsEntity
import com.example.nagaassist.domain.repository.AnalyticsRepository

class AnalyticsRepositoryImpl(
    private val analyticsDao: AnalyticsDao
) : AnalyticsRepository {
    
    override suspend fun getMostSearchedServices(limit: Int): List<AnalyticsDao.ServiceCount> {
        return analyticsDao.getMostSearchedServices(limit)
    }
    
    override suspend fun getPeakInquiryTimes(): List<AnalyticsDao.HourCount> {
        return analyticsDao.getPeakInquiryTimes()
    }
    
    override suspend fun getInquiryTypeStats(): List<AnalyticsDao.InquiryTypeCount> {
        return analyticsDao.getInquiryTypeStats()
    }
    
    override suspend fun insertAnalytics(serviceName: String, inquiryType: String, timestamp: Long, hourOfDay: Int) {
        analyticsDao.insertAnalytics(
            AnalyticsEntity(
                id = 0,
                serviceName = serviceName,
                inquiryType = inquiryType,
                timestamp = timestamp,
                hourOfDay = hourOfDay
            )
        )
    }
    
    override suspend fun deleteOldAnalytics(cutoffTimestamp: Long) {
        analyticsDao.deleteOldAnalytics(cutoffTimestamp)
    }
}

