package com.example.nagaassist.domain.usecase

import com.example.nagaassist.domain.model.Requirement
import com.example.nagaassist.domain.repository.RequirementRepository
import kotlinx.coroutines.flow.Flow

class TravelChecklistUseCase(
    private val requirementRepository: RequirementRepository
) {
    fun getRequirementsForProgram(programId: Long): Flow<List<Requirement>> {
        return requirementRepository.getRequirementsByProgramId(programId)
    }
    
    fun getTravelChecklist(requirements: List<Requirement>): List<String> {
        val checklist = mutableListOf<String>()
        
        checklist.add("What to Bring:")
        requirements.forEach { req ->
            checklist.add("✓ ${req.documentName} - ${req.description}")
        }
        
        checklist.add("")
        checklist.add("What to Do While Traveling:")
        checklist.add("• Keep all documents in a safe place")
        checklist.add("• Bring a copy of important documents")
        checklist.add("• Have emergency contact numbers ready")
        checklist.add("• Arrive early to avoid long queues")
        
        checklist.add("")
        checklist.add("Who to Inform:")
        checklist.add("• Inform family members about your destination")
        checklist.add("• Share your expected return time")
        checklist.add("• Keep your phone charged and accessible")
        
        return checklist
    }
}

