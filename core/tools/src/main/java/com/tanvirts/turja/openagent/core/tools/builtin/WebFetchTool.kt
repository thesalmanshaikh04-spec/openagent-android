package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import com.tanvirts.turja.openagent.search.api.SearchProvider
import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class WebFetchTool @Inject constructor() : Tool {

    override val name: String = "web_fetch"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Fetch and extract the content of a web page by URL. Returns the page title, text content, and links.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("url", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("The URL of the web page to fetch"))
                })
                put("max_characters", buildJsonObject {
                    put("type", JsonPrimitive("integer"))
                    put("description", JsonPrimitive("Optional maximum characters to extract (default: no limit)"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray { add(JsonPrimitive("url")) })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val provider = context.searchProvider
            ?: return ToolResult.Error("No search provider available", isToolError = false)

        val url = arguments["url"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: url")

        val maxChars = arguments["max_characters"]?.toString()?.toIntOrNull()

        return try {
            val response = provider.fetch(
                FetchRequest(
                    url = url,
                    includeLinks = true,
                    maxCharacters = maxChars
                )
            )

            if (response.error != null) {
                return ToolResult.Error("Fetch failed: ${response.error}")
            }

            val output = buildString {
                appendLine("Title: ${response.title}")
                appendLine("URL: ${response.url}")
                appendLine()
                appendLine(response.content)
                if (response.links.isNotEmpty()) {
                    appendLine()
                    appendLine("--- Links found on page ---")
                    response.links.take(20).forEach { link ->
                        appendLine("• ${link.text}: ${link.url}")
                    }
                    if (response.links.size > 20) {
                        appendLine("... and ${response.links.size - 20} more links")
                    }
                }
            }
            ToolResult.Success(output)
        } catch (e: Exception) {
            ToolResult.Error("Fetch failed: ${e.message}")
        }
    }
}
