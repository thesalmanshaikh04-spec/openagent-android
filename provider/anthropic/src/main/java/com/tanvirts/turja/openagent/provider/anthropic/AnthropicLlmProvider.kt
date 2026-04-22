package com.tanvirts.turja.openagent.provider.anthropic

import com.tanvirts.turja.openagent.provider.api.LlmProvider
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.ChatResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.CompletionRequest
import com.tanvirts.turja.openagent.provider.api.model.CompletionResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingRequest
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingResponse
import com.tanvirts.turja.openagent.provider.api.model.ModelInfo
import com.tanvirts.turja.openagent.provider.api.model.ModerationRequest
import com.tanvirts.turja.openagent.provider.api.model.ModerationResponse
import com.tanvirts.turja.openagent.provider.anthropic.api.AnthropicApiService
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessagesRequest
import com.tanvirts.turja.openagent.provider.anthropic.mapper.parseAnthropicStreamEvent
import com.tanvirts.turja.openagent.provider.anthropic.mapper.toAnthropic
import com.tanvirts.turja.openagent.provider.anthropic.mapper.toModelInfo
import com.tanvirts.turja.openagent.provider.anthropic.streaming.AnthropicSseParser
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Singleton
class AnthropicLlmProvider(
    private val apiService: AnthropicApiService,
    private val sseParser: AnthropicSseParser,
    private val json: Json,
    private val baseUrl: String,
    private val streamClient: OkHttpClient
) : LlmProvider {

    override suspend fun listModels(): List<ModelInfo> {
        return try {
            apiService.listModels().data.map { it.toModelInfo() }
        } catch (_: Exception) {
            getHardcodedModels()
        }
    }

    override fun chat(request: ChatRequest): Flow<ChatResponseChunk> {
        val anthropicRequest = request.toAnthropic()
        val requestBody = json.encodeToString(serializer<AnthropicMessagesRequest>(), anthropicRequest)

        return sseParser.stream(
            url = "${baseUrl.ensureTrailingSlash()}v1/messages",
            requestBody = requestBody,
            parser = { eventType, data ->
                runCatching {
                    parseAnthropicStreamEvent(eventType, data, json)
                }.getOrNull()
            }
        )
    }

    override fun complete(request: CompletionRequest): Flow<CompletionResponseChunk> {
        val anthropicRequest = com.tanvirts.turja.openagent.provider.api.model.ChatRequest(
            model = request.model,
            messages = listOf(
                com.tanvirts.turja.openagent.provider.api.model.ChatMessage(
                    role = com.tanvirts.turja.openagent.provider.api.model.ChatMessageRole.USER,
                    content = request.prompt
                )
            ),
            temperature = request.temperature,
            topP = request.topP,
            maxTokens = request.maxTokens,
            stream = true
        ).toAnthropic()
        val requestBody = json.encodeToString(serializer<AnthropicMessagesRequest>(), anthropicRequest)

        return sseParser.stream(
            url = "${baseUrl.ensureTrailingSlash()}v1/messages",
            requestBody = requestBody,
            parser = { eventType, data ->
                runCatching {
                    val chatChunk = parseAnthropicStreamEvent(eventType, data, json)
                    chatChunk?.let {
                        CompletionResponseChunk(
                            id = it.id,
                            text = it.content,
                            finishReason = it.finishReason,
                            usage = it.usage,
                            model = it.model
                        )
                    }
                }.getOrNull()
            }
        )
    }

    override suspend fun embed(request: EmbeddingRequest): EmbeddingResponse {
        throw UnsupportedOperationException("Anthropic does not support embeddings")
    }

    override suspend fun moderate(request: ModerationRequest): ModerationResponse {
        throw UnsupportedOperationException("Anthropic does not support moderation")
    }

    private fun getHardcodedModels(): List<ModelInfo> = listOf(
        ModelInfo(
            id = "claude-sonnet-4-20250514",
            name = "Claude Sonnet 4",
            ownedBy = "anthropic",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        ),
        ModelInfo(
            id = "claude-opus-4-20250514",
            name = "Claude Opus 4",
            ownedBy = "anthropic",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        ),
        ModelInfo(
            id = "claude-3-5-sonnet-20241022",
            name = "Claude 3.5 Sonnet",
            ownedBy = "anthropic",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        ),
        ModelInfo(
            id = "claude-3-5-haiku-20241022",
            name = "Claude 3.5 Haiku",
            ownedBy = "anthropic",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        )
    )

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"
}
