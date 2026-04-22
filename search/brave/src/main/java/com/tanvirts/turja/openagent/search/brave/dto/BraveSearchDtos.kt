package com.tanvirts.turja.openagent.search.brave.dto

import kotlinx.serialization.Serializable

@Serializable
data class BraveSearchResponse(
    val type: String = "",
    val web: BraveWebResults = BraveWebResults(),
    val query: BraveQuery = BraveQuery()
)

@Serializable
data class BraveWebResults(
    val results: List<BraveWebResult> = emptyList()
)

@Serializable
data class BraveWebResult(
    val title: String = "",
    val url: String = "",
    val description: String = ""
)

@Serializable
data class BraveQuery(
    val original: String = ""
)
