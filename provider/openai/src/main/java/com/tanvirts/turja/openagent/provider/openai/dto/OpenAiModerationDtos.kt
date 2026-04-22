package com.tanvirts.turja.openagent.provider.openai.dto

import kotlinx.serialization.Serializable

@Serializable
data class OpenAiModerationRequest(
    val model: String? = null,
    val input: List<String>
)

@Serializable
data class OpenAiModerationResponse(
    val id: String = "",
    val model: String = "",
    val results: List<OpenAiModerationResult> = emptyList()
)

@Serializable
data class OpenAiModerationResult(
    val flagged: Boolean = false,
    val categories: Map<String, Boolean> = emptyMap(),
    @Deprecated("Use categoryApplierScoresMap") val categoryScores: Map<String, Float> = emptyMap(),
    @Deprecated("Use categoryApplierScoresMap") val categoryAppliedInputTypes: Map<String, List<String>> = emptyMap()
)
