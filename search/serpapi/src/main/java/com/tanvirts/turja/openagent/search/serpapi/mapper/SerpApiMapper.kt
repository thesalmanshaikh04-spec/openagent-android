package com.tanvirts.turja.openagent.search.serpapi.mapper

import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import com.tanvirts.turja.openagent.search.serpapi.dto.SerpApiOrganicResult
import com.tanvirts.turja.openagent.search.serpapi.dto.SerpApiSearchResponse

fun SerpApiSearchResponse.toSearchResponse(): SearchResponse = SearchResponse(
    query = searchInformation.queryDisplayed,
    results = organicResults.map { it.toSearchResult() }
)

private fun SerpApiOrganicResult.toSearchResult(): SearchResult = SearchResult(
    title = title,
    url = link,
    snippet = snippet
)
