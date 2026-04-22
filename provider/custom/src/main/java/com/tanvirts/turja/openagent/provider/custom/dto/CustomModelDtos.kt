package com.tanvirts.turja.openagent.provider.custom.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CustomModelListResponse(
    val `object`: String = "",
    val data: List<CustomModelData> = emptyList()
)

@Serializable
data class CustomModelData(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    @SerialName("owned_by") val ownedBy: String = ""
)
