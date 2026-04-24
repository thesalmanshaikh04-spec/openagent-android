package com.tanvirts.turja.openagent.provider.gemini.mapper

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
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiContent
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiFunctionDeclaration
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerateRequest
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerateResponse
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerationConfig
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiInlineData
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiModelData
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiPart
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiToolDeclaration
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiUsageMetadata

fun ChatRequest.toGemini(): GeminiGenerateRequest {
    val systemMessage = messages.find { it.role == ChatMessageRole.SYSTEM }
    val nonSystemMessages = messages.filter { it.role != ChatMessageRole.SYSTEM }

    val systemInstruction = systemMessage?.let {
        GeminiContent(
            role = "system",
            parts = listOf(GeminiPart(text = it.content))
        )
    }

    val generationConfig = GeminiGenerationConfig(
        temperature = temperature,
        topP = topP,
        maxOutputTokens = maxTokens,
        stopSequences = stop.ifEmpty { null }
    )

    return GeminiGenerateRequest(
        contents = nonSystemMessages.map { it.toGemini() },
        systemInstruction = systemInstruction,
        generationConfig = generationConfig,
        tools = tools.ifEmpty { null }?.let { toolList ->
            listOf(
                GeminiToolDeclaration(
                    functionDeclarations = toolList.map { it.toGemini() }
                )
            )
        }
    )
}

private fun ChatMessage.toGemini(): GeminiContent {
    val geminiRole = when (role) {
        ChatMessageRole.USER -> "user"
        ChatMessageRole.ASSISTANT -> "model"
        ChatMessageRole.SYSTEM -> "user"
        ChatMessageRole.TOOL -> "function"
    }

    val parts = mutableListOf<GeminiPart>()

    if (role == ChatMessageRole.TOOL) {
        parts.add(
            GeminiPart(
                functionResponse = com.tanvirts.turja.openagent.provider.gemini.dto.GeminiFunctionResponse(
                    name = name ?: "",
                    response = kotlinx.serialization.json.buildJsonObject {
                        put("result", kotlinx.serialization.json.JsonPrimitive(content))
                    }
                )
            )
        )
    } else if (toolCalls.isNotEmpty()) {
        toolCalls.forEach { tc ->
            val args = try {
                kotlinx.serialization.json.Json.decodeFromString<kotlinx.serialization.json.JsonObject>(tc.arguments)
            } catch (_: Exception) {
                kotlinx.serialization.json.JsonObject(emptyMap())
            }
            parts.add(
                GeminiPart(
                    functionCall = com.tanvirts.turja.openagent.provider.gemini.dto.GeminiFunctionCall(
                        name = tc.name,
                        args = args
                    )
                )
            )
        }
    } else {
        if (content.isNotEmpty()) {
            parts.add(GeminiPart(text = content))
        }
        images.forEach { img ->
            val b64 = img.base64
            if (b64 != null) {
                parts.add(
                    GeminiPart(
                        inlineData = GeminiInlineData(
                            mimeType = img.mimeType,
                            data = b64
                        )
                    )
                )
            }
        }
    }

    return GeminiContent(
        role = geminiRole,
        parts = parts
    )
}

private fun FunctionTool.toGemini(): GeminiFunctionDeclaration = GeminiFunctionDeclaration(
    name = name,
    description = description,
    parameters = parameters
)

fun GeminiGenerateResponse.toChatResponseChunk(model: String = ""): ChatResponseChunk {
    val candidate = candidates.firstOrNull()
    val textPart = candidate?.content?.parts?.firstOrNull { it.text != null }
    val functionCallParts = candidate?.content?.parts?.filter { it.functionCall != null } ?: emptyList()

    return ChatResponseChunk(
        id = "",
        content = textPart?.text ?: "",
        finishReason = candidate?.finishReason.toFinishReason(),
        toolCalls = functionCallParts.mapIndexed { index, part ->
            FunctionToolCallDelta(
                index = index,
                id = "",
                name = part.functionCall?.name ?: "",
                arguments = part.functionCall?.args.toString()
            )
        },
        usage = usageMetadata?.toUsage() ?: Usage(),
        model = model
    )
}

private fun String?.toFinishReason(): FinishReason? = when (this) {
    "STOP" -> FinishReason.STOP
    "MAX_TOKENS" -> FinishReason.LENGTH
    "SAFETY" -> FinishReason.CONTENT_FILTER
    "RECITATION" -> FinishReason.CONTENT_FILTER
    else -> null
}

fun GeminiUsageMetadata.toUsage(): Usage = Usage(
    promptTokens = promptTokenCount,
    completionTokens = candidatesTokenCount,
    totalTokens = totalTokenCount
)

fun GeminiModelData.toModelInfo(): ModelInfo {
    val modelId = name.removePrefix("models/")
    return ModelInfo(
        id = modelId,
        name = displayName.ifEmpty { modelId },
        ownedBy = "google",
        contextWindow = inputTokenLimit,
        capabilities = inferGeminiCapabilities(modelId)
    )
}

private fun inferGeminiCapabilities(modelId: String): ModelCapabilities {
    val lower = modelId.lowercase()
    return ModelCapabilities(
        supportsChat = !lower.contains("embedding") && !lower.contains("aqa"),
        supportsCompletion = false,
        supportsVision = lower.contains("vision") || lower.contains("pro") || lower.contains("flash") || lower.contains("gemini-1.5") || lower.contains("gemini-2"),
        supportsTools = !lower.contains("embedding") && !lower.contains("aqa"),
        supportsStreaming = !lower.contains("embedding") && !lower.contains("aqa"),
        supportsJsonResponse = !lower.contains("embedding") && !lower.contains("aqa"),
        supportsEmbedding = lower.contains("embedding"),
        supportsModeration = false
    )
}
