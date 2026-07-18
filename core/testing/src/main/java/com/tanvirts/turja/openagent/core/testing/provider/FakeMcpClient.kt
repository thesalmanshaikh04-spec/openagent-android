package com.tanvirts.turja.openagent.core.testing.provider

import com.tanvirts.turja.openagent.core.mcp.McpClient
import com.tanvirts.turja.openagent.core.mcp.model.McpPrompt
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptContent
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptMessage
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptContentPart
import com.tanvirts.turja.openagent.core.mcp.model.McpResource
import com.tanvirts.turja.openagent.core.mcp.model.McpResourceContent
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallRequest
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallResponse
import com.tanvirts.turja.openagent.core.mcp.model.McpToolInfo
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeMcpClient @Inject constructor() : McpClient {

    private var connected = false
    private var currentServerUrl: String? = null

    var shouldFail: Boolean = false
    var failureMessage: String = "Fake MCP error"

    override suspend fun connect(serverUrl: String, authToken: String?) {
        guard()
        currentServerUrl = serverUrl
        connected = true
    }

    override suspend fun disconnect() {
        connected = false
        currentServerUrl = null
    }

    override suspend fun listTools(): List<McpToolInfo> {
        guard()
        requireConnected()
        return FAKE_TOOLS
    }

    override suspend fun callTool(request: McpToolCallRequest): McpToolCallResponse {
        guard()
        requireConnected()
        val startTime = System.currentTimeMillis()
        val result = FAKE_TOOL_RESPONSES[request.toolName]
            ?: "Executed tool '${request.toolName}' with arguments: ${request.arguments}. Result: OK"
        return McpToolCallResponse(
            content = result,
            isError = false,
            executionTimeMs = System.currentTimeMillis() - startTime
        )
    }

    override suspend fun listResources(): List<McpResource> {
        guard()
        requireConnected()
        return FAKE_RESOURCES
    }

    override suspend fun readResource(uri: String): McpResourceContent {
        guard()
        requireConnected()
        return McpResourceContent(
            uri = uri,
            mimeType = "text/plain",
            text = "Content of resource at $uri. Server: $currentServerUrl."
        )
    }

    override suspend fun ping(): Boolean {
        guard()
        return connected
    }

    override suspend fun listPrompts(): List<McpPrompt> {
        guard()
        requireConnected()
        return FAKE_PROMPTS
    }

    override suspend fun getPrompt(
        name: String,
        arguments: Map<String, String>,
    ): McpPromptContent {
        guard()
        requireConnected()
        return McpPromptContent(
            description = "Fake prompt: $name",
            messages = listOf(
                McpPromptMessage(
                    role = "user",
                    content = McpPromptContentPart(
                        type = "text",
                        text = "Rendered prompt '$name' with args $arguments",
                    ),
                ),
            ),
        )
    }

    override fun isConnected(): Boolean = connected

    private fun requireConnected() {
        check(connected) { "MCP client is not connected. Call connect() first." }
    }

    private fun guard() {
        if (shouldFail) {
            throw IllegalStateException(failureMessage)
        }
    }

    companion object {
        val FAKE_TOOLS = listOf(
            McpToolInfo(
                name = "calculator",
                description = "Performs arithmetic calculations",
                parameters = buildJsonObject {
                    put("type", "object")
                    put("expression", "string")
                },
                serverName = "fake-server"
            ),
            McpToolInfo(
                name = "web_search",
                description = "Searches the web for information",
                parameters = buildJsonObject {
                    put("type", "object")
                    put("query", "string")
                },
                serverName = "fake-server"
            ),
            McpToolInfo(
                name = "file_reader",
                description = "Reads content from a file",
                parameters = buildJsonObject {
                    put("type", "object")
                    put("path", "string")
                },
                serverName = "fake-server"
            ),
            McpToolInfo(
                name = "note_taker",
                description = "Creates and manages notes",
                parameters = buildJsonObject {
                    put("type", "object")
                    put("action", "string")
                    put("content", "string")
                },
                serverName = "fake-server"
            )
        )

        val FAKE_RESOURCES = listOf(
            McpResource(
                uri = "fake:///notes/daily",
                name = "Daily Notes",
                description = "Today's notes",
                mimeType = "text/plain"
            ),
            McpResource(
                uri = "fake:///config/settings",
                name = "Settings",
                description = "Current configuration",
                mimeType = "application/json"
            )
        )

        val FAKE_TOOL_RESPONSES = mapOf(
            "calculator" to "Result: 42",
            "web_search" to "Found 5 results for the query.",
            "file_reader" to "File content loaded successfully. 1,234 characters read.",
            "note_taker" to "Note saved successfully."
        )

        val FAKE_PROMPTS = listOf(
            McpPrompt(
                name = "greeting",
                description = "A simple greeting prompt",
                arguments = emptyList(),
            ),
            McpPrompt(
                name = "summarize",
                description = "Summarize the given text",
                arguments = emptyList(),
            ),
        )
    }
}
