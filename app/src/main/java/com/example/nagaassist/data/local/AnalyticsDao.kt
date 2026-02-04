package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyticsDao {
    @Query("SELECT serviceName, COUNT(*) as count FROM analytics GROUP BY serviceName ORDER BY count DESC LIMIT :limit")
    suspend fun getMostSearchedServices(limit: Int = 10): List<ServiceCount>
    
    @Query("SELECT hourOfDay, COUNT(*) as count FROM analytics GROUP BY hourOfDay ORDER BY hourOfDay")
    suspend fun getPeakInquiryTimes(): List<HourCount>
    
    @Query("SELECT inquiryType, COUNT(*) as count FROM analytics GROUP BY inquiryType")
    suspend fun getInquiryTypeStats(): List<InquiryTypeCount>
    
    @Insert
    suspend fun insertAnalytics(analytics: AnalyticsEntity)
    
    @Query("DELETE FROM analytics WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteOldAnalytics(cutoffTimestamp: Long)
    
    data class ServiceCount(val serviceName: String, val count: Int)
    data class HourCount(val hourOfDay: Int, val count: Int)
    data class InquiryTypeCount(val inquiryType: String, val count: Int)
}

