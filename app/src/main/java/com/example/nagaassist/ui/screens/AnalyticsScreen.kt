package com.example.nagaassist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nagaassist.domain.usecase.AnalyticsUseCase
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    analyticsUseCase: AnalyticsUseCase
) {
    val mostSearched by remember {
        mutableStateOf(
            kotlinx.coroutines.runBlocking {
                analyticsUseCase.getMostSearchedServices(10)
            }
        )
    }
    
    val peakTimes by remember {
        mutableStateOf(
            kotlinx.coroutines.runBlocking {
                analyticsUseCase.getPeakInquiryTimes()
            }
        )
    }
    
    val inquiryStats by remember {
        mutableStateOf(
            kotlinx.coroutines.runBlocking {
                analyticsUseCase.getInquiryTypeStats()
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Health Service Analytics") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Most Searched Services",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            
            items(mostSearched) { service ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = service.serviceName)
                        Text(
                            text = "${service.count} searches",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            item {
                Text(
                    text = "Peak Inquiry Times",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            items(peakTimes) { hour ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${hour.hourOfDay}:00")
                        Text(
                            text = "${hour.count} inquiries",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            item {
                Text(
                    text = "Inquiry Type Statistics",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            items(inquiryStats) { stat ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = stat.inquiryType)
                        Text(
                            text = "${stat.count} inquiries",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

