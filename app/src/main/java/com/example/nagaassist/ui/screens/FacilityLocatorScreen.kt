package com.example.nagaassist.ui.screens

import android.view.ViewGroup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nagaassist.ui.components.FacilityCard
import com.example.nagaassist.domain.model.DayOfWeek
import com.example.nagaassist.domain.model.TimeBlock
import com.example.nagaassist.ui.viewmodel.FacilityViewModel
import org.osmdroid.api.IMapController
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import org.osmdroid.views.overlay.Polyline
import android.graphics.Paint

// Naga City center coordinates
private val NAGA_CITY_CENTER = GeoPoint(13.6192, 123.1814)

// Helper function to get coordinates for facilities
// For map results (from Nominatim), coordinates are stored in address field
// For database results, use barangay matching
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
        else -> NAGA_CITY_CENTER // Default to city center
    }
}

// Helper function to get display address (remove coordinate prefix for map results)
private fun getDisplayAddress(address: String): String {
    return if (address.startsWith("COORDS:")) {
        address.substringAfter("|")
    } else {
        address
    }
}

// Helper functions to format distance and duration
private fun formatDistance(meters: Double): String {
    return if (meters >= 1000) {
        String.format("%.1f km", meters / 1000)
    } else {
        String.format("%.0f m", meters)
    }
}

private fun formatDuration(seconds: Double): String {
    val minutes = (seconds / 60).toInt()
    return if (minutes < 60) {
        "$minutes min"
    } else {
        val hours = minutes / 60
        val mins = minutes % 60
        if (mins == 0) {
            "$hours hr"
        } else {
            "$hours hr $mins min"
        }
    }
}

