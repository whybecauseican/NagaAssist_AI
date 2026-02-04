package com.example.nagaassist.data.remote

import com.google.gson.annotations.SerializedName

data class OsrmResponse(
    val code: String,
    val routes: List<OsrmRoute>?,
    val waypoints: List<OsrmWaypoint>?
)

data class OsrmRoute(
    val distance: Double,
    val duration: Double,
    val geometry: OsrmGeometry
)

data class OsrmGeometry(
    val type: String,
    val coordinates: List<List<Double>>
)

data class OsrmWaypoint(
    val location: List<Double>
)

