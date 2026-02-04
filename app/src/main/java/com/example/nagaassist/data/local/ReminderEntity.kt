package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val reminderDate: Long, // Timestamp
    val reminderType: String, // "Vaccination", "Prenatal", "Checkup", etc.
    val isCompleted: Boolean = false
)

