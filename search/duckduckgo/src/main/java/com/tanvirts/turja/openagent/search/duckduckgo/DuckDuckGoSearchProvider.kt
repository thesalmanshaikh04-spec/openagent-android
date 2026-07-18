package com.tanvirts.turja.openagent.search.duckduckgo

import com.tanvirts.turja.openagent.core.network.html.HtmlContentFetcher
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SafeSearch
import com.tanvirts.turja.openagent.search.duckduckgo.api.DefaultDuckDuckGoApiService
import com.tanvirts.turja.openagent.search.duckduckgo.mapper.DuckDuckGoMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Free, no-API-key DuckDuckGo search provider. Ported from
 * `odysseus/services/search/providers.py:384-450` (HTML fallback path).
 *
 * DuckDuckGo does not expose a content-extraction endpoint; [fetch] delegates
 * to the shared [HtmlContentFetcher] (Phase 3 consolidation).
 */
@Singleton
class DuckDuckGoSearchProvider @Inject constructor(
    private val apiService: DefaultDuckDuckGoApiService,
    private val htmlContentFetcher: HtmlContentFetcher,
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse =
        withContext(Dispatchers.IO) {
            try {
                val kp = when (request.safeSearch) {
                    SafeSearch.STRICT -> KP_STRICT
                    SafeSearch.MODERATE -> KP_MODERATE
                    SafeSearch.OFF -> KP_OFF
                }
                val html = apiService.fetchHtml(request.query, kp)
                DuckDuckGoMapper.toSearchResponse(html, request.query, request.maxResults)
            } catch (e: Exception) {
                SearchResponse(results = emptyList(), query = request.query)
            }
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

    private companion object {
        const val KP_STRICT = "1"
        const val KP_MODERATE = "-1"
        const val KP_OFF = "-2"
    }
}
