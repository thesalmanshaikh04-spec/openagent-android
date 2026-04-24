package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.SearchDepth
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class WebSearchTool @Inject constructor() : Tool {

    override val name: String = "web_search"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Search the web for information. Returns a list of results with titles, URLs, and snippets.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("query", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The search query"))
                })
                put("max_results", buildJsonObject {
                    put("type", JsonPrimitive("integer"))
                    put("description", JsonPrimitive("Maximum number of results (default: 5, max: 10)"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray { add(JsonPrimitive("query")) })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val provider = context.searchProvider
            ?: return ToolResult.Error("No search provider available", isToolError = false)

        val query = arguments["query"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: query")

        val maxResults = arguments["max_results"]?.toString()?.toIntOrNull()
            ?.coerceIn(1, 10) ?: 5

        return try {
            val response = provider.search(
                SearchRequest(
                    query = query,
                    maxResults = maxResults,
                    searchDepth = SearchDepth.BASIC
                )
            )

            if (response.results.isEmpty()) {
                ToolResult.Success("No results found for \"$query\"")
            } else {
                val output = buildString {
                    response.answer?.let { answer ->
                        appendLine("Answer: $answer")
                        appendLine()
                    }
                    appendLine("Search results for \"$query\":")
                    appendLine()
                    response.results.forEachIndexed { index, result ->
                        appendLine("${index + 1}. ${result.title}")
                        appendLine("   URL: ${result.url}")
                        appendLine("   ${result.snippet}")
                        if (index < response.results.lastIndex) appendLine()
                    }
                }
                ToolResult.Success(output)
            }
        } catch (e: Exception) {
            ToolResult.Error("Search failed: ${e.message}")
        }
    }
}
