package com.tanvirts.turja.openagent.provider.ollama.mapper

import com.tanvirts.turja.openagent.provider.api.model.ChatMessage
import com.tanvirts.turja.openagent.provider.api.model.ChatMessageRole
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.ChatResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.CompletionRequest
import com.tanvirts.turja.openagent.provider.api.model.CompletionResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingData
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingRequest
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingResponse
import com.tanvirts.turja.openagent.provider.api.model.FinishReason
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCall
import com.tanvirts.turja.openagent.provider.api.model.FunctionToolCallDelta
import com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities
import com.tanvirts.turja.openagent.provider.api.model.ModelInfo
import com.tanvirts.turja.openagent.provider.api.model.ResponseFormat
import com.tanvirts.turja.openagent.provider.api.model.Usage
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatMessage
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatStreamChunk
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaCompletionRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaEmbeddingRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaEmbeddingResponse
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaFunction
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaFunctionCall
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaModelData
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaResponseFormat
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaTool
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaToolCall
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaToolCallDelta
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaUsage
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

fun ChatRequest.toOllama(streaming: Boolean = true): OllamaChatRequest = OllamaChatRequest(
    model = model,
    messages = messages.map { it.toOllama() },
    temperature = temperature,
    topP = topP,
    maxTokens = maxTokens,
    stop = stop.ifEmpty { null },
    stream = streaming,
    tools = tools.ifEmpty { null }?.map { it.toOllama() },
    responseFormat = responseFormat?.toOllama(),
    seed = seed
)

private fun ChatMessage.toOllama(): OllamaChatMessage {
    val messageContent: JsonElement = if (images.isNotEmpty()) {
        val parts = mutableListOf<JsonElement>()
        parts.add(
            buildJsonObject {
                put("type", JsonPrimitive("text"))
                put("text", JsonPrimitive(content))
            }
        )
        images.forEach { img ->
            val imageUrl = img.base64?.let { "data:${img.mimeType};base64,$it" } ?: img.url ?: ""
            parts.add(
                buildJsonObject {
                    put("type", JsonPrimitive("image_url"))
                    put("image_url", buildJsonObject {
                        put("url", JsonPrimitive(imageUrl))
                        put("detail", JsonPrimitive("auto"))
                    })
                }
            )
        }
        JsonArray(parts)
    } else {
        JsonPrimitive(content)
    }

    return OllamaChatMessage(
        role = role.toOllamaRole(),
        content = messageContent,
        name = name,
        toolCalls = toolCalls.ifEmpty { null }?.map { it.toOllama() },
        toolCallId = toolCallId
    )
}

private fun ChatMessageRole.toOllamaRole(): String = when (this) {
    ChatMessageRole.SYSTEM -> "system"
    ChatMessageRole.USER -> "user"
    ChatMessageRole.ASSISTANT -> "assistant"
    ChatMessageRole.TOOL -> "tool"
}

private fun FunctionToolCall.toOllama(): OllamaToolCall = OllamaToolCall(
    id = id,
    function = OllamaFunctionCall(
        name = name,
        arguments = arguments
    )
)

private fun FunctionTool.toOllama(): OllamaTool = OllamaTool(
    function = OllamaFunction(
        name = name,
        description = description,
        parameters = parameters
    )
)

private fun ResponseFormat.toOllama() = OllamaResponseFormat(
        type = type,
        jsonSchema = jsonSchema
    )

fun CompletionRequest.toOllama(streaming: Boolean = true): OllamaCompletionRequest =
    OllamaCompletionRequest(
        model = model,
        prompt = prompt,
        temperature = temperature,
        topP = topP,
        maxTokens = maxTokens,
        stop = stop.ifEmpty { null },
        stream = streaming,
        echo = echo
    )

fun EmbeddingRequest.toOllama(): OllamaEmbeddingRequest = OllamaEmbeddingRequest(
    model = model,
    input = input,
    dimensions = dimensions
)

fun OllamaModelData.toModelInfo(): ModelInfo {
    val id = id
    return ModelInfo(
        id = id,
        name = id,
        ownedBy = ownedBy,
        capabilities = inferOllamaCapabilities(id)
    )
}

private fun inferOllamaCapabilities(modelId: String): ModelCapabilities {
    val lower = modelId.lowercase()
    val isEmbedding = lower.contains("embed")
    return ModelCapabilities(
        supportsChat = !isEmbedding,
        supportsCompletion = !isEmbedding,
        supportsVision = lower.contains("vision") || lower.contains("llava") || lower.contains("bakllava"),
        supportsTools = !isEmbedding,
        supportsStreaming = true,
        supportsJsonResponse = !isEmbedding,
        supportsEmbedding = isEmbedding,
        supportsModeration = false
    )
}

fun OllamaChatStreamChunk.toChatResponseChunk(): ChatResponseChunk {
    val choice = choices.firstOrNull()
    val delta = choice?.delta
    return ChatResponseChunk(
        id = id,
        content = delta?.content ?: "",
        finishReason = choice?.finishReason?.toFinishReason(),
        toolCalls = delta?.toolCalls?.map { it.toToolCallDelta() } ?: emptyList(),
        usage = usage?.toUsage() ?: Usage(),
        model = model
    )
}

private fun String?.toFinishReason(): FinishReason? = when (this) {
    "stop" -> FinishReason.STOP
    "length" -> FinishReason.LENGTH
    "tool_calls" -> FinishReason.TOOL_CALLS
    else -> null
}

private fun OllamaToolCallDelta.toToolCallDelta(): FunctionToolCallDelta = FunctionToolCallDelta(
    index = index,
    id = id,
    name = function?.name,
    arguments = function?.arguments ?: ""
)

fun OllamaCompletionStreamChunk.toCompletionResponseChunk(): CompletionResponseChunk {
    val choice = choices.firstOrNull()
    return CompletionResponseChunk(
        id = id,
        text = choice?.text ?: "",
        finishReason = choice?.finishReason?.toFinishReason(),
        usage = usage?.toUsage() ?: Usage(),
        model = model
    )
}

fun OllamaUsage?.toUsage(): Usage = Usage(
    promptTokens = this?.promptTokens ?: 0,
    completionTokens = this?.completionTokens ?: 0,
    totalTokens = this?.totalTokens ?: 0
)

fun OllamaEmbeddingResponse.toEmbeddingResponse(): EmbeddingResponse =
    EmbeddingResponse(
        data = data.map { EmbeddingData(index = it.index, embedding = it.embedding) },
        model = model,
        usage = usage.toUsage()
    )
