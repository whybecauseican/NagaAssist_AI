package com.example.nagaassist.domain.model

data class Reminder(
    val id: Long,
    val title: String,
    val description: String,
    val reminderDate: Long,
    val reminderType: String,
    val isCompleted: Boolean
)

