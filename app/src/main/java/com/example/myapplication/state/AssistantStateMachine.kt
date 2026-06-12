package com.example.myapplication.state

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AssistantStateMachine(
    private val scope: CoroutineScope,
    private val onResponseSaved: suspend (text: String, response: String) -> Unit = { _, _ -> }
) {
    private val _uiState = MutableStateFlow<AssistantState>(AssistantState.Idle)
    val uiState: StateFlow<AssistantState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    fun sendMessage(text: String) {
        // Cancel any existing message pipeline job instantly
        activeJob?.cancel()
        
        activeJob = scope.launch {
            try {
                runPipeline(text)
            } catch (e: CancellationException) {
                // Clean up if cancelled mid-flow, but only if we are still the active job
                if (activeJob == coroutineContext[Job] && _uiState.value !is AssistantState.Idle) {
                    _uiState.value = AssistantState.Idle
                }
                throw e
            }
        }
    }

    private suspend fun runPipeline(text: String) {
        // 1. Typing
        _uiState.value = AssistantState.Typing(text)
        delay(300)

        // 2. Validating
        _uiState.value = AssistantState.Validating(text)
        delay(400)
        
        if (text.trim().isEmpty()) {
            _uiState.value = AssistantState.Error(text, "Message cannot be empty")
            return
        }

        // 3. Processing (with 8 seconds timeout)
        _uiState.value = AssistantState.Processing(text)
        
        val response = try {
            withTimeout(8000) {
                simulateProcessing(text)
            }
        } catch (e: TimeoutCancellationException) {
            _uiState.value = AssistantState.Error(text, "Processing timed out (8s limit exceeded)")
            return
        }

        // 4. Responding (typewriter response reveal)
        val fullResponse = response
        var currentResponse = ""
        
        // Emulate streaming/typewriter output
        for (char in fullResponse) {
            currentResponse += char
            _uiState.value = AssistantState.Responding(text, currentResponse)
            delay(30) // Character typing speed
        }

        // Save to database/offline cache
        onResponseSaved(text, fullResponse)

        // 5. Idle
        delay(500)
        _uiState.value = AssistantState.Idle
    }

    private suspend fun simulateProcessing(text: String): String {
        // Check for specific test conditions
        if (text.contains("trigger_timeout", ignoreCase = true)) {
            delay(10000) // Trigger 10s delay to exceed 8s timeout
        } else {
            delay(2000) // Default mock network / AI thinking delay
        }
        
        return when {
            text.contains("hello", ignoreCase = true) -> "Hello! I am your local assistant. How can I help you today?"
            text.contains("help", ignoreCase = true) -> "Sure! I can help you manage your settings, take notes, or answer queries offline."
            text.contains("name", ignoreCase = true) -> "I'm KaStack AI, running completely on your device."
            else -> "I processed your prompt: \"$text\". I am here in offline mode!"
        }
    }

    fun retry(text: String) {
        sendMessage(text)
    }

    fun cancelActiveJob() {
        activeJob?.cancel()
        _uiState.value = AssistantState.Idle
    }
}
