package com.tanvirts.turja.openagent.provider.ollama.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OllamaEmbeddingRequest(
    val model: String,
    val input: List<String>,
    val dimensions: Int? = null
)

@Serializable
data class OllamaEmbeddingResponse(
    val `object`: String = "",
    val data: List<OllamaEmbeddingData> = emptyList(),
    val model: String = "",
    val usage: OllamaUsage? = null
)

@Serializable
data class OllamaEmbeddingData(
    val `object`: String = "",
    val index: Int = 0,
    val embedding: List<Float> = emptyList()
)
