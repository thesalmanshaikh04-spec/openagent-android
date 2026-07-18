package com.tanvirts.turja.openagent.core.mcp

import com.tanvirts.turja.openagent.core.mcp.model.McpPrompt
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptContent
import com.tanvirts.turja.openagent.core.mcp.model.McpResource
import com.tanvirts.turja.openagent.core.mcp.model.McpResourceContent
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallRequest
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallResponse
import com.tanvirts.turja.openagent.core.mcp.model.McpToolInfo

interface McpClient {

    suspend fun connect(serverUrl: String, authToken: String? = null)

    suspend fun disconnect()

    suspend fun listTools(): List<McpToolInfo>

    suspend fun callTool(request: McpToolCallRequest): McpToolCallResponse

    suspend fun listResources(): List<McpResource>

    suspend fun readResource(uri: String): McpResourceContent

    /**
     * `ping` — server liveness check. Returns true if the server responded
     * within the client's request timeout. Used by [McpHeartbeat] for
     * connection health monitoring.
     *
     * Added in Phase 6 (protocol 2025-06-18).
     */
    suspend fun ping(): Boolean

    /**
     * `prompts/list` — enumerates server-side prompt templates the user
     * can pick from.
     *
     * Added in Phase 6.
     */
    suspend fun listPrompts(): List<McpPrompt>

    /**
     * `prompts/get` — fetches the rendered messages for a named prompt.
     *
     * Added in Phase 6.
     */
    suspend fun getPrompt(name: String, arguments: Map<String, String> = emptyMap()): McpPromptContent

    fun isConnected(): Boolean
}
