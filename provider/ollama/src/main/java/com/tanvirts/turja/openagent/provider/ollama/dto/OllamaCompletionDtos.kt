package com.tanvirts.turja.openagent.provider.ollama.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OllamaCompletionRequest(
    val model: String,
    val prompt: String,
    val temperature: Float? = null,
    val topP: Float? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stop: List<String>? = null,
    val stream: Boolean = false,
    val echo: Boolean = false
)

@Serializable
data class OllamaCompletionStreamChunk(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<OllamaCompletionStreamChoice> = emptyList(),
    val usage: OllamaUsage? = null
)

@Serializable
data class OllamaCompletionStreamChoice(
    val index: Int = 0,
    val text: String? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)
