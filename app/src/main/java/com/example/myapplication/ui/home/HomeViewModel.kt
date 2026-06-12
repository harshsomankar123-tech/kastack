package com.example.myapplication.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.*
import com.example.myapplication.state.AssistantState
import com.example.myapplication.state.AssistantStateMachine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val onboardingStore = OnboardingStore(application)
    
    val audioProvider = AudioAmplitudeProvider(application)
    val syncManager = SyncManager(application, viewModelScope)
    val syncStatus: StateFlow<SyncStatus> = syncManager.syncStatus

    // UI Input States
    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isKeyboardVisible = MutableStateFlow(false)
    val isKeyboardVisible: StateFlow<Boolean> = _isKeyboardVisible.asStateFlow()

    // State Machine
    val stateMachine = AssistantStateMachine(viewModelScope) { prompt, response ->
        saveMessagesToDb(prompt, response)
    }
    val uiState: StateFlow<AssistantState> = stateMachine.uiState

    // Paginated Messages Flow
    private val _visibleMessagesCount = MutableStateFlow(20)
    val chatMessages: StateFlow<List<ChatMessageEntity>> = _visibleMessagesCount
        .flatMapLatest { limit ->
            database.chatMessageDao().getMessagesPaginatedFlow(limit = limit, offset = 0)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Active User Profile Flow
    val userProfile: StateFlow<UserProfile?> = onboardingStore.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    init {
        // Observe State Machine states to toggle listening mode if needed
        viewModelScope.launch {
            uiState.collect { state ->
                if (state !is AssistantState.Idle && _isListening.value) {
                    toggleListening(false)
                }
            }
        }
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun toggleKeyboardInput(visible: Boolean) {
        _isKeyboardVisible.value = visible
        if (visible && _isListening.value) {
            toggleListening(false)
        }
    }

    fun toggleListening(listening: Boolean) {
        _isListening.value = listening
        if (listening) {
            _isKeyboardVisible.value = false
            audioProvider.startListening(viewModelScope)
        } else {
            audioProvider.stopListening()
        }
    }

    fun sendPrompt() {
        val text = _inputText.value.trim()
        if (text.isNotEmpty()) {
            _inputText.value = ""
            _isKeyboardVisible.value = false
            stateMachine.sendMessage(text)
        }
    }

    fun loadMoreMessages() {
        _visibleMessagesCount.value += 20
    }

    private fun saveMessagesToDb(prompt: String, response: String) {
        viewModelScope.launch {
            val userTimestamp = System.currentTimeMillis()
            val userMeta = MessageMeta(
                wordCount = prompt.split("\\s+".toRegex()).size,
                charCount = prompt.length,
                isImportant = false
            )
            val userMessage = ChatMessageEntity(
                sender = "user",
                message = prompt,
                timestamp = userTimestamp,
                meta = userMeta,
                lastSyncedAt = 0L // Unsynced
            )
            database.chatMessageDao().insertMessage(userMessage)

            val assistantTimestamp = userTimestamp + 100 // Slightly after
            val assistantMeta = MessageMeta(
                wordCount = response.split("\\s+".toRegex()).size,
                charCount = response.length,
                isImportant = response.length > 50
            )
            val assistantMessage = ChatMessageEntity(
                sender = "assistant",
                message = response,
                timestamp = assistantTimestamp,
                meta = assistantMeta,
                lastSyncedAt = 0L // Unsynced
            )
            database.chatMessageDao().insertMessage(assistantMessage)

            // Trigger sync worker
            syncManager.startSync()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioProvider.stopListening()
    }
}
