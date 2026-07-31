package com.example.core.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "swapilot_prefs")

class SwaPilotPreferences(private val context: Context) {

    companion object {
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_HARDWARE_BACKEND = stringPreferencesKey("hardware_backend") // "GPU" or "CPU"
        val KEY_VOICE_LANGUAGE = stringPreferencesKey("voice_language") // "en-IN" or "hi-IN"
        val KEY_AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val KEY_MODEL_PROFILE = stringPreferencesKey("model_profile") // "Gemma 3 1B 4-bit"
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val hardwareBackend: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_HARDWARE_BACKEND] ?: "GPU"
    }

    val voiceLanguage: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_VOICE_LANGUAGE] ?: "en-IN"
    }

    val autoSpeakEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_SPEAK] ?: false
    }

    val modelProfile: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_MODEL_PROFILE] ?: "Gemma 3 1B (Instruction-Tuned 4-bit)"
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setHardwareBackend(backend: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_HARDWARE_BACKEND] = backend
        }
    }

    suspend fun setVoiceLanguage(language: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_VOICE_LANGUAGE] = language
        }
    }

    suspend fun setAutoSpeakEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_SPEAK] = enabled
        }
    }

    suspend fun setModelProfile(profile: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MODEL_PROFILE] = profile
        }
    }
}
