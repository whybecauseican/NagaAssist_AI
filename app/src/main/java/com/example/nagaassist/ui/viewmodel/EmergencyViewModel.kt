package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.domain.model.EmergencyContact
import com.example.nagaassist.domain.usecase.EmergencyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmergencyUiState(
    val contacts: List<EmergencyContact> = emptyList(),
    val filteredContacts: List<EmergencyContact> = emptyList(),
    val selectedType: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    private val emergencyUseCase: EmergencyUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EmergencyUiState())
    val uiState: StateFlow<EmergencyUiState> = _uiState.asStateFlow()
    
    init {
        loadContacts()
    }
    
    private fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            emergencyUseCase.getEmergencyContacts().collect { contacts ->
                _uiState.value = _uiState.value.copy(
                    contacts = contacts,
                    filteredContacts = contacts,
                    isLoading = false
                )
            }
        }
    }
    
    fun filterByType(type: String?) {
        _uiState.value = _uiState.value.copy(selectedType = type)
        
        val contacts = _uiState.value.contacts
        val filtered = if (type != null) {
            contacts.filter { it.type == type }
        } else {
            contacts
        }
        
        _uiState.value = _uiState.value.copy(filteredContacts = filtered)
    }
    
    fun getContactTypes(): List<String> {
        return _uiState.value.contacts.map { it.type }.distinct().sorted()
    }
}

