package com.tanvirts.turja.openagent.search.tavily.mapper

import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchDepth
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import com.tanvirts.turja.openagent.search.tavily.dto.TavilyExtractRequest
import com.tanvirts.turja.openagent.search.tavily.dto.TavilyExtractResponse
import com.tanvirts.turja.openagent.search.tavily.dto.TavilySearchRequest
import com.tanvirts.turja.openagent.search.tavily.dto.TavilySearchResponse
import com.tanvirts.turja.openagent.search.tavily.dto.TavilySearchResult

fun SearchRequest.toTavilyRequest(apiKey: String): TavilySearchRequest = TavilySearchRequest(
    query = query,
    apiKey = apiKey,
    searchDepth = if (searchDepth == SearchDepth.ADVANCED) "advanced" else "basic",
    includeDomains = includeDomains,
    excludeDomains = excludeDomains,
    maxResults = maxResults,
    includeRawContent = includeRawContent,
    includeAnswer = includeAnswer
)

fun TavilySearchResponse.toSearchResponse(): SearchResponse = SearchResponse(
    query = query,
    answer = answer,
    results = results.map { it.toSearchResult() }
)

private fun TavilySearchResult.toSearchResult(): SearchResult = SearchResult(
    title = title,
    url = url,
    snippet = content,
    rawContent = rawContent,
    score = score,
    publishedDate = publishedDate
)

fun FetchRequest.toTavilyExtractRequest(apiKey: String): TavilyExtractRequest = TavilyExtractRequest(
    urls = listOf(url),
    apiKey = apiKey,
    extractDepth = "basic"
)

fun TavilyExtractResponse.toFetchResponse(originalUrl: String): FetchResponse {
    val result = results.firstOrNull { it.url == originalUrl }
    val failed = failed.firstOrNull { it.url == originalUrl }
    return FetchResponse(
        url = originalUrl,
        content = result?.rawContent ?: "",
        error = failed?.error
    )
}
