package com.tanvirts.turja.openagent.provider.anthropic.mapper

import com.tanvirts.turja.openagent.provider.api.model.ChatMessage
import com.tanvirts.turja.openagent.provider.api.model.ChatMessageRole
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.ChatResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.FinishReason
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCallDelta
import com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities
import com.tanvirts.turja.openagent.provider.api.model.ModelInfo
import com.tanvirts.turja.openagent.provider.api.model.Usage
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicContentBlockDelta
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicContentBlockStart
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicInputMessage
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessagesRequest
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessagesResponse
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessageDeltaEvent
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessageStart
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicModelData
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicTool
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicUsage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun ChatRequest.toAnthropic(): AnthropicMessagesRequest {
    val systemMessage = messages.find { it.role == ChatMessageRole.SYSTEM }
    val nonSystemMessages = messages.filter { it.role != ChatMessageRole.SYSTEM }

    val systemContent: JsonElement? = systemMessage?.let {
        if (it.images.isNotEmpty()) {
            buildContentBlocks(it)
        } else {
            JsonPrimitive(it.content)
        }
    }

    return AnthropicMessagesRequest(
        model = model,
        messages = nonSystemMessages.map { it.toAnthropic() },
        maxTokens = maxTokens ?: 4096,
        temperature = temperature,
        topP = topP,
        stopSequences = stop.ifEmpty { null },
        stream = true,
        system = systemContent,
        tools = tools.ifEmpty { null }?.map { it.toAnthropic() }
    )
}

private fun ChatMessage.toAnthropic(): AnthropicInputMessage {
    val anthropicRole = when (role) {
        ChatMessageRole.SYSTEM -> "user"
        ChatMessageRole.USER -> "user"
        ChatMessageRole.ASSISTANT -> "assistant"
        ChatMessageRole.TOOL -> "user"
    }

    val content: JsonElement = if (role == ChatMessageRole.TOOL) {
        buildJsonArray {
            add(buildJsonObject {
                put("type", "tool_result")
                put("tool_use_id", toolCallId ?: "")
                put("content", this@toAnthropic.content)
            })
        }
    } else if (toolCalls.isNotEmpty()) {
        buildJsonArray {
            if (this@toAnthropic.content.isNotEmpty()) {
                add(buildJsonObject {
                    put("type", "text")
                    put("text", this@toAnthropic.content)
                })
            }
            toolCalls.forEach { tc ->
                val inputJson = try {
                    Json.decodeFromString<JsonObject>(tc.arguments)
                } catch (_: Exception) {
                    JsonObject(emptyMap())
                }
                add(buildJsonObject {
                    put("type", "tool_use")
                    put("id", tc.id)
                    put("name", tc.name)
                    put("input", inputJson)
                })
            }
        }
    } else if (images.isNotEmpty()) {
        buildContentBlocks(this)
    } else {
        JsonPrimitive(content)
    }

    return AnthropicInputMessage(
        role = anthropicRole,
        content = content
    )
}

private fun buildContentBlocks(message: ChatMessage): JsonElement {
    val parts = mutableListOf<JsonElement>()
    if (message.content.isNotEmpty()) {
        parts.add(
            buildJsonObject {
                put("type", "text")
                put("text", message.content)
            }
        )
    }
    message.images.forEach { img ->
        val source = if (img.base64 != null) {
            buildJsonObject {
                put("type", "base64")
                put("media_type", img.mimeType)
                put("data", img.base64)
            }
        } else {
            buildJsonObject {
                put("type", "url")
                put("url", img.url ?: "")
            }
        }
        parts.add(
            buildJsonObject {
                put("type", "image")
                put("source", source)
            }
        )
    }
    return JsonArray(parts)
}

private fun FunctionTool.toAnthropic(): AnthropicTool = AnthropicTool(
    name = name,
    description = description,
    inputSchema = parameters
)

fun parseAnthropicStreamEvent(
    eventType: String,
    data: String,
    json: kotlinx.serialization.json.Json
): ChatResponseChunk? {
    return when (eventType) {
        "message_start" -> {
            val event = json.decodeFromString<AnthropicMessageStart>(data)
            ChatResponseChunk(
                id = event.message.id,
                content = "",
                model = event.message.model,
                usage = event.message.usage.toUsage()
            )
        }
        "content_block_start" -> {
            val event = json.decodeFromString<AnthropicContentBlockStart>(data)
            val block = event.contentBlock
            when (block.type) {
                "tool_use" -> ChatResponseChunk(
                    content = "",
                    toolCalls = listOf(
                        FunctionToolCallDelta(
                            index = event.index,
                            id = block.id ?: "",
                            name = block.name ?: ""
                        )
                    )
                )
                else -> ChatResponseChunk(content = "")
            }
        }
        "content_block_delta" -> {
            val event = json.decodeFromString<AnthropicContentBlockDelta>(data)
            val delta = event.delta
            when (delta.type) {
                "text_delta" -> ChatResponseChunk(
                    content = delta.text ?: "",
                    toolCalls = emptyList()
                )
                "input_json_delta" -> ChatResponseChunk(
                    content = "",
                    toolCalls = listOf(
                        FunctionToolCallDelta(
                            index = event.index,
                            arguments = delta.partialJson ?: ""
                        )
                    )
                )
                else -> null
            }
        }
        "content_block_stop" -> null
        "message_delta" -> {
            val event = json.decodeFromString<AnthropicMessageDeltaEvent>(data)
            ChatResponseChunk(
                content = "",
                finishReason = event.delta.stopReason.toFinishReason(),
                usage = event.usage?.toUsage() ?: Usage()
            )
        }
        "message_stop" -> null
        else -> null
    }
}

private fun String?.toFinishReason(): FinishReason? = when (this) {
    "end_turn" -> FinishReason.STOP
    "max_tokens" -> FinishReason.LENGTH
    "stop_sequence" -> FinishReason.STOP
    "tool_use" -> FinishReason.TOOL_CALLS
    else -> null
}

fun AnthropicUsage.toUsage(): Usage = Usage(
    promptTokens = inputTokens,
    completionTokens = outputTokens,
    totalTokens = inputTokens + outputTokens
)

fun AnthropicMessagesResponse.toModelInfo(): ModelInfo {
    val modelId = model
    return ModelInfo(
        id = modelId,
        name = modelId,
        ownedBy = "anthropic",
        capabilities = inferAnthropicCapabilities(modelId)
    )
}

fun AnthropicModelData.toModelInfo(): ModelInfo = ModelInfo(
    id = id,
    name = displayName.ifEmpty { id },
    ownedBy = "anthropic",
    capabilities = inferAnthropicCapabilities(id)
)

private fun inferAnthropicCapabilities(modelId: String): ModelCapabilities {
    val lower = modelId.lowercase()
    return ModelCapabilities(
        supportsChat = true,
        supportsCompletion = false,
        supportsVision = lower.contains("claude-3") || lower.contains("claude-4") || lower.contains("sonnet") || lower.contains("opus"),
        supportsTools = true,
        supportsStreaming = true,
        supportsJsonResponse = true,
        supportsEmbedding = false,
        supportsModeration = false
    )
}
