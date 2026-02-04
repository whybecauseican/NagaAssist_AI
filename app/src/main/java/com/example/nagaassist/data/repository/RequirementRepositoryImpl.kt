package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.RequirementDao
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.domain.model.Requirement
import com.example.nagaassist.domain.repository.RequirementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RequirementRepositoryImpl(
    private val requirementDao: RequirementDao
) : RequirementRepository {
    
    override fun getRequirementsByProgramId(programId: Long): Flow<List<Requirement>> {
        return requirementDao.getRequirementsByProgramId(programId)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun getRequirementsByProgramIdSuspend(programId: Long): List<Requirement> {
        return requirementDao.getRequirementsByProgramIdSuspend(programId)
            .map { it.toDomain() }
    }
    
    override suspend fun getRequirementById(id: Long): Requirement? {
        return requirementDao.getRequirementById(id)?.toDomain()
    }
    
    override suspend fun insertRequirement(requirement: Requirement): Long {
        return requirementDao.insertRequirement(requirement.toData())
    }
    
    override suspend fun insertRequirements(requirements: List<Requirement>) {
        requirementDao.insertRequirements(requirements.map { it.toData() })
    }
    
    override suspend fun updateRequirement(requirement: Requirement) {
        requirementDao.updateRequirement(requirement.toData())
    }
}

