package com.tanvirts.turja.openagent.core.mcp

import com.tanvirts.turja.openagent.core.mcp.model.McpPrompt
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptContent
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallRequest
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallResponse
import com.tanvirts.turja.openagent.core.mcp.model.McpToolInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One logical MCP server connection — name + URL + the active client.
 *
 * The [McpClient] is created lazily by [McpManager] when [McpManager.connect]
 * is called. Until then [client] is null.
 */
data class McpServerEntry(
    val serverId: String,
    val name: String,
    val url: String,
    val authToken: String? = null,
    val transport: McpTransport = McpTransport.WEBSOCKET,
    @Volatile var client: McpClient? = null,
)

enum class McpTransport { WEBSOCKET, STREAMABLE_HTTP }

/**
 * Public snapshot of a server's state for UI / observation. Decoupled from
 * the mutable [McpServerEntry] so consumers can read it safely.
 */
data class McpServerStatus(
    val serverId: String,
    val name: String,
    val url: String,
    val transport: McpTransport,
    val connected: Boolean,
    val toolCount: Int,
)

/**
 * Aggregates multiple MCP server connections into a single facade.
 *
 * - [connect] / [disconnect] manage one server by ID, creating the
 *   underlying [McpClient] (WebSocket or HTTP based on transport).
 * - [listAllTools] returns every tool from every connected server,
 *   namespaced with the server ID so two servers can't collide on
 *   same-named tools.
 * - [callTool] dispatches to the owning server.
 *
 * Singleton-scoped so the heartbeat and chat agent see the same set of
 * connections as the UI.
 *
 * Ported from `odysseus/src/mcp_manager.py:McpManager` (server registry
 * shape), minus the stdio transport (N/A on Android).
 */
@Singleton
class McpManager @Inject constructor(
    private val clientFactory: McpClientFactory,
) {
    private val servers = ConcurrentHashMap<String, McpServerEntry>()
    private val mutexes = ConcurrentHashMap<String, Mutex>()

    private val _status = MutableStateFlow<List<McpServerStatus>>(emptyList())
    val status: StateFlow<List<McpServerStatus>> = _status.asStateFlow()

    suspend fun connect(
        serverId: String,
        name: String,
        url: String,
        authToken: String? = null,
        transport: McpTransport = McpTransport.WEBSOCKET,
    ): Result<Unit> {
        val mutex = mutexes.computeIfAbsent(serverId) { Mutex() }
        return mutex.withLock {
            try {
                disconnectInternal(serverId)
                val entry = McpServerEntry(
                    serverId = serverId,
                    name = name,
                    url = url,
                    authToken = authToken,
                    transport = transport,
                )
                val client = clientFactory.create(transport)
                client.connect(url, authToken)
                entry.client = client
                servers[serverId] = entry
                refreshStatus()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun disconnect(serverId: String) {
        val mutex = mutexes.computeIfAbsent(serverId) { Mutex() }
        mutex.withLock { disconnectInternal(serverId) }
    }

    suspend fun disconnectAll() {
        val ids = servers.keys.toList()
        for (id in ids) disconnect(id)
    }

    /**
     * Lists tools from every connected server, namespaced by server ID:
     * `"<serverId>__<toolName>"`. The original tool name is preserved in
     * [McpToolInfo.serverName] so callers can route calls back.
     */
    suspend fun listAllTools(): List<McpToolInfo> {
        val out = ArrayList<McpToolInfo>()
        for ((id, entry) in servers) {
            val client = entry.client ?: continue
            if (!client.isConnected()) continue
            val tools = try { client.listTools() } catch (_: Exception) { emptyList() }
            out.addAll(
                tools.map { tool ->
                    tool.copy(
                        name = "${id}__${tool.name}",
                        serverName = id,
                    )
                }
            )
        }
        return out
    }

    suspend fun callTool(
        serverId: String,
        toolName: String,
        arguments: kotlinx.serialization.json.JsonObject,
        timeoutMs: Long = 30_000L,
    ): McpToolCallResponse {
        val client = servers[serverId]?.client
            ?: return McpToolCallResponse(
                content = "MCP server '$serverId' is not connected",
                isError = true,
            )
        return try {
            client.callTool(
                McpToolCallRequest(
                    toolName = toolName,
                    arguments = arguments,
                    timeoutMs = timeoutMs,
                )
            )
        } catch (e: Exception) {
            McpToolCallResponse(
                content = "MCP tool call failed: ${e.message}",
                isError = true,
            )
        }
    }

    suspend fun listAllPrompts(): Map<String, List<McpPrompt>> {
        val out = HashMap<String, List<McpPrompt>>()
        for ((id, entry) in servers) {
            val client = entry.client ?: continue
            if (!client.isConnected()) continue
            out[id] = try { client.listPrompts() } catch (_: Exception) { emptyList() }
        }
        return out
    }

    suspend fun getPrompt(
        serverId: String,
        name: String,
        arguments: Map<String, String> = emptyMap(),
    ): McpPromptContent {
        val client = servers[serverId]?.client
            ?: return McpPromptContent(description = "Server '$serverId' not connected")
        return try {
            client.getPrompt(name, arguments)
        } catch (e: Exception) {
            McpPromptContent(description = "Failed to load prompt: ${e.message}")
        }
    }

    fun pingAll(): Map<String, Boolean> {
        val out = HashMap<String, Boolean>()
        for ((id, entry) in servers) {
            val client = entry.client
            out[id] = client?.isConnected() ?: false
        }
        return out
    }

    fun getConnectedServerIds(): Set<String> =
        servers.filterValues { it.client?.isConnected() == true }.keys

    private suspend fun disconnectInternal(serverId: String) {
        servers.remove(serverId)?.let { entry ->
            entry.client?.let { runCatching { it.disconnect() } }
            entry.client = null
        }
        refreshStatus()
    }

    private suspend fun refreshStatus() {
        val snapshot = servers.values.map { entry ->
            val client = entry.client
            val tools = if (client?.isConnected() == true) {
                try { client.listTools().size } catch (_: Exception) { 0 }
            } else 0
            McpServerStatus(
                serverId = entry.serverId,
                name = entry.name,
                url = entry.url,
                transport = entry.transport,
                connected = client?.isConnected() == true,
                toolCount = tools,
            )
        }.sortedBy { it.name }
        _status.value = snapshot
    }
}
