package com.example.nagaassist.domain.repository

import com.example.nagaassist.domain.model.FacilityDoctorAvailability

/**
 * Provides indicative doctor availability for facilities.
 * Implemented using dummy/static data for now.
 */
interface DoctorAvailabilityRepository {
    suspend fun getAvailabilityForFacility(facilityId: Long): FacilityDoctorAvailability?
}


