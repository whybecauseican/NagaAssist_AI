package com.example.nagaassist.domain.model

data class HealthProgram(
    val id: Long,
    val name: String,
    val description: String,
    val category: String,
    val requirements: String
)

