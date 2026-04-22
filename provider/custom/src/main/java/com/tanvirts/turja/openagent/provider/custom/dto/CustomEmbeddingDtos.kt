package com.tanvirts.turja.openagent.provider.custom.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CustomEmbeddingRequest(
    val model: String,
    val input: List<String>,
    val dimensions: Int? = null
)

@Serializable
data class CustomEmbeddingResponse(
    val `object`: String = "",
    val data: List<CustomEmbeddingData> = emptyList(),
    val model: String = "",
    val usage: CustomUsage? = null
)

@Serializable
data class CustomEmbeddingData(
    val `object`: String = "",
    val index: Int = 0,
    val embedding: List<Float> = emptyList()
)
