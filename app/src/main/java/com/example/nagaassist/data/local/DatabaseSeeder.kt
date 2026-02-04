package com.example.nagaassist.data.local

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseSeeder(private val context: Context) {
    
    suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        val database = Room.databaseBuilder(
            context,
            NagaAssistDatabase::class.java,
            "naga_assist_database"
        ).build()
        
        // Check if data already exists
        val programCount = database.healthProgramDao().getProgramCount()
        if (programCount > 0) {
            database.close()
            return@withContext // Data already exists
        }
        
        // Seed Health Programs
        val programs = listOf(
            HealthProgram(
                id = 0,
                name = "Maternal and Child Care Program",
                description = "Comprehensive healthcare services for pregnant women and children including prenatal check-ups, postnatal care, and child immunization.",
                category = "Maternal",
                requirements = "Valid ID, Barangay Certificate, Medical Records"
            ),
            HealthProgram(
                id = 0,
                name = "Vaccination Program",
                description = "Free vaccination services for children and adults including routine immunizations and special vaccination campaigns.",
                category = "Vaccination",
                requirements = "Valid ID, Vaccination Card (if returning)"
            ),
            HealthProgram(
                id = 0,
                name = "Senior Citizen Health Services",
                description = "Dedicated health services for senior citizens including free check-ups, medicines, and health consultations.",
                category = "Senior",
                requirements = "Senior Citizen ID, Valid ID, Barangay Certificate"
            ),
            HealthProgram(
                id = 0,
                name = "Free Medical Consultation",
                description = "Free general medical consultations for all residents of Naga City.",
                category = "Free Consultation",
                requirements = "Valid ID, Barangay Certificate"
            ),
            HealthProgram(
                id = 0,
                name = "Family Planning Services",
                description = "Family planning counseling and services including contraceptive methods and reproductive health education.",
                category = "Family Planning",
                requirements = "Valid ID, Barangay Certificate"
            )
        )
        
        programs.forEach { program ->
            val programId = database.healthProgramDao().insertProgram(program)
            
            // Add requirements for each program
            when (program.category) {
                "Maternal" -> {
                    database.requirementDao().insertRequirements(listOf(
                        Requirement(0, programId, "Valid ID", "Any government-issued ID", true),
                        Requirement(0, programId, "Barangay Certificate", "Certificate from your barangay", true),
                        Requirement(0, programId, "Medical Records", "Previous medical records if available", false),
                        Requirement(0, programId, "PhilHealth ID", "PhilHealth membership ID if available", false)
                    ))
                }
                "Vaccination" -> {
                    database.requirementDao().insertRequirements(listOf(
                        Requirement(0, programId, "Valid ID", "Any government-issued ID", true),
                        Requirement(0, programId, "Vaccination Card", "Previous vaccination card if returning", false),
                        Requirement(0, programId, "Barangay Certificate", "Certificate from your barangay", true)
                    ))
                }
                "Senior" -> {
                    database.requirementDao().insertRequirements(listOf(
                        Requirement(0, programId, "Senior Citizen ID", "Senior Citizen identification card", true),
                        Requirement(0, programId, "Valid ID", "Any government-issued ID", true),
                        Requirement(0, programId, "Barangay Certificate", "Certificate from your barangay", true)
                    ))
                }
                else -> {
                    database.requirementDao().insertRequirements(listOf(
                        Requirement(0, programId, "Valid ID", "Any government-issued ID", true),
                        Requirement(0, programId, "Barangay Certificate", "Certificate from your barangay", true)
                    ))
                }
            }
        }
        
        // Seed Health Facilities - Real Naga City Data
        val facilities = listOf(
            // City Health Offices
            HealthFacility(
                id = 0,
                name = "Naga City Health Office I",
                type = "City Health Office",
                address = "J. Miranda Avenue, Concepcion Pequeña, Naga City, 4400",
                operatingHours = "Monday-Friday: 8:00 AM - 5:00 PM",
                contactInfo = "(054) 881-9386 / 881-9306 / 0917-8590285",
                barangay = "Concepcion Pequeña"
            ),
            HealthFacility(
                id = 0,
                name = "Naga City Health Office II",
                type = "City Health Office",
                address = "Zone 7 Urban, Sta. Cruz, Naga City, 4400",
                operatingHours = "Monday-Friday: 8:00 AM - 5:00 PM",
                contactInfo = "0917-7019705 / 0938-3394346",
                barangay = "Sta. Cruz"
            ),
            // Hospitals
            HealthFacility(
                id = 0,
                name = "NICC Doctors Hospital",
                type = "Hospital",
                address = "Roxas Avenue, Naga City, 4400 Camarines Sur",
                operatingHours = "24/7",
                contactInfo = "Emergency: 0998-976-2712 | (054) 475-00-00 / 472-60-94 / 472-60-40 / 472-72-52",
                barangay = "Central"
            ),
            HealthFacility(
                id = 0,
                name = "Bicol AccessHealth Centrum Hospital",
                type = "Hospital",
                address = "Central Business District II, Barangay Triangulo, Naga City, 4400",
                operatingHours = "24/7",
                contactInfo = "Emergency: (+63)968-852-5794 / (+63)917-880-1198",
                barangay = "Triangulo"
            ),
            HealthFacility(
                id = 0,
                name = "Naga City Hospital",
                type = "Hospital",
                address = "Peñafrancia Avenue, Zone 1, Peñafrancia, Naga City, 4400",
                operatingHours = "24/7",
                contactInfo = "(054) 881-95-80 / 881-95-48",
                barangay = "Peñafrancia"
            ),
            HealthFacility(
                id = 0,
                name = "Our Lady of Lourdes Infirmary",
                type = "Hospital",
                address = "Zone 2, Km 12, Carolina, Naga City, 4400",
                operatingHours = "24/7",
                contactInfo = "0995-5489155",
                barangay = "Carolina"
            ),
            // Major Barangay Health Centers (based on 27 barangays of Naga City)
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Concepcion Pequeña",
                type = "Barangay Health Center",
                address = "Concepcion Pequeña Barangay Hall, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office I: (054) 881-9386",
                barangay = "Concepcion Pequeña"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Sta. Cruz",
                type = "Barangay Health Center",
                address = "Sta. Cruz Barangay Hall, Zone 7 Urban, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office II: 0917-7019705",
                barangay = "Sta. Cruz"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Sabang",
                type = "Barangay Health Center",
                address = "Zamora Street, Barangay Sabang, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Sabang"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Triangulo",
                type = "Barangay Health Center",
                address = "Triangulo Barangay Hall, Central Business District II, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Triangulo"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Peñafrancia",
                type = "Barangay Health Center",
                address = "Peñafrancia Barangay Hall, Zone 1, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Peñafrancia"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Carolina",
                type = "Barangay Health Center",
                address = "Carolina Barangay Hall, Zone 2, Km 12, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Carolina"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Balatas",
                type = "Barangay Health Center",
                address = "Balatas Barangay Hall, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Balatas"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Pacol",
                type = "Barangay Health Center",
                address = "Pacol Barangay Hall, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Pacol"
            ),
            HealthFacility(
                id = 0,
                name = "Barangay Health Center - Del Rosario",
                type = "Barangay Health Center",
                address = "Del Rosario Barangay Hall, Naga City",
                operatingHours = "Monday-Friday: 8:00 AM - 4:00 PM",
                contactInfo = "Contact Naga City Health Office: (054) 881-9386",
                barangay = "Del Rosario"
            )
        )
        
        database.healthFacilityDao().insertFacilities(facilities)
        
        // Seed FAQs
        val faqs = listOf(
            FAQ(
                id = 0,
                question = "Saan ako pwedeng magpa-prenatal check-up?",
                answer = "Maaari kang pumunta sa Naga City Health Office o sa pinakamalapit na Barangay Health Center. Operating hours: Monday-Friday, 8:00 AM - 5:00 PM.",
                category = "Services",
                language = "filipino"
            ),
            FAQ(
                id = 0,
                question = "Libre ba ang vaccination?",
                answer = "Oo, libre ang vaccination services sa lahat ng Barangay Health Centers at City Health Office. Magdala lang ng Valid ID at Barangay Certificate.",
                category = "Services",
                language = "filipino"
            ),
            FAQ(
                id = 0,
                question = "Ano ang requirements para sa senior citizen health services?",
                answer = "Kailangan mo ng Senior Citizen ID, Valid ID, at Barangay Certificate. Pumunta sa City Health Office o sa Barangay Health Center.",
                category = "Requirements",
                language = "filipino"
            ),
            FAQ(
                id = 0,
                question = "Ano ang operating hours ng health centers?",
                answer = "Barangay Health Centers: Monday-Friday, 8:00 AM - 4:00 PM. Naga City Health Office I & II: Monday-Friday, 8:00 AM - 5:00 PM. Hospitals: 24/7.",
                category = "General",
                language = "filipino"
            ),
            FAQ(
                id = 0,
                question = "Saan matatagpuan ang Naga City Health Office?",
                answer = "May dalawang City Health Office: Health Office I sa J. Miranda Avenue, Concepcion Pequeña (881-9386) at Health Office II sa Zone 7 Urban, Sta. Cruz (0917-7019705).",
                category = "General",
                language = "filipino"
            ),
            FAQ(
                id = 0,
                question = "Ano ang emergency hotline para sa medical emergencies?",
                answer = "Tumawag sa 911 para sa emergency. Para sa hospitals: NICC Doctors Hospital Emergency - 0998-976-2712, Bicol AccessHealth - 968-852-5794, Naga City Hospital - 881-95-80.",
                category = "Emergency",
                language = "filipino"
            ),
            FAQ(
                id = 0,
                question = "Where can I get a prenatal check-up?",
                answer = "You can go to Naga City Health Office or the nearest Barangay Health Center. Operating hours: Monday-Friday, 8:00 AM - 5:00 PM.",
                category = "Services",
                language = "english"
            ),
            FAQ(
                id = 0,
                question = "Is vaccination free?",
                answer = "Yes, vaccination services are free at all Barangay Health Centers and City Health Office. Just bring a Valid ID and Barangay Certificate.",
                category = "Services",
                language = "english"
            ),
            FAQ(
                id = 0,
                question = "Where is the Naga City Health Office located?",
                answer = "There are two City Health Offices: Health Office I at J. Miranda Avenue, Concepcion Pequeña (881-9386) and Health Office II at Zone 7 Urban, Sta. Cruz (0917-7019705).",
                category = "General",
                language = "english"
            ),
            FAQ(
                id = 0,
                question = "What is the emergency hotline for medical emergencies?",
                answer = "Call 911 for emergencies. For hospitals: NICC Doctors Hospital Emergency - 0998-976-2712, Bicol AccessHealth - 968-852-5794, Naga City Hospital - 881-95-80.",
                category = "Emergency",
                language = "english"
            )
        )
        
        database.faqDao().insertFAQs(faqs)
        
        // Seed Emergency Contacts - Real Naga City Data
        val emergencyContacts = listOf(
            EmergencyContact(
                id = 0,
                name = "Emergency Hotline",
                type = "Emergency Response",
                phone = "911",
                description = "National emergency hotline for medical emergencies"
            ),
            EmergencyContact(
                id = 0,
                name = "Naga City Health Office I",
                type = "City Health Office",
                phone = "(054) 881-9386 / 881-9306 / 0917-8590285",
                description = "Main health office for general inquiries and health services. Located at J. Miranda Avenue, Concepcion Pequeña"
            ),
            EmergencyContact(
                id = 0,
                name = "Naga City Health Office II",
                type = "City Health Office",
                phone = "0917-7019705 / 0938-3394346",
                description = "Secondary health office. Located at Zone 7 Urban, Sta. Cruz"
            ),
            EmergencyContact(
                id = 0,
                name = "NICC Doctors Hospital Emergency",
                type = "Hospital",
                phone = "0998-976-2712",
                description = "Emergency room hotline. Main: (054) 475-00-00. Located at Roxas Avenue"
            ),
            EmergencyContact(
                id = 0,
                name = "Bicol AccessHealth Centrum Hospital Emergency",
                type = "Hospital",
                phone = "(+63)968-852-5794 / (+63)917-880-1198",
                description = "Emergency services. Located at Central Business District II, Barangay Triangulo"
            ),
            EmergencyContact(
                id = 0,
                name = "Naga City Hospital",
                type = "Hospital",
                phone = "(054) 881-95-80 / 881-95-48",
                description = "City hospital. Located at Peñafrancia Avenue, Zone 1, Peñafrancia"
            ),
            EmergencyContact(
                id = 0,
                name = "Naga City Police Office",
                type = "Emergency Response",
                phone = "166",
                description = "Police emergency hotline"
            ),
            EmergencyContact(
                id = 0,
                name = "Bureau of Fire Protection (BFP)",
                type = "Emergency Response",
                phone = "160",
                description = "Fire emergency hotline"
            ),
            EmergencyContact(
                id = 0,
                name = "Naga City Disaster Risk Reduction and Management Office",
                type = "Emergency Response",
                phone = "472-3000 / 811-3000 / 478-3000",
                description = "Disaster and emergency management"
            )
        )
        
        database.emergencyContactDao().insertContacts(emergencyContacts)
        
        database.close()
    }
}

