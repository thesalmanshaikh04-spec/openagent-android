package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable

@Serializable
data class EmbeddingRequest(
    val model: String,
    val input: List<String>,
    val dimensions: Int? = null
)

@Serializable
data class EmbeddingResponse(
    val data: List<EmbeddingData>,
    val model: String = "",
    val usage: Usage = Usage()
)

@Serializable
data class EmbeddingData(
    val index: Int,
    val embedding: List<Float>
)
