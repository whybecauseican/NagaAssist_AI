package com.example.nagaassist.data.local

import com.example.nagaassist.domain.model.DayOfWeek
import com.example.nagaassist.domain.model.DoctorSchedule
import com.example.nagaassist.domain.model.FacilityDoctorAvailability
import com.example.nagaassist.domain.model.TimeBlock

/**
 * Static, indicative doctor schedules for demo purposes.
 *
 * NOTE: These are NOT real-time and may not be accurate. They are meant only
 * to demonstrate the Doctor Availability Viewer UX.
 */
object DummyDoctorSchedules {

    // For simplicity we assume facility IDs assigned by Room follow the order
    // defined in DatabaseSeeder. Adjust IDs here if your actual data differs.
    //
    // Example mapping (approximate):
    //  1 - Naga City Health Office I
    //  2 - Naga City Health Office II
    //  3 - NICC Doctors Hospital
    //  4 - Bicol AccessHealth Centrum Hospital
    //  5 - Naga City Hospital
    //  6 - Our Lady of Lourdes Infirmary

    private val schedules: List<DoctorSchedule> = listOf(
        // NICC Doctors Hospital – Internal Medicine, Pediatrics
        DoctorSchedule(
            facilityId = 3L,
            doctorName = "Dr. Juan Dela Cruz",
            specialty = "Internal Medicine",
            dayOfWeek = DayOfWeek.MONDAY,
            timeBlock = TimeBlock.MORNING,
            notes = "Outpatient clinic"
        ),
        DoctorSchedule(
            facilityId = 3L,
            doctorName = "Dr. Juan Dela Cruz",
            specialty = "Internal Medicine",
            dayOfWeek = DayOfWeek.WEDNESDAY,
            timeBlock = TimeBlock.AFTERNOON,
            notes = "Follow-up patients"
        ),
        DoctorSchedule(
            facilityId = 3L,
            doctorName = "Dr. Maria Santos",
            specialty = "Pediatrics",
            dayOfWeek = DayOfWeek.TUESDAY,
            timeBlock = TimeBlock.MORNING
        ),
        DoctorSchedule(
            facilityId = 3L,
            doctorName = "Dr. Maria Santos",
            specialty = "Pediatrics",
            dayOfWeek = DayOfWeek.THURSDAY,
            timeBlock = TimeBlock.AFTERNOON
        ),

        // Bicol AccessHealth Centrum Hospital – OB-Gyne
        DoctorSchedule(
            facilityId = 4L,
            doctorName = "Dr. Liza Robles",
            specialty = "OB-Gyne",
            dayOfWeek = DayOfWeek.MONDAY,
            timeBlock = TimeBlock.AFTERNOON,
            notes = "Prenatal check-ups"
        ),
        DoctorSchedule(
            facilityId = 4L,
            doctorName = "Dr. Liza Robles",
            specialty = "OB-Gyne",
            dayOfWeek = DayOfWeek.FRIDAY,
            timeBlock = TimeBlock.MORNING
        ),

        // Naga City Hospital – General Medicine, Pediatrics
        DoctorSchedule(
            facilityId = 5L,
            doctorName = "Dr. Carlo Reyes",
            specialty = "General Medicine",
            dayOfWeek = DayOfWeek.MONDAY,
            timeBlock = TimeBlock.MORNING
        ),
        DoctorSchedule(
            facilityId = 5L,
            doctorName = "Dr. Carlo Reyes",
            specialty = "General Medicine",
            dayOfWeek = DayOfWeek.WEDNESDAY,
            timeBlock = TimeBlock.AFTERNOON
        ),
        DoctorSchedule(
            facilityId = 5L,
            doctorName = "Dr. Anna Lopez",
            specialty = "Pediatrics",
            dayOfWeek = DayOfWeek.TUESDAY,
            timeBlock = TimeBlock.MORNING
        ),

        // Sample Barangay Health Center – Concepcion Pequeña
        DoctorSchedule(
            facilityId = 7L,
            doctorName = "Dr. Ramon Villanueva",
            specialty = "Family Medicine",
            dayOfWeek = DayOfWeek.MONDAY,
            timeBlock = TimeBlock.MORNING,
            notes = "Consultation for common illnesses"
        ),
        DoctorSchedule(
            facilityId = 7L,
            doctorName = "Dr. Ramon Villanueva",
            specialty = "Family Medicine",
            dayOfWeek = DayOfWeek.THURSDAY,
            timeBlock = TimeBlock.MORNING
        )
    )

    fun getAvailabilityForFacility(facilityId: Long): FacilityDoctorAvailability? {
        val facilitySchedules = schedules.filter { it.facilityId == facilityId }
        if (facilitySchedules.isEmpty()) return null

        return FacilityDoctorAvailability(
            facilityId = facilityId,
            doctors = facilitySchedules,
            isIndicativeOnly = true,
            sourceNote = "Indicative schedules only. Please call the facility to confirm."
        )
    }
}


