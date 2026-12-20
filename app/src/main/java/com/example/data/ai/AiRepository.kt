package com.example.data.ai

import com.example.core.preferences.AiProviderMode
import com.example.core.preferences.RaphaelSettings
import com.example.core.security.SecureCredentialStore

/**
 * Single unified interface routing all AI interactions across:
 * 1. Offline Local Engine (deterministic on-device tools & recall)
 * 2. User-configured Custom OpenAI-Compatible Endpoint (encrypted key)
 * 3. Placeholder Gemini slot (explicitly labeled notice since Firebase setup was declined)
 */
interface AiRepository {
    suspend fun sendMessage(
        request: AiRequest,
        settings: RaphaelSettings,
    ): AiResponse

    suspend fun testCustomConnection(settings: RaphaelSettings): ConnectionStatus
}

class RaphaelAiRouter(
    private val credentialStore: SecureCredentialStore,
    private val offlineEngine: OfflineAssistantEngine = OfflineAssistantEngine(),
    private val customProvider: CustomEndpointProvider = CustomEndpointProvider(),
) : AiRepository {

    override suspend fun sendMessage(
        request: AiRequest,
        settings: RaphaelSettings,
    ): AiResponse {
        if (settings.offlineStrictMode) {
            return offlineEngine.respond(request)
        }
        return when (settings.providerMode) {
            AiProviderMode.OFFLINE_LOCAL -> offlineEngine.respond(request)

            AiProviderMode.CUSTOM_ENDPOINT -> {
                val apiKey = credentialStore.readApiKey(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS)
                customProvider.sendChat(
                    endpointUrl = settings.customEndpointUrl,
                    apiKey = apiKey,
                    modelName = settings.customModelName,
                    request = request,
                )
            }

            AiProviderMode.BUILT_IN_FIREBASE -> buildFirebasePlaceholderResponse(request)
        }
    }

    override suspend fun testCustomConnection(settings: RaphaelSettings): ConnectionStatus {
        val apiKey = credentialStore.readApiKey(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS)
        return customProvider.testConnection(
            endpointUrl = settings.customEndpointUrl,
            apiKey = apiKey,
            modelName = settings.customModelName,
        )
    }

    /**
     * Clearly labeled placeholder implementation used because Firebase AI Logic setup was declined.
     * Never calls a direct Gemini REST API or uses an embedded key.
     */
    private fun buildFirebasePlaceholderResponse(request: AiRequest): AiResponse.Success {
        val promptPreview = request.prompt.take(120)
        return AiResponse.Success(
            text = buildString {
                append("[SAMPLE PLACEHOLDER — FIREBASE REQUIRED]\n\n")
                append("Built-in Gemini intelligence requires enabling Firebase AI Logic.\n\n")
                append("Received query: \"$promptPreview\"\n\n")
                append("To activate real AI reasoning right now, either:\n")
                append("• Enable **Firebase** when prompted so Raphael can connect via Firebase AI Logic, or\n")
                append("• Open **Settings → Custom API Endpoint** to connect your own OpenAI-compatible provider (key encrypted with Android Keystore), or\n")
                append("• Switch to **Offline Local Engine** for real on-device math, JSON, Base64, hashing, memory search, and code checks.")
            },
            sourceLabel = "PLACEHOLDER • FIREBASE REQUIRED",
            isPlaceholder = true,
            latencyMs = 1L,
        )
    }
}
