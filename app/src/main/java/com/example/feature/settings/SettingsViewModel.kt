package com.example.feature.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.database.repository.BusinessRepository
import com.example.core.engine.OnDeviceModelEngine
import com.example.core.preferences.SwaPilotPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: BusinessRepository,
    private val modelEngine: OnDeviceModelEngine,
    private val preferences: SwaPilotPreferences
) : ViewModel() {

    val hardwareBackend: StateFlow<String> = preferences.hardwareBackend
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "GPU")

    val voiceLanguage: StateFlow<String> = preferences.voiceLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en-IN")

    val autoSpeak: StateFlow<Boolean> = preferences.autoSpeakEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val modelProfile: StateFlow<String> = preferences.modelProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Gemma 3 1B (4-bit Instruction)")

    fun setHardwareBackend(backend: String) {
        viewModelScope.launch {
            preferences.setHardwareBackend(backend)
        }
    }

    fun setVoiceLanguage(language: String) {
        viewModelScope.launch {
            preferences.setVoiceLanguage(language)
        }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoSpeakEnabled(enabled)
        }
    }

    fun resetWorkspace() {
        viewModelScope.launch {
            repository.resetToSampleData()
        }
    }

    class Factory(
        private val repository: BusinessRepository,
        private val modelEngine: OnDeviceModelEngine,
        private val preferences: SwaPilotPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository, modelEngine, preferences) as T
        }
    }
}
