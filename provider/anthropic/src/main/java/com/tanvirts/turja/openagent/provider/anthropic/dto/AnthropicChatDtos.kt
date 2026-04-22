package com.tanvirts.turja.openagent.provider.anthropic.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class AnthropicMessagesRequest(
    val model: String,
    val messages: List<AnthropicInputMessage>,
    @SerialName("max_tokens") val maxTokens: Int = 4096,
    val temperature: Float? = null,
    @SerialName("top_p") val topP: Float? = null,
    @SerialName("top_k") val topK: Int? = null,
    @SerialName("stop_sequences") val stopSequences: List<String>? = null,
    val stream: Boolean = false,
    val system: JsonElement? = null,
    val tools: List<AnthropicTool>? = null,
    @SerialName("tool_choice") val toolChoice: AnthropicToolChoice? = null,
    val metadata: AnthropicMetadata? = null
)

@Serializable
data class AnthropicMetadata(
    @SerialName("user_id") val userId: String? = null
)

@Serializable
data class AnthropicInputMessage(
    val role: String,
    val content: JsonElement
)

@Serializable
data class AnthropicTool(
    val name: String,
    val description: String = "",
    @SerialName("input_schema") val inputSchema: JsonObject = JsonObject(emptyMap())
)

@Serializable
data class AnthropicToolChoice(
    val type: String = "auto",
    val name: String? = null,
    @SerialName("disable_parallel_tool_use") val disableParallelToolUse: Boolean? = null
)

@Serializable
data class AnthropicMessagesResponse(
    val id: String = "",
    val type: String = "message",
    val role: String = "assistant",
    val content: List<AnthropicContentBlock> = emptyList(),
    val model: String = "",
    @SerialName("stop_reason") val stopReason: String? = null,
    @SerialName("stop_sequence") val stopSequence: String? = null,
    val usage: AnthropicUsage = AnthropicUsage()
)

@Serializable
data class AnthropicContentBlock(
    val type: String = "text",
    val text: String? = null,
    val id: String? = null,
    val name: String? = null,
    val input: JsonObject? = null
)

@Serializable
data class AnthropicUsage(
    @SerialName("input_tokens") val inputTokens: Int = 0,
    @SerialName("output_tokens") val outputTokens: Int = 0,
    @SerialName("cache_creation_input_tokens") val cacheCreationInputTokens: Int? = null,
    @SerialName("cache_read_input_tokens") val cacheReadInputTokens: Int? = null
)
