package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun getActiveReminders(): Flow<List<Reminder>>
    suspend fun getReminderById(id: Long): Reminder?
    fun getRemindersByType(type: String): Flow<List<Reminder>>
    suspend fun insertReminder(reminder: Reminder): Long
    suspend fun insertReminders(reminders: List<Reminder>)
    suspend fun updateReminder(reminder: Reminder)
    suspend fun markReminderCompleted(id: Long)
    suspend fun deleteReminder(id: Long)
}

