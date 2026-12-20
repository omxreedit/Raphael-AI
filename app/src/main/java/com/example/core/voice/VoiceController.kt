package com.example.core.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

sealed interface VoiceState {
    data object Idle : VoiceState
    data object Listening : VoiceState
    data object Processing : VoiceState
    data object Speaking : VoiceState
    data class Error(val message: String) : VoiceState
}

/**
 * Manages real Android SpeechRecognizer (STT) and TextToSpeech (TTS) lifecycle safely.
 */
class VoiceController(
    private val context: Context,
    private val onTranscript: (String) -> Unit,
) {
    private val _state = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var currentSpeechRate: Float = 1.0f

    init {
        try {
            textToSpeech = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    textToSpeech?.language = Locale.US
                    textToSpeech?.setSpeechRate(currentSpeechRate)
                    textToSpeech?.setPitch(0.95f)
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.value = VoiceState.Speaking
                        }

                        override fun onDone(utteranceId: String?) {
                            if (_state.value is VoiceState.Speaking) {
                                _state.value = VoiceState.Idle
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.value = VoiceState.Idle
                        }
                    })
                    _ttsReady.value = true
                }
            }
        } catch (_: Exception) {
            _ttsReady.value = false
        }
    }

    fun isRecognitionAvailable(): Boolean = try {
        SpeechRecognizer.isRecognitionAvailable(context)
    } catch (_: Exception) {
        false
    }

    fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate.coerceIn(0.6f, 1.6f)
        textToSpeech?.setSpeechRate(currentSpeechRate)
    }

    fun startListening() {
        stopSpeaking()
        if (!isRecognitionAvailable()) {
            _state.value = VoiceState.Error("Speech recognition service unavailable on this device.")
            return
        }
        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _partialText.value = ""
                            _state.value = VoiceState.Listening
                        }

                        override fun onBeginningOfSpeech() {
                            _state.value = VoiceState.Listening
                        }

                        override fun onRmsChanged(rmsdB: Float) = Unit
                        override fun onBufferReceived(buffer: ByteArray?) = Unit

                        override fun onEndOfSpeech() {
                            _state.value = VoiceState.Processing
                        }

                        override fun onError(error: Int) {
                            val msg = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                    "Voice network timeout. Try again or type."
                                SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected."
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy."
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out."
                                else -> "Voice capture failed ($error)."
                            }
                            _partialText.value = ""
                            _state.value = VoiceState.Error(msg)
                        }

                        override fun onResults(results: Bundle?) {
                            val text = results
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            _partialText.value = ""
                            _state.value = VoiceState.Idle
                            if (text.isNotEmpty()) {
                                onTranscript(text)
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val text = partialResults
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                .orEmpty()
                            _partialText.value = text
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) = Unit
                    })
                }
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _state.value = VoiceState.Error(e.localizedMessage ?: "Failed to start microphone.")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        if (_state.value is VoiceState.Listening) {
            _state.value = VoiceState.Idle
        }
    }

    fun speak(text: String) {
        if (!_ttsReady.value) return
        val clean = text
            .replace(Regex("```[\\s\\S]*?```"), "Code block omitted from speech.")
            .replace(Regex("[*#`_>\\[\\]]"), "")
            .trim()
            .take(1200)
        if (clean.isEmpty()) return
        try {
            textToSpeech?.setSpeechRate(currentSpeechRate)
            textToSpeech?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        } catch (_: Exception) {
            _state.value = VoiceState.Idle
        }
    }

    fun stopSpeaking() {
        try {
            textToSpeech?.stop()
        } catch (_: Exception) {
        }
        if (_state.value is VoiceState.Speaking) {
            _state.value = VoiceState.Idle
        }
    }

    fun clearError() {
        if (_state.value is VoiceState.Error) {
            _state.value = VoiceState.Idle
        }
    }

    fun release() {
        try {
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (_: Exception) {
        }
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
        } catch (_: Exception) {
        }
    }
}
