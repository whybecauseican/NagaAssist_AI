package com.example.nagaassist.data.local

import com.example.nagaassist.domain.model.ChatConversation as DomainChatConversation
import com.example.nagaassist.domain.model.ChatMessage as DomainChatMessage
import com.example.nagaassist.domain.model.EmergencyContact as DomainEmergencyContact
import com.example.nagaassist.domain.model.FAQ as DomainFAQ
import com.example.nagaassist.domain.model.HealthFacility as DomainHealthFacility
import com.example.nagaassist.domain.model.HealthProgram as DomainHealthProgram
import com.example.nagaassist.domain.model.Reminder as DomainReminder
import com.example.nagaassist.domain.model.Requirement as DomainRequirement

// HealthFacility Mappers
fun HealthFacility.toDomain(): DomainHealthFacility {
    return DomainHealthFacility(
        id = id,
        name = name,
        type = type,
        address = address,
        operatingHours = operatingHours,
        contactInfo = contactInfo,
        barangay = barangay
    )
}

fun DomainHealthFacility.toData(): HealthFacility {
    return HealthFacility(
        id = id,
        name = name,
        type = type,
        address = address,
        operatingHours = operatingHours,
        contactInfo = contactInfo,
        barangay = barangay
    )
}

// HealthProgram Mappers
fun HealthProgram.toDomain(): DomainHealthProgram {
    return DomainHealthProgram(
        id = id,
        name = name,
        description = description,
        category = category,
        requirements = requirements
    )
}

fun DomainHealthProgram.toData(): HealthProgram {
    return HealthProgram(
        id = id,
        name = name,
        description = description,
        category = category,
        requirements = requirements
    )
}

// Requirement Mappers
fun Requirement.toDomain(): DomainRequirement {
    return DomainRequirement(
        id = id,
        programId = programId,
        documentName = documentName,
        description = description,
        isRequired = isRequired
    )
}

fun DomainRequirement.toData(): Requirement {
    return Requirement(
        id = id,
        programId = programId,
        documentName = documentName,
        description = description,
        isRequired = isRequired
    )
}

// FAQ Mappers
fun FAQ.toDomain(): DomainFAQ {
    return DomainFAQ(
        id = id,
        question = question,
        answer = answer,
        category = category,
        language = language
    )
}

fun DomainFAQ.toData(): FAQ {
    return FAQ(
        id = id,
        question = question,
        answer = answer,
        category = category,
        language = language
    )
}

// EmergencyContact Mappers
fun EmergencyContact.toDomain(): DomainEmergencyContact {
    return DomainEmergencyContact(
        id = id,
        name = name,
        type = type,
        phone = phone,
        description = description
    )
}

fun DomainEmergencyContact.toData(): EmergencyContact {
    return EmergencyContact(
        id = id,
        name = name,
        type = type,
        phone = phone,
        description = description
    )
}

// Reminder Mappers
fun ReminderEntity.toDomain(): DomainReminder {
    return DomainReminder(
        id = id,
        title = title,
        description = description,
        reminderDate = reminderDate,
        reminderType = reminderType,
        isCompleted = isCompleted
    )
}

fun DomainReminder.toData(): ReminderEntity {
    return ReminderEntity(
        id = id,
        title = title,
        description = description,
        reminderDate = reminderDate,
        reminderType = reminderType,
        isCompleted = isCompleted
    )
}

// Chat mappers
fun ChatConversationEntity.toDomain(): DomainChatConversation {
    return DomainChatConversation(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isBookmarked = isBookmarked,
        lastSummary = lastSummary,
        language = language,
        isActive = isActive
    )
}

fun DomainChatConversation.toData(): ChatConversationEntity {
    return ChatConversationEntity(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isBookmarked = isBookmarked,
        lastSummary = lastSummary,
        language = language,
        isActive = isActive
    )
}

fun ChatMessageEntity.toDomain(): DomainChatMessage {
    return DomainChatMessage(
        id = id.toString(),
        content = content,
        isUser = isUser,
        timestamp = timestamp
    )
}


