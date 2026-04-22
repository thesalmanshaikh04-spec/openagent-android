package com.tanvirts.turja.openagent.provider.custom.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class CustomChatRequest(
    val model: String,
    val messages: List<CustomChatMessage>,
    val temperature: Float? = null,
    val topP: Float? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stop: List<String>? = null,
    val stream: Boolean = false,
    val tools: List<CustomTool>? = null,
    @SerialName("response_format") val responseFormat: CustomResponseFormat? = null,
    val seed: Long? = null
)

@Serializable
data class CustomChatMessage(
    val role: String,
    val content: JsonElement,
    val name: String? = null,
    @SerialName("tool_calls") val toolCalls: List<CustomToolCall>? = null,
    @SerialName("tool_call_id") val toolCallId: String? = null
)

@Serializable
data class CustomTool(
    val type: String = "function",
    val function: CustomFunction
)

@Serializable
data class CustomFunction(
    val name: String,
    val description: String = "",
    val parameters: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class CustomToolCall(
    val id: String,
    val type: String = "function",
    val function: CustomFunctionCall
)

@Serializable
data class CustomFunctionCall(
    val name: String,
    val arguments: String
)

@Serializable
data class CustomResponseFormat(
    val type: String = "text",
    @SerialName("json_schema") val jsonSchema: JsonObject? = null
)

@Serializable
data class CustomChatStreamChunk(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<CustomChatStreamChoice> = emptyList(),
    val usage: CustomUsage? = null
)

@Serializable
data class CustomChatStreamChoice(
    val index: Int = 0,
    val delta: CustomChatStreamDelta? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class CustomChatStreamDelta(
    val role: String? = null,
    val content: String? = null,
    @SerialName("tool_calls") val toolCalls: List<CustomToolCallDelta>? = null
)

@Serializable
data class CustomToolCallDelta(
    val index: Int = 0,
    val id: String? = null,
    val type: String? = null,
    val function: CustomFunctionCallDelta? = null
)

@Serializable
data class CustomFunctionCallDelta(
    val name: String? = null,
    val arguments: String? = null
)

@Serializable
data class CustomUsage(
    @SerialName("prompt_tokens") val promptTokens: Int = 0,
    @SerialName("completion_tokens") val completionTokens: Int = 0,
    @SerialName("total_tokens") val totalTokens: Int = 0
)
