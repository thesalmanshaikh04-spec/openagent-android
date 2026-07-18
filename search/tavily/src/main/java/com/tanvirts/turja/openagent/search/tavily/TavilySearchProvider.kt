package com.tanvirts.turja.openagent.search.tavily

import com.tanvirts.turja.openagent.core.network.html.HtmlContentFetcher
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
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
    private val apiKey: String,
    private val htmlContentFetcher: HtmlContentFetcher,
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse {
        val tavilyRequest = request.toTavilyRequest(apiKey)
        val response = apiService.search(tavilyRequest)
        return response.toSearchResponse()
    }

    /**
     * Tries the Tavily Extract API first (cleaner output, no JS-framework
     * noise). On any failure — API down, extract error, empty content, or
     * missing API key — falls back to the shared [HtmlContentFetcher] so the
     * caller still gets useful page text. Mirrors the resilience pattern in
     * the other providers.
     */
    override suspend fun fetch(request: FetchRequest): FetchResponse {
        if (apiKey.isBlank()) return fetchViaHttp(request)
        return try {
            val extractRequest = request.toTavilyExtractRequest(apiKey)
            val response = apiService.extract(extractRequest)
            val result = response.toFetchResponse(request.url)
            if (result.content.isBlank() && result.error == null) {
                // Extract returned nothing useful; fall back to HTML scrape.
                fetchViaHttp(request)
            } else {
                result
            }
        } catch (_: Exception) {
            fetchViaHttp(request)
        }
    }

    private suspend fun fetchViaHttp(request: FetchRequest): FetchResponse {
        val page = htmlContentFetcher.fetch(
            url = request.url,
            maxChars = request.maxCharacters,
            includeLinks = request.includeLinks,
        )
        return FetchResponse(
            url = page.url,
            title = page.title,
            content = page.content,
            links = page.links.map { FetchLink(text = it.text, url = it.url) },
            error = page.error,
        )
    }
}
