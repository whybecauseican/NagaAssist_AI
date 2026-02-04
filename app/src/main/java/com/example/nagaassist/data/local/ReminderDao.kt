package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY reminderDate ASC")
    fun getActiveReminders(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?
    
    @Query("SELECT * FROM reminders WHERE reminderType = :type AND isCompleted = 0")
    fun getRemindersByType(type: String): Flow<List<ReminderEntity>>
    
    @Insert
    suspend fun insertReminder(reminder: ReminderEntity): Long
    
    @Insert
    suspend fun insertReminders(reminders: List<ReminderEntity>)
    
    @Update
    suspend fun updateReminder(reminder: ReminderEntity)
    
    @Query("UPDATE reminders SET isCompleted = 1 WHERE id = :id")
    suspend fun markReminderCompleted(id: Long)
    
    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)
}

