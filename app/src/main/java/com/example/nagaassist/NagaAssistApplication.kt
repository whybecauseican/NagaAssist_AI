package com.example.nagaassist

import android.app.Application
import com.example.nagaassist.data.local.DatabaseSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class NagaAssistApplication : Application() {
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    
    override fun onCreate() {
        super.onCreate()
        
        // Seed database with sample data on app startup
        applicationScope.launch {
            DatabaseSeeder(this@NagaAssistApplication).seedDatabase()
        }
    }
}

