package com.tanvirts.turja.openagent.provider.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiCompletionRequest(
    val model: String,
    val prompt: String,
    val temperature: Float? = null,
    @SerialName("top_p") val topP: Float? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stop: List<String>? = null,
    val stream: Boolean = false,
    val echo: Boolean = false,
    @SerialName("stream_options") val streamOptions: OpenAiStreamOptions? = null
)

@Serializable
data class OpenAiCompletionResponse(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<OpenAiCompletionChoice> = emptyList(),
    val usage: OpenAiUsage? = null
)

@Serializable
data class OpenAiCompletionChoice(
    val index: Int = 0,
    val text: String = "",
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class OpenAiCompletionStreamChunk(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<OpenAiCompletionStreamChoice> = emptyList(),
    val usage: OpenAiUsage? = null
)

@Serializable
data class OpenAiCompletionStreamChoice(
    val index: Int = 0,
    val text: String = "",
    @SerialName("finish_reason") val finishReason: String? = null
)
