package com.example.nagaassist.domain.usecase

class PrivacyUseCase {
    
    fun sanitizeMessage(message: String): String {
        // Remove potential personal identifiers
        // This is a simple implementation - can be enhanced
        var sanitized = message
        
        // Remove phone numbers (basic pattern)
        sanitized = sanitized.replace(Regex("\\d{11}|\\d{4}-\\d{3}-\\d{4}"), "[PHONE]")
        
        // Remove email addresses
        sanitized = sanitized.replace(Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"), "[EMAIL]")
        
        return sanitized
    }
    
    fun shouldStoreMessage(message: String): Boolean {
        // Don't store messages that might contain personal info
        val personalInfoKeywords = listOf(
            "pangalan ko", "name", "address", "address ko",
            "phone", "cellphone", "number", "numero"
        )
        
        val lowerMessage = message.lowercase()
        return !personalInfoKeywords.any { lowerMessage.contains(it) }
    }
}

