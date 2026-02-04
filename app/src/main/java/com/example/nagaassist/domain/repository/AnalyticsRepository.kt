package com.example.nagaassist.domain.repository

import com.example.nagaassist.data.local.AnalyticsDao

interface AnalyticsRepository {
    suspend fun getMostSearchedServices(limit: Int = 10): List<AnalyticsDao.ServiceCount>
    suspend fun getPeakInquiryTimes(): List<AnalyticsDao.HourCount>
    suspend fun getInquiryTypeStats(): List<AnalyticsDao.InquiryTypeCount>
    suspend fun insertAnalytics(serviceName: String, inquiryType: String, timestamp: Long, hourOfDay: Int)
    suspend fun deleteOldAnalytics(cutoffTimestamp: Long)
}

