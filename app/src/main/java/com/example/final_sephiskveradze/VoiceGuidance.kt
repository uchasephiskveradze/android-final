package com.example.final_sephiskveradze

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class VoiceGuidance private constructor(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isInitializing = false
    private val pendingMessages = mutableListOf<String>()
    private val onReadyCallbacks = mutableListOf<() -> Unit>()
    private var useFemaleVoice = true
    private var speechRate = 1.0f

    companion object {
        @Volatile
        private var instance: VoiceGuidance? = null

        fun getInstance(context: Context): VoiceGuidance =
            instance ?: synchronized(this) {
                instance ?: VoiceGuidance(context).also { guidance ->
                    instance = guidance
                    guidance.init()
                }
            }
    }

    fun applySettings(useFemale: Boolean, rate: Float) {
        useFemaleVoice = useFemale
        speechRate = rate
        if (isInitialized) configureEngine()
    }

    fun init(onReady: (() -> Unit)? = null) {
        onReady?.let { onReadyCallbacks.add(it) }
        if (isInitialized) {
            configureEngine()
            dispatchReady()
            return
        }
        if (isInitializing) return
        isInitializing = true

        tts = TextToSpeech(appContext) { status ->
            isInitializing = false
            if (status == TextToSpeech.SUCCESS) {
                tts?.let { engine ->
                    engine.setLanguage(Locale.US)
                    val audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                    engine.setAudioAttributes(audioAttributes)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onDone(utteranceId: String?) {}
                        @Suppress("OVERRIDE_DEPRECATION")
                        override fun onError(utteranceId: String?) {}
                        override fun onStart(utteranceId: String?) {}
                    })
                    isInitialized = true
                    engine.setSpeechRate(speechRate)
                    flushPending()
                    dispatchReady()
                    configureEngine()
                }
            }
        }
    }

    private fun configureEngine() {
        tts?.setSpeechRate(speechRate)
        val voices = tts?.voices ?: return
        val preferred = voices.firstOrNull { voice ->
            if (useFemaleVoice) {
                voice.name.contains("female", ignoreCase = true) ||
                    voice.name.contains("en-us-x-sfg", ignoreCase = true)
            } else {
                voice.name.contains("male", ignoreCase = true) ||
                    voice.name.contains("en-us-x-smd", ignoreCase = true)
            }
        }
        if (preferred != null) tts?.voice = preferred
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (isInitialized) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
        } else {
            pendingMessages.clear()
            pendingMessages.add(text)
            if (!isInitializing) init()
        }
    }

    fun speakAll(vararg texts: String) {
        val messages = texts.filter { it.isNotBlank() }
        if (messages.isEmpty()) return
        if (isInitialized) {
            messages.forEachIndexed { index, text ->
                val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                tts?.speak(text, queueMode, null, text)
            }
        } else {
            pendingMessages.clear()
            pendingMessages.addAll(messages)
            if (!isInitializing) init()
        }
    }

    private fun flushPending() {
        if (pendingMessages.isEmpty()) return
        val messages = pendingMessages.toList()
        pendingMessages.clear()
        speakAll(*messages.toTypedArray())
    }

    private fun dispatchReady() {
        val callbacks = onReadyCallbacks.toList()
        onReadyCallbacks.clear()
        callbacks.forEach { it() }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        isInitializing = false
        pendingMessages.clear()
        onReadyCallbacks.clear()
    }
}
