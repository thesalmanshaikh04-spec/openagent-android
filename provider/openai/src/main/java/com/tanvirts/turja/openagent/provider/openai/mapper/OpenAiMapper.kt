package com.tanvirts.turja.openagent.provider.openai.mapper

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
import com.tanvirts.turja.openagent.provider.api.model.ModerationRequest
import com.tanvirts.turja.openagent.provider.api.model.ModerationResponse
import com.tanvirts.turja.openagent.provider.api.model.ModerationResult
import com.tanvirts.turja.openagent.provider.api.model.ResponseFormat
import com.tanvirts.turja.openagent.provider.api.model.Usage
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatMessage
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatStreamChunk
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiCompletionRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiEmbeddingRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiEmbeddingResponse
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiFunction
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiFunctionCall
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiModelData
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiModerationRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiModerationResponse
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiResponseFormat
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiStreamOptions
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiTool
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiToolCall
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiToolCallDelta
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiUsage
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun ChatRequest.toOpenAi(streaming: Boolean = true): OpenAiChatRequest = OpenAiChatRequest(
    model = model,
    messages = messages.map { it.toOpenAi() },
    temperature = temperature,
    topP = topP,
    maxTokens = maxTokens,
    stop = stop.ifEmpty { null },
    stream = streaming,
    tools = tools.ifEmpty { null }?.map { it.toOpenAi() },
    responseFormat = responseFormat?.toOpenAi(),
    seed = seed,
    streamOptions = if (streaming) OpenAiStreamOptions(includeUsage = true) else null
)

private fun ChatMessage.toOpenAi(): OpenAiChatMessage {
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

    return OpenAiChatMessage(
        role = role.toOpenAiRole(),
        content = messageContent,
        name = name,
        toolCalls = toolCalls.ifEmpty { null }?.map { it.toOpenAi() },
        toolCallId = toolCallId
    )
}

private fun ChatMessageRole.toOpenAiRole(): String = when (this) {
    ChatMessageRole.SYSTEM -> "system"
    ChatMessageRole.USER -> "user"
    ChatMessageRole.ASSISTANT -> "assistant"
    ChatMessageRole.TOOL -> "tool"
}

private fun FunctionToolCall.toOpenAi(): OpenAiToolCall = OpenAiToolCall(
    id = id,
    function = OpenAiFunctionCall(
        name = name,
        arguments = arguments
    )
)

private fun FunctionTool.toOpenAi(): OpenAiTool = OpenAiTool(
    function = OpenAiFunction(
        name = name,
        description = description,
        parameters = parameters
    )
)

private fun ResponseFormat.toOpenAi(): OpenAiResponseFormat = OpenAiResponseFormat(
    type = type,
    jsonSchema = jsonSchema
)

fun CompletionRequest.toOpenAi(streaming: Boolean = true): OpenAiCompletionRequest =
    OpenAiCompletionRequest(
        model = model,
        prompt = prompt,
        temperature = temperature,
        topP = topP,
        maxTokens = maxTokens,
        stop = stop.ifEmpty { null },
        stream = streaming,
        echo = echo,
        streamOptions = if (streaming) OpenAiStreamOptions(includeUsage = true) else null
    )

fun EmbeddingRequest.toOpenAi(): OpenAiEmbeddingRequest = OpenAiEmbeddingRequest(
    model = model,
    input = input,
    dimensions = dimensions
)

fun ModerationRequest.toOpenAi(): OpenAiModerationRequest = OpenAiModerationRequest(
    model = model,
    input = input
)

fun OpenAiModelData.toModelInfo(): ModelInfo {
    val id = id
    return ModelInfo(
        id = id,
        name = id,
        ownedBy = ownedBy,
        capabilities = inferCapabilities(id)
    )
}

private fun inferCapabilities(modelId: String): ModelCapabilities {
    val lower = modelId.lowercase()
    return ModelCapabilities(
        supportsChat = !lower.contains("embed") && !lower.contains("dall") && !lower.contains("whisper") && !lower.contains("tts") && !lower.contains("moderation"),
        supportsCompletion = lower.contains("gpt-3") || lower.contains("davinci") || lower.contains("babbage"),
        supportsVision = lower.contains("vision") || lower.contains("gpt-4o") || lower.contains("gpt-4-turbo") || lower == "gpt-4",
        supportsTools = !lower.contains("embed") && !lower.contains("dall") && !lower.contains("whisper") && !lower.contains("tts") && !lower.contains("moderation") && !lower.contains("instruct"),
        supportsStreaming = true,
        supportsJsonResponse = !lower.contains("embed") && !lower.contains("dall") && !lower.contains("whisper") && !lower.contains("tts") && !lower.contains("moderation"),
        supportsEmbedding = lower.contains("embed") || lower.contains("text-embedding"),
        supportsModeration = lower.contains("moderation")
    )
}

fun OpenAiChatStreamChunk.toChatResponseChunk(): ChatResponseChunk {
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

private fun OpenAiToolCallDelta.toToolCallDelta(): FunctionToolCallDelta = FunctionToolCallDelta(
    index = index,
    id = id,
    name = function?.name,
    arguments = function?.arguments ?: ""
)

fun OpenAiCompletionStreamChunk.toCompletionResponseChunk(): CompletionResponseChunk {
    val choice = choices.firstOrNull()
    return CompletionResponseChunk(
        id = id,
        text = choice?.text ?: "",
        finishReason = choice?.finishReason?.toFinishReason(),
        usage = usage?.toUsage() ?: Usage(),
        model = model
    )
}

fun OpenAiUsage?.toUsage(): Usage = Usage(
    promptTokens = this?.promptTokens ?: 0,
    completionTokens = this?.completionTokens ?: 0,
    totalTokens = this?.totalTokens ?: 0
)

fun OpenAiEmbeddingResponse.toEmbeddingResponse(): EmbeddingResponse =
    EmbeddingResponse(
        data = data.map { EmbeddingData(index = it.index, embedding = it.embedding) },
        model = model,
        usage = usage.toUsage()
    )

fun OpenAiModerationResponse.toModerationResponse(): ModerationResponse =
    ModerationResponse(
        results = results.map {
            ModerationResult(
                flagged = it.flagged,
                categories = it.categories,
                categoryScores = it.categoryScores
            )
        },
        model = model
    )
