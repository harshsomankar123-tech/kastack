package com.example.myapplication.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class OnboardingStore(private val context: Context) {

    private val userProfileKey = stringPreferencesKey("user_profile")

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[userProfileKey]
            if (jsonString != null) {
                try {
                    Json.decodeFromString<UserProfile>(jsonString)
                } catch (e: Exception) {
                    UserProfile()
                }
            } else {
                UserProfile()
            }
        }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.dataStore.edit { preferences ->
            val jsonString = Json.encodeToString(UserProfile.serializer(), profile)
            preferences[userProfileKey] = jsonString
        }
    }

    suspend fun clear() {
        context.dataStore.edit { preferences ->
            preferences.remove(userProfileKey)
        }
    }
}
