package com.example.myapplication.state

sealed class AssistantState {
    object Idle : AssistantState()
    
    data class Typing(val text: String) : AssistantState()
    
    data class Validating(val text: String) : AssistantState()
    
    data class Processing(val text: String) : AssistantState()
    
    data class Responding(val text: String, val response: String) : AssistantState()
    
    data class Error(val text: String, val errorMessage: String) : AssistantState()
}
