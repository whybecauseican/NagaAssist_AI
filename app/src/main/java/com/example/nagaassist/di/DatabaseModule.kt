package com.example.nagaassist.di

import android.content.Context
import androidx.room.Room
import com.example.nagaassist.data.local.NagaAssistDatabase
import com.example.nagaassist.data.local.*
import com.example.nagaassist.data.repository.*
import com.example.nagaassist.domain.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NagaAssistDatabase {
        return Room.databaseBuilder(
            context,
            NagaAssistDatabase::class.java,
            "naga_assist_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun provideHealthFacilityDao(database: NagaAssistDatabase): HealthFacilityDao {
        return database.healthFacilityDao()
    }
    
    @Provides
    fun provideHealthProgramDao(database: NagaAssistDatabase): HealthProgramDao {
        return database.healthProgramDao()
    }
    
    @Provides
    fun provideRequirementDao(database: NagaAssistDatabase): RequirementDao {
        return database.requirementDao()
    }
    
    @Provides
    fun provideFAQDao(database: NagaAssistDatabase): FAQDao {
        return database.faqDao()
    }
    
    @Provides
    fun provideEmergencyContactDao(database: NagaAssistDatabase): EmergencyContactDao {
        return database.emergencyContactDao()
    }
    
    @Provides
    fun provideReminderDao(database: NagaAssistDatabase): ReminderDao {
        return database.reminderDao()
    }
    
    @Provides
    fun provideAnalyticsDao(database: NagaAssistDatabase): AnalyticsDao {
        return database.analyticsDao()
    }

    @Provides
    fun provideChatConversationDao(database: NagaAssistDatabase): ChatConversationDao {
        return database.chatConversationDao()
    }

    @Provides
    fun provideChatMessageDao(database: NagaAssistDatabase): ChatMessageDao {
        return database.chatMessageDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideHealthFacilityRepository(
        dao: HealthFacilityDao,
        nominatimRepository: NominatimRepository
    ): HealthFacilityRepository {
        return HealthFacilityRepositoryImpl(dao, nominatimRepository)
    }
    
    @Provides
    @Singleton
    fun provideHealthProgramRepository(dao: HealthProgramDao): HealthProgramRepository {
        return HealthProgramRepositoryImpl(dao)
    }
    
    @Provides
    @Singleton
    fun provideRequirementRepository(dao: RequirementDao): RequirementRepository {
        return RequirementRepositoryImpl(dao)
    }
    
    @Provides
    @Singleton
    fun provideFAQRepository(dao: FAQDao): FAQRepository {
        return FAQRepositoryImpl(dao)
    }
    
    @Provides
    @Singleton
    fun provideEmergencyContactRepository(dao: EmergencyContactDao): EmergencyContactRepository {
        return EmergencyContactRepositoryImpl(dao)
    }
    
    @Provides
    @Singleton
    fun provideReminderRepository(dao: ReminderDao): ReminderRepository {
        return ReminderRepositoryImpl(dao)
    }
    
    @Provides
    @Singleton
    fun provideAnalyticsRepository(dao: AnalyticsDao): AnalyticsRepository {
        return AnalyticsRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideChatRepository(
        conversationDao: ChatConversationDao,
        messageDao: ChatMessageDao
    ): ChatRepository {
        return ChatRepositoryImpl(conversationDao, messageDao)
    }
    
    @Provides
    @Singleton
    fun provideRouteRepository(osrmApi: com.example.nagaassist.data.remote.OsrmApi): RouteRepository {
        return RouteRepositoryImpl(osrmApi)
    }

    @Provides
    @Singleton
    fun provideDoctorAvailabilityRepository(): DoctorAvailabilityRepository {
        return DummyDoctorAvailabilityRepository()
    }
}

