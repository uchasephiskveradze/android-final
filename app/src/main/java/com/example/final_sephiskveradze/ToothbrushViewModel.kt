package com.example.final_sephiskveradze

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.final_sephiskveradze.data.AppDatabase
import com.example.final_sephiskveradze.data.BrushingSession
import com.example.final_sephiskveradze.data.SettingsRepository
import com.example.final_sephiskveradze.data.UserSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ZoneState { PENDING, ACTIVE, COMPLETED }

data class BrushingState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isComplete: Boolean = false,
    val totalSeconds: Int = 180,
    val zoneSeconds: Int = 30,
    val totalTimeRemaining: Int = 180,
    val currentZoneIndex: Int = 0,
    val currentZoneTimeRemaining: Int = 30,
    val zoneStates: List<ZoneState> = List(ZONE_COUNT) { ZoneState.PENDING },
    val elapsedSeconds: Int = 0,
    val zoneNames: List<String> = listOf(
        "Upper Right", "Upper Left", "Lower Left",
        "Lower Right", "Front Teeth", "Tongue"
    ),
    val currentAnnouncement: String = "",
    val recentlyCompletedZone: Int? = null
) {
    companion object {
        const val ZONE_COUNT = 6

        fun idle(settings: UserSettings) = BrushingState(
            totalSeconds = settings.totalSeconds,
            zoneSeconds = settings.zoneSeconds,
            totalTimeRemaining = settings.totalSeconds,
            currentZoneTimeRemaining = settings.zoneSeconds
        )
    }
}

class ToothbrushViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(BrushingState.idle(UserSettings()))
    val state: StateFlow<BrushingState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var flashJob: Job? = null
    private var sessionId: Long = 0
    private var timerSegmentStartMs = 0L
    private var elapsedBaseSeconds = 0
    private var lastProcessedSecond = 0

    private val dao = AppDatabase.getInstance(application).brushingDao()
    private val settingsRepository = SettingsRepository.getInstance(application)

    val voiceGuidance = VoiceGuidance.getInstance(application)

    private var userSettings = UserSettings()

    init {
        voiceGuidance.init()
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                userSettings = settings
                voiceGuidance.applySettings(settings.useFemaleVoice, settings.speechRate)
                if (!_state.value.isRunning && !_state.value.isPaused && !_state.value.isComplete) {
                    _state.value = BrushingState.idle(settings)
                }
            }
        }
    }

    fun start() {
        if (_state.value.isRunning) return
        if (_state.value.isComplete) reset()

        val total = userSettings.totalSeconds
        val zoneSec = userSettings.zoneSeconds
        elapsedBaseSeconds = 0
        lastProcessedSecond = 0
        timerSegmentStartMs = SystemClock.elapsedRealtime()

        speakForZone(0)

        _state.value = BrushingState.idle(userSettings).copy(
            isRunning = true,
            isPaused = false,
            zoneStates = List(BrushingState.ZONE_COUNT) { if (it == 0) ZoneState.ACTIVE else ZoneState.PENDING }
        )

        startTimer()
        viewModelScope.launch {
            sessionId = dao.insert(
                BrushingSession(
                    startTime = System.currentTimeMillis(),
                    durationSeconds = total,
                    completed = false
                )
            )
        }
    }

    fun pause() {
        if (!_state.value.isRunning) return
        timerJob?.cancel()
        elapsedBaseSeconds = currentElapsedSeconds()
        lastProcessedSecond = elapsedBaseSeconds
        syncDisplayState(elapsedBaseSeconds)
        _state.value = _state.value.copy(isPaused = true, isRunning = false)
        voiceGuidance.stop()
    }

    fun resume() {
        if (!_state.value.isPaused) return
        timerSegmentStartMs = SystemClock.elapsedRealtime()
        _state.value = _state.value.copy(isRunning = true, isPaused = false)
        startTimer()
    }

    fun reset() {
        timerJob?.cancel()
        flashJob?.cancel()
        voiceGuidance.stop()
        val elapsed = _state.value.elapsedSeconds
        val id = sessionId
        if (id > 0) {
            viewModelScope.launch {
                if (elapsed == 0) dao.deleteById(id)
                else dao.updateSession(id, completed = false, duration = elapsed)
            }
        }
        sessionId = 0
        elapsedBaseSeconds = 0
        lastProcessedSecond = 0
        _state.value = BrushingState.idle(userSettings)
    }

    private fun currentElapsedSeconds(): Int {
        if (!_state.value.isRunning) return _state.value.elapsedSeconds
        return elapsedBaseSeconds +
            ((SystemClock.elapsedRealtime() - timerSegmentStartMs) / 1000).toInt()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_state.value.isRunning) {
                val elapsed = currentElapsedSeconds()
                if (elapsed >= _state.value.totalSeconds) {
                    processNewSeconds(_state.value.totalSeconds)
                    syncDisplayState(_state.value.totalSeconds)
                    finish()
                    break
                }
                processNewSeconds(elapsed)
                syncDisplayState(elapsed)
                delay(250L)
            }
        }
    }

    private fun processNewSeconds(elapsed: Int) {
        if (elapsed <= lastProcessedSecond) return
        for (second in (lastProcessedSecond + 1)..elapsed) {
            onSecondElapsed(second)
        }
        lastProcessedSecond = elapsed
    }

    private fun onSecondElapsed(second: Int) {
        val total = _state.value.totalSeconds
        val zoneSec = _state.value.zoneSeconds

        if (second > 0 && second % zoneSec == 0 && second < total) {
            val newZone = second / zoneSec
            zoneAnnouncement(newZone)?.let { speakIfEnabled(it) }
            if (userSettings.hapticFeedbackEnabled) {
                HapticHelper.vibrateZoneChange(getApplication())
            }
            triggerZoneCompleteFlash(newZone - 1)
        }

        when (second) {
            total / 2 -> speakIfEnabled("Halfway there!")
            total - 30 -> if (total >= 60) speakIfEnabled("30 seconds remaining")
        }
    }

    private fun triggerZoneCompleteFlash(zoneIndex: Int) {
        if (zoneIndex < 0) return
        flashJob?.cancel()
        _state.value = _state.value.copy(recentlyCompletedZone = zoneIndex)
        flashJob = viewModelScope.launch {
            delay(900L)
            _state.value = _state.value.copy(recentlyCompletedZone = null)
        }
    }

    private fun syncDisplayState(elapsed: Int) {
        val total = _state.value.totalSeconds
        val zoneSec = _state.value.zoneSeconds
        val clamped = elapsed.coerceAtMost(total)
        val zoneIndex = if (clamped >= total) {
            BrushingState.ZONE_COUNT - 1
        } else {
            (clamped / zoneSec).coerceIn(0, BrushingState.ZONE_COUNT - 1)
        }
        val zoneElapsed = clamped % zoneSec
        val zoneRemaining = if (clamped >= total) 0 else zoneSec - zoneElapsed

        val zoneStates = List(BrushingState.ZONE_COUNT) { index ->
            when {
                index < zoneIndex -> ZoneState.COMPLETED
                index == zoneIndex && clamped < total -> ZoneState.ACTIVE
                index == zoneIndex && clamped >= total -> ZoneState.COMPLETED
                else -> ZoneState.PENDING
            }
        }

        _state.value = _state.value.copy(
            elapsedSeconds = clamped,
            totalTimeRemaining = (total - clamped).coerceAtLeast(0),
            currentZoneIndex = zoneIndex,
            currentZoneTimeRemaining = zoneRemaining,
            zoneStates = zoneStates
        )
    }

    private fun finish() {
        timerJob?.cancel()
        val total = _state.value.totalSeconds
        val zoneStates = List(BrushingState.ZONE_COUNT) { ZoneState.COMPLETED }
        _state.value = _state.value.copy(
            isRunning = false,
            isComplete = true,
            totalTimeRemaining = 0,
            currentZoneTimeRemaining = 0,
            elapsedSeconds = total,
            zoneStates = zoneStates,
            currentAnnouncement = "Great job! All done!"
        )
        speakIfEnabled("Great job! All done!")
        val id = sessionId
        if (id > 0) {
            viewModelScope.launch {
                dao.updateSession(id, completed = true, duration = total)
            }
        }
    }

    private fun speakIfEnabled(text: String) {
        if (userSettings.voiceGuidanceEnabled) voiceGuidance.speak(text)
    }

    private fun zoneAnnouncement(zoneIndex: Int): String? = when (zoneIndex) {
        1 -> "Now switch to top left"
        2 -> "Now the bottom left"
        3 -> "Now the bottom right"
        4 -> "Now brush your front teeth"
        5 -> "Now brush your tongue"
        else -> null
    }

    private fun speakForZone(zoneIndex: Int) {
        val message = when (zoneIndex) {
            0 -> "Start brushing the top right teeth"
            1 -> "Now switch to top left"
            2 -> "Now the bottom left"
            3 -> "Now the bottom right"
            4 -> "Now brush your front teeth"
            5 -> "Now brush your tongue"
            else -> return
        }
        speakIfEnabled(message)
    }

}
