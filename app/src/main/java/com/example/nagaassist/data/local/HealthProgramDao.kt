package com.example.nagaassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthProgramDao {
    @Query("SELECT * FROM health_programs")
    fun getAllPrograms(): Flow<List<HealthProgram>>
    
    @Query("SELECT COUNT(*) FROM health_programs")
    suspend fun getProgramCount(): Int
    
    @Query("SELECT * FROM health_programs WHERE id = :id")
    suspend fun getProgramById(id: Long): HealthProgram?
    
    @Query("SELECT * FROM health_programs WHERE category = :category")
    fun getProgramsByCategory(category: String): Flow<List<HealthProgram>>
    
    @Query("SELECT * FROM health_programs WHERE name LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%'")
    fun searchPrograms(searchQuery: String): Flow<List<HealthProgram>>
    
    @Insert
    suspend fun insertProgram(program: HealthProgram): Long
    
    @Insert
    suspend fun insertPrograms(programs: List<HealthProgram>)
    
    @Update
    suspend fun updateProgram(program: HealthProgram)
    
    @Query("DELETE FROM health_programs")
    suspend fun deleteAllPrograms()
}

