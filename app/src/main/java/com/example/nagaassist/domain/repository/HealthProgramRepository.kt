package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.HealthProgram
import kotlinx.coroutines.flow.Flow

interface HealthProgramRepository {
    fun getAllPrograms(): Flow<List<HealthProgram>>
    suspend fun getProgramById(id: Long): HealthProgram?
    fun getProgramsByCategory(category: String): Flow<List<HealthProgram>>
    fun searchPrograms(searchQuery: String): Flow<List<HealthProgram>>
    suspend fun insertProgram(program: HealthProgram): Long
    suspend fun insertPrograms(programs: List<HealthProgram>)
    suspend fun updateProgram(program: HealthProgram)
}

