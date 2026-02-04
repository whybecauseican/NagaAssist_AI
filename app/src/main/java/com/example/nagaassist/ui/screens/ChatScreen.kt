package com.example.nagaassist.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.nagaassist.ui.components.MessageBubble
import com.example.nagaassist.ui.components.QuickQuestionChips
import com.example.nagaassist.ui.navigation.Screen
import com.example.nagaassist.ui.theme.PrimaryBlue
import com.example.nagaassist.ui.viewmodel.ChatViewModel
import com.example.nagaassist.util.SpeechRecognitionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavHostController,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var messageText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var isRecording by remember { mutableStateOf(false) }

    val speechRecognitionManager = remember {
        SpeechRecognitionManager(
            context = context,
            onResult = { text ->
                messageText = text
                isRecording = false
            },
            onError = { errorMessage ->
                isRecording = false
                scope.launch {
                    snackbarHostState.showSnackbar(errorMessage)
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognitionManager.destroy()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isRecording = true
            speechRecognitionManager.startListening()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Microphone permission is needed to use voice input."
                )
            }
        }
    }

    fun handleMicClick() {
        if (isRecording) {
            speechRecognitionManager.stopListening()
            isRecording = false
        } else {
            val permissionStatus = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            )
            if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
                isRecording = true
                speechRecognitionManager.startListening()
            } else {
                recordAudioPermissionLauncher.launch(
                    Manifest.permission.RECORD_AUDIO
                )
            }
        }
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(uiState.messages.size - 1)
            }
        }
    }

    // Detect if the latest bot message is giving emergency guidance
    // Only show emergency button for very clear emergency situations (911, emergency, ER)
    val latestBotMessage = uiState.messages.lastOrNull { !it.isUser }?.content ?: ""
    val isEmergencyContext = remember(latestBotMessage, uiState.messages.size) {
        // Only show emergency button if there are messages and the latest bot message contains strict emergency keywords
        if (uiState.messages.isEmpty() || latestBotMessage.isEmpty()) {
            false
        } else {
            // Only trigger on very clear emergency keywords, not on general hospital/health facility mentions
            latestBotMessage.contains("911", ignoreCase = true) ||
            (latestBotMessage.contains("emergency", ignoreCase = true) && 
             !latestBotMessage.contains("emergency facility", ignoreCase = true)) ||
            latestBotMessage.contains(" ER ", ignoreCase = true) ||
            latestBotMessage.contains("emergency room", ignoreCase = true)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = if (uiState.messages.isEmpty()) {
                        Arrangement.Center
                    } else {
                        Arrangement.spacedBy(4.dp)
                    }
                ) {
                    items(uiState.messages) { message ->
                        MessageBubble(
                            message = message.content,
                            isUser = message.isUser
                        )
                    }
                    
                    // Show initial greeting suggestions if no messages yet
                    if (uiState.messages.isEmpty() && uiState.followUpQuestions.isNotEmpty()) {
                        item {
                            QuickQuestionChips(
                                questions = uiState.followUpQuestions,
                                onQuestionClick = { question ->
                                    viewModel.selectFollowUpQuestion(question)
                                }
                            )
                        }
                    }

                    // CTA: Open Emergency Pre-Alert Mode when in emergency context
                    if (isEmergencyContext && !uiState.isLoading) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Button(
                                    onClick = {
                                        navController.navigate(
                                            Screen.EmergencyPreAlert.createRoute("general")
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text(
                                        "🚨 Open Emergency Pre-Alert Mode (Demo)",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    
                    if (uiState.followUpQuestions.isNotEmpty() && !uiState.isLoading) {
                        item {
                            QuickQuestionChips(
                                questions = uiState.followUpQuestions,
                                onQuestionClick = { question ->
                                    viewModel.selectFollowUpQuestion(question)
                                }
                            )
                        }
                    }
                }
                
                uiState.error?.let { error ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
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
                
                // Modern input field at the bottom
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Listening indicator
                    if (isRecording) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎤 Listening...",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                        TextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                // Mic trigger inside the text field for a cleaner look
                                IconButton(onClick = { handleMicClick() }) {
                                    Text(
                                        text = "🎤",
                                        fontSize = 18.sp
                                    )
                                }
                            },
                            placeholder = { 
                                Text(
                                    text = if (isRecording) "Listening..." else "Press the mic to talk to NagaAssist",
                                    color = if (isRecording) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                    fontSize = 14.sp
                                ) 
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp
                            )
                        )
                    }

                    FloatingActionButton(
                        onClick = {
                            if (messageText.isNotBlank() && !uiState.isLoading) {
                                viewModel.sendMessage(messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier.size(48.dp),
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    }
                }
            }
        }
    }
}

