package com.tanvirts.turja.openagent.provider.anthropic.api

import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessagesRequest
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicMessagesResponse
import com.tanvirts.turja.openagent.provider.anthropic.dto.AnthropicModelListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AnthropicApiService {

    @GET("v1/models")
    suspend fun listModels(
        @Query("limit") limit: Int = 100
    ): AnthropicModelListResponse

    @POST("v1/messages")
    suspend fun createMessage(
        @Body request: AnthropicMessagesRequest
    ): AnthropicMessagesResponse
}
