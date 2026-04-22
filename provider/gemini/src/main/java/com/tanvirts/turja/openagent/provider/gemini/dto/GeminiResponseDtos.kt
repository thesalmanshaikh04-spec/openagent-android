package com.tanvirts.turja.openagent.provider.gemini.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    @SerialName("usage_metadata") val usageMetadata: GeminiUsageMetadata? = null,
    @SerialName("model_version") val modelVersion: String? = null,
    @SerialName("prompt_feedback") val promptFeedback: GeminiPromptFeedback? = null
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
    @SerialName("finish_reason") val finishReason: String? = null,
    @SerialName("token_count") val tokenCount: Int? = null,
    @SerialName("safety_ratings") val safetyRatings: List<GeminiSafetyRating>? = null
)

@Serializable
data class GeminiSafetyRating(
    val category: String = "",
    val probability: String = ""
)

@Serializable
data class GeminiUsageMetadata(
    @SerialName("prompt_token_count") val promptTokenCount: Int = 0,
    @SerialName("candidates_token_count") val candidatesTokenCount: Int = 0,
    @SerialName("total_token_count") val totalTokenCount: Int = 0
)

@Serializable
data class GeminiPromptFeedback(
    @SerialName("block_reason") val blockReason: String? = null,
    @SerialName("safety_ratings") val safetyRatings: List<GeminiSafetyRating>? = null
)

@Serializable
data class GeminiModelListResponse(
    val models: List<GeminiModelData> = emptyList(),
    @SerialName("next_page_token") val nextPageToken: String? = null
)

@Serializable
data class GeminiModelData(
    val name: String = "",
    @SerialName("display_name") val displayName: String = "",
    val description: String = "",
    @SerialName("supported_generation_methods") val supportedGenerationMethods: List<String> = emptyList(),
    @SerialName("input_token_limit") val inputTokenLimit: Int? = null,
    @SerialName("output_token_limit") val outputTokenLimit: Int? = null
)
