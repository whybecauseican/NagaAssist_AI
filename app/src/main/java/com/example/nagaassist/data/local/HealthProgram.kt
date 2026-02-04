package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_programs")
data class HealthProgram(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val category: String, // "Maternal", "Vaccination", "Senior", "Free Consultation", etc.
    val requirements: String // JSON string or comma-separated for MVP
)

