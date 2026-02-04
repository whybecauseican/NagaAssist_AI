package com.example.nagaassist.domain.usecase

import com.example.nagaassist.domain.model.FacilityDoctorAvailability
import com.example.nagaassist.domain.repository.DoctorAvailabilityRepository

class DoctorAvailabilityUseCase(
    private val doctorAvailabilityRepository: DoctorAvailabilityRepository
) {

    /**
     * Returns indicative doctor availability for the given facility, or null if we
     * don't have any data yet.
     */
    suspend fun getAvailabilityForFacility(facilityId: Long): FacilityDoctorAvailability? {
        return doctorAvailabilityRepository.getAvailabilityForFacility(facilityId)
    }
}


