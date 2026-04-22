package com.tanvirts.turja.openagent.search.brave.mapper

import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import com.tanvirts.turja.openagent.search.brave.dto.BraveSearchResponse
import com.tanvirts.turja.openagent.search.brave.dto.BraveWebResult

fun BraveSearchResponse.toSearchResponse(): SearchResponse = SearchResponse(
    query = query.original,
    results = web.results.map { it.toSearchResult() }
)

private fun BraveWebResult.toSearchResult(): SearchResult = SearchResult(
    title = title,
    url = url,
    snippet = description
)
