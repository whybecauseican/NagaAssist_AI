package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_facilities")
data class HealthFacility(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String, // "Barangay Health Center", "City Health Office", etc.
    val address: String,
    val operatingHours: String,
    val contactInfo: String,
    val barangay: String
)

