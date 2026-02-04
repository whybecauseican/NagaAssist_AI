package com.example.nagaassist.domain.usecase

import com.example.nagaassist.data.local.PreferencesManager
import com.example.nagaassist.data.remote.AiService
import com.example.nagaassist.domain.model.ChatConversation
import com.example.nagaassist.domain.model.ChatMessage
import com.example.nagaassist.domain.repository.ChatRepository
import com.example.nagaassist.domain.repository.HealthFacilityRepository
import com.example.nagaassist.domain.repository.HealthProgramRepository
import kotlinx.coroutines.flow.first
import org.osmdroid.util.GeoPoint

class ChatUseCase(
    private val aiService: AiService,
    private val preferencesManager: PreferencesManager,
    private val chatRepository: ChatRepository,
    private val healthProgramRepository: HealthProgramRepository,
    private val healthFacilityRepository: HealthFacilityRepository
) {

    /**
     * Ensures there is an active conversation for the given language.
     * If none exists, a new one is created and returned.
     */
    suspend fun getOrCreateActiveConversation(language: String): Pair<ChatConversation, List<ChatMessage>> {
        val active = chatRepository.getActiveConversation()
        if (active != null) {
            return active
        }

        val newConversation = chatRepository.createConversation(
            language = language,
            initialTitle = null
        )
        return newConversation to emptyList()
    }

    fun getAllConversations() = chatRepository.getAllConversations()

    suspend fun deleteConversation(conversationId: Long) {
        chatRepository.deleteConversation(conversationId)
    }

    suspend fun getConversationWithMessages(
        conversationId: Long
    ): Pair<ChatConversation, List<ChatMessage>>? {
        return chatRepository.getConversationWithMessages(conversationId)
    }

    /**
     * Explicitly start a brand new conversation for the current language,
     * regardless of any existing active conversation.
     */
    suspend fun startNewConversation(): ChatConversation {
        val language = preferencesManager.language.first()
        return chatRepository.createConversation(
            language = language,
            initialTitle = null
        )
    }

    suspend fun sendMessage(
        userMessage: String,
        conversation: ChatConversation,
        conversationHistory: List<ChatMessage>
    ): Result<ChatMessage> {
        return try {
            val language = preferencesManager.language.first()
            val userName = preferencesManager.userName.first()
            val userLocation = preferencesManager.userLocation.first()
            
            // Search for relevant health programs and facilities based on user query
            val relevantPrograms = searchRelevantPrograms(userMessage)
            val relevantFacilities = searchRelevantFacilities(userMessage, userLocation)
            
            val systemPrompt = aiService.getSystemPrompt(
                language, 
                userName, 
                userLocation,
                relevantPrograms,
                relevantFacilities
            )
            
            val updatedHistory = conversationHistory + ChatMessage(
                content = userMessage,
                isUser = true
            )
            
            val result = aiService.sendMessage(updatedHistory, systemPrompt, language)
            
            result.fold(
                onSuccess = { response ->
                    val aiMessage = ChatMessage(
                        content = response,
                        isUser = false
                    )
                    // Persist both the user message and AI response for this conversation.
                    // If the conversation was deleted in the meantime, ignore the DB error
                    // and still return a successful AI response to the user.
                    try {
                        chatRepository.appendMessages(
                            conversationId = conversation.id,
                            messages = listOf(
                                updatedHistory.last(), // user message we just added
                                aiMessage
                            )
                        )
                    } catch (e: Exception) {
                        // Swallow persistence errors (e.g., FOREIGN KEY) to avoid surfacing
                        // low-level DB details to the user.
                    }
                    Result.success(aiMessage)
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getFollowUpQuestions(context: String): List<String> {
        // Simple follow-up questions based on context
        // Can be enhanced with AI later
        return when {
            context.contains("prenatal") || context.contains("buntis") -> listOf(
                "Ano ang requirements para sa prenatal check-up?",
                "Saan ako pwedeng magpa-prenatal check-up?",
                "Kailan dapat magsimula ng prenatal check-up?"
            )
            context.contains("vaccination") || context.contains("bakuna") -> listOf(
                "Ano ang available na vaccines?",
                "Saan ako pwedeng magpabakuna?",
                "Libre ba ang vaccination?"
            )
            context.contains("senior") || context.contains("matanda") -> listOf(
                "Ano ang health services para sa senior citizens?",
                "Saan ang senior citizen health center?",
                "Ano ang requirements para sa senior citizen services?"
            )
            else -> listOf(
                "Ano ang available na health programs?",
                "Saan ang pinakamalapit na health center?",
                "Ano ang requirements?"
            )
        }
    }
    
    private suspend fun searchRelevantPrograms(query: String): List<String> {
        return try {
            val queryLower = query.lowercase()
            val allPrograms = healthProgramRepository.getAllPrograms().first()
            
            val relevant = allPrograms.filter { program ->
                program.name.lowercase().contains(queryLower) ||
                program.description.lowercase().contains(queryLower) ||
                program.category.lowercase().contains(queryLower) ||
                matchesCheckUpQuery(queryLower, program)
            }
            
            relevant.map { program ->
                "${program.name}: ${program.description}. Requirements: ${program.requirements}"
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private suspend fun searchRelevantFacilities(query: String, userLocation: String?): List<String> {
        return try {
            val queryLower = query.lowercase()
            val allFacilities = healthFacilityRepository.getAllFacilities().first()
            
            // Check if query is asking for nearest/location-based facilities
            val isLocationQuery = queryLower.contains("pinakamalapit") || 
                                 queryLower.contains("malapit") || 
                                 queryLower.contains("nearest") || 
                                 queryLower.contains("near") ||
                                 queryLower.contains("saan") ||
                                 queryLower.contains("where")
            
            // Also search map if query contains location-specific terms or hospital/health facility keywords
            var mapFacilities = emptyList<com.example.nagaassist.domain.model.HealthFacility>()
            if (queryLower.contains("check") || queryLower.contains("consultation") || 
                queryLower.contains("health center") || queryLower.contains("clinic") ||
                queryLower.contains("hospital") || queryLower.contains("ospital") ||
                isLocationQuery) {
                try {
                    mapFacilities = healthFacilityRepository.searchFacilitiesFromMap(query)
                } catch (e: Exception) {
                    // Silently fail
                }
            }
            
            // If it's a location query (nearest, malapit, etc.) or contains hospital/health keywords,
            // search ALL facilities and sort by distance
            val relevant = if (isLocationQuery || 
                              queryLower.contains("hospital") || 
                              queryLower.contains("ospital") ||
                              queryLower.contains("health") ||
                              queryLower.contains("facility") ||
                              queryLower.contains("center") ||
                              queryLower.contains("centre")) {
                // For location-based queries, include ALL facilities (will be sorted by distance)
                allFacilities
            } else {
                // For specific queries, filter by name/type/barangay
                allFacilities.filter { facility ->
                    facility.name.lowercase().contains(queryLower) ||
                    facility.type.lowercase().contains(queryLower) ||
                    facility.barangay.lowercase().contains(queryLower) ||
                    matchesCheckUpQuery(queryLower, facility)
                }
            }
            
            var combined = (relevant + mapFacilities).distinctBy { "${it.name}_${it.address}" }
            
            // If no facilities found but user has location and query is location-based, search map with location context
            if (combined.isEmpty() && userLocation != null && isLocationQuery) {
                try {
                    val locationQuery = "$query near $userLocation, Naga City"
                    val additionalMapFacilities = healthFacilityRepository.searchFacilitiesFromMap(locationQuery)
                    combined = additionalMapFacilities.distinctBy { "${it.name}_${it.address}" }
                } catch (e: Exception) {
                    // Silently fail
                }
            }
            
            // Get user location coordinates for distance calculation
            val userCoords = userLocation?.let { getUserLocationCoordinates(it) }
            
            // If no facilities found at all, return empty list
            if (combined.isEmpty()) {
                return emptyList()
            }
            
            // Calculate distances and sort by proximity
            val facilitiesWithDistance = combined.map { facility ->
                val facilityCoords = getFacilityCoordinates(facility.barangay, facility.address)
                val distance = userCoords?.let { calculateDistance(it, facilityCoords) }
                FacilityWithDistance(facility, distance, facilityCoords)
            }
            
            // Sort by: 1) Same barangay (if user location available), 2) Distance
            val sortedFacilities = if (userLocation != null && userCoords != null) {
                facilitiesWithDistance.sortedWith(compareBy<FacilityWithDistance> { facility ->
                    // Prioritize facilities in same barangay
                    val userBarangay = extractBarangayFromLocation(userLocation)
                    if (facility.facility.barangay.equals(userBarangay, ignoreCase = true)) 0 else 1
                }.thenBy { facility ->
                    // Then sort by distance
                    facility.distance ?: Double.MAX_VALUE
                })
            } else {
                facilitiesWithDistance.sortedBy { it.distance ?: Double.MAX_VALUE }
            }
            
            // Limit to top 5 nearest facilities (or more if user location is available)
            val limit = if (userLocation != null) 5 else 5
            sortedFacilities.take(limit).map { facilityWithDist ->
                val facility = facilityWithDist.facility
                val distanceText = facilityWithDist.distance?.let { dist ->
                    if (dist < 1000) {
                        "${dist.toInt()} m away"
                    } else {
                        String.format("%.1f km away", dist / 1000)
                    }
                } ?: ""
                
                val distanceInfo = if (distanceText.isNotEmpty()) " (${distanceText})" else ""
                val priorityInfo = if (userLocation != null && 
                    facility.barangay.equals(extractBarangayFromLocation(userLocation), ignoreCase = true)) {
                    " [NEAREST - Same Barangay]"
                } else if (facilityWithDist.distance != null && facilityWithDist.distance < 2000) {
                    " [NEAREST]"
                } else ""
                
                "${facility.name} (${facility.type}) - ${facility.address}${distanceInfo}${priorityInfo}. " +
                "Hours: ${facility.operatingHours}. Contact: ${facility.contactInfo}"
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private data class FacilityWithDistance(
        val facility: com.example.nagaassist.domain.model.HealthFacility,
        val distance: Double?,
        val coordinates: GeoPoint
    )
    
    private fun getUserLocationCoordinates(barangay: String): GeoPoint? {
        // Naga City center coordinates
        val nagaCityCenter = GeoPoint(13.6192, 123.1814)
        
        return when {
            barangay.contains("Concepcion", ignoreCase = true) -> GeoPoint(13.6250, 123.1750)
            barangay.contains("Sta. Cruz", ignoreCase = true) || barangay.contains("Santa Cruz", ignoreCase = true) -> GeoPoint(13.6150, 123.1850)
            barangay.contains("Central", ignoreCase = true) -> GeoPoint(13.6192, 123.1814)
            barangay.contains("Triangulo", ignoreCase = true) -> GeoPoint(13.6200, 123.1800)
            barangay.contains("Peñafrancia", ignoreCase = true) || barangay.contains("Penafrancia", ignoreCase = true) -> GeoPoint(13.6100, 123.1750)
            barangay.contains("Carolina", ignoreCase = true) -> GeoPoint(13.6300, 123.1900)
            barangay.contains("Tabuco", ignoreCase = true) -> GeoPoint(13.6180, 123.1830)
            barangay.contains("Dinaga", ignoreCase = true) -> GeoPoint(13.6170, 123.1820)
            barangay.contains("San Francisco", ignoreCase = true) -> GeoPoint(13.6160, 123.1840)
            barangay.contains("Pacol", ignoreCase = true) -> GeoPoint(13.6280, 123.1880)
            barangay.contains("Balatas", ignoreCase = true) -> GeoPoint(13.6320, 123.1920)
            barangay.contains("Del Rosario", ignoreCase = true) -> GeoPoint(13.6140, 123.1860)
            barangay.contains("Aboitiz", ignoreCase = true) -> GeoPoint(13.6210, 123.1790)
            barangay.contains("Bagumbayan", ignoreCase = true) -> GeoPoint(13.6220, 123.1770)
            barangay.contains("Calauag", ignoreCase = true) -> GeoPoint(13.6130, 123.1870)
            barangay.contains("Cararayan", ignoreCase = true) -> GeoPoint(13.6310, 123.1910)
            barangay.contains("Dayangdang", ignoreCase = true) -> GeoPoint(13.6120, 123.1880)
            barangay.contains("Igualdad", ignoreCase = true) -> GeoPoint(13.6230, 123.1780)
            barangay.contains("Lerma", ignoreCase = true) -> GeoPoint(13.6240, 123.1760)
            barangay.contains("Panicuason", ignoreCase = true) -> GeoPoint(13.6110, 123.1890)
            barangay.contains("Sabang", ignoreCase = true) -> GeoPoint(13.6150, 123.1900)
            else -> nagaCityCenter
        }
    }
    
    private fun getFacilityCoordinates(barangay: String, address: String): GeoPoint {
        // Check if address contains coordinates (map results from Nominatim)
        if (address.startsWith("COORDS:")) {
            val coordsPart = address.substringAfter("COORDS:").substringBefore("|")
            val parts = coordsPart.split(",")
            if (parts.size == 2) {
                val lat = parts[0].toDoubleOrNull()
                val lon = parts[1].toDoubleOrNull()
                if (lat != null && lon != null) {
                    return GeoPoint(lat, lon)
                }
            }
        }
        
        // For database results, use barangay matching
        return getUserLocationCoordinates(barangay) ?: GeoPoint(13.6192, 123.1814)
    }
    
    private fun calculateDistance(point1: GeoPoint, point2: GeoPoint): Double {
        // Haversine formula for calculating distance between two coordinates
        val earthRadius = 6371000.0 // meters
        
        val lat1Rad = Math.toRadians(point1.latitude)
        val lat2Rad = Math.toRadians(point2.latitude)
        val deltaLatRad = Math.toRadians(point2.latitude - point1.latitude)
        val deltaLonRad = Math.toRadians(point2.longitude - point1.longitude)
        
        val a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                Math.sin(deltaLonRad / 2) * Math.sin(deltaLonRad / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return earthRadius * c
    }
    
    private fun extractBarangayFromLocation(location: String): String {
        // Extract barangay name from location string
        // Handle cases like "Dayangdang", "Dayangdang Health Center", etc.
        val locationLower = location.lowercase()
        
        // Remove common suffixes
        val cleaned = locationLower
            .replace("health center", "", ignoreCase = true)
            .replace("health centre", "", ignoreCase = true)
            .replace("naga city", "", ignoreCase = true)
            .trim()
        
        // Try to match known barangays
        val knownBarangays = listOf(
            "Concepcion", "Sta. Cruz", "Santa Cruz", "Central", "Triangulo",
            "Peñafrancia", "Penafrancia", "Carolina", "Tabuco", "Dinaga",
            "San Francisco", "Pacol", "Balatas", "Del Rosario", "Aboitiz",
            "Bagumbayan", "Calauag", "Cararayan", "Dayangdang", "Igualdad",
            "Lerma", "Panicuason", "Sabang"
        )
        
        for (barangay in knownBarangays) {
            if (cleaned.contains(barangay.lowercase())) {
                return barangay
            }
        }
        
        return cleaned
    }
    
    private fun matchesCheckUpQuery(query: String, program: com.example.nagaassist.domain.model.HealthProgram): Boolean {
        val checkUpKeywords = listOf("check", "consultation", "check-up", "checkup", "medical")
        return checkUpKeywords.any { keyword ->
            query.contains(keyword) && (
                program.name.lowercase().contains("consultation") ||
                program.name.lowercase().contains("check") ||
                program.category.lowercase().contains("consultation")
            )
        }
    }
    
    private fun matchesCheckUpQuery(query: String, facility: com.example.nagaassist.domain.model.HealthFacility): Boolean {
        val checkUpKeywords = listOf("check", "consultation", "check-up", "checkup", "medical")
        return checkUpKeywords.any { keyword ->
            query.contains(keyword) && (
                facility.type.lowercase().contains("health") ||
                facility.type.lowercase().contains("clinic") ||
                facility.name.lowercase().contains("health")
            )
        }
    }
}

