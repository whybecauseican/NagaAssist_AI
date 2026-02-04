package com.example.nagaassist.domain.model

/**
 * Represents indicative doctor availability for a given facility.
 * This is strictly for decision support (not for booking or diagnosis).
 */
data class DoctorSchedule(
    val facilityId: Long,
    val doctorName: String,
    val specialty: String,
    val dayOfWeek: DayOfWeek,
    val timeBlock: TimeBlock,
    val notes: String? = null
)

/**
 * High‑level view of availability for a facility, grouped by doctor.
 */
data class FacilityDoctorAvailability(
    val facilityId: Long,
    val doctors: List<DoctorSchedule>,
    val isIndicativeOnly: Boolean = true,
    val sourceNote: String? = null
)

enum class DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}

/**
 * Coarse time blocks instead of exact times to keep data simple and indicative.
 */
enum class TimeBlock {
    MORNING,   // e.g. 8:00–12:00
    AFTERNOON, // e.g. 13:00–17:00
    EVENING,   // e.g. 17:00–21:00
    ON_CALL
}


