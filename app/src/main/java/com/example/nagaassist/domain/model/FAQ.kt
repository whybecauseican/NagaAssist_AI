package com.example.nagaassist.domain.model

data class FAQ(
    val id: Long,
    val question: String,
    val answer: String,
    val category: String,
    val language: String
)

