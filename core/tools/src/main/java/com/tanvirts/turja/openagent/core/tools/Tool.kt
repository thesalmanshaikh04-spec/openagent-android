package com.tanvirts.turja.openagent.core.tools

import com.tanvirts.turja.openagent.core.mcp.McpClient
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import com.tanvirts.turja.openagent.search.api.SearchProvider
import kotlinx.serialization.json.JsonObject

interface Tool {
    val name: String

    fun definition(): FunctionTool

    suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult
}

data class ToolContext(
    val workspaceId: String,
    val conversationId: String? = null,
    val messageId: String? = null,
    val searchProvider: SearchProvider? = null,
    val mcpClient: McpClient? = null
)

sealed class ToolResult {
    data class Success(val output: String) : ToolResult()
    data class Error(val message: String, val isToolError: Boolean = true) : ToolResult()

    fun toOutput(): String = when (this) {
        is Success -> output
        is Error -> if (isToolError) "Tool error: $message" else "Error: $message"
    }
}
