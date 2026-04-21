package com.tanvirts.turja.openagent.provider.api

import com.tanvirts.turja.openagent.provider.api.model.ChatRequest
import com.tanvirts.turja.openagent.provider.api.model.ChatResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.CompletionRequest
import com.tanvirts.turja.openagent.provider.api.model.CompletionResponseChunk
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingRequest
import com.tanvirts.turja.openagent.provider.api.model.EmbeddingResponse
import com.tanvirts.turja.openagent.provider.api.model.ModelInfo
import com.tanvirts.turja.openagent.provider.api.model.ModerationRequest
import com.tanvirts.turja.openagent.provider.api.model.ModerationResponse
import kotlinx.coroutines.flow.Flow

interface LlmProvider {

    suspend fun listModels(): List<ModelInfo>

    fun chat(request: ChatRequest): Flow<ChatResponseChunk>

    fun complete(request: CompletionRequest): Flow<CompletionResponseChunk>

    suspend fun embed(request: EmbeddingRequest): EmbeddingResponse

    suspend fun moderate(request: ModerationRequest): ModerationResponse
}
