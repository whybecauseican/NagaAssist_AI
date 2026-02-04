package com.example.nagaassist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nagaassist.ui.components.RequirementItem
import com.example.nagaassist.ui.viewmodel.RequirementsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequirementsScreen(
    programId: Long,
    navController: NavController? = null,
    viewModel: RequirementsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(programId) {
        viewModel.loadRequirements(programId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Requirements: ${uiState.programName}") },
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
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                item {
                    Text(
                        text = "Please check all required documents:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                
                items(uiState.requirements) { requirement ->
                    RequirementItem(
                        documentName = requirement.documentName,
                        description = requirement.description,
                        isRequired = requirement.isRequired,
                        isChecked = uiState.checkedItems[requirement.id] ?: false,
                        onCheckedChange = { viewModel.toggleRequirement(requirement.id) }
                    )
                }
            }
        }
    }
}

