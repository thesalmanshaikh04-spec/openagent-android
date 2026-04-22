package com.tanvirts.turja.openagent.provider.gemini.api

import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerateRequest
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiGenerateResponse
import com.tanvirts.turja.openagent.provider.gemini.dto.GeminiModelListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GeminiApiService {

    @GET("v1beta/models")
    suspend fun listModels(
        @Query("pageSize") pageSize: Int = 100
    ): GeminiModelListResponse

    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Body request: GeminiGenerateRequest
    ): GeminiGenerateResponse
}
