package com.tanvirts.turja.openagent.provider.api.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

enum class ChatMessageRole {
    SYSTEM,
    USER,
    ASSISTANT,
    TOOL
}

enum class FinishReason {
    STOP,
    LENGTH,
    TOOL_CALLS,
    CONTENT_FILTER
}

@Serializable
data class ChatMessage(
    val role: ChatMessageRole,
    val content: String = "",
    val name: String? = null,
    val toolCalls: List<FunctionToolCall> = emptyList(),
    val toolCallId: String? = null,
    val images: List<ImageContent> = emptyList()
)

@Serializable
data class ImageContent(
    val url: String? = null,
    val base64: String? = null,
    val mimeType: String = "image/png"
)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Float? = null,
    val topP: Float? = null,
    val maxTokens: Int? = null,
    val stop: List<String> = emptyList(),
    val stream: Boolean = true,
    val tools: List<FunctionTool> = emptyList(),
    val responseFormat: ResponseFormat? = null,
    val seed: Long? = null
)

@Serializable
data class ResponseFormat(
    val type: String = "text",
    val jsonSchema: JsonObject? = null
)

@Serializable
data class ChatResponseChunk(
    val id: String = "",
    val content: String = "",
    val finishReason: FinishReason? = null,
    val toolCalls: List<FunctionToolCallDelta> = emptyList(),
    val usage: Usage = Usage(),
    val model: String = ""
)

@Serializable
data class ChatResponse(
    val id: String = "",
    val choices: List<ChatResponseChunk> = emptyList(),
    val usage: Usage = Usage(),
    val model: String = ""
)
