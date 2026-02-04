package com.example.nagaassist.data.repository

import com.example.nagaassist.data.remote.OsrmApi
import com.example.nagaassist.data.remote.OsrmResponse
import com.example.nagaassist.domain.model.RouteInfo
import com.example.nagaassist.domain.repository.RouteRepository
import org.osmdroid.util.GeoPoint
import java.io.IOException

class RouteRepositoryImpl(
    private val osrmApi: OsrmApi
) : RouteRepository {
    
    override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): Result<RouteInfo> {
        return try {
            // Format coordinates as "longitude,latitude;longitude,latitude"
            val coordinates = "${origin.longitude},${origin.latitude};${destination.longitude},${destination.latitude}"
            
            val response = osrmApi.getRoute(coordinates)
            
            if (response.code == "Ok" && !response.routes.isNullOrEmpty()) {
                val route = response.routes.first()
                val polyline = convertGeometryToGeoPoints(route.geometry)
                
                Result.success(
                    RouteInfo(
                        distance = route.distance,
                        duration = route.duration,
                        polyline = polyline
                    )
                )
            } else {
                Result.failure(Exception("No route found: ${response.code}"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.message}", e))
        } catch (e: Exception) {
            Result.failure(Exception("Error calculating route: ${e.message}", e))
        }
    }
    
    private fun convertGeometryToGeoPoints(geometry: com.example.nagaassist.data.remote.OsrmGeometry): List<GeoPoint> {
        return geometry.coordinates.map { coord ->
            // GeoJSON format is [longitude, latitude]
            GeoPoint(coord[1], coord[0])
        }
    }
}

