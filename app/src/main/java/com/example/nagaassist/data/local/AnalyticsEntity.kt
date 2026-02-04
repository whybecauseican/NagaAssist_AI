package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analytics")
data class AnalyticsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val serviceName: String,
    val inquiryType: String, // "search", "chat", "program_view", etc.
    val timestamp: Long,
    val hourOfDay: Int // 0-23 for peak time analysis
)

