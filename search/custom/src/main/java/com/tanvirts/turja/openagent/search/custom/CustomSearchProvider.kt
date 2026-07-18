package com.tanvirts.turja.openagent.search.custom

import com.tanvirts.turja.openagent.core.network.html.HtmlContentFetcher
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchLink
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.custom.api.CustomSearchApiService
import com.tanvirts.turja.openagent.search.custom.config.CustomSearchConfig
import com.tanvirts.turja.openagent.search.custom.mapper.toSearchResponse
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomSearchProvider @Inject constructor(
    private val apiService: CustomSearchApiService,
    private val config: CustomSearchConfig,
    private val htmlContentFetcher: HtmlContentFetcher,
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
