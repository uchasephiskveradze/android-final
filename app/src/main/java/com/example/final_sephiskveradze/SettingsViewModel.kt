package com.example.final_sephiskveradze

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.final_sephiskveradze.data.SettingsRepository
import com.example.final_sephiskveradze.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository.getInstance(application)

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    fun setVoiceGuidanceEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setVoiceGuidanceEnabled(enabled) }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedbackEnabled(enabled) }
    }

    fun setDurationMinutes(minutes: Int) {
        viewModelScope.launch { repository.setDurationMinutes(minutes) }
    }

    fun setUseFemaleVoice(useFemale: Boolean) {
        viewModelScope.launch { repository.setUseFemaleVoice(useFemale) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { repository.setSpeechRate(rate) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(true) }
    }
}
