package com.example.nagaassist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nagaassist.domain.model.ChatConversation
import com.example.nagaassist.domain.model.ChatMessage
import com.example.nagaassist.domain.usecase.AnalyticsUseCase
import com.example.nagaassist.domain.usecase.ChatUseCase
import com.example.nagaassist.domain.usecase.LanguageUseCase
import com.example.nagaassist.domain.usecase.PrivacyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val followUpQuestions: List<String> = emptyList(),
    val currentConversation: ChatConversation? = null,
    val conversations: List<ChatConversation> = emptyList()
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatUseCase: ChatUseCase,
    private val privacyUseCase: PrivacyUseCase,
    private val analyticsUseCase: AnalyticsUseCase,
    private val languageUseCase: LanguageUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()
    
    private var hasShownGreeting = false
    
    init {
        viewModelScope.launch {
            initializeConversationAndGreeting()
            observeConversations()
        }
    }

    private fun observeConversations() {
        viewModelScope.launch {
            chatUseCase.getAllConversations().collect { list ->
                _uiState.value = _uiState.value.copy(conversations = list)
            }
        }
    }

    private suspend fun initializeConversationAndGreeting() {
        val language = languageUseCase.getCurrentLanguage().first()

        // Get or create the active conversation and its messages
        val (conversation, history) = chatUseCase.getOrCreateActiveConversation(language)

        // If there is already history, we keep it as messages and don't re-show greeting
        if (history.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                messages = history,
                currentConversation = conversation
            )
            hasShownGreeting = true
            return
        }

        // No history yet, show greeting and seed follow-up questions
        showGreeting(language, conversation)
    }

    private suspend fun showGreeting(language: String, conversation: ChatConversation) {
        if (!hasShownGreeting) {
            hasShownGreeting = true
            val greetingMessage = ChatMessage(
                content = getGreetingMessage(language),
                isUser = false
            )
            val followUpQuestions = if (language == "filipino") {
                listOf(
                    "Saan po ako pwede magpa-prenatal check-up?",
                    "Ano ang available na health programs?",
                    "Saan ang pinakamalapit na health center?",
                    "Ano ang requirements para sa vaccination?"
                )
            } else {
                listOf(
                    "Where can I get a prenatal check-up?",
                    "What health programs are available?",
                    "Where is the nearest health center?",
                    "What are the requirements for vaccination?"
                )
            }
            
            _uiState.value = _uiState.value.copy(
                messages = listOf(greetingMessage),
                followUpQuestions = followUpQuestions,
                currentConversation = conversation
            )
        }
    }
    
    private fun getGreetingMessage(language: String): String {
        return if (language == "filipino") {
            """Kumusta! Ako si NagaAssist, ang inyong health services assistant. 🏥

Paano ko kayo matutulungan ngayon?

Maaari ko kayong gabayan tungkol sa:
• Health programs at services
• Health facilities at locations
• Requirements para sa iba't ibang services
• Operating hours at contact information

Tandaan: Hindi ako nagdi-diagnose ng sakit. Gabayan ko lang kayo kung saan at paano makakuha ng health services.

Ano ang inyong kailangan?"""
        } else {
            """Hello! I'm NagaAssist, your health services assistant. 🏥

How can I help you today?

I can guide you about:
• Health programs and services
• Health facilities and locations
• Requirements for different services
• Operating hours and contact information

Note: I do not diagnose illnesses. I only guide you on where and how to get health services.

What do you need?"""
        }
    }
    
    fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        val currentConversation = _uiState.value.currentConversation ?: return

        val sanitizedMessage = privacyUseCase.sanitizeMessage(message)
        
        // Add user message to UI
        val userMessage = ChatMessage(
            content = sanitizedMessage,
            isUser = true
        )
        
        val currentMessages = _uiState.value.messages
        _uiState.value = _uiState.value.copy(
            messages = currentMessages + userMessage,
            isLoading = true,
            error = null
        )
        
        viewModelScope.launch {
            // Track analytics
            analyticsUseCase.trackChatInquiry(sanitizedMessage)
            
            val result = chatUseCase.sendMessage(
                userMessage = sanitizedMessage,
                conversation = currentConversation,
                conversationHistory = currentMessages
            )
            
            result.fold(
                onSuccess = { aiMessage ->
                    val updatedMessages = _uiState.value.messages + aiMessage
                    val followUpQuestions = chatUseCase.getFollowUpQuestions(aiMessage.content)
                    
                    _uiState.value = _uiState.value.copy(
                        messages = updatedMessages,
                        isLoading = false,
                        followUpQuestions = followUpQuestions
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Error sending message"
                    )
                }
            )
        }
    }
    
    fun selectFollowUpQuestion(question: String) {
        sendMessage(question)
    }
    
    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            chatUseCase.deleteConversation(conversationId)
            // If the deleted conversation is the one currently open, just clear the UI state.
            // Do not auto-create a new conversation; the user can start a new one via "+".
            if (_uiState.value.currentConversation?.id == conversationId) {
                hasShownGreeting = false
                _uiState.value = ChatUiState()
            }
        }
    }

    fun startNewChat() {
        viewModelScope.launch {
            hasShownGreeting = false
            val newConversation = chatUseCase.startNewConversation()
            val language = languageUseCase.getCurrentLanguage().first()
            // Reset UI state and show greeting for the new conversation
            _uiState.value = ChatUiState()
            showGreeting(language, newConversation)
        }
    }

    fun openConversation(conversationId: Long) {
        viewModelScope.launch {
            val result = chatUseCase.getConversationWithMessages(conversationId)
            if (result != null) {
                val (conversation, messages) = result
                hasShownGreeting = true
                _uiState.value = _uiState.value.copy(
                    messages = messages,
                    currentConversation = conversation,
                    followUpQuestions = emptyList(),
                    error = null,
                    isLoading = false
                )
            }
        }
    }
    
    fun clearChat() {
        hasShownGreeting = false
        _uiState.value = ChatUiState()
        viewModelScope.launch {
            initializeConversationAndGreeting()
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

