package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable

@Serializable
data class ModerationRequest(
    val model: String? = null,
    val input: List<String>
)

@Serializable
data class ModerationResponse(
    val results: List<ModerationResult>,
    val model: String = ""
)

@Serializable
data class ModerationResult(
    val flagged: Boolean = false,
    val categories: Map<String, Boolean> = emptyMap(),
    val categoryScores: Map<String, Float> = emptyMap()
)
