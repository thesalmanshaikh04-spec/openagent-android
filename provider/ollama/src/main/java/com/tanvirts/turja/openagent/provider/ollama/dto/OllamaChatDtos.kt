package com.tanvirts.turja.openagent.provider.ollama.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class OllamaChatRequest(
    val model: String,
    val messages: List<OllamaChatMessage>,
    val temperature: Float? = null,
    val topP: Float? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stop: List<String>? = null,
    val stream: Boolean = false,
    val tools: List<OllamaTool>? = null,
    @SerialName("response_format") val responseFormat: OllamaResponseFormat? = null,
    val seed: Long? = null
)

@Serializable
data class OllamaChatMessage(
    val role: String,
    val content: JsonElement,
    val name: String? = null,
    @SerialName("tool_calls") val toolCalls: List<OllamaToolCall>? = null,
    @SerialName("tool_call_id") val toolCallId: String? = null
)

@Serializable
data class OllamaTool(
    val type: String = "function",
    val function: OllamaFunction
)

@Serializable
data class OllamaFunction(
    val name: String,
    val description: String = "",
    val parameters: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class OllamaToolCall(
    val id: String,
    val type: String = "function",
    val function: OllamaFunctionCall
)

@Serializable
data class OllamaFunctionCall(
    val name: String,
    val arguments: String
)

@Serializable
data class OllamaResponseFormat(
    val type: String = "text",
    @SerialName("json_schema") val jsonSchema: JsonObject? = null
)

@Serializable
data class OllamaChatResponse(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<OllamaChatChoice> = emptyList(),
    val usage: OllamaUsage? = null
)

@Serializable
data class OllamaChatChoice(
    val index: Int = 0,
    val message: OllamaChatMessage? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class OllamaChatStreamChunk(
    val id: String = "",
    val `object`: String = "",
    val created: Long = 0,
    val model: String = "",
    val choices: List<OllamaChatStreamChoice> = emptyList(),
    val usage: OllamaUsage? = null
)

@Serializable
data class OllamaChatStreamChoice(
    val index: Int = 0,
    val delta: OllamaChatStreamDelta? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class OllamaChatStreamDelta(
    val role: String? = null,
    val content: String? = null,
    @SerialName("tool_calls") val toolCalls: List<OllamaToolCallDelta>? = null
)

@Serializable
data class OllamaToolCallDelta(
    val index: Int = 0,
    val id: String? = null,
    val type: String? = null,
    val function: OllamaFunctionCallDelta? = null
)

@Serializable
data class OllamaFunctionCallDelta(
    val name: String? = null,
    val arguments: String? = null
)

@Serializable
data class OllamaUsage(
    @SerialName("prompt_tokens") val promptTokens: Int = 0,
    @SerialName("completion_tokens") val completionTokens: Int = 0,
    @SerialName("total_tokens") val totalTokens: Int = 0
)
