package com.tanvirts.turja.openagent.provider.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiUsage(
    @SerialName("prompt_tokens") val promptTokens: Int = 0,
    @SerialName("completion_tokens") val completionTokens: Int = 0,
    @SerialName("total_tokens") val totalTokens: Int = 0
)

@Serializable
data class OpenAiModelListResponse(
    val `object`: String = "",
    val data: List<OpenAiModelData> = emptyList()
)

@Serializable
data class OpenAiModelData(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    @SerialName("owned_by") val ownedBy: String = ""
)
