package com.tanvirts.turja.openagent.core.common.model

import kotlinx.serialization.json.JsonObject
import java.time.Instant
import java.util.UUID

enum class McpAuthType {
    NONE,
    API_KEY,
    BEARER,
    BASIC,
    CUSTOM
}

data class McpServer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val baseUrl: String,
    val authType: McpAuthType = McpAuthType.NONE,
    val authRefId: String? = null,
    val enabled: Boolean = true,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

data class McpTool(
    val id: String = UUID.randomUUID().toString(),
    val serverId: String,
    val toolName: String,
    val description: String = "",
    val schemaJson: JsonObject = JsonObject(emptyMap()),
    val enabled: Boolean = true
)
