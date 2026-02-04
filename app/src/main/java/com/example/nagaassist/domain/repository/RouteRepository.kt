package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.RouteInfo
import org.osmdroid.util.GeoPoint

interface RouteRepository {
    suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): Result<RouteInfo>
}

