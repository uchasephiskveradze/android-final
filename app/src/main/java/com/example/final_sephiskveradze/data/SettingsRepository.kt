package com.example.final_sephiskveradze.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "brush_coach_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val VOICE_GUIDANCE = booleanPreferencesKey("voice_guidance_enabled")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
        val DURATION_MINUTES = intPreferencesKey("duration_minutes")
        val USE_FEMALE_VOICE = booleanPreferencesKey("use_female_voice")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            voiceGuidanceEnabled = prefs[Keys.VOICE_GUIDANCE] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            durationMinutes = prefs[Keys.DURATION_MINUTES] ?: 3,
            useFemaleVoice = prefs[Keys.USE_FEMALE_VOICE] ?: true,
            speechRate = normalizeSpeechRate(prefs[Keys.SPEECH_RATE]),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun setVoiceGuidanceEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VOICE_GUIDANCE] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setDurationMinutes(minutes: Int) {
        context.settingsDataStore.edit { it[Keys.DURATION_MINUTES] = minutes }
    }

    suspend fun setUseFemaleVoice(useFemale: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_FEMALE_VOICE] = useFemale }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.settingsDataStore.edit { it[Keys.SPEECH_RATE] = rate }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    private fun normalizeSpeechRate(raw: Float?): Float = when {
        raw == null -> 1.0f
        raw < 0.95f -> 0.85f
        raw > 1.05f -> 1.15f
        else -> 1.0f
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
