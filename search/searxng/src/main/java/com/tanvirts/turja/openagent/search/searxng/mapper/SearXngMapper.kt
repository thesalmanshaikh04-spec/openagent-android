package com.tanvirts.turja.openagent.search.searxng.mapper

import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import com.tanvirts.turja.openagent.search.searxng.dto.SearXngResult
import com.tanvirts.turja.openagent.search.searxng.dto.SearXngSearchResponse

fun SearXngSearchResponse.toSearchResponse(): SearchResponse = SearchResponse(
    query = query,
    results = results.map { it.toSearchResult() }
)

private fun SearXngResult.toSearchResult(): SearchResult = SearchResult(
    title = title,
    url = url,
    snippet = content,
    score = score,
    publishedDate = publishedDate
)
