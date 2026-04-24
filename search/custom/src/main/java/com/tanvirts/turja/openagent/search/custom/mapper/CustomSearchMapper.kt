package com.tanvirts.turja.openagent.search.custom.mapper

import com.tanvirts.turja.openagent.search.api.model.SearchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchResult
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun JsonObject.toSearchResponse(query: String): SearchResponse {
    val results = extractResults()
    return SearchResponse(
        query = query,
        results = results.map { it.toSearchResult() }
    )
}

private fun JsonObject.extractResults(): List<CustomSearchResultDto> {
    val paths = listOf("results", "data", "organic_results")

    for (path in paths) {
        val element = get(path)
        if (element is JsonArray) {
            return element.mapNotNull { it.toCustomSearchResult() }
        }
        if (element is JsonObject) {
            val nested = element.get("results")
            if (nested is JsonArray) {
                return nested.mapNotNull { it.toCustomSearchResult() }
            }
        }
    }

    return emptyList()
}

private fun JsonElement.toCustomSearchResult(): CustomSearchResultDto? {
    if (this !is JsonObject) return null
    return CustomSearchResultDto(
        title = getStringField("title"),
        url = getStringField("url").ifEmpty { getStringField("link") },
        snippet = getStringField("snippet")
            .ifEmpty { getStringField("content") }
            .ifEmpty { getStringField("description") },
        score = get("score")?.jsonPrimitive?.floatOrNull,
        publishedDate = getStringField("published_date")
            .ifEmpty { getStringField("publishedDate") }
    )
}

private fun JsonObject.getStringField(key: String): String {
    return try {
        get(key)?.jsonPrimitive?.content ?: ""
    } catch (_: Exception) {
        ""
    }
}

data class CustomSearchResultDto(
    val title: String,
    val url: String,
    val snippet: String,
    val score: Float?,
    val publishedDate: String?
)

private fun CustomSearchResultDto.toSearchResult(): SearchResult = SearchResult(
    title = title,
    url = url,
    snippet = snippet,
    score = score,
    publishedDate = publishedDate
)
