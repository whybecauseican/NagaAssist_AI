package com.example.nagaassist.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        HealthFacility::class,
        HealthProgram::class,
        Requirement::class,
        FAQ::class,
        EmergencyContact::class,
        ReminderEntity::class,
        AnalyticsEntity::class,
        ChatConversationEntity::class,
        ChatMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters
abstract class NagaAssistDatabase : RoomDatabase() {
    abstract fun healthFacilityDao(): HealthFacilityDao
    abstract fun healthProgramDao(): HealthProgramDao
    abstract fun requirementDao(): RequirementDao
    abstract fun faqDao(): FAQDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun reminderDao(): ReminderDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun chatConversationDao(): ChatConversationDao
    abstract fun chatMessageDao(): ChatMessageDao
}

