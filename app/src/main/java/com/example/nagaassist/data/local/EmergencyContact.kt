package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String, // "Hospital", "City Health Office", "Emergency Response", etc.
    val phone: String,
    val description: String
)

