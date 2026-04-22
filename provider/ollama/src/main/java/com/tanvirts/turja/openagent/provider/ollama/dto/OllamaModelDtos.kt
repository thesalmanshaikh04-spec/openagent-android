package com.tanvirts.turja.openagent.provider.ollama.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OllamaModelListResponse(
    val `object`: String = "",
    val data: List<OllamaModelData> = emptyList()
)

@Serializable
data class OllamaModelData(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    @SerialName("owned_by") val ownedBy: String = ""
)
