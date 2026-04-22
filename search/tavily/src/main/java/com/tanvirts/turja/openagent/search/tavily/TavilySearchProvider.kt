package com.tanvirts.turja.openagent.search.tavily

import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.tavily.api.TavilyApiService
import com.tanvirts.turja.openagent.search.tavily.mapper.toFetchResponse
import com.tanvirts.turja.openagent.search.tavily.mapper.toSearchResponse
import com.tanvirts.turja.openagent.search.tavily.mapper.toTavilyExtractRequest
import com.tanvirts.turja.openagent.search.tavily.mapper.toTavilyRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TavilySearchProvider @Inject constructor(
    private val apiService: TavilyApiService,
    private val apiKey: String
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse {
        val tavilyRequest = request.toTavilyRequest(apiKey)
        val response = apiService.search(tavilyRequest)
        return response.toSearchResponse()
    }

    override suspend fun fetch(request: FetchRequest): FetchResponse {
        val extractRequest = request.toTavilyExtractRequest(apiKey)
        val response = apiService.extract(extractRequest)
        return response.toFetchResponse(request.url)
    }
}
