package com.example.nagaassist.data.repository

import com.example.nagaassist.data.local.DummyDoctorSchedules
import com.example.nagaassist.domain.model.FacilityDoctorAvailability
import com.example.nagaassist.domain.repository.DoctorAvailabilityRepository

/**
 * Dummy implementation backed by static in-app data.
 */
class DummyDoctorAvailabilityRepository : DoctorAvailabilityRepository {
    override suspend fun getAvailabilityForFacility(facilityId: Long): FacilityDoctorAvailability? {
        return DummyDoctorSchedules.getAvailabilityForFacility(facilityId)
    }
}


