package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.domain.model.Requirement
import com.example.nagaassist.domain.repository.HealthProgramRepository
import com.example.nagaassist.domain.repository.RequirementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RequirementsUiState(
    val requirements: List<Requirement> = emptyList(),
    val checkedItems: Map<Long, Boolean> = emptyMap(),
    val programName: String = "Program",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RequirementsViewModel @Inject constructor(
    private val requirementRepository: RequirementRepository,
    private val healthProgramRepository: HealthProgramRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RequirementsUiState())
    val uiState: StateFlow<RequirementsUiState> = _uiState.asStateFlow()
    
    fun loadRequirements(programId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Get program name
            val program = healthProgramRepository.getProgramById(programId)
            val programName = program?.name ?: "Program"
            
            requirementRepository.getRequirementsByProgramId(programId).collect { requirements ->
                _uiState.value = _uiState.value.copy(
                    requirements = requirements,
                    programName = programName,
                    isLoading = false
                )
            }
        }
    }
    
    fun toggleRequirement(requirementId: Long) {
        val currentChecked = _uiState.value.checkedItems.toMutableMap()
        currentChecked[requirementId] = !(currentChecked[requirementId] ?: false)
        _uiState.value = _uiState.value.copy(checkedItems = currentChecked)
    }
}

