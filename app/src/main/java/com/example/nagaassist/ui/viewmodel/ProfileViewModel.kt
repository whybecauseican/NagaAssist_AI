package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.data.local.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val userName: String = "",
    val userLocation: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    init {
        loadProfile()
    }
    
    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val name = preferencesManager.userName.first() ?: ""
            val location = preferencesManager.userLocation.first() ?: ""
            
            _uiState.value = _uiState.value.copy(
                userName = name,
                userLocation = location,
                isLoading = false
            )
        }
    }
    
    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name, isSaved = false)
    }
    
    fun updateUserLocation(location: String) {
        _uiState.value = _uiState.value.copy(userLocation = location, isSaved = false)
    }
    
    fun saveProfile() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                
                if (_uiState.value.userName.isNotBlank()) {
                    preferencesManager.setUserName(_uiState.value.userName)
                }
                
                if (_uiState.value.userLocation.isNotBlank()) {
                    preferencesManager.setUserLocation(_uiState.value.userLocation)
                }
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSaved = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Error saving profile"
                )
            }
        }
    }
    
    fun clearSavedState() {
        _uiState.value = _uiState.value.copy(isSaved = false, error = null)
    }
}

