package com.example.nagaassist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nagaassist.ui.navigation.Screen
import com.example.nagaassist.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController? = null,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var nameText by remember { mutableStateOf(uiState.userName) }
    var locationText by remember { mutableStateOf(uiState.userLocation) }
    
    // Update text fields when state changes
    LaunchedEffect(uiState.userName) {
        nameText = uiState.userName
    }
    LaunchedEffect(uiState.userLocation) {
        locationText = uiState.userLocation
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile Settings") },
                navigationIcon = {
                    if (navController != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Personal Information",
                style = MaterialTheme.typography.titleLarge
            )
            
            Text(
                text = "Help us personalize your experience by providing your name and location. This information helps the chatbot provide better, location-specific guidance for Naga City health services.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            OutlinedTextField(
                value = nameText,
                onValueChange = {
                    nameText = it
                    viewModel.updateUserName(it)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your Name") },
                placeholder = { Text("Enter your name") },
                singleLine = true
            )
            
            OutlinedTextField(
                value = locationText,
                onValueChange = {
                    locationText = it
                    viewModel.updateUserLocation(it)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your Location") },
                placeholder = { Text("e.g., Barangay, Naga City") },
                singleLine = true,
                supportingText = {
                    Text("Enter your barangay or area in Naga City")
                }
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (uiState.isSaved) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "Profile saved successfully!",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            uiState.error?.let { error ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            Button(
                onClick = {
                    viewModel.saveProfile()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && (nameText.isNotBlank() || locationText.isNotBlank())
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Profile")
                }
            }
        }
    }
    
    // Navigate to Chat screen after saving profile
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved && navController != null) {
            // Show success message for a brief moment, then navigate
            kotlinx.coroutines.delay(1500)
            navController.navigate(Screen.Chat.route) {
                // Clear the back stack so user can't go back to profile screen
                popUpTo(Screen.Chat.route) { inclusive = true }
            }
        }
    }
}

