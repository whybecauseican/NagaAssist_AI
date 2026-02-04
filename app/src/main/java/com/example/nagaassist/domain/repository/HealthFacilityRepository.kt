package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.HealthFacility
import kotlinx.coroutines.flow.Flow

interface HealthFacilityRepository {
    fun getAllFacilities(): Flow<List<HealthFacility>>
    suspend fun getFacilityById(id: Long): HealthFacility?
    fun searchFacilities(barangay: String = "", searchQuery: String = ""): Flow<List<HealthFacility>>
    fun getFacilitiesByType(type: String): Flow<List<HealthFacility>>
    suspend fun insertFacility(facility: HealthFacility): Long
    suspend fun insertFacilities(facilities: List<HealthFacility>)
    suspend fun updateFacility(facility: HealthFacility)
    suspend fun searchFacilitiesFromMap(query: String): List<HealthFacility>
}

