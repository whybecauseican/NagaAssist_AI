package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.domain.model.HealthProgram
import com.example.nagaassist.domain.repository.HealthProgramRepository
import com.example.nagaassist.domain.usecase.AnalyticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgramUiState(
    val programs: List<HealthProgram> = emptyList(),
    val filteredPrograms: List<HealthProgram> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProgramViewModel @Inject constructor(
    private val healthProgramRepository: HealthProgramRepository,
    private val analyticsUseCase: AnalyticsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProgramUiState())
    val uiState: StateFlow<ProgramUiState> = _uiState.asStateFlow()
    
    init {
        loadPrograms()
    }
    
    private fun loadPrograms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            healthProgramRepository.getAllPrograms().collect { programs ->
                _uiState.value = _uiState.value.copy(
                    programs = programs,
                    filteredPrograms = programs,
                    isLoading = false
                )
            }
        }
    }
    
    fun searchPrograms(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        
        viewModelScope.launch {
            if (query.isBlank()) {
                val programs = _uiState.value.programs
                filterPrograms(programs, _uiState.value.selectedCategory)
            } else {
                healthProgramRepository.searchPrograms(query).collect { programs ->
                    filterPrograms(programs, _uiState.value.selectedCategory)
                    analyticsUseCase.trackServiceSearch(query)
                }
            }
        }
    }
    
    fun filterByCategory(category: String?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        filterPrograms(_uiState.value.programs, category)
    }
    
    private fun filterPrograms(programs: List<HealthProgram>, category: String?) {
        val filtered = if (category != null) {
            programs.filter { it.category == category }
        } else {
            programs
        }
        _uiState.value = _uiState.value.copy(filteredPrograms = filtered)
    }
    
    fun getCategories(): List<String> {
        return _uiState.value.programs.map { it.category }.distinct().sorted()
    }
}

