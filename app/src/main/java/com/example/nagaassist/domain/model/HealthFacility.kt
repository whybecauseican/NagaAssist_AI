package com.example.nagaassist.domain.model

data class HealthFacility(
    val id: Long,
    val name: String,
    val type: String,
    val address: String,
    val operatingHours: String,
    val contactInfo: String,
    val barangay: String
)

