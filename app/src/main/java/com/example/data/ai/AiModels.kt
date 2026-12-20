package com.example.data.ai

data class AiTurn(
    val role: String, // "user" or "assistant"
    val content: String,
)

data class AiRequest(
    val prompt: String,
    val history: List<AiTurn>,
    val systemPrompt: String,
    val memoryContext: List<String>,
    val fileContext: List<String>,
    val temperature: Float,
)

sealed interface AiResponse {
    data class Success(
        val text: String,
        val sourceLabel: String,
        val isPlaceholder: Boolean = false,
        val latencyMs: Long = 0L,
    ) : AiResponse

    data class Failure(
        val message: String,
        val sourceLabel: String,
    ) : AiResponse
}

sealed interface ConnectionStatus {
    data object Idle : ConnectionStatus
    data object Testing : ConnectionStatus
    data class Connected(val detail: String, val latencyMs: Long) : ConnectionStatus
    data class Error(val detail: String) : ConnectionStatus
}
