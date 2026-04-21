package com.tanvirts.turja.openagent.core.mcp.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class McpToolInfo(
    val name: String,
    val description: String = "",
    val parameters: JsonObject = JsonObject(emptyMap()),
    val serverName: String = ""
)

@Serializable
data class McpToolCallRequest(
    val toolName: String,
    val arguments: JsonObject = JsonObject(emptyMap()),
    val timeoutMs: Long = 30_000L
)

@Serializable
data class McpToolCallResponse(
    val content: String,
    val isError: Boolean = false,
    val executionTimeMs: Long? = null
)

@Serializable
data class McpResource(
    val uri: String,
    val name: String,
    val description: String = "",
    val mimeType: String? = null
)

@Serializable
data class McpResourceContent(
    val uri: String,
    val mimeType: String? = null,
    val text: String? = null,
    val blob: String? = null
)
