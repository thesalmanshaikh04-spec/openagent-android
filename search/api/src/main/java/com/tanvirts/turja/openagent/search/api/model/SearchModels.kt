package com.tanvirts.turja.openagent.search.api.model

import kotlinx.serialization.Serializable

enum class SearchDepth {
    BASIC,
    ADVANCED
}

@Serializable
data class SearchRequest(
    val query: String,
    val maxResults: Int = 10,
    val searchDepth: SearchDepth = SearchDepth.BASIC,
    val includeDomains: List<String> = emptyList(),
    val excludeDomains: List<String> = emptyList(),
    val includeRawContent: Boolean = false,
    val includeAnswer: Boolean = false
)

@Serializable
data class SearchResponse(
    val results: List<SearchResult>,
    val query: String,
    val answer: String? = null
)

@Serializable
data class SearchResult(
    val title: String,
    val url: String,
    val snippet: String = "",
    val rawContent: String? = null,
    val score: Float? = null,
    val publishedDate: String? = null
)
