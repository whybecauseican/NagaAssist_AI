package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.domain.model.FAQ
import com.example.nagaassist.domain.repository.FAQRepository
import com.example.nagaassist.domain.usecase.LanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FAQUiState(
    val faqs: List<FAQ> = emptyList(),
    val filteredFAQs: List<FAQ> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class FAQViewModel @Inject constructor(
    private val faqRepository: FAQRepository,
    private val languageUseCase: LanguageUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(FAQUiState())
    val uiState: StateFlow<FAQUiState> = _uiState.asStateFlow()
    
    init {
        loadFAQs()
    }
    
    private fun loadFAQs() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            combine(
                faqRepository.getAllFAQs(),
                languageUseCase.getCurrentLanguage()
            ) { faqs, language ->
                val languageFAQs = faqs.filter { it.language == language }
                _uiState.value = _uiState.value.copy(
                    faqs = languageFAQs,
                    filteredFAQs = languageFAQs,
                    isLoading = false
                )
            }.collect {}
        }
    }
    
    fun searchFAQs(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        
        viewModelScope.launch {
            if (query.isBlank()) {
                val faqs = _uiState.value.faqs
                filterFAQs(faqs, _uiState.value.selectedCategory)
            } else {
                faqRepository.searchFAQs(query).collect { faqs ->
                    filterFAQs(faqs, _uiState.value.selectedCategory)
                }
            }
        }
    }
    
    fun filterByCategory(category: String?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        filterFAQs(_uiState.value.faqs, category)
    }
    
    private fun filterFAQs(faqs: List<FAQ>, category: String?) {
        val filtered = if (category != null) {
            faqs.filter { it.category == category }
        } else {
            faqs
        }
        _uiState.value = _uiState.value.copy(filteredFAQs = filtered)
    }
    
    fun getCategories(): List<String> {
        return _uiState.value.faqs.map { it.category }.distinct().sorted()
    }
}

