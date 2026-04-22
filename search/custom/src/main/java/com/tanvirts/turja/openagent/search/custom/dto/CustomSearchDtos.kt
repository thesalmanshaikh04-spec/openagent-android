package com.tanvirts.turja.openagent.search.custom.dto

import kotlinx.serialization.Serializable

@Serializable
data class CustomSearchResponse(
    val results: List<CustomSearchResult> = emptyList(),
    val data: List<CustomSearchResult> = emptyList()
)

@Serializable
data class CustomSearchResult(
    val title: String = "",
    val url: String = "",
    val link: String = "",
    val snippet: String = "",
    val content: String = "",
    val description: String = "",
    val score: Float? = null,
    val publishedDate: String? = null
)
