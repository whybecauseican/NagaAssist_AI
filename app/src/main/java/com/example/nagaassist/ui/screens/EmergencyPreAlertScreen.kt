package com.example.nagaassist.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.nagaassist.ui.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyPreAlertScreen(
    serviceType: String = "general",
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val checklist = remember(serviceType) {
        when {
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

    val travelPrep = listOf(
        "Dalhin ang lahat ng required documents",
        "Magdala ng tubig at snacks",
        "Magdala ng umbrella o payong",
        "Magdala ng face mask",
        "Ipaalam sa pamilya kung saan ka pupunta",
        "Magdala ng emergency contact number"
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Emergency Pre-Alert (Demo)") })
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Safety Notice - Always visible at top
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "⚠️ Important Safety Notice",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Ito ay DEMO lang. HINDI ito tumatawag sa 911 o ospital.\n\n" +
                                "Para sa totoong emergency, tumawag agad sa 911 o pumunta sa pinakamalapit na emergency room.",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Step 0: What to do RIGHT NOW
            item {
                Text(
                    text = "Step 0: What to Do Right Now",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:911")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("📞 Call 911", fontSize = 16.sp)
                    }
                    
                    if (navController != null) {
                        Button(
                            onClick = {
                                navController.navigate(Screen.EmergencyContact.route)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("📋 Contacts", fontSize = 16.sp)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Step 1: Prepare Your Documents",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(checklist) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("✓", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp))
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Step 2: Before You Travel",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(travelPrep) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("✓", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp))
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "What this pre-alert would contain (demo):",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "• Service type: $serviceType\n" +
                                "• Location: Naga City (sample)\n" +
                                "• Time: current date & time\n" +
                                "• Note: No personal data is actually sent in this demo.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Pre-alert sent (demo only). In a real system, this would notify your chosen facility."
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("📤 Send Pre-Alert (Demo)", fontSize = 18.sp)
                    }

                    Text(
                        text = "Reminder: This feature is for demonstration only. For real emergencies, call 911 or go to the nearest ER.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

