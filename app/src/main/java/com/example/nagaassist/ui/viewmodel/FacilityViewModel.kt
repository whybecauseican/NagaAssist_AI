package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.domain.model.HealthFacility
import com.example.nagaassist.domain.model.RouteInfo
import com.example.nagaassist.domain.model.FacilityDoctorAvailability
import com.example.nagaassist.domain.repository.HealthFacilityRepository
import com.example.nagaassist.domain.repository.RouteRepository
import com.example.nagaassist.domain.usecase.AnalyticsUseCase
import com.example.nagaassist.domain.usecase.DoctorAvailabilityUseCase
import com.example.nagaassist.data.local.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import javax.inject.Inject

data class FacilityUiState(
    val facilities: List<HealthFacility> = emptyList(),
    val filteredFacilities: List<HealthFacility> = emptyList(),
    val searchQuery: String = "",
    val selectedBarangay: String? = null,
    val selectedType: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val userLocation: String? = null,
    val userLocationCoordinates: GeoPoint? = null,
    val facilityRoutes: Map<Long, RouteInfo> = emptyMap(),
    val isCalculatingRoutes: Boolean = false,
    val selectedFacilityId: Long? = null,
    val selectedFacilityAvailability: FacilityDoctorAvailability? = null
)

@HiltViewModel
class FacilityViewModel @Inject constructor(
    private val healthFacilityRepository: HealthFacilityRepository,
    private val analyticsUseCase: AnalyticsUseCase,
    private val routeRepository: RouteRepository,
    private val preferencesManager: PreferencesManager,
    private val doctorAvailabilityUseCase: DoctorAvailabilityUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(FacilityUiState())
    val uiState: StateFlow<FacilityUiState> = _uiState.asStateFlow()
    
    init {
        loadFacilities()
        loadUserLocation()
    }
    
    private fun loadUserLocation() {
        viewModelScope.launch {
            val location = preferencesManager.userLocation.first()
            if (location != null && location.isNotBlank()) {
                val coordinates = getUserLocationCoordinates(location)
                _uiState.value = _uiState.value.copy(
                    userLocation = location,
                    userLocationCoordinates = coordinates
                )
                // Auto-calculate routes when user location is loaded
                if (coordinates != null && _uiState.value.filteredFacilities.isNotEmpty()) {
                    calculateRoutesForFacilities(_uiState.value.filteredFacilities, coordinates)
                }
            }
        }
    }
    
    private fun loadFacilities() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
                healthFacilityRepository.getAllFacilities().collect { facilities ->
                    _uiState.value = _uiState.value.copy(
                        facilities = facilities,
                        filteredFacilities = facilities,
                        isLoading = false
                    )
                    // Calculate routes if user location is available
                    val userCoords = _uiState.value.userLocationCoordinates
                    if (userCoords != null) {
                        calculateRoutesForFacilities(facilities, userCoords)
                    }
                }
        }
    }
    
    fun searchFacilities(query: String, barangay: String = "") {
        // Update search query but DON'T trigger full-screen loading spinner
        // Searching is relatively fast and we want a smooth, live-search UX
        _uiState.value = _uiState.value.copy(searchQuery = query)
        
        viewModelScope.launch {
            val currentType = _uiState.value.selectedType
            
            if (query.isBlank() && barangay.isBlank() && currentType == null) {
                // If no filters, show all facilities from database
                healthFacilityRepository.getAllFacilities().collect { facilities ->
                    _uiState.value = _uiState.value.copy(
                        filteredFacilities = facilities
                    )
                }
            } else {
                // Combine database and map search results
                var mapResults = emptyList<HealthFacility>()
                
                // Search map if there's a query (do this first as it's async)
                if (query.isNotBlank()) {
                    try {
                        mapResults = healthFacilityRepository.searchFacilitiesFromMap(query)
                    } catch (e: Exception) {
                        // Silently fail map search, continue with database results
                        mapResults = emptyList()
                    }
                }
                
                // Search database
                healthFacilityRepository.searchFacilities(barangay, query).collect { dbFacilities ->
                    // Combine and deduplicate results
                    // Prioritize database results (they have complete info)
                    val combined = mutableListOf<HealthFacility>()
                    val seenNames = mutableSetOf<String>()
                    
                    // Add database results first
                    dbFacilities.forEach { facility ->
                        val key = "${facility.name.lowercase()}_${facility.address.lowercase()}"
                        if (!seenNames.contains(key)) {
                            combined.add(facility)
                            seenNames.add(key)
                        }
                    }
                    
                    // Add map results that aren't duplicates
                    mapResults.forEach { facility ->
                        val key = "${facility.name.lowercase()}_${facility.address.lowercase()}"
                        if (!seenNames.contains(key)) {
                            combined.add(facility)
                            seenNames.add(key)
                        }
                    }
                    
                    // Apply type filter if selected
                    var filtered: List<HealthFacility> = combined
                    if (currentType != null) {
                        filtered = filtered.filter { it.type == currentType }
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        filteredFacilities = filtered,
                        isLoading = false
                    )
                    
                    // Calculate routes if user location is available
                    val userCoords = _uiState.value.userLocationCoordinates
                    if (userCoords != null) {
                        calculateRoutesForFacilities(filtered, userCoords)
                    }
                    
                    if (query.isNotBlank()) {
                        analyticsUseCase.trackServiceSearch(query)
                    }
                }
            }
        }
    }
    
    fun filterByBarangay(barangay: String?) {
        _uiState.value = _uiState.value.copy(selectedBarangay = barangay)
        searchFacilities(_uiState.value.searchQuery, barangay ?: "")
    }
    
    fun filterByType(type: String?) {
        _uiState.value = _uiState.value.copy(selectedType = type)
        // Re-apply search with new type filter
        searchFacilities(_uiState.value.searchQuery, _uiState.value.selectedBarangay ?: "")
    }
    
    fun getBarangays(): List<String> {
        return _uiState.value.facilities.map { it.barangay }.distinct().sorted()
    }
    
    fun getFacilityTypes(): List<String> {
        return _uiState.value.facilities.map { it.type }.distinct().sorted()
    }
    
    fun getUserLocationCoordinates(barangay: String): GeoPoint? {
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
            else -> nagaCityCenter // Default to city center
        }
    }
    
    private fun calculateRoutesForFacilities(facilities: List<HealthFacility>, userLocation: GeoPoint) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCalculatingRoutes = true)
            
            val routes = mutableMapOf<Long, RouteInfo>()
            
            facilities.forEach { facility ->
                val facilityCoords = getFacilityCoordinates(facility.barangay, facility.address)
                routeRepository.getRoute(userLocation, facilityCoords).onSuccess { routeInfo ->
                    routes[facility.id] = routeInfo
                }
            }
            
            _uiState.value = _uiState.value.copy(
                facilityRoutes = routes,
                isCalculatingRoutes = false
            )
        }
    }
    
    fun calculateRoute(facility: HealthFacility) {
        val userCoords = _uiState.value.userLocationCoordinates
        if (userCoords == null) return
        
        viewModelScope.launch {
            val facilityCoords = getFacilityCoordinates(facility.barangay, facility.address)
            routeRepository.getRoute(userCoords, facilityCoords).onSuccess { routeInfo ->
                _uiState.value = _uiState.value.copy(
                    facilityRoutes = _uiState.value.facilityRoutes + (facility.id to routeInfo)
                )
            }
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
    
    fun selectFacility(facilityId: Long?) {
        // Toggle selection: if same facility is clicked, clear selection
        val newSelection = if (_uiState.value.selectedFacilityId == facilityId) {
            null
        } else {
            facilityId
        }
        
        _uiState.value = _uiState.value.copy(
            selectedFacilityId = newSelection,
            selectedFacilityAvailability = null
        )
        
        // Calculate route if not already calculated and user location is available
        if (newSelection != null) {
            val facility = _uiState.value.filteredFacilities.find { it.id == newSelection }
            val userCoords = _uiState.value.userLocationCoordinates
            
            if (facility != null && userCoords != null) {
                // Check if route already exists
                if (!_uiState.value.facilityRoutes.containsKey(newSelection)) {
                    calculateRoute(facility)
                }
            }
            
            // Load indicative doctor availability for this facility
            viewModelScope.launch {
                val availability = doctorAvailabilityUseCase.getAvailabilityForFacility(newSelection)
                _uiState.value = _uiState.value.copy(
                    selectedFacilityAvailability = availability
                )
            }
        }
    }
    
    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedFacilityId = null,
            selectedFacilityAvailability = null
        )
    }
}

