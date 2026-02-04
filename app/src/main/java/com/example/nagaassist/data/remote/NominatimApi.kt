package com.example.nagaassist.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface NominatimApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 50,
        @Query("bounded") bounded: Int = 1,
        @Query("viewbox") viewbox: String = "123.1,13.5,123.3,13.7", // Naga City bounding box
        @Query("addressdetails") addressdetails: Int = 1,
        @Query("extratags") extratags: Int = 1
    ): List<NominatimResult>
    
    @GET("search")
    suspend fun searchByAmenity(
        @Query("amenity") amenity: String,
        @Query("city") city: String = "Naga City",
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 50,
        @Query("bounded") bounded: Int = 1,
        @Query("viewbox") viewbox: String = "123.1,13.5,123.3,13.7",
        @Query("addressdetails") addressdetails: Int = 1,
        @Query("extratags") extratags: Int = 1
    ): List<NominatimResult>
}

