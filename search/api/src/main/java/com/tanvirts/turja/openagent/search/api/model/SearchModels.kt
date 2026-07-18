package com.tanvirts.turja.openagent.search.api.model

import kotlinx.serialization.Serializable

enum class SearchDepth {
    BASIC,
    ADVANCED
}

/**
 * SafeSearch level. Translated per-provider in each `*ApiService`:
 *
 * - SearXng: `safesearch=2|1|0`
 * - Brave:   `safesearch=strict|moderate|off`
 * - SerpApi: `safe=active|active|null` (no moderate)
 * - Tavily:  ignored (no native support)
 * - DuckDuckGo: `kp=1|-1|-2`
 * - Custom:  ignored
 */
enum class SafeSearch {
    STRICT,
    MODERATE,
    OFF
}

@Serializable
data class SearchRequest(
    val query: String,
    val maxResults: Int = 10,
    val searchDepth: SearchDepth = SearchDepth.BASIC,
    val includeDomains: List<String> = emptyList(),
    val excludeDomains: List<String> = emptyList(),
    val includeRawContent: Boolean = false,
    val includeAnswer: Boolean = false,
    val safeSearch: SafeSearch = SafeSearch.STRICT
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
