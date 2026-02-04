package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.EmergencyContact
import kotlinx.coroutines.flow.Flow

interface EmergencyContactRepository {
    fun getAllContacts(): Flow<List<EmergencyContact>>
    suspend fun getContactById(id: Long): EmergencyContact?
    fun getContactsByType(type: String): Flow<List<EmergencyContact>>
    suspend fun insertContact(contact: EmergencyContact): Long
    suspend fun insertContacts(contacts: List<EmergencyContact>)
    suspend fun updateContact(contact: EmergencyContact)
}

