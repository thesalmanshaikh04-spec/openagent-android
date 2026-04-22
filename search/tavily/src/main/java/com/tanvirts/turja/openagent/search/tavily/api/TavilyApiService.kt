package com.tanvirts.turja.openagent.search.tavily.api

import com.tanvirts.turja.openagent.search.tavily.dto.TavilyExtractRequest
import com.tanvirts.turja.openagent.search.tavily.dto.TavilyExtractResponse
import com.tanvirts.turja.openagent.search.tavily.dto.TavilySearchRequest
import com.tanvirts.turja.openagent.search.tavily.dto.TavilySearchResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface TavilyApiService {

    @POST("search")
    suspend fun search(@Body request: TavilySearchRequest): TavilySearchResponse

    @POST("extract")
    suspend fun extract(@Body request: TavilyExtractRequest): TavilyExtractResponse
}
