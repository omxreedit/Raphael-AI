package com.example.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Provider-independent OpenAI-compatible HTTP client targeting strictly user-configured
 * endpoints and AndroidKeyStore-encrypted API keys. Never embeds hardcoded credentials
 * or provider endpoints.
 */
class CustomEndpointProvider {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private fun normalizeChatUrl(rawBase: String): String {
        val trimmed = rawBase.trim().trimEnd('/')
        require(trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            "Endpoint must start with https:// or http://"
        }
        return when {
            trimmed.endsWith("/chat/completions") -> trimmed
            trimmed.endsWith("/v1") -> "$trimmed/chat/completions"
            else -> "$trimmed/v1/chat/completions"
        }
    }

    suspend fun sendChat(
        endpointUrl: String,
        apiKey: String,
        modelName: String,
        request: AiRequest,
    ): AiResponse = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        if (endpointUrl.isBlank()) {
            return@withContext AiResponse.Failure(
                message = "No custom API endpoint configured. Enter your endpoint URL in Settings.",
                sourceLabel = "CUSTOM API",
            )
        }
        if (modelName.isBlank()) {
            return@withContext AiResponse.Failure(
                message = "No model name specified. Enter a model ID in Settings.",
                sourceLabel = "CUSTOM API",
            )
        }

        val url = try {
            normalizeChatUrl(endpointUrl)
        } catch (e: Exception) {
            return@withContext AiResponse.Failure(
                message = e.message ?: "Invalid endpoint URL.",
                sourceLabel = "CUSTOM API",
            )
        }

        try {
            val messages = JSONArray()
            val systemContext = buildString {
                append(request.systemPrompt)
                if (request.memoryContext.isNotEmpty()) {
                    append("\n\nRelevant User Memories:\n")
                    request.memoryContext.take(8).forEach { append("- $it\n") }
                }
                if (request.fileContext.isNotEmpty()) {
                    append("\n\nReferenced Local Files:\n")
                    request.fileContext.take(4).forEach { append("- $it\n") }
                }
            }
            messages.put(JSONObject().put("role", "system").put("content", systemContext))
            request.history.takeLast(12).forEach { turn ->
                messages.put(
                    JSONObject()
                        .put("role", if (turn.role == "user") "user" else "assistant")
                        .put("content", turn.content),
                )
            }
            messages.put(JSONObject().put("role", "user").put("content", request.prompt))

            val bodyJson = JSONObject()
                .put("model", modelName.trim())
                .put("messages", messages)
                .put("temperature", request.temperature.toDouble())
                .toString()

            val reqBuilder = Request.Builder()
                .url(url)
                .post(bodyJson.toRequestBody(jsonMedia))
                .header("Content-Type", "application/json")
            if (apiKey.isNotBlank()) {
                reqBuilder.header("Authorization", "Bearer ${apiKey.trim()}")
            }

            client.newCall(reqBuilder.build()).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                val latency = System.currentTimeMillis() - start
                if (!response.isSuccessful) {
                    val detail = extractErrorMessage(rawBody).ifBlank { response.message }
                    return@withContext AiResponse.Failure(
                        message = "HTTP ${response.code}: $detail",
                        sourceLabel = modelName,
                    )
                }
                val parsed = JSONObject(rawBody)
                val choices = parsed.optJSONArray("choices")
                val text = choices
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    ?.trim()
                    .orEmpty()
                if (text.isEmpty()) {
                    AiResponse.Failure(
                        message = "Endpoint responded (HTTP ${response.code}) but returned empty message content.",
                        sourceLabel = modelName,
                    )
                } else {
                    AiResponse.Success(
                        text = text,
                        sourceLabel = modelName,
                        latencyMs = latency,
                    )
                }
            }
        } catch (e: Exception) {
            AiResponse.Failure(
                message = "Connection error: ${e.localizedMessage ?: e.javaClass.simpleName}",
                sourceLabel = modelName,
            )
        }
    }

    suspend fun testConnection(
        endpointUrl: String,
        apiKey: String,
        modelName: String,
    ): ConnectionStatus = withContext(Dispatchers.IO) {
        val result = sendChat(
            endpointUrl = endpointUrl,
            apiKey = apiKey,
            modelName = modelName,
            request = AiRequest(
                prompt = "Respond with exactly: ONLINE",
                history = emptyList(),
                systemPrompt = "You are a connectivity probe.",
                memoryContext = emptyList(),
                fileContext = emptyList(),
                temperature = 0f,
            ),
        )
        when (result) {
            is AiResponse.Success -> ConnectionStatus.Connected(
                detail = "Verified $modelName (${result.latencyMs} ms)",
                latencyMs = result.latencyMs,
            )
            is AiResponse.Failure -> ConnectionStatus.Error(result.message)
        }
    }

    private fun extractErrorMessage(body: String): String = try {
        val root = JSONObject(body)
        when (val err = root.opt("error")) {
            is JSONObject -> err.optString("message", body.take(180))
            is String -> err.take(180)
            else -> body.take(180)
        }
    } catch (_: Exception) {
        body.take(180)
    }
}
