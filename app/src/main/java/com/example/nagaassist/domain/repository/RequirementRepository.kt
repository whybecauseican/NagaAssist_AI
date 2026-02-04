package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.Requirement
import kotlinx.coroutines.flow.Flow

interface RequirementRepository {
    fun getRequirementsByProgramId(programId: Long): Flow<List<Requirement>>
    suspend fun getRequirementsByProgramIdSuspend(programId: Long): List<Requirement>
    suspend fun getRequirementById(id: Long): Requirement?
    suspend fun insertRequirement(requirement: Requirement): Long
    suspend fun insertRequirements(requirements: List<Requirement>)
    suspend fun updateRequirement(requirement: Requirement)
}

