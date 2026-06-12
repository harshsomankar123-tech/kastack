package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class MessageMeta(
    val wordCount: Int = 0,
    val charCount: Int = 0,
    val isImportant: Boolean = false
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val phone: String,
    val name: String,
    val age: Int,
    val traits: List<String>,
    val lastSyncedAt: Long = 0L
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user" or "assistant"
    val message: String,
    val timestamp: Long,
    val meta: MessageMeta,
    val lastSyncedAt: Long = 0L
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val triggerTime: Long,
    val isCompleted: Boolean = false,
    val lastSyncedAt: Long = 0L
)
