package com.tanvirts.turja.openagent.provider.ollama

import com.tanvirts.turja.openagent.provider.api.LlmProvider
import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.ChatResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.CompletionRequest
import com.tanvirts.turja.openagent.provider.api.model.CompletionResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingRequest
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingResponse
import com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities
import com.tanvirts.turja.openagent.provider.api.model.ModelInfo
import com.tanvirts.turja.openagent.provider.api.model.ModerationRequest
import com.tanvirts.turja.openagent.provider.api.model.ModerationResponse
import com.tanvirts.turja.openagent.provider.ollama.api.OllamaApiService
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatStreamChunk
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaCompletionRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.ollama.mapper.toChatResponseChunk
import com.tanvirts.turja.openagent.provider.ollama.mapper.toCompletionResponseChunk
import com.tanvirts.turja.openagent.provider.ollama.mapper.toEmbeddingResponse
import com.tanvirts.turja.openagent.provider.ollama.mapper.toModelInfo
import com.tanvirts.turja.openagent.provider.ollama.mapper.toOllama
import com.tanvirts.turja.openagent.provider.ollama.streaming.OllamaSseParser
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Singleton
class OllamaLlmProvider(
    private val apiService: OllamaApiService,
    private val sseParser: OllamaSseParser,
    private val json: Json,
    private val baseUrl: String,
    private val streamClient: OkHttpClient
) : LlmProvider {

    override suspend fun listModels(): List<ModelInfo> {
        return try {
            apiService.listModels().data.map { it.toModelInfo() }
        } catch (_: Exception) {
            FALLBACK_MODELS
        }
    }

    override fun chat(request: ChatRequest): Flow<ChatResponseChunk> {
        val ollamaRequest = request.toOllama(streaming = true)
        val requestBody = json.encodeToString(serializer<OllamaChatRequest>(), ollamaRequest)

        return sseParser.stream(
            url = "${baseUrl.ensureTrailingSlash()}v1/chat/completions",
            requestBody = requestBody,
            parser = { chunkJson ->
                runCatching {
                    val chunk = json.decodeFromString<OllamaChatStreamChunk>(chunkJson)
                    chunk.toChatResponseChunk()
                }.getOrNull()
            }
        )
    }

    override fun complete(request: CompletionRequest): Flow<CompletionResponseChunk> {
        val ollamaRequest = request.toOllama(streaming = true)
        val requestBody = json.encodeToString(serializer<OllamaCompletionRequest>(), ollamaRequest)

        return sseParser.stream(
            url = "${baseUrl.ensureTrailingSlash()}v1/completions",
            requestBody = requestBody,
            parser = { chunkJson ->
                runCatching {
                    val chunk = json.decodeFromString<OllamaCompletionStreamChunk>(chunkJson)
                    chunk.toCompletionResponseChunk()
                }.getOrNull()
            }
        )
    }

    override suspend fun embed(request: EmbeddingRequest): EmbeddingResponse {
        return apiService.embeddings(request.toOllama()).toEmbeddingResponse()
    }

    override suspend fun moderate(request: ModerationRequest): ModerationResponse {
        throw UnsupportedOperationException("Ollama does not support moderation")
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"

    companion object {
        private val FALLBACK_MODELS = listOf(
            ModelInfo(
                id = "llama3.2",
                name = "Llama 3.2",
                ownedBy = "meta",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = true,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "llama3.2-vision",
                name = "Llama 3.2 Vision",
                ownedBy = "meta",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = true,
                    supportsTools = true,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "mistral",
                name = "Mistral",
                ownedBy = "mistral",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = true,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "gemma2",
                name = "Gemma 2",
                ownedBy = "google",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = false,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "nomic-embed-text",
                name = "Nomic Embed Text",
                ownedBy = "nomic",
                capabilities = ModelCapabilities(
                    supportsChat = false,
                    supportsCompletion = false,
                    supportsVision = false,
                    supportsTools = false,
                    supportsStreaming = false,
                    supportsJsonResponse = false,
                    supportsEmbedding = true,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "phi3",
                name = "Phi 3",
                ownedBy = "microsoft",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = false,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "qwen2.5",
                name = "Qwen 2.5",
                ownedBy = "alibaba",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = true,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "deepseek-r1",
                name = "DeepSeek R1",
                ownedBy = "deepseek",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = false,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            ),
            ModelInfo(
                id = "codellama",
                name = "Code Llama",
                ownedBy = "meta",
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = false,
                    supportsTools = false,
                    supportsStreaming = true,
                    supportsJsonResponse = true,
                    supportsEmbedding = false,
                    supportsModeration = false
                )
            )
        )
    }
}
