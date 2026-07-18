package com.tanvirts.turja.openagent.search.searxng

import com.tanvirts.turja.openagent.core.network.html.HtmlContentFetcher
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SafeSearch
import com.tanvirts.turja.openagent.search.searxng.api.SearXngApiService
import com.tanvirts.turja.openagent.search.searxng.mapper.toSearchResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearXngSearchProvider @Inject constructor(
    private val apiService: SearXngApiService,
    private val htmlContentFetcher: HtmlContentFetcher,
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse {
        val page = if (request.maxResults <= 10) 1 else (request.maxResults / 10) + 1
        val response = apiService.search(
            query = request.query,
            page = page,
            safeSearch = when (request.safeSearch) {
                SafeSearch.STRICT -> "2"
                SafeSearch.MODERATE -> "1"
                SafeSearch.OFF -> "0"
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
