package com.example.nagaassist.domain.usecase

import com.example.nagaassist.domain.model.EmergencyContact
import com.example.nagaassist.domain.repository.EmergencyContactRepository
import kotlinx.coroutines.flow.Flow

class EmergencyUseCase(
    private val emergencyContactRepository: EmergencyContactRepository
) {
    fun getEmergencyContacts(): Flow<List<EmergencyContact>> {
        return emergencyContactRepository.getAllContacts()
    }
    
    fun getContactsByType(type: String): Flow<List<EmergencyContact>> {
        return emergencyContactRepository.getContactsByType(type)
    }
    
    fun getEmergencyGuidance(concern: String): String {
        return when {
            concern.contains("emergency") || concern.contains("emergency") -> {
                "Para sa emergency, tumawag agad sa 911 o pumunta sa pinakamalapit na hospital. " +
                "Huwag mag-diagnose - pumunta agad sa emergency room."
            }
            concern.contains("hospital") || concern.contains("ospital") -> {
                "Para sa hospital services, maaari kang pumunta sa Naga City Hospital o sa iba pang " +
                "malapit na hospital. Tignan ang contact information sa Emergency Contacts."
            }
            else -> {
                "Para sa health concerns, maaari kang pumunta sa City Health Office o sa Barangay Health Center. " +
                "Tignan ang operating hours at contact information."
            }
        }
    }
}

