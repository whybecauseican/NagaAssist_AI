package com.example.nagaassist.domain.model

data class EmergencyContact(
    val id: Long,
    val name: String,
    val type: String,
    val phone: String,
    val description: String
)

