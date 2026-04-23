package com.tanvirts.turja.openagent.core.mcp.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
internal data class JsonRpcRequest(
    val jsonrpc: String = "2.0",
    val id: Int,
    val method: String,
    val params: JsonObject = JsonObject(emptyMap())
)

@Serializable
internal data class JsonRpcNotification(
    val jsonrpc: String = "2.0",
    val method: String,
    val params: JsonObject? = null
)

@Serializable
internal data class JsonRpcResponse(
    val jsonrpc: String = "2.0",
    val id: Int? = null,
    val result: JsonObject? = null,
    val error: JsonRpcError? = null
)

@Serializable
internal data class JsonRpcError(
    val code: Int,
    val message: String,
    val data: JsonObject? = null
)
