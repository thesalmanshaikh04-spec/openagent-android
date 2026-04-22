package com.tanvirts.turja.openagent.core.testing.provider

import com.tanvirts.turja.openagent.provider.api.LlmProvider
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
import com.tanvirts.turja.openagent.provider.api.model.ModelCapabilities
import com.tanvirts.turja.openagent.provider.api.model.ModelInfo
import com.tanvirts.turja.openagent.provider.api.model.ModerationRequest
import com.tanvirts.turja.openagent.provider.api.model.ModerationResponse
import com.tanvirts.turja.openagent.provider.api.model.ModerationResult
import com.tanvirts.turja.openagent.provider.api.model.Usage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class FakeLlmProvider @Inject constructor() : LlmProvider {

    var streamingDelayMs: Long = DEFAULT_STREAMING_DELAY_MS
    var cannedResponse: String = DEFAULT_RESPONSE
    var shouldFail: Boolean = false
    var failureMessage: String = "Fake provider error"

    override suspend fun listModels(): List<ModelInfo> {
        guard()
        return FAKE_MODELS
    }

    override fun chat(request: ChatRequest): Flow<ChatResponseChunk> = flow {
        guard()
        val responseText = buildChatResponse(request)
        val words = responseResponseChunks(responseText, request.model)
        for (chunk in words) {
            emit(chunk)
            delay(streamingDelayMs)
        }
    }

    override fun complete(request: CompletionRequest): Flow<CompletionResponseChunk> = flow {
        guard()
        val responseText = "$cannedResponse (completion for: ${request.prompt.take(50)})"
        val words = responseText.split(" ")
        for ((index, word) in words.withIndex()) {
            val isLast = index == words.lastIndex
            emit(
                CompletionResponseChunk(
                    id = "fake-comp-${index}",
                    text = if (isLast) word else "$word ",
                    finishReason = if (isLast) FinishReason.STOP else null,
                    usage = if (isLast) Usage(
                        promptTokens = request.prompt.split(" ").size,
                        completionTokens = words.size,
                        totalTokens = request.prompt.split(" ").size + words.size
                    ) else Usage(),
                    model = request.model
                )
            )
            delay(streamingDelayMs)
        }
    }

    override suspend fun embed(request: EmbeddingRequest): EmbeddingResponse {
        guard()
        return EmbeddingResponse(
            data = request.input.mapIndexed { index, _ ->
                EmbeddingData(
                    index = index,
                    embedding = List(EMBEDDING_DIMENSIONS) { Random.nextFloat() }
                )
            },
            model = request.model,
            usage = Usage(
                promptTokens = request.input.sumOf { it.split(" ").size },
                completionTokens = 0,
                totalTokens = request.input.sumOf { it.split(" ").size }
            )
        )
    }

    override suspend fun moderate(request: ModerationRequest): ModerationResponse {
        guard()
        return ModerationResponse(
            results = request.input.map { ModerationResult() },
            model = request.model ?: "fake-moderation"
        )
    }

    private fun buildChatResponse(request: ChatRequest): String {
        val lastUserMessage = request.messages.lastOrNull { it.role == ChatMessageRole.USER }?.content
            ?: "Hello"
        return when {
            lastUserMessage.lowercase().contains("hello") -> "Hello! I'm a fake AI assistant. How can I help you today?"
            lastUserMessage.lowercase().contains("code") -> "Here's an example:\n```kotlin\nfun main() {\n    println(\"Hello, World!\")\n}\n```\nThis is a simple Kotlin program."
            lastUserMessage.lowercase().contains("explain") -> "Great question! Let me break this down for you. The concept works by processing input data through a series of transformations. Each step builds upon the previous one, creating a pipeline that produces the final output."
            lastUserMessage.lowercase().contains("list") -> "Here are some items:\n1. First item\n2. Second item\n3. Third item\n4. Fourth item\n5. Fifth item\n\nLet me know if you need more details on any of these."
            else -> "$cannedResponse (responding to: \"${lastUserMessage.take(80)}\")"
        }
    }

    private fun responseResponseChunks(text: String, model: String): List<ChatResponseChunk> {
        val words = text.split(" ")
        return words.mapIndexed { index, word ->
            val isLast = index == words.lastIndex
            ChatResponseChunk(
                id = "fake-chat-${System.currentTimeMillis()}",
                content = if (isLast) word else "$word ",
                finishReason = if (isLast) FinishReason.STOP else null,
                usage = if (isLast) Usage(
                    promptTokens = 10,
                    completionTokens = words.size,
                    totalTokens = 10 + words.size
                ) else Usage(),
                model = model
            )
        }
    }

    private fun guard() {
        if (shouldFail) {
            throw IllegalStateException(failureMessage)
        }
    }

    companion object {
        const val DEFAULT_STREAMING_DELAY_MS = 30L
        const val DEFAULT_RESPONSE = "This is a fake response from the test provider. I can help you test the UI and integration flows."
        const val EMBEDDING_DIMENSIONS = 1536

        val FAKE_MODELS = listOf(
            ModelInfo(
                id = "fake-gpt-4",
                name = "Fake GPT-4",
                ownedBy = "test",
                contextWindow = 8192,
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsCompletion = true,
                    supportsVision = true,
                    supportsTools = true,
                    supportsStreaming = true,
                    supportsJsonResponse = true
                )
            ),
            ModelInfo(
                id = "fake-claude-3",
                name = "Fake Claude 3",
                ownedBy = "test",
                contextWindow = 200000,
                capabilities = ModelCapabilities(
                    supportsChat = true,
                    supportsVision = true,
                    supportsTools = true,
                    supportsStreaming = true
                )
            ),
            ModelInfo(
                id = "fake-embedding",
                name = "Fake Embedding",
                ownedBy = "test",
                contextWindow = 8191,
                capabilities = ModelCapabilities(
                    supportsChat = false,
                    supportsEmbedding = true
                )
            ),
            ModelInfo(
                id = "fake-moderation",
                name = "Fake Moderation",
                ownedBy = "test",
                capabilities = ModelCapabilities(
                    supportsModeration = true
                )
            )
        )
    }
}
