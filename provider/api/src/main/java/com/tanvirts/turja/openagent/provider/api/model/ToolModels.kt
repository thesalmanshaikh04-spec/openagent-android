package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class FunctionTool(
    val name: String,
    val description: String = "",
    val parameters: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class FunctionToolCall(
    val id: String,
    val name: String,
    val arguments: String
)

@Serializable
data class FunctionToolCallDelta(
    val index: Int = 0,
    val id: String? = null,
    val name: String? = null,
    val arguments: String = ""
)
