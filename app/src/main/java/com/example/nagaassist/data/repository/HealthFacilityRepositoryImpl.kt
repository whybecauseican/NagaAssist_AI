package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.HealthFacilityDao
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.domain.model.HealthFacility
import com.example.nagaassist.domain.repository.HealthFacilityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HealthFacilityRepositoryImpl(
    private val healthFacilityDao: HealthFacilityDao,
    private val nominatimRepository: NominatimRepository
) : HealthFacilityRepository {
    
    override fun getAllFacilities(): Flow<List<HealthFacility>> {
        return healthFacilityDao.getAllFacilities().map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun getFacilityById(id: Long): HealthFacility? {
        return healthFacilityDao.getFacilityById(id)?.toDomain()
    }
    
    override fun searchFacilities(barangay: String, searchQuery: String): Flow<List<HealthFacility>> {
        return healthFacilityDao.searchFacilities(barangay, searchQuery)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override fun getFacilitiesByType(type: String): Flow<List<HealthFacility>> {
        return healthFacilityDao.getFacilitiesByType(type)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun insertFacility(facility: HealthFacility): Long {
        return healthFacilityDao.insertFacility(facility.toData())
    }
    
    override suspend fun insertFacilities(facilities: List<HealthFacility>) {
        healthFacilityDao.insertFacilities(facilities.map { it.toData() })
    }
    
    override suspend fun updateFacility(facility: HealthFacility) {
        healthFacilityDao.updateFacility(facility.toData())
    }
    
    override suspend fun searchFacilitiesFromMap(query: String): List<HealthFacility> {
        return nominatimRepository.searchHealthFacilities(query)
    }
}

