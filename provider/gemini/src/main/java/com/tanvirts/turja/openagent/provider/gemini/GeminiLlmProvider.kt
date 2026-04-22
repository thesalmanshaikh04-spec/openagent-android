package com.tanvirts.turja.openagent.provider.gemini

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
import com.tanvirts.turja.openagent.provider.gemini.api.GeminiApiService
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerateRequest
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerateResponse
import com.tanvirts.turja.openagent.provider.gemini.mapper.toChatResponseChunk
import com.tanvirts.turja.openagent.provider.gemini.mapper.toGemini
import com.tanvirts.turja.openagent.provider.gemini.mapper.toModelInfo
import com.tanvirts.turja.openagent.provider.gemini.streaming.GeminiSseParser
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Singleton
class GeminiLlmProvider(
    private val apiService: GeminiApiService,
    private val sseParser: GeminiSseParser,
    private val json: Json,
    private val baseUrl: String,
    private val streamClient: OkHttpClient
) : LlmProvider {

    override suspend fun listModels(): List<ModelInfo> {
        return try {
            apiService.listModels().models.map { it.toModelInfo() }
        } catch (_: Exception) {
            getHardcodedModels()
        }
    }

    override fun chat(request: ChatRequest): Flow<ChatResponseChunk> {
        val geminiRequest = request.toGemini()
        val requestBody = json.encodeToString(serializer<GeminiGenerateRequest>(), geminiRequest)
        val model = request.model
        val url = buildStreamUrl(model)

        return sseParser.stream(
            url = url,
            requestBody = requestBody,
            parser = { data ->
                runCatching {
                    val response = json.decodeFromString<GeminiGenerateResponse>(data)
                    response.toChatResponseChunk(model)
                }.getOrNull()
            }
        )
    }

    override fun complete(request: CompletionRequest): Flow<CompletionResponseChunk> {
        val chatRequest = com.tanvirts.turja.openagent.provider.api.model.ChatRequest(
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
        )
        val geminiRequest = chatRequest.toGemini()
        val requestBody = json.encodeToString(serializer<GeminiGenerateRequest>(), geminiRequest)
        val model = request.model
        val url = buildStreamUrl(model)

        return sseParser.stream(
            url = url,
            requestBody = requestBody,
            parser = { data ->
                runCatching {
                    val response = json.decodeFromString<GeminiGenerateResponse>(data)
                    val chatChunk = response.toChatResponseChunk(model)
                    CompletionResponseChunk(
                        id = chatChunk.id,
                        text = chatChunk.content,
                        finishReason = chatChunk.finishReason,
                        usage = chatChunk.usage,
                        model = chatChunk.model
                    )
                }.getOrNull()
            }
        )
    }

    override suspend fun embed(request: EmbeddingRequest): EmbeddingResponse {
        throw UnsupportedOperationException("Gemini provider does not implement embedding via this method. Use embedContent endpoint directly.")
    }

    override suspend fun moderate(request: ModerationRequest): ModerationResponse {
        throw UnsupportedOperationException("Gemini does not support moderation endpoint")
    }

    private fun buildStreamUrl(model: String): String {
        val base = baseUrl.ensureTrailingSlash()
        return "${base}v1beta/models/${model}:streamGenerateContent?alt=sse"
    }

    private fun getHardcodedModels(): List<ModelInfo> = listOf(
        ModelInfo(
            id = "gemini-2.5-flash",
            name = "Gemini 2.5 Flash",
            ownedBy = "google",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        ),
        ModelInfo(
            id = "gemini-2.5-pro",
            name = "Gemini 2.5 Pro",
            ownedBy = "google",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        ),
        ModelInfo(
            id = "gemini-2.0-flash",
            name = "Gemini 2.0 Flash",
            ownedBy = "google",
            capabilities = com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities(
                supportsChat = true,
                supportsVision = true,
                supportsTools = true,
                supportsStreaming = true,
                supportsJsonResponse = true
            )
        ),
        ModelInfo(
            id = "gemini-1.5-pro",
            name = "Gemini 1.5 Pro",
            ownedBy = "google",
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
