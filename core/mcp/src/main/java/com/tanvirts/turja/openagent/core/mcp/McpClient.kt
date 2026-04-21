package com.tanvirts.turja.openagent.core.mcp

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

    fun isConnected(): Boolean
}
