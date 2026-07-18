package com.tanvirts.turja.openagent.search.duckduckgo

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
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Free, no-API-key DuckDuckGo search provider. Ported from
 * `odysseus/services/search/providers.py:384-450` (HTML fallback path).
 *
 * DuckDuckGo does not expose a content-extraction endpoint; [fetch] uses the
 * same generic Jsoup HTML scrape that the other OpenAgent providers use. That
 * logic will be consolidated into a shared `HtmlContentFetcher` in Phase 3.
 */
@Singleton
class DuckDuckGoSearchProvider @Inject constructor(
    private val apiService: DefaultDuckDuckGoApiService,
    private val fetchClient: OkHttpClient,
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

    override suspend fun fetch(request: FetchRequest): FetchResponse =
        withContext(Dispatchers.IO) {
            try {
                val httpRequest = Request.Builder().url(request.url).build()
                fetchClient.newCall(httpRequest).execute().use { httpResponse ->
                    if (!httpResponse.isSuccessful) {
                        return@withContext FetchResponse(
                            url = request.url,
                            content = "",
                            error = "HTTP ${httpResponse.code}"
                        )
                    }
                    val html = httpResponse.body?.string() ?: ""
                    val doc = Jsoup.parse(html, request.url)
                    val links = if (request.includeLinks) {
                        doc.select("a[href]").map { element ->
                            FetchLink(
                                text = element.text().trim(),
                                url = element.absUrl("href")
                            )
                        }.filter { it.url.isNotEmpty() && it.text.isNotEmpty() }
                    } else emptyList()

                    val content = when (val max = request.maxCharacters) {
                        null -> doc.body()?.text().orEmpty()
                        else -> doc.body()?.text()?.take(max).orEmpty()
                    }
                    FetchResponse(
                        url = request.url,
                        title = doc.title(),
                        content = content,
                        links = links
                    )
                }
            } catch (e: Exception) {
                FetchResponse(
                    url = request.url,
                    content = "",
                    error = e.message ?: "Unknown error"
                )
            }
        }

    /**
     * DuckDuckGo `kp` SafeSearch values. Until Phase 2 wires SafeSearch into
     * [SearchRequest], default to strict.
     */
    private companion object {
        const val KP_STRICT = "1"
        const val KP_MODERATE = "-1"
        const val KP_OFF = "-2"
    }
}
