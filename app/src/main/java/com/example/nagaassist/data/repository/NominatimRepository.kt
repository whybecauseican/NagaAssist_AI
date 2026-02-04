package com.example.nagaassist.data.repository

import com.example.nagaassist.data.remote.NominatimApi
import com.example.nagaassist.data.remote.NominatimResult
import com.example.nagaassist.data.remote.NominatimAddress
import com.example.nagaassist.domain.model.HealthFacility
import kotlinx.coroutines.delay

class NominatimRepository(
    private val nominatimApi: NominatimApi
) {
    
    // Rate limiting: Nominatim requires max 1 request per second
    private var lastRequestTime = 0L
    private val minRequestInterval = 1000L // 1 second
    
    private suspend fun ensureRateLimit() {
        val currentTime = System.currentTimeMillis()
        val timeSinceLastRequest = currentTime - lastRequestTime
        if (timeSinceLastRequest < minRequestInterval) {
            delay(minRequestInterval - timeSinceLastRequest)
        }
        lastRequestTime = System.currentTimeMillis()
    }
    
    suspend fun searchHealthFacilities(query: String): List<HealthFacility> {
        return try {
            ensureRateLimit()
            val results = nominatimApi.search(
                query = "$query Naga City",
                limit = 50
            )
            results.mapNotNull { it.toHealthFacility() }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun searchByBarangay(barangay: String): List<HealthFacility> {
        return try {
            ensureRateLimit()
            val results = nominatimApi.search(
                query = "health center $barangay Naga City",
                limit = 20
            )
            results.mapNotNull { it.toHealthFacility() }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun searchHospitals(): List<HealthFacility> {
        return try {
            ensureRateLimit()
            val results = nominatimApi.search(
                query = "hospital Naga City",
                limit = 20
            )
            results.mapNotNull { it.toHealthFacility() }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun searchCityHealthOffices(): List<HealthFacility> {
        return try {
            ensureRateLimit()
            val results = nominatimApi.search(
                query = "city health office Naga City",
                limit = 10
            )
            results.mapNotNull { it.toHealthFacility() }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun searchAllHealthFacilities(): List<HealthFacility> {
        return try {
            val allResults = mutableListOf<HealthFacility>()
            
            // Search for hospitals
            allResults.addAll(searchHospitals())
            
            // Search for clinics and health centers
            ensureRateLimit()
            val clinicResults = nominatimApi.searchByAmenity("clinic")
            allResults.addAll(clinicResults.mapNotNull { it.toHealthFacility() })
            
            // Search for doctors/health facilities
            ensureRateLimit()
            val doctorResults = nominatimApi.searchByAmenity("doctors")
            allResults.addAll(doctorResults.mapNotNull { it.toHealthFacility() })
            
            // Deduplicate by name and coordinates
            allResults.distinctBy { "${it.name}_${it.address}" }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun NominatimResult.toHealthFacility(): HealthFacility? {
        return try {
            val lat = lat.toDoubleOrNull() ?: return null
            val lon = lon.toDoubleOrNull() ?: return null
            
            // Extract facility name from display_name
            val name = extractFacilityName(displayName)
            
            // Determine facility type
            val type = determineFacilityType(category, type, displayName)
            
            // Extract address
            val addressObj = this.address
            
            // Extract barangay
            val barangay = addressObj?.barangay 
                ?: addressObj?.village 
                ?: addressObj?.suburb 
                ?: extractBarangayFromDisplayName(displayName)
            
            // Store coordinates in address for map results (format: "COORDS:lat,lon|address")
            val fullAddress = addressObj?.let { buildFullAddress(it) } ?: displayName
            val addressWithCoords = "COORDS:$lat,$lon|$fullAddress"
            
            HealthFacility(
                id = -placeId, // Use negative ID to distinguish from database entries
                name = name,
                type = type,
                address = addressWithCoords,
                operatingHours = "Check with facility", // Default since not available from OSM
                contactInfo = "Not available", // Default since not available from OSM
                barangay = barangay ?: "Naga City"
            )
        } catch (e: Exception) {
            null
        }
    }
    
    private fun extractFacilityName(displayName: String): String {
        // Extract name before first comma (usually the facility name)
        return displayName.split(",").firstOrNull()?.trim() ?: displayName
    }
    
    private fun determineFacilityType(category: String?, type: String?, displayName: String): String {
        val lowerDisplayName = displayName.lowercase()
        
        return when {
            category == "healthcare" && (type == "hospital" || lowerDisplayName.contains("hospital")) -> "Hospital"
            category == "healthcare" && (type == "clinic" || lowerDisplayName.contains("clinic")) -> "Clinic"
            lowerDisplayName.contains("health center") || lowerDisplayName.contains("health centre") -> "Barangay Health Center"
            lowerDisplayName.contains("city health") || lowerDisplayName.contains("health office") -> "City Health Office"
            lowerDisplayName.contains("hospital") -> "Hospital"
            lowerDisplayName.contains("clinic") -> "Clinic"
            else -> "Health Facility"
        }
    }
    
    private fun buildFullAddress(addr: NominatimAddress): String {
        val parts = mutableListOf<String>()
        
        addr.houseNumber?.let { parts.add(it) }
        addr.road?.let { parts.add(it) }
        addr.barangay?.let { parts.add(it) }
        addr.village?.let { parts.add(it) }
        addr.suburb?.let { parts.add(it) }
        addr.city?.let { parts.add(it) }
        addr.postcode?.let { parts.add(it) }
        
        return parts.joinToString(", ")
    }
    
    private fun extractBarangayFromDisplayName(displayName: String): String? {
        // Try to extract barangay from display name
        val parts = displayName.split(",")
        for (part in parts) {
            val trimmed = part.trim()
            if (trimmed.contains("Barangay", ignoreCase = true) || 
                trimmed.contains("Brgy", ignoreCase = true)) {
                return trimmed.replace("Barangay", "", ignoreCase = true)
                    .replace("Brgy", "", ignoreCase = true)
                    .replace(".", "")
                    .trim()
            }
        }
        return null
    }
}

