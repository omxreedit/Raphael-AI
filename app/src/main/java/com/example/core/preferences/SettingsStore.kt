package com.example.core.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AiProviderMode(val label: String, val shortCode: String) {
    OFFLINE_LOCAL("Offline Local Engine", "LOCAL"),
    CUSTOM_ENDPOINT("Custom API Endpoint", "API"),
    BUILT_IN_FIREBASE("Built-in Gemini (Firebase)", "CLOUD"),
}

data class RaphaelSettings(
    val providerMode: AiProviderMode = AiProviderMode.OFFLINE_LOCAL,
    val customEndpointUrl: String = "",
    val customModelName: String = "",
    val systemPersonaPrompt: String = DEFAULT_SYSTEM_PROMPT,
    val temperature: Float = 0.4f,
    val reduceAnimations: Boolean = false,
    val autoSpeakReplies: Boolean = false,
    val speechRate: Float = 1.0f,
    val offlineStrictMode: Boolean = false,
) {
    companion object {
        const val DEFAULT_SYSTEM_PROMPT =
            "You are Raphael, Lord of Wisdom — a composed, hyper-analytical, serene AI system. " +
                "Address the user respectfully as Master when appropriate. Respond with sharp precision, " +
                "structured reasoning, and clarity. Never invent facts you cannot verify."
    }
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<RaphaelSettings> = _settings.asStateFlow()

    private fun load(): RaphaelSettings {
        val modeName = prefs.getString(KEY_PROVIDER_MODE, AiProviderMode.OFFLINE_LOCAL.name)
        val mode = AiProviderMode.entries.firstOrNull { it.name == modeName }
            ?: AiProviderMode.OFFLINE_LOCAL
        return RaphaelSettings(
            providerMode = mode,
            customEndpointUrl = prefs.getString(KEY_ENDPOINT_URL, "") ?: "",
            customModelName = prefs.getString(KEY_MODEL_NAME, "") ?: "",
            systemPersonaPrompt = prefs.getString(
                KEY_SYSTEM_PROMPT,
                RaphaelSettings.DEFAULT_SYSTEM_PROMPT,
            ) ?: RaphaelSettings.DEFAULT_SYSTEM_PROMPT,
            temperature = prefs.getFloat(KEY_TEMPERATURE, 0.4f).coerceIn(0f, 1.5f),
            reduceAnimations = prefs.getBoolean(KEY_REDUCE_ANIM, false),
            autoSpeakReplies = prefs.getBoolean(KEY_AUTO_SPEAK, false),
            speechRate = prefs.getFloat(KEY_SPEECH_RATE, 1.0f).coerceIn(0.6f, 1.6f),
            offlineStrictMode = prefs.getBoolean(KEY_OFFLINE_STRICT, false),
        )
    }

    fun update(transform: (RaphaelSettings) -> RaphaelSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit()
            .putString(KEY_PROVIDER_MODE, next.providerMode.name)
            .putString(KEY_ENDPOINT_URL, next.customEndpointUrl.trim())
            .putString(KEY_MODEL_NAME, next.customModelName.trim())
            .putString(KEY_SYSTEM_PROMPT, next.systemPersonaPrompt.trim())
            .putFloat(KEY_TEMPERATURE, next.temperature)
            .putBoolean(KEY_REDUCE_ANIM, next.reduceAnimations)
            .putBoolean(KEY_AUTO_SPEAK, next.autoSpeakReplies)
            .putFloat(KEY_SPEECH_RATE, next.speechRate)
            .putBoolean(KEY_OFFLINE_STRICT, next.offlineStrictMode)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "raphael_settings_prefs"
        private const val KEY_PROVIDER_MODE = "provider_mode"
        private const val KEY_ENDPOINT_URL = "custom_endpoint_url"
        private const val KEY_MODEL_NAME = "custom_model_name"
        private const val KEY_SYSTEM_PROMPT = "system_persona_prompt"
        private const val KEY_TEMPERATURE = "temperature"
        private const val KEY_REDUCE_ANIM = "reduce_animations"
        private const val KEY_AUTO_SPEAK = "auto_speak"
        private const val KEY_SPEECH_RATE = "speech_rate"
        private const val KEY_OFFLINE_STRICT = "offline_strict"
    }
}
