package com.tanvirts.turja.openagent.search.searxng.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearXngSearchResponse(
    val query: String = "",
    @SerialName("number_of_results")
    val numberOfResults: Int = 0,
    val results: List<SearXngResult> = emptyList(),
    val suggestions: List<String> = emptyList()
)

@Serializable
data class SearXngResult(
    val url: String = "",
    val title: String = "",
    val content: String = "",
    val engine: String = "",
    val score: Float? = null,
    @SerialName("publishedDate")
    val publishedDate: String? = null
)
