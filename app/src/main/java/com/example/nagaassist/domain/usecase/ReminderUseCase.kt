package com.example.nagaassist.domain.usecase

import com.example.nagaassist.domain.model.Reminder
import com.example.nagaassist.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow

class ReminderUseCase(
    private val reminderRepository: ReminderRepository
) {
    fun getActiveReminders(): Flow<List<Reminder>> {
        return reminderRepository.getActiveReminders()
    }
    
    fun getRemindersByType(type: String): Flow<List<Reminder>> {
        return reminderRepository.getRemindersByType(type)
    }
    
    suspend fun createReminder(
        title: String,
        description: String,
        reminderDate: Long,
        reminderType: String
    ): Long {
        val reminder = Reminder(
            id = 0,
            title = title,
            description = description,
            reminderDate = reminderDate,
            reminderType = reminderType,
            isCompleted = false
        )
        return reminderRepository.insertReminder(reminder)
    }
    
    suspend fun markReminderCompleted(id: Long) {
        reminderRepository.markReminderCompleted(id)
    }
    
    suspend fun deleteReminder(id: Long) {
        reminderRepository.deleteReminder(id)
    }
}

