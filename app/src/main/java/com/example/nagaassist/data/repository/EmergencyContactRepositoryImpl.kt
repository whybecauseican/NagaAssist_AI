package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.EmergencyContactDao
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.domain.model.EmergencyContact
import com.example.nagaassist.domain.repository.EmergencyContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EmergencyContactRepositoryImpl(
    private val emergencyContactDao: EmergencyContactDao
) : EmergencyContactRepository {
    
    override fun getAllContacts(): Flow<List<EmergencyContact>> {
        return emergencyContactDao.getAllContacts().map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun getContactById(id: Long): EmergencyContact? {
        return emergencyContactDao.getContactById(id)?.toDomain()
    }
    
    override fun getContactsByType(type: String): Flow<List<EmergencyContact>> {
        return emergencyContactDao.getContactsByType(type)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun insertContact(contact: EmergencyContact): Long {
        return emergencyContactDao.insertContact(contact.toData())
    }
    
    override suspend fun insertContacts(contacts: List<EmergencyContact>) {
        emergencyContactDao.insertContacts(contacts.map { it.toData() })
    }
    
    override suspend fun updateContact(contact: EmergencyContact) {
        emergencyContactDao.updateContact(contact.toData())
    }
}

