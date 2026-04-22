package com.tanvirts.turja.openagent.search.serpapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SerpApiSearchResponse(
    @SerialName("organic_results")
    val organicResults: List<SerpApiOrganicResult> = emptyList(),
    @SerialName("search_information")
    val searchInformation: SerpApiSearchInformation = SerpApiSearchInformation()
)

@Serializable
data class SerpApiOrganicResult(
    val position: Int = 0,
    val title: String = "",
    val link: String = "",
    val snippet: String = ""
)

@Serializable
data class SerpApiSearchInformation(
    @SerialName("query_displayed")
    val queryDisplayed: String = ""
)
