package com.example.nagaassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import kotlinx.coroutines.launch
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nagaassist.ui.screens.*
import com.example.nagaassist.ui.theme.NagaAssistTheme
import com.example.nagaassist.ui.theme.PrimaryBlue
import com.example.nagaassist.ui.viewmodel.ChatViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NagaAssistTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val chatViewModel: ChatViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "NagaAssist",
                        style = MaterialTheme.typography.titleMedium
                    ) 
                },
                actions = {
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        },
        bottomBar = {
            CustomBottomNavigationBar(
                navController = navController,
                onNewChatClick = {
                    // Navigate to chat screen first, then start new chat
                    navController.navigate("chat") {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = false
                    }
                    // Start new chat after a small delay to ensure navigation completes
                    scope.launch {
                        kotlinx.coroutines.delay(100)
                        chatViewModel.startNewChat()
                    }
                }
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "chat",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("chat") {
                ChatScreen(navController = navController, viewModel = chatViewModel)
            }
            
            composable("program_finder") {
                ProgramFinderScreen(
                    onProgramClick = { programId ->
                        navController.navigate("requirements/$programId")
                    }
                )
            }
            
            composable("facility_locator") {
                FacilityLocatorScreen()
            }
            
            composable("faq") {
                FAQScreen()
            }
            
            composable("emergency") {
                EmergencyScreen()
            }
            
            composable("requirements/{programId}") { backStackEntry ->
                val programId = backStackEntry.arguments?.getString("programId")?.toLongOrNull() ?: 0L
                RequirementsScreen(programId = programId, navController = navController)
            }
            
            composable("profile") {
                ProfileScreen(navController = navController)
            }

            composable("chat_history") {
                ChatHistoryScreen(
                    onConversationSelected = {
                        // After selecting a conversation, go back to chat screen
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    navController: androidx.navigation.NavHostController,
    onNewChatClick: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side - Chat icon
            NavigationBarItem(
                icon = { 
                    Text(
                        "💬",
                        fontSize = 24.sp
                    ) 
                },
                label = { Text("Chat") },
                selected = currentDestination?.hierarchy?.any { it.route == "chat" } == true,
                onClick = {
                    if (currentDestination?.route == "chat_history") {
                        navController.popBackStack("chat", inclusive = false)
                    } else {
                        navController.navigate("chat") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = Color.Transparent
                )
            )
            
            // Left side - Programs icon
            NavigationBarItem(
                icon = { 
                    Text(
                        "🏥",
                        fontSize = 24.sp
                    ) 
                },
                label = { Text("Programs") },
                selected = currentDestination?.hierarchy?.any { it.route == "program_finder" } == true,
                onClick = { 
                    navController.navigate("program_finder") {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = Color.Transparent
                )
            )
            
            // Center - New Chat Button (Large, Hexagonal-like, Blue)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onNewChatClick,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Chat",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            // Right side - Facilities icon
            NavigationBarItem(
                icon = { 
                    Text(
                        "📍",
                        fontSize = 24.sp
                    ) 
                },
                label = { Text("Facilities") },
                selected = currentDestination?.hierarchy?.any { it.route == "facility_locator" } == true,
                onClick = { 
                    navController.navigate("facility_locator") {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = Color.Transparent
                )
            )
            
            // Right side - FAQ icon
            NavigationBarItem(
                icon = { 
                    Text(
                        "❓",
                        fontSize = 24.sp
                    ) 
                },
                label = { Text("FAQ") },
                selected = currentDestination?.hierarchy?.any { it.route == "faq" } == true,
                onClick = { 
                    navController.navigate("faq") {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}