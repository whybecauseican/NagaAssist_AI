package com.example.nagaassist.domain.model

import org.osmdroid.util.GeoPoint

data class RouteInfo(
    val distance: Double, // in meters
    val duration: Double, // in seconds
    val polyline: List<GeoPoint> // route coordinates
)

