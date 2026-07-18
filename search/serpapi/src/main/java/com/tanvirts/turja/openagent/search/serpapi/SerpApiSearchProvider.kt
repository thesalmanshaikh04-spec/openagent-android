package com.tanvirts.turja.openagent.search.serpapi

import com.tanvirts.turja.openagent.core.network.html.HtmlContentFetcher
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SafeSearch
import com.tanvirts.turja.openagent.search.serpapi.api.SerpApiService
import com.tanvirts.turja.openagent.search.serpapi.mapper.toSearchResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SerpApiSearchProvider @Inject constructor(
    private val apiService: SerpApiService,
    private val apiKey: String,
    private val htmlContentFetcher: HtmlContentFetcher,
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse {
        val response = apiService.search(
            query = request.query,
            num = request.maxResults,
            apiKey = apiKey,
            // SerpApi has no "moderate" — both STRICT and MODERATE map to
            // `active`. OFF maps to null (omit the param entirely).
            safe = when (request.safeSearch) {
                SafeSearch.STRICT, SafeSearch.MODERATE -> "active"
                SafeSearch.OFF -> null
            }
        )
        return response.toSearchResponse()
    }

    override suspend fun fetch(request: FetchRequest): FetchResponse {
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
