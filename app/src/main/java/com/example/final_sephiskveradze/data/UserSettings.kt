package com.example.final_sephiskveradze.data

data class UserSettings(
    val voiceGuidanceEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val durationMinutes: Int = 3,
    val useFemaleVoice: Boolean = true,
    val speechRate: Float = 1.0f,
    val onboardingCompleted: Boolean = false
) {
    val totalSeconds: Int get() = durationMinutes * 60
    val zoneSeconds: Int get() = totalSeconds / 6
}
