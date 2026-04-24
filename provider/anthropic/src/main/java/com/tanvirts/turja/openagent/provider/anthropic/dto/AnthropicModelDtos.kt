package com.tanvirts.turja.openagent.provider.anthropic.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnthropicModelListResponse(
    val data: List<AnthropicModelData> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("first_id") val firstId: String? = null,
    @SerialName("last_id") val lastId: String? = null
)

@Serializable
data class AnthropicModelData(
    val id: String = "",
    val type: String = "model",
    @SerialName("display_name") val displayName: String = "",
    @SerialName("created_at") val createdAt: String? = null
)
