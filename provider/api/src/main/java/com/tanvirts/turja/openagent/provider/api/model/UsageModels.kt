package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable

@Serializable
data class Usage(
    val promptTokens: Int = 0,
    val completionTokens: Int = 0,
    val totalTokens: Int = 0
)