@Composable
private fun FacilityDetailsBottomCard(
    facility: com.example.nagaassist.domain.model.HealthFacility,
    availability: com.example.nagaassist.domain.model.FacilityDoctorAvailability?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        tonalElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = facility.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = facility.type,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(onClick = onClose) {
                    Text("Close")
                }
            }

            Text(
                text = "📍 ${getDisplayAddress(facility.address)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Doctor availability section
            Text(
                text = "Doctor availability",
                style = MaterialTheme.typography.titleSmall
            )

            if (availability == null || availability.doctors.isEmpty()) {
                Text(
                    text = "Wala pa kaming indicative schedule data para sa facility na ito. " +
                        "Maaaring tumawag muna sa facility para makasiguro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Indicative schedules only. This is not a booking or diagnosis tool. Please contact the facility to confirm schedules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                availability.doctors.groupBy { it.doctorName }.forEach { (doctorName, entries) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = doctorName,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = entries.first().specialty,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            // Simple week row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                DayOfWeek.values().forEach { day ->
                                    val blocks = entries.filter { it.dayOfWeek == day }
                                    val label = when {
                                        blocks.any { it.timeBlock == TimeBlock.MORNING } &&
                                            blocks.any { it.timeBlock == TimeBlock.AFTERNOON } -> "AM/PM"
                                        blocks.any { it.timeBlock == TimeBlock.MORNING } -> "AM"
                                        blocks.any { it.timeBlock == TimeBlock.AFTERNOON } -> "PM"
                                        blocks.any { it.timeBlock == TimeBlock.EVENING } -> "Eve"
                                        blocks.any { it.timeBlock == TimeBlock.ON_CALL } -> "On call"
                                        else -> "-"
                                    }

                                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                        Text(
                                            text = day.name.take(3),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (label == "-") {
                                                MaterialTheme.colorScheme.surface
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                            }
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                color = if (label == "-") {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            entries.firstOrNull { !it.notes.isNullOrBlank() }?.notes?.let { note ->
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacilityLocatorScreen(
    viewModel: FacilityViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showList by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    // Generate search suggestions based on facilities
    val searchSuggestions = remember(searchQuery, uiState.facilities) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            val queryLower = searchQuery.lowercase()
            val suggestions = mutableSetOf<String>()
            
            uiState.facilities.forEach { facility ->
                // Add facility name if matches
                if (facility.name.lowercase().contains(queryLower)) {
                    suggestions.add(facility.name)
                }
                // Add barangay if matches
                if (facility.barangay.lowercase().contains(queryLower)) {
                    suggestions.add(facility.barangay)
                }
                // Add type if matches
                if (facility.type.lowercase().contains(queryLower)) {
                    suggestions.add(facility.type)
                }
            }
            
            suggestions.take(5).sorted() // Limit to 5 suggestions
        }
    }
    
    // Initialize osmdroid configuration
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", 0))
        Configuration.getInstance().userAgentValue = "NagaAssist"
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Facility Locator") },
                actions = {
                    IconButton(onClick = { showList = !showList }) {
                        Text(if (showList) "🗺️" else "📋")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (showList) {
            // List View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                var showSuggestionsList by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { newValue ->
                            searchQuery = newValue
                            showSuggestionsList = newValue.isNotBlank()
                            viewModel.searchFacilities(newValue)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search facilities, barangay, or type...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        },
                        singleLine = true
                    )
                    
                    // Autocomplete suggestions dropdown for list view
                    if (showSuggestionsList && searchSuggestions.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 56.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                searchSuggestions.forEach { suggestion ->
                                    Text(
                                        text = suggestion,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                searchQuery = suggestion
                                                showSuggestionsList = false
                                                viewModel.searchFacilities(suggestion)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (suggestion != searchSuggestions.last()) {
                                        HorizontalDivider()
                                    }
                                }
                            }
                        }
                    }
                }
                
                val types = viewModel.getFacilityTypes()
                
                if (types.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            FilterChip(
                                selected = uiState.selectedType != null,
                                onClick = { expanded = true },
                                label = { Text(uiState.selectedType ?: "Type") }
                            )
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All") },
                                    onClick = {
                                        viewModel.filterByType(null)
                                        expanded = false
                                    }
                                )
                                types.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            viewModel.filterByType(type)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredFacilities) { facility ->
                        val routeInfo = uiState.facilityRoutes[facility.id]
                        FacilityCard(
                            name = facility.name,
                            type = facility.type,
                            address = getDisplayAddress(facility.address),
                            operatingHours = facility.operatingHours,
                            contactInfo = facility.contactInfo,
                            distance = routeInfo?.let { formatDistance(it.distance) },
                            duration = routeInfo?.let { formatDuration(it.duration) },
                            modifier = Modifier.clickable {
                                viewModel.selectFacility(facility.id)
                            }
                        )
                    }
                }
            }
        } else {
            // Map View (Default) - More prominent
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
            ) {
                // Map takes full space
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // OpenStreetMap using osmdroid
                    var mapView by remember { mutableStateOf<MapView?>(null) }
                    
                    // Update markers, user location, and routes when state changes
                    LaunchedEffect(uiState.filteredFacilities, uiState.userLocationCoordinates, uiState.facilityRoutes, uiState.selectedFacilityId) {
                        mapView?.let { view ->
                            view.overlays.clear()
                            
                            // Add user location marker if available
                            uiState.userLocationCoordinates?.let { userLocation ->
                                val userMarker = Marker(view).apply {
                                    position = userLocation
                                    title = "Your Location"
                                    snippet = uiState.userLocation ?: "Your Location"
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                }
                                view.overlays.add(userMarker)
                            }
                            
                            // Add route polyline only for selected facility
                            uiState.selectedFacilityId?.let { selectedId ->
                                val selectedFacility = uiState.filteredFacilities.find { it.id == selectedId }
                                selectedFacility?.let { facility ->
                                    val routeInfo = uiState.facilityRoutes[facility.id]
                                    routeInfo?.let { route ->
                                        val polyline = Polyline().apply {
                                            setPoints(ArrayList(route.polyline))
                                            paint.color = android.graphics.Color.parseColor("#2196F3") // Blue color
                                            paint.strokeWidth = 12f
                                            paint.style = Paint.Style.STROKE
                                            isGeodesic = true
                                        }
                                        view.overlays.add(polyline)
                                    }
                                }
                            }
                            
                            // Add facility markers with click handlers
                            uiState.filteredFacilities.forEach { facility ->
                                val coordinates = getFacilityCoordinates(facility.barangay, facility.address)
                                val routeInfo = uiState.facilityRoutes[facility.id]
                                val isSelected = uiState.selectedFacilityId == facility.id
                                
                                // Add facility marker
                                val marker = Marker(view).apply {
                                    position = coordinates
                                    title = facility.name
                                    // Always show distance and time if route info is available
                                    val routeText = routeInfo?.let { 
                                        "\n📍 ${formatDistance(it.distance)} • ⏱️ ${formatDuration(it.duration)}"
                                    } ?: ""
                                    snippet = "${facility.type}\n${getDisplayAddress(facility.address)}$routeText"
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    
                                    // Set click listener - manually show info window
                                    setOnMarkerClickListener { clickedMarker, _ ->
                                        viewModel.selectFacility(facility.id)
                                        // Manually show info window
                                        clickedMarker.showInfoWindow()
                                        true // Return true since we handled it manually
                                    }
                                }
                                view.overlays.add(marker)
                            }
                            
                            view.invalidate()
                        }
                    }
                    
                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                
                                // Set initial position to Naga City
                                controller.setCenter(NAGA_CITY_CENTER)
                                controller.setZoom(13.0)
                                
                                mapView = this
                                
                                // Markers and routes will be added by LaunchedEffect
                                invalidate()
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    // Show message if no facilities found
                    if (uiState.filteredFacilities.isEmpty() && !uiState.isLoading) {
                        Card(
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.Center)
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                text = "No facilities found",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                
                // Facility details / doctor availability bottom sheet-style card
                val selectedFacilityId = uiState.selectedFacilityId
                val selectedFacility = uiState.filteredFacilities.find { it.id == selectedFacilityId }
                if (selectedFacility != null) {
                    FacilityDetailsBottomCard(
                        facility = selectedFacility,
                        availability = uiState.selectedFacilityAvailability,
                        onClose = { viewModel.clearSelection() },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    )
                }
                
                // Modern floating search bar overlay on top of map
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                ) {
                    // Modern search card with shadow
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { newValue ->
                                        searchQuery = newValue
                                        showSuggestions = newValue.isNotBlank()
                                        viewModel.searchFacilities(newValue)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { 
                                        Text(
                                            "Search facilities, barangay, or type...",
                                            style = MaterialTheme.typography.bodyMedium
                                        ) 
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )
                                
                                // Autocomplete suggestions dropdown
                                if (showSuggestions && searchSuggestions.isNotEmpty()) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 56.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            searchSuggestions.forEachIndexed { index, suggestion ->
                                                Text(
                                                    text = suggestion,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            searchQuery = suggestion
                                                            showSuggestions = false
                                                            viewModel.searchFacilities(suggestion)
                                                        }
                                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (index < searchSuggestions.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 8.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            
                            // Filter chip row
                            val types = viewModel.getFacilityTypes()
                            if (types.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                var expanded by remember { mutableStateOf(false) }
                                Box {
                                    FilterChip(
                                        selected = uiState.selectedType != null,
                                        onClick = { expanded = true },
                                        label = { 
                                            Text(
                                                uiState.selectedType ?: "Filter by Type",
                                                style = MaterialTheme.typography.labelMedium
                                            ) 
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false },
                                        modifier = Modifier.fillMaxWidth(0.5f)
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("All") },
                                            onClick = {
                                                viewModel.filterByType(null)
                                                expanded = false
                                            }
                                        )
                                        types.forEach { type ->
                                            DropdownMenuItem(
                                                text = { Text(type) },
                                                onClick = {
                                                    viewModel.filterByType(type)
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
