package com.tanvirts.turja.openagent.provider.ollama.api

import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaChatResponse
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaCompletionRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaEmbeddingRequest
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaEmbeddingResponse
import com.tanvirts.turja.openagent.provider.ollama.dto.OllamaModelListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface OllamaApiService {

    @GET("v1/models")
    suspend fun listModels(): OllamaModelListResponse

    @POST("v1/chat/completions")
    suspend fun chatCompletions(@Body request: OllamaChatRequest): OllamaChatResponse

    @POST("v1/completions")
    suspend fun completions(@Body request: OllamaCompletionRequest): com.tanvirts.turja.openagent.provider.ollama.dto.OllamaCompletionStreamChunk

    @POST("v1/embeddings")
    suspend fun embeddings(@Body request: OllamaEmbeddingRequest): OllamaEmbeddingResponse
}
