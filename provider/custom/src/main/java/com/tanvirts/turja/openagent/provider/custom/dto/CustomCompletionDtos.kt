package com.tanvirts.turja.openagent.provider.custom.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CustomCompletionRequest(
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
data class CustomCompletionStreamChunk(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<CustomCompletionStreamChoice> = emptyList(),
    val usage: CustomUsage? = null
)

@Serializable
data class CustomCompletionStreamChoice(
    val index: Int = 0,
    val text: String? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)
