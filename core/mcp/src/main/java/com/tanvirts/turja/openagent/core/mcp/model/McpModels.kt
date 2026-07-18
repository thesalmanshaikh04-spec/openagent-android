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

/**
 * One server-defined prompt template. Arguments are the variables the
 * template accepts (name + description + required flag).
 *
 * Added in Phase 6.
 */
@Serializable
data class McpPrompt(
    val name: String,
    val description: String = "",
    val arguments: List<McpPromptArgument> = emptyList(),
)

@Serializable
data class McpPromptArgument(
    val name: String,
    val description: String = "",
    val required: Boolean = false,
)

/**
 * Rendered prompt content returned by `prompts/get`. [messages] is a list
 * of role/content pairs ready to drop into an LLM chat request.
 *
 * Added in Phase 6.
 */
@Serializable
data class McpPromptContent(
    val description: String = "",
    val messages: List<McpPromptMessage> = emptyList(),
)

@Serializable
data class McpPromptMessage(
    val role: String,    // "user" | "assistant" | "system"
    val content: McpPromptContentPart,
)

@Serializable
data class McpPromptContentPart(
    val type: String,    // "text" | "image" | "resource"
    val text: String? = null,
    val data: String? = null,        // base64 for image
    val mimeType: String? = null,
    val uri: String? = null,         // for resource
)

