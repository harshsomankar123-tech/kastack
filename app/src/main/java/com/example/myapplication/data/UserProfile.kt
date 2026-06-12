package com.example.myapplication.data

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val name: String = "",
    val age: Int = 0,
    val phone: String = "",
    val traits: List<String> = emptyList(),
    val isOnboarded: Boolean = false,
    val lastSyncedAt: Long = 0L
)
