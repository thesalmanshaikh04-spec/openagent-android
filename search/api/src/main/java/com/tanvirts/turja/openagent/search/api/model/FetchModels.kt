package com.tanvirts.turja.openagent.search.api.model

import kotlinx.serialization.Serializable

@Serializable
data class FetchRequest(
    val url: String,
    val includeLinks: Boolean = true,
    val maxCharacters: Int? = null
)

@Serializable
data class FetchResponse(
    val url: String,
    val title: String = "",
    val content: String,
    val links: List<FetchLink> = emptyList(),
    val error: String? = null
)

@Serializable
data class FetchLink(
    val text: String,
    val url: String
)
