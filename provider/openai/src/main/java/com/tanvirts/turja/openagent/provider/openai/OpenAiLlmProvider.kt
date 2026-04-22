package com.tanvirts.turja.openagent.provider.openai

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
import com.tanvirts.turja.openagent.provider.openai.api.OpenAiApiService
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatStreamChunk
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiCompletionRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.openai.mapper.toChatResponseChunk
import com.tanvirts.turja.openagent.provider.openai.mapper.toCompletionResponseChunk
import com.tanvirts.turja.openagent.provider.openai.mapper.toEmbeddingResponse
import com.tanvirts.turja.openagent.provider.openai.mapper.toModelInfo
import com.tanvirts.turja.openagent.provider.openai.mapper.toModerationResponse
import com.tanvirts.turja.openagent.provider.openai.mapper.toOpenAi
import com.tanvirts.turja.openagent.provider.openai.streaming.OpenAiSseParser
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Singleton
class OpenAiLlmProvider(
    private val apiService: OpenAiApiService,
    private val sseParser: OpenAiSseParser,
    private val json: Json,
    private val baseUrl: String,
    private val streamClient: OkHttpClient
) : LlmProvider {

    override suspend fun listModels(): List<ModelInfo> {
        return apiService.listModels().data.map { it.toModelInfo() }
    }

    override fun chat(request: ChatRequest): Flow<ChatResponseChunk> {
        val openAiRequest = request.toOpenAi(streaming = true)
        val requestBody = json.encodeToString(serializer<OpenAiChatRequest>(), openAiRequest)

        return sseParser.stream(
            url = "${baseUrl.ensureTrailingSlash()}v1/chat/completions",
            requestBody = requestBody,
            parser = { chunkJson ->
                runCatching {
                    val chunk = json.decodeFromString<OpenAiChatStreamChunk>(chunkJson)
                    chunk.toChatResponseChunk()
                }.getOrNull()
            }
        )
    }

    override fun complete(request: CompletionRequest): Flow<CompletionResponseChunk> {
        val openAiRequest = request.toOpenAi(streaming = true)
        val requestBody = json.encodeToString(serializer<OpenAiCompletionRequest>(), openAiRequest)

        return sseParser.stream(
            url = "${baseUrl.ensureTrailingSlash()}v1/completions",
            requestBody = requestBody,
            parser = { chunkJson ->
                runCatching {
                    val chunk = json.decodeFromString<OpenAiCompletionStreamChunk>(chunkJson)
                    chunk.toCompletionResponseChunk()
                }.getOrNull()
            }
        )
    }

    override suspend fun embed(request: EmbeddingRequest): EmbeddingResponse {
        return apiService.embeddings(request.toOpenAi()).toEmbeddingResponse()
    }

    override suspend fun moderate(request: ModerationRequest): ModerationResponse {
        return apiService.moderations(request.toOpenAi()).toModerationResponse()
    }

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"
}
