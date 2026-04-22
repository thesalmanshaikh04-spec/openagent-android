package com.tanvirts.turja.openagent.provider.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiEmbeddingRequest(
    val model: String,
    val input: List<String>,
    val dimensions: Int? = null,
    @SerialName("encoding_format") val encodingFormat: String = "float"
)

@Serializable
data class OpenAiEmbeddingResponse(
    val `object`: String = "",
    val data: List<OpenAiEmbeddingData> = emptyList(),
    val model: String = "",
    val usage: OpenAiUsage? = null
)

@Serializable
data class OpenAiEmbeddingData(
    val `object`: String = "embedding",
    val index: Int = 0,
    val embedding: List<Float> = emptyList()
)
