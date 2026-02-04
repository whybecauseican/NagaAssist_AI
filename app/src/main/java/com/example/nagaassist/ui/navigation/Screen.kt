package com.example.nagaassist.ui.navigation

sealed class Screen(val route: String) {
    object Chat : Screen("chat")
    object ChatHistory : Screen("chat_history")
    object ProgramFinder : Screen("program_finder")
    object FacilityLocator : Screen("facility_locator")
    object Requirements : Screen("requirements/{programId}") {
        fun createRoute(programId: Long) = "requirements/$programId"
    }
    object Emergency : Screen("emergency")
    object FAQ : Screen("faq")
    object EmergencyPreAlert : Screen("emergency_pre_alert/{serviceType}") {
        fun createRoute(serviceType: String) = "emergency_pre_alert/$serviceType"
    }
    object EmergencyContact : Screen("emergency_contact")
    object Reminder : Screen("reminder")
    object TravelChecklist : Screen("travel_checklist/{programId}") {
        fun createRoute(programId: Long) = "travel_checklist/$programId"
    }
    object ChecklistPreview : Screen("checklist_preview/{programName}") {
        fun createRoute(programName: String) = "checklist_preview/$programName"
    }
    object Analytics : Screen("analytics")
    object Profile : Screen("profile")
}

