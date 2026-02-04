package com.example.nagaassist.domain.usecase

class EmergencyPreAlertUseCase {
    
    fun getPreAlertChecklist(serviceType: String): List<String> {
        return when {
            serviceType.contains("prenatal") || serviceType.contains("buntis") -> listOf(
                "Valid ID",
                "Barangay Certificate",
                "Previous medical records (if any)",
                "PhilHealth ID (if available)",
                "Contact number ng emergency contact"
            )
            serviceType.contains("vaccination") || serviceType.contains("bakuna") -> listOf(
                "Valid ID",
                "Vaccination card (if returning)",
                "Barangay Certificate",
                "Medical clearance (if required)"
            )
            serviceType.contains("senior") -> listOf(
                "Senior Citizen ID",
                "Valid ID",
                "Barangay Certificate",
                "Medical records (if any)"
            )
            else -> listOf(
                "Valid ID",
                "Barangay Certificate",
                "Medical records (if any)",
                "Contact information"
            )
        }
    }
    
    fun getTravelPreparation(serviceType: String): List<String> {
        return listOf(
            "Dalhin ang lahat ng required documents",
            "Magdala ng tubig at snacks",
            "Magdala ng umbrella o payong",
            "Magdala ng face mask",
            "Ipaalam sa pamilya kung saan ka pupunta",
            "Magdala ng emergency contact number"
        )
    }
}

