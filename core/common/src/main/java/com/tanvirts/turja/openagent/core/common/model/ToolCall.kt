package com.tanvirts.turja.openagent.core.common.model

import kotlinx.serialization.json.JsonObject
import java.util.UUID

data class ToolCall(
    val id: String = UUID.randomUUID().toString(),
    val toolName: String,
    val arguments: JsonObject = JsonObject(emptyMap()),
    val result: String? = null,
    val isError: Boolean = false,
    val executionTimeMs: Long? = null
)

data class ToolDefinition(
    val name: String,
    val description: String,
    val parameters: JsonObject = JsonObject(emptyMap()),
    val isBuiltIn: Boolean = false
)

data class ToolPermission(
    val id: String = UUID.randomUUID().toString(),
    val workspaceId: String,
    val toolKey: String,
    val allowed: Boolean = false,
    val askEveryTime: Boolean = true
)
