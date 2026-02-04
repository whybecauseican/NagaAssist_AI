package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RequirementDao {
    @Query("SELECT * FROM requirements WHERE programId = :programId")
    fun getRequirementsByProgramId(programId: Long): Flow<List<Requirement>>
    
    @Query("SELECT * FROM requirements WHERE programId = :programId")
    suspend fun getRequirementsByProgramIdSuspend(programId: Long): List<Requirement>
    
    @Query("SELECT * FROM requirements WHERE id = :id")
    suspend fun getRequirementById(id: Long): Requirement?
    
    @Insert
    suspend fun insertRequirement(requirement: Requirement): Long
    
    @Insert
    suspend fun insertRequirements(requirements: List<Requirement>)
    
    @Update
    suspend fun updateRequirement(requirement: Requirement)
    
    @Query("DELETE FROM requirements WHERE programId = :programId")
    suspend fun deleteRequirementsByProgramId(programId: Long)
}

