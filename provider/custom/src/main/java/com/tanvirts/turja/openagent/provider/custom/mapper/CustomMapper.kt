package com.tanvirts.turja.openagent.provider.custom.mapper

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
import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatMessage
import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatStreamChunk
import com.tanvirts.turja.openagent.provider.custom.dto.CustomCompletionRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.custom.dto.CustomEmbeddingRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomEmbeddingResponse
import com.tanvirts.turja.openagent.provider.custom.dto.CustomFunction
import com.tanvirts.turja.openagent.provider.custom.dto.CustomFunctionCall
import com.tanvirts.turja.openagent.provider.custom.dto.CustomModelData
import com.tanvirts.turja.openagent.provider.custom.dto.CustomResponseFormat
import com.tanvirts.turja.openagent.provider.custom.dto.CustomTool
import com.tanvirts.turja.openagent.provider.custom.dto.CustomToolCall
import com.tanvirts.turja.openagent.provider.custom.dto.CustomToolCallDelta
import com.tanvirts.turja.openagent.provider.custom.dto.CustomUsage
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

fun ChatRequest.toCustom(streaming: Boolean = true): CustomChatRequest = CustomChatRequest(
    model = model,
    messages = messages.map { it.toCustom() },
    temperature = temperature,
    topP = topP,
    maxTokens = maxTokens,
    stop = stop.ifEmpty { null },
    stream = streaming,
    tools = tools.ifEmpty { null }?.map { it.toCustom() },
    responseFormat = responseFormat?.toCustom(),
    seed = seed
)

private fun ChatMessage.toCustom(): CustomChatMessage {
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

    return CustomChatMessage(
        role = role.toCustomRole(),
        content = messageContent,
        name = name,
        toolCalls = toolCalls.ifEmpty { null }?.map { it.toCustom() },
        toolCallId = toolCallId
    )
}

private fun ChatMessageRole.toCustomRole(): String = when (this) {
    ChatMessageRole.SYSTEM -> "system"
    ChatMessageRole.USER -> "user"
    ChatMessageRole.ASSISTANT -> "assistant"
    ChatMessageRole.TOOL -> "tool"
}

private fun FunctionToolCall.toCustom(): CustomToolCall = CustomToolCall(
    id = id,
    function = CustomFunctionCall(
        name = name,
        arguments = arguments
    )
)

private fun FunctionTool.toCustom(): CustomTool = CustomTool(
    function = CustomFunction(
        name = name,
        description = description,
        parameters = parameters
    )
)

private fun ResponseFormat.toCustom() = CustomResponseFormat(
        type = type,
        jsonSchema = jsonSchema
    )

fun CompletionRequest.toCustom(streaming: Boolean = true): CustomCompletionRequest =
    CustomCompletionRequest(
        model = model,
        prompt = prompt,
        temperature = temperature,
        topP = topP,
        maxTokens = maxTokens,
        stop = stop.ifEmpty { null },
        stream = streaming,
        echo = echo
    )

fun EmbeddingRequest.toCustom(): CustomEmbeddingRequest = CustomEmbeddingRequest(
    model = model,
    input = input,
    dimensions = dimensions
)

fun CustomModelData.toModelInfo(): ModelInfo = ModelInfo(
    id = id,
    name = id,
    ownedBy = ownedBy,
    capabilities = ModelCapabilities(
        supportsChat = true,
        supportsCompletion = true,
        supportsStreaming = true,
        supportsJsonResponse = true
    )
)

fun CustomChatStreamChunk.toChatResponseChunk(): ChatResponseChunk {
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
    "content_filter" -> FinishReason.CONTENT_FILTER
    else -> null
}

private fun CustomToolCallDelta.toToolCallDelta(): FunctionToolCallDelta = FunctionToolCallDelta(
    index = index,
    id = id,
    name = function?.name,
    arguments = function?.arguments ?: ""
)

fun CustomCompletionStreamChunk.toCompletionResponseChunk(): CompletionResponseChunk {
    val choice = choices.firstOrNull()
    return CompletionResponseChunk(
        id = id,
        text = choice?.text ?: "",
        finishReason = choice?.finishReason?.toFinishReason(),
        usage = usage?.toUsage() ?: Usage(),
        model = model
    )
}

fun CustomUsage?.toUsage(): Usage = Usage(
    promptTokens = this?.promptTokens ?: 0,
    completionTokens = this?.completionTokens ?: 0,
    totalTokens = this?.totalTokens ?: 0
)

fun CustomEmbeddingResponse.toEmbeddingResponse(): EmbeddingResponse =
    EmbeddingResponse(
        data = data.map { EmbeddingData(index = it.index, embedding = it.embedding) },
        model = model,
        usage = usage.toUsage()
    )
