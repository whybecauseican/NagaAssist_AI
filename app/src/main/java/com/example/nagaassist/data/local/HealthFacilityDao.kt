package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthFacilityDao {
    @Query("SELECT * FROM health_facilities")
    fun getAllFacilities(): Flow<List<HealthFacility>>
    
    @Query("SELECT * FROM health_facilities WHERE id = :id")
    suspend fun getFacilityById(id: Long): HealthFacility?
    
    @Query("SELECT * FROM health_facilities WHERE " +
           "(:barangay = '' OR barangay LIKE '%' || :barangay || '%') AND " +
           "(:searchQuery = '' OR name LIKE '%' || :searchQuery || '%' OR barangay LIKE '%' || :searchQuery || '%' OR type LIKE '%' || :searchQuery || '%' OR address LIKE '%' || :searchQuery || '%')")
    fun searchFacilities(barangay: String = "", searchQuery: String = ""): Flow<List<HealthFacility>>
    
    @Query("SELECT * FROM health_facilities WHERE type = :type")
    fun getFacilitiesByType(type: String): Flow<List<HealthFacility>>
    
    @Insert
    suspend fun insertFacility(facility: HealthFacility): Long
    
    @Insert
    suspend fun insertFacilities(facilities: List<HealthFacility>)
    
    @Update
    suspend fun updateFacility(facility: HealthFacility)
    
    @Query("DELETE FROM health_facilities")
    suspend fun deleteAllFacilities()
}

