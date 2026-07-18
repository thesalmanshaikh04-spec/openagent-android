package com.tanvirts.turja.openagent.search.brave

import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SafeSearch
import com.tanvirts.turja.openagent.search.brave.api.BraveApiService
import com.tanvirts.turja.openagent.search.brave.mapper.toSearchResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BraveSearchProvider @Inject constructor(
    private val apiService: BraveApiService,
    private val fetchClient: OkHttpClient
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse {
        val response = apiService.search(
            query = request.query,
            count = request.maxResults,
            safeSearch = when (request.safeSearch) {
                SafeSearch.STRICT -> "strict"
                SafeSearch.MODERATE -> "moderate"
                SafeSearch.OFF -> "off"
            }
        )
        return response.toSearchResponse()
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
                    } else {
                        emptyList()
                    }

                    val maxChars = request.maxCharacters
                    val content = if (maxChars != null) {
                        doc.body()?.text()?.take(maxChars) ?: ""
                    } else {
                        doc.body()?.text() ?: ""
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
}
