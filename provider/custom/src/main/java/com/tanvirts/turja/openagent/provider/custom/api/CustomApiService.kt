package com.tanvirts.turja.openagent.provider.custom.api

import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomChatStreamChunk
import com.tanvirts.turja.openagent.provider.custom.dto.CustomCompletionRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomCompletionStreamChunk
import com.tanvirts.turja.openagent.provider.custom.dto.CustomEmbeddingRequest
import com.tanvirts.turja.openagent.provider.custom.dto.CustomEmbeddingResponse
import com.tanvirts.turja.openagent.provider.custom.dto.CustomModelListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface CustomApiService {

    @GET
    suspend fun listModels(@Url url: String): CustomModelListResponse

    @POST
    suspend fun chatCompletions(
        @Url url: String,
        @Body request: CustomChatRequest
    ): CustomChatStreamChunk

    @POST
    suspend fun completions(
        @Url url: String,
        @Body request: CustomCompletionRequest
    ): CustomCompletionStreamChunk

    @POST
    suspend fun embeddings(
        @Url url: String,
        @Body request: CustomEmbeddingRequest
    ): CustomEmbeddingResponse
}
