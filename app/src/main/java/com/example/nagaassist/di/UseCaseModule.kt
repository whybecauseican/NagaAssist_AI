package com.example.nagaassist.di

import com.example.nagaassist.data.local.PreferencesManager
import com.example.nagaassist.data.remote.AiService
import com.example.nagaassist.domain.repository.*
import com.example.nagaassist.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    
    @Provides
    @Singleton
    fun provideChatUseCase(
        aiService: AiService,
        preferencesManager: PreferencesManager,
        chatRepository: ChatRepository,
        healthProgramRepository: HealthProgramRepository,
        healthFacilityRepository: HealthFacilityRepository
    ): ChatUseCase {
        return ChatUseCase(
            aiService, 
            preferencesManager, 
            chatRepository,
            healthProgramRepository,
            healthFacilityRepository
        )
    }
    
    @Provides
    @Singleton
    fun provideLanguageUseCase(
        preferencesManager: PreferencesManager
    ): LanguageUseCase {
        return LanguageUseCase(preferencesManager)
    }
    
    @Provides
    @Singleton
    fun providePrivacyUseCase(): PrivacyUseCase {
        return PrivacyUseCase()
    }
    
    @Provides
    @Singleton
    fun provideEmergencyUseCase(
        emergencyContactRepository: EmergencyContactRepository
    ): EmergencyUseCase {
        return EmergencyUseCase(emergencyContactRepository)
    }
    
    @Provides
    @Singleton
    fun provideEmergencyPreAlertUseCase(): EmergencyPreAlertUseCase {
        return EmergencyPreAlertUseCase()
    }
    
    @Provides
    @Singleton
    fun provideTravelChecklistUseCase(
        requirementRepository: RequirementRepository
    ): TravelChecklistUseCase {
        return TravelChecklistUseCase(requirementRepository)
    }
    
    @Provides
    @Singleton
    fun provideChecklistGeneratorUseCase(): ChecklistGeneratorUseCase {
        return ChecklistGeneratorUseCase()
    }
    
    @Provides
    @Singleton
    fun provideReminderUseCase(
        reminderRepository: ReminderRepository
    ): ReminderUseCase {
        return ReminderUseCase(reminderRepository)
    }
    
    @Provides
    @Singleton
    fun provideAnalyticsUseCase(
        analyticsRepository: AnalyticsRepository
    ): AnalyticsUseCase {
        return AnalyticsUseCase(analyticsRepository)
    }

    @Provides
    @Singleton
    fun provideDoctorAvailabilityUseCase(
        doctorAvailabilityRepository: DoctorAvailabilityRepository
    ): DoctorAvailabilityUseCase {
        return DoctorAvailabilityUseCase(doctorAvailabilityRepository)
    }
}

