package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable

@Serializable
data class ModelInfo(
    val id: String,
    val name: String = id,
    val ownedBy: String = "",
    val contextWindow: Int? = null,
    val capabilities: ModelCapabilities = ModelCapabilities()
)

@Serializable
data class ModelCapabilities(
    val supportsChat: Boolean = true,
    val supportsCompletion: Boolean = false,
    val supportsVision: Boolean = false,
    val supportsTools: Boolean = false,
    val supportsStreaming: Boolean = true,
    val supportsJsonResponse: Boolean = false,
    val supportsEmbedding: Boolean = false,
    val supportsModeration: Boolean = false
)
