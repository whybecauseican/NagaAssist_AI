package com.example.nagaassist.data.remote

import com.google.gson.annotations.SerializedName

data class NominatimResult(
    @SerializedName("place_id")
    val placeId: Long,
    val lat: String,
    val lon: String,
    @SerializedName("display_name")
    val displayName: String,
    val type: String?,
    val category: String?,
    val importance: Double?,
    val address: NominatimAddress?,
    val extratags: Map<String, String>?
)

data class NominatimAddress(
    val road: String?,
    val suburb: String?,
    val city: String?,
    val municipality: String?,
    val state: String?,
    val postcode: String?,
    val country: String?,
    @SerializedName("house_number")
    val houseNumber: String?,
    @SerializedName("barangay")
    val barangay: String?,
    @SerializedName("village")
    val village: String?
)

