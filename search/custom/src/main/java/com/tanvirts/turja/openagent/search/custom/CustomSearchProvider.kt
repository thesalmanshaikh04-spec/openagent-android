package com.tanvirts.turja.openagent.search.custom

import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.custom.api.CustomSearchApiService
import com.tanvirts.turja.openagent.search.custom.config.CustomSearchConfig
import com.tanvirts.turja.openagent.search.custom.mapper.toSearchResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomSearchProvider @Inject constructor(
    private val apiService: CustomSearchApiService,
    private val config: CustomSearchConfig,
    private val fetchClient: OkHttpClient
) : SearchProvider {

    override suspend fun search(request: SearchRequest): SearchResponse {
        val searchUrl = "${config.baseUrl}${config.searchEndpoint}"

        val response: JsonObject = if (config.usePost) {
            apiService.searchPost(
                url = searchUrl,
                body = buildJsonObject {
                    put(config.queryParamName, request.query)
                    put(config.countParamName, request.maxResults)
                }
            )
        } else {
            apiService.searchGet(
                url = searchUrl,
                query = request.query,
                count = request.maxResults
            )
        }

        return response.toSearchResponse(request.query)
    }

    override suspend fun fetch(request: FetchRequest): FetchResponse {
        if (config.fetchEndpoint.isNotEmpty()) {
            return fetchViaApi(request)
        }
        return fetchViaHttp(request)
    }

    private suspend fun fetchViaApi(request: FetchRequest): FetchResponse {
        return try {
            val fetchUrl = "${config.baseUrl}${config.fetchEndpoint}"
            val response = apiService.searchPost(
                url = fetchUrl,
                body = buildJsonObject { put("url", request.url) }
            )
            val content = response["content"]?.toString()?.removeSurrounding("\"") ?: ""
            val title = response["title"]?.toString()?.removeSurrounding("\"") ?: ""
            FetchResponse(
                url = request.url,
                title = title,
                content = content
            )
        } catch (_: Exception) {
            fetchViaHttp(request)
        }
    }

    private suspend fun fetchViaHttp(request: FetchRequest): FetchResponse =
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
