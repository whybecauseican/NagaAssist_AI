package com.example.nagaassist.domain.model

data class Requirement(
    val id: Long,
    val programId: Long,
    val documentName: String,
    val description: String,
    val isRequired: Boolean
)

