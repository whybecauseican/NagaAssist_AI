package com.example.nagaassist.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "naga_assist_preferences")

class PreferencesManager(private val context: Context) {
    
    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("language")
        val DEFAULT_LANGUAGE = "filipino"
        val USER_NAME_KEY = stringPreferencesKey("user_name")
        val USER_LOCATION_KEY = stringPreferencesKey("user_location")
    }
    
    val language: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: DEFAULT_LANGUAGE
    }
    
    suspend fun setLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language
        }
    }
    
    val userName: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_NAME_KEY]
    }
    
    val userLocation: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_LOCATION_KEY]
    }
    
    suspend fun setUserName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME_KEY] = name
        }
    }
    
    suspend fun setUserLocation(location: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_LOCATION_KEY] = location
        }
    }
    
    suspend fun clearUserProfile() {
        context.dataStore.edit { preferences ->
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_LOCATION_KEY)
        }
    }
}

