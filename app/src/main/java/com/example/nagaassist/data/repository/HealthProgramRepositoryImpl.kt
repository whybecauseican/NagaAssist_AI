package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.HealthProgramDao
import com.example.nagaassist.data.local.toDomain
import com.example.nagaassist.data.local.toData
import com.example.nagaassist.domain.model.HealthProgram
import com.example.nagaassist.domain.repository.HealthProgramRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HealthProgramRepositoryImpl(
    private val healthProgramDao: HealthProgramDao
) : HealthProgramRepository {
    
    override fun getAllPrograms(): Flow<List<HealthProgram>> {
        return healthProgramDao.getAllPrograms().map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun getProgramById(id: Long): HealthProgram? {
        return healthProgramDao.getProgramById(id)?.toDomain()
    }
    
    override fun getProgramsByCategory(category: String): Flow<List<HealthProgram>> {
        return healthProgramDao.getProgramsByCategory(category)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override fun searchPrograms(searchQuery: String): Flow<List<HealthProgram>> {
        return healthProgramDao.searchPrograms(searchQuery)
            .map { it.map { entity -> entity.toDomain() } }
    }
    
    override suspend fun insertProgram(program: HealthProgram): Long {
        return healthProgramDao.insertProgram(program.toData())
    }
    
    override suspend fun insertPrograms(programs: List<HealthProgram>) {
        healthProgramDao.insertPrograms(programs.map { it.toData() })
    }
    
    override suspend fun updateProgram(program: HealthProgram) {
        healthProgramDao.updateProgram(program.toData())
    }
}

