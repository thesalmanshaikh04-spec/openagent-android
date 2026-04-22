package com.tanvirts.turja.openagent.provider.openai.api

import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiChatResponse
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiCompletionRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiCompletionResponse
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiEmbeddingRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiEmbeddingResponse
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiModelListResponse
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiModerationRequest
import com.tanvirts.turja.openagent.provider.openai.dto.OpenAiModerationResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface OpenAiApiService {

    @GET("v1/models")
    suspend fun listModels(): OpenAiModelListResponse

    @POST("v1/chat/completions")
    suspend fun chatCompletions(@Body request: OpenAiChatRequest): OpenAiChatResponse

    @POST("v1/completions")
    suspend fun completions(@Body request: OpenAiCompletionRequest): OpenAiCompletionResponse

    @POST("v1/embeddings")
    suspend fun embeddings(@Body request: OpenAiEmbeddingRequest): OpenAiEmbeddingResponse

    @POST("v1/moderations")
    suspend fun moderations(@Body request: OpenAiModerationRequest): OpenAiModerationResponse
}
