package com.example.nagaassist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nagaassist.ui.screens.*

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Chat.route
    ) {
        composable(Screen.Chat.route) {
            ChatScreen(navController = navController)
        }
        
        composable(Screen.ProgramFinder.route) {
            ProgramFinderScreen(
                onProgramClick = { programId ->
                    navController.navigate(Screen.Requirements.createRoute(programId))
                }
            )
        }
        
        composable(Screen.FacilityLocator.route) {
            FacilityLocatorScreen()
        }
        
        composable(Screen.Requirements.route) { backStackEntry ->
            val programId = backStackEntry.arguments?.getString("programId")?.toLongOrNull() ?: 0L
            RequirementsScreen(programId = programId)
        }
        
        composable(Screen.Emergency.route) {
            EmergencyScreen()
        }
        
        composable(Screen.FAQ.route) {
            FAQScreen()
        }
        
        composable(Screen.EmergencyPreAlert.route) { backStackEntry ->
            val serviceType = backStackEntry.arguments?.getString("serviceType") ?: "general"
            EmergencyPreAlertScreen(serviceType = serviceType, navController = navController)
        }
        
        composable(Screen.EmergencyContact.route) {
            EmergencyContactScreen()
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }

        composable(Screen.ChatHistory.route) {
            ChatHistoryScreen(
                onConversationSelected = {
                    // For now, when a conversation is selected we just go back
                    // ChatViewModel already keeps track of the active conversation
                    navController.popBackStack()
                }
            )
        }
    }
}

