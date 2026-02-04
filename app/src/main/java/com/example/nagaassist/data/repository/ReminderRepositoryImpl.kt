package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.ReminderDao
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.domain.model.Reminder
import com.example.nagaassist.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepositoryImpl(
    private val reminderDao: ReminderDao
) : ReminderRepository {
    
    override fun getActiveReminders(): Flow<List<Reminder>> {
        return reminderDao.getActiveReminders().map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun getReminderById(id: Long): Reminder? {
        return reminderDao.getReminderById(id)?.toDomain()
    }
    
    override fun getRemindersByType(type: String): Flow<List<Reminder>> {
        return reminderDao.getRemindersByType(type)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun insertReminder(reminder: Reminder): Long {
        return reminderDao.insertReminder(reminder.toData())
    }
    
    override suspend fun insertReminders(reminders: List<Reminder>) {
        reminderDao.insertReminders(reminders.map { it.toData() })
    }
    
    override suspend fun updateReminder(reminder: Reminder) {
        reminderDao.updateReminder(reminder.toData())
    }
    
    override suspend fun markReminderCompleted(id: Long) {
        reminderDao.markReminderCompleted(id)
    }
    
    override suspend fun deleteReminder(id: Long) {
        reminderDao.deleteReminder(id)
    }
}

