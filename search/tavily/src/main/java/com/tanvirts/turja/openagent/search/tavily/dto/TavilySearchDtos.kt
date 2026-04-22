package com.tanvirts.turja.openagent.search.tavily.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TavilySearchRequest(
    val query: String,
    @SerialName("api_key") val apiKey: String = "",
    @SerialName("search_depth") val searchDepth: String = "basic",
    @SerialName("include_domains") val includeDomains: List<String> = emptyList(),
    @SerialName("exclude_domains") val excludeDomains: List<String> = emptyList(),
    @SerialName("max_results") val maxResults: Int = 10,
    @SerialName("include_raw_content") val includeRawContent: Boolean = false,
    @SerialName("include_answer") val includeAnswer: Boolean = false
)

@Serializable
data class TavilySearchResponse(
    val query: String,
    val answer: String? = null,
    val results: List<TavilySearchResult> = emptyList()
)

@Serializable
data class TavilySearchResult(
    val title: String,
    val url: String,
    val content: String = "",
    @SerialName("raw_content") val rawContent: String? = null,
    val score: Float? = null,
    @SerialName("published_date") val publishedDate: String? = null
)

@Serializable
data class TavilyExtractRequest(
    val urls: List<String>,
    @SerialName("api_key") val apiKey: String = "",
    @SerialName("extract_depth") val extractDepth: String = "basic"
)

@Serializable
data class TavilyExtractResponse(
    val results: List<TavilyExtractResult> = emptyList(),
    val failed: List<TavilyExtractFailed> = emptyList()
)

@Serializable
data class TavilyExtractResult(
    val url: String,
    @SerialName("raw_content") val rawContent: String = ""
)

@Serializable
data class TavilyExtractFailed(
    val url: String,
    val error: String = ""
)
