package com.example.nagaassist.domain.usecase

import com.example.nagaassist.data.local.PreferencesManager
import kotlinx.coroutines.flow.Flow

class LanguageUseCase(
    private val preferencesManager: PreferencesManager
) {
    fun getCurrentLanguage(): Flow<String> {
        return preferencesManager.language
    }
    
    suspend fun setLanguage(language: String) {
        preferencesManager.setLanguage(language)
    }
}

