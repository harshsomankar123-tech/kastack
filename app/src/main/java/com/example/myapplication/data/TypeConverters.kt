package com.example.myapplication.data

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RoomConverters {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return try {
            Json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromMessageMeta(value: MessageMeta): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toMessageMeta(value: String): MessageMeta {
        return try {
            Json.decodeFromString(value)
        } catch (e: Exception) {
            MessageMeta()
        }
    }
}
