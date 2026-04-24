package com.tanvirts.turja.openagent.provider.custom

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
import com.tanvirts.turja.openagent.provider.custom.api.CustomApiService
import com.tanvirts.turja.openagent.provider.custom.config.CustomProviderConfig
import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatStreamChunk
import com.tanvirts.turja.openagent.provider.custom.dto.CustomCompletionRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.custom.mapper.toChatResponseChunk
import com.tanvirts.turja.openagent.provider.custom.mapper.toCompletionResponseChunk
import com.tanvirts.turja.openagent.provider.custom.mapper.toCustom
import com.tanvirts.turja.openagent.provider.custom.mapper.toEmbeddingResponse
import com.tanvirts.turja.openagent.provider.custom.mapper.toModelInfo
import com.tanvirts.turja.openagent.provider.custom.streaming.CustomSseParser
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Singleton
class CustomLlmProvider(
    private val apiService: CustomApiService,
    private val sseParser: CustomSseParser,
    private val json: Json,
    private val config: CustomProviderConfig,
    private val streamClient: OkHttpClient
) : LlmProvider {

    override suspend fun listModels(): List<ModelInfo> {
        return try {
            val url = buildFullUrl(config.modelsEndpoint)
            apiService.listModels(url).data.map { it.toModelInfo() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override fun chat(request: ChatRequest): Flow<ChatResponseChunk> {
        val customRequest = request.toCustom(streaming = true)
        val requestBody = json.encodeToString(serializer<CustomChatRequest>(), customRequest)
        val url = buildFullUrl(config.chatEndpoint)

        return sseParser.stream(
            url = url,
            requestBody = requestBody,
            parser = { chunkJson ->
                runCatching {
                    val chunk = json.decodeFromString<CustomChatStreamChunk>(chunkJson)
                    chunk.toChatResponseChunk()
                }.getOrNull()
            }
        )
    }

    override fun complete(request: CompletionRequest): Flow<CompletionResponseChunk> {
        val customRequest = request.toCustom(streaming = true)
        val requestBody = json.encodeToString(serializer<CustomCompletionRequest>(), customRequest)
        val url = buildFullUrl(config.completionsEndpoint)

        return sseParser.stream(
            url = url,
            requestBody = requestBody,
            parser = { chunkJson ->
                runCatching {
                    val chunk = json.decodeFromString<CustomCompletionStreamChunk>(chunkJson)
                    chunk.toCompletionResponseChunk()
                }.getOrNull()
            }
        )
    }

    override suspend fun embed(request: EmbeddingRequest): EmbeddingResponse {
        val url = buildFullUrl(config.embeddingsEndpoint)
        return apiService.embeddings(url, request.toCustom()).toEmbeddingResponse()
    }

    override suspend fun moderate(request: ModerationRequest): ModerationResponse {
        throw UnsupportedOperationException("Custom provider does not support moderation")
    }

    private fun buildFullUrl(endpoint: String): String {
        if (endpoint.isBlank()) return config.baseUrl.trimEnd('/')
        val base = config.baseUrl.trimEnd('/')
        val path = endpoint.trimStart('/')
        return "$base/$path"
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"
}
