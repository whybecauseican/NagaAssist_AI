package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts")
    fun getAllContacts(): Flow<List<EmergencyContact>>
    
    @Query("SELECT * FROM emergency_contacts WHERE id = :id")
    suspend fun getContactById(id: Long): EmergencyContact?
    
    @Query("SELECT * FROM emergency_contacts WHERE type = :type")
    fun getContactsByType(type: String): Flow<List<EmergencyContact>>
    
    @Insert
    suspend fun insertContact(contact: EmergencyContact): Long
    
    @Insert
    suspend fun insertContacts(contacts: List<EmergencyContact>)
    
    @Update
    suspend fun updateContact(contact: EmergencyContact)
    
    @Query("DELETE FROM emergency_contacts")
    suspend fun deleteAllContacts()
}

