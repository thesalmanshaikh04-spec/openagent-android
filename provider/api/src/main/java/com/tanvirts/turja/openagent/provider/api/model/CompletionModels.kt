package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable

@Serializable
data class CompletionRequest(
    val model: String,
    val prompt: String,
    val temperature: Float? = null,
    val topP: Float? = null,
    val maxTokens: Int? = null,
    val stop: List<String> = emptyList(),
    val stream: Boolean = true,
    val echo: Boolean = false
)

@Serializable
data class CompletionResponseChunk(
    val id: String = "",
    val text: String = "",
    val finishReason: FinishReason? = null,
    val usage: Usage = Usage(),
    val model: String = ""
)
