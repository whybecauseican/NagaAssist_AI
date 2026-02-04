package com.example.nagaassist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nagaassist.domain.model.Requirement
import com.example.nagaassist.domain.usecase.ChecklistGeneratorUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistPreviewScreen(
    programName: String,
    requirements: List<Requirement>,
    checklistGeneratorUseCase: ChecklistGeneratorUseCase,
    onShare: (String) -> Unit = {}
) {
    val checklistText = remember(programName, requirements) {
        checklistGeneratorUseCase.generatePrintableChecklist(programName, requirements)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Checklist Preview") })
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onShare(checklistText) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Share")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = checklistText,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

