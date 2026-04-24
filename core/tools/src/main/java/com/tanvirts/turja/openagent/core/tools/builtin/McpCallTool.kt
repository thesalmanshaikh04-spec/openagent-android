package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.mcp.McpClient
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallRequest
import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class McpCallTool @Inject constructor() : Tool {

    override val name: String = "mcp_call"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Call a tool on a connected MCP (Model Context Protocol) server. Requires an active MCP connection.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("tool_name", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Name of the MCP tool to call"))
                })
                put("arguments", buildJsonObject {
                    put("type", JsonPrimitive("object"))
                    put("description", JsonPrimitive("Arguments to pass to the MCP tool"))
                })
                put("timeout_ms", buildJsonObject {
                    put("type", JsonPrimitive("integer"))
                    put("description", JsonPrimitive("Optional timeout in milliseconds (default: 30000)"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray { add(JsonPrimitive("tool_name")) })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val mcpClient = context.mcpClient
            ?: return ToolResult.Error("No MCP client connected", isToolError = false)

        if (!mcpClient.isConnected()) {
            return ToolResult.Error("MCP client is not connected", isToolError = false)
        }

        val toolName = arguments["tool_name"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: tool_name")

        val toolArguments = arguments["arguments"] as? JsonObject ?: JsonObject(emptyMap())
        val timeoutMs = arguments["timeout_ms"]?.toString()?.toLongOrNull() ?: 30_000L

        return try {
            val response = mcpClient.callTool(
                McpToolCallRequest(
                    toolName = toolName,
                    arguments = toolArguments,
                    timeoutMs = timeoutMs
                )
            )

            if (response.isError) {
                ToolResult.Error("MCP tool error: ${response.content}")
            } else {
                val output = buildString {
                    append(response.content)
                    response.executionTimeMs?.let { ms ->
                        append("\n\nExecution time: ${ms}ms")
                    }
                }
                ToolResult.Success(output)
            }
        } catch (e: Exception) {
            ToolResult.Error("MCP call failed: ${e.message}")
        }
    }
}
