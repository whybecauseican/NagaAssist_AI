package com.example.nagaassist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nagaassist.domain.model.Requirement
import com.example.nagaassist.domain.usecase.TravelChecklistUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelChecklistScreen(
    programId: Long,
    travelChecklistUseCase: TravelChecklistUseCase
) {
    val requirements by remember {
        mutableStateOf(
            kotlinx.coroutines.runBlocking {
                travelChecklistUseCase.getRequirementsForProgram(programId).first()
            }
        )
    }
    
    val checklist = remember(requirements) {
        travelChecklistUseCase.getTravelChecklist(requirements)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Emergency Travel Checklist") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(checklist) { item ->
                if (item.startsWith("What to") || item.startsWith("Who to")) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else if (item.startsWith("•") || item.startsWith("✓")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else if (item.isBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

