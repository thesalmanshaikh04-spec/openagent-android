package com.tanvirts.turja.openagent.core.mcp

import com.tanvirts.turja.openagent.core.mcp.model.JsonRpcError
import com.tanvirts.turja.openagent.core.mcp.model.JsonRpcNotification
import com.tanvirts.turja.openagent.core.mcp.model.JsonRpcRequest
import com.tanvirts.turja.openagent.core.mcp.model.JsonRpcResponse
import com.tanvirts.turja.openagent.core.mcp.model.McpPrompt
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptArgument
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptContent
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptContentPart
import com.tanvirts.turja.openagent.core.mcp.model.McpPromptMessage
import com.tanvirts.turja.openagent.core.mcp.model.McpResource
import com.tanvirts.turja.openagent.core.mcp.model.McpResourceContent
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallRequest
import com.tanvirts.turja.openagent.core.mcp.model.McpToolCallResponse
import com.tanvirts.turja.openagent.core.mcp.model.McpToolInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class McpWebSocketClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) : McpClient {

    private val connected = AtomicBoolean(false)
    private val nextId = AtomicInteger(0)
    private val pendingRequests = ConcurrentHashMap<Int, CompletableDeferred<JsonObject>>()
    private val connectionMutex = Mutex()

    @Volatile private var webSocket: WebSocket? = null
    private var currentServerUrl: String = ""

    override suspend fun connect(serverUrl: String, authToken: String?) =
        connectionMutex.withLock {
            if (connected.get()) disconnectInternal()

            currentServerUrl = serverUrl
            val connectDeferred = CompletableDeferred<Unit>()

            val requestBuilder = Request.Builder().url(serverUrl)
            if (!authToken.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $authToken")
            }

            val listener = object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
                    connectDeferred.complete(Unit)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    handleMessage(text)
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(1000, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    cleanup()
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: okhttp3.Response?) {
                    connectDeferred.completeExceptionally(
                        t ?: IllegalStateException("WebSocket connection failed")
                    )
                    cleanup()
                }
            }

            val ws = okHttpClient.newWebSocket(requestBuilder.build(), listener)
            webSocket = ws

            val result = withTimeoutOrNull(CONNECT_TIMEOUT_MS) {
                connectDeferred.await()
            }

            if (result == null) {
                ws.close(1000, "Connection timeout")
                cleanup()
                throw IllegalStateException("Connection to MCP server timed out: $serverUrl")
            }

            try {
                initialize()
                connected.set(true)
            } catch (e: Exception) {
                ws.close(1000, "Initialization failed")
                cleanup()
                throw e
            }
        }

    private suspend fun initialize() {
        val initParams = buildJsonObject {
            put("protocolVersion", PROTOCOL_VERSION)
            putJsonObject("capabilities") {}
            putJsonObject("clientInfo") {
                put("name", CLIENT_NAME)
                put("version", CLIENT_VERSION)
            }
        }

        sendRawRequest("initialize", initParams)

        sendNotification("initialized")
    }

    override suspend fun disconnect() = connectionMutex.withLock {
        disconnectInternal()
    }

    private fun disconnectInternal() {
        webSocket?.close(1000, "Client disconnecting")
        cleanup()
    }

    private fun cleanup() {
        connected.set(false)
        webSocket = null
        pendingRequests.values.forEach { it.completeExceptionally(IllegalStateException("Connection closed")) }
        pendingRequests.clear()
    }

    override suspend fun listTools(): List<McpToolInfo> {
        val result = sendRequest("tools/list")
        val toolsArray = result["tools"]?.jsonArray
        return toolsArray?.mapIndexed { _, element ->
            val obj = element.jsonObject
            McpToolInfo(
                name = obj["name"]!!.jsonPrimitive.content,
                description = obj["description"]?.jsonPrimitive?.content ?: "",
                parameters = obj["inputSchema"]?.jsonObject ?: JsonObject(emptyMap()),
                serverName = currentServerUrl
            )
        } ?: emptyList()
    }

    override suspend fun callTool(request: McpToolCallRequest): McpToolCallResponse {
        val startTime = System.currentTimeMillis()
        val params = buildJsonObject {
            put("name", request.toolName)
            put("arguments", request.arguments)
        }
        val result = withTimeoutOrNull(request.timeoutMs) {
            sendRequest("tools/call", params)
        } ?: return McpToolCallResponse(
            content = "Tool call timed out after ${request.timeoutMs}ms",
            isError = true,
            executionTimeMs = request.timeoutMs
        )
        val elapsed = System.currentTimeMillis() - startTime

        val contentArray = result["content"]?.jsonArray
        val textContent = contentArray
            ?.map { it.jsonObject["text"]?.jsonPrimitive?.content ?: "" }
            ?.joinToString("\n")
            ?: result.toString()

        val isError = result["isError"]?.jsonPrimitive?.boolean ?: false

        return McpToolCallResponse(
            content = textContent,
            isError = isError,
            executionTimeMs = elapsed
        )
    }

    override suspend fun listResources(): List<McpResource> {
        val result = sendRequest("resources/list")
        val resourcesArray = result["resources"]?.jsonArray
        return resourcesArray?.map { element ->
            val obj = element.jsonObject
            McpResource(
                uri = obj["uri"]!!.jsonPrimitive.content,
                name = obj["name"]!!.jsonPrimitive.content,
                description = obj["description"]?.jsonPrimitive?.content ?: "",
                mimeType = obj["mimeType"]?.jsonPrimitive?.content
            )
        } ?: emptyList()
    }

    override suspend fun readResource(uri: String): McpResourceContent {
        val params = buildJsonObject {
            put("uri", uri)
        }
        val result = sendRequest("resources/read", params)
        val contentsArray = result["contents"]?.jsonArray
        val first = contentsArray?.firstOrNull()?.jsonObject

        return McpResourceContent(
            uri = first?.get("uri")?.jsonPrimitive?.content ?: uri,
            mimeType = first?.get("mimeType")?.jsonPrimitive?.content,
            text = first?.get("text")?.jsonPrimitive?.content,
            blob = first?.get("blob")?.jsonPrimitive?.content
        )
    }

    override fun isConnected(): Boolean = connected.get()

    override suspend fun ping(): Boolean = try {
        sendRequest("ping")
        true
    } catch (_: Exception) {
        false
    }

    override suspend fun listPrompts(): List<McpPrompt> {
        val result = sendRequest("prompts/list")
        val promptsArray = result["prompts"]?.jsonArray ?: return emptyList()
        return promptsArray.map { element ->
            val obj = element.jsonObject
            val args = obj["arguments"]?.jsonArray?.map { argEl ->
                val argObj = argEl.jsonObject
                McpPromptArgument(
                    name = argObj["name"]?.jsonPrimitive?.content ?: "",
                    description = argObj["description"]?.jsonPrimitive?.content ?: "",
                    required = argObj["required"]?.jsonPrimitive?.boolean ?: false,
                )
            } ?: emptyList()
            McpPrompt(
                name = obj["name"]?.jsonPrimitive?.content ?: "",
                description = obj["description"]?.jsonPrimitive?.content ?: "",
                arguments = args,
            )
        }
    }

    override suspend fun getPrompt(name: String, arguments: Map<String, String>): McpPromptContent {
        val params = buildJsonObject {
            put("name", name)
            if (arguments.isNotEmpty()) {
                putJsonObject("arguments") {
                    arguments.forEach { (k, v) -> put(k, v) }
                }
            }
        }
        val result = sendRequest("prompts/get", params)
        val messages = result["messages"]?.jsonArray?.map { msgEl ->
            val msgObj = msgEl.jsonObject
            val role = msgObj["role"]?.jsonPrimitive?.content ?: "user"
            val contentEl = msgObj["content"]?.jsonObject
            val part = if (contentEl != null) {
                McpPromptContentPart(
                    type = contentEl["type"]?.jsonPrimitive?.content ?: "text",
                    text = contentEl["text"]?.jsonPrimitive?.content,
                    data = contentEl["data"]?.jsonPrimitive?.content,
                    mimeType = contentEl["mimeType"]?.jsonPrimitive?.content,
                    uri = contentEl["uri"]?.jsonPrimitive?.content,
                )
            } else McpPromptContentPart(type = "text", text = "")
            McpPromptMessage(role = role, content = part)
        } ?: emptyList()
        return McpPromptContent(
            description = result["description"]?.jsonPrimitive?.content ?: "",
            messages = messages,
        )
    }

    private suspend fun sendRequest(method: String, params: JsonObject? = null): JsonObject {
        if (!connected.get()) throw IllegalStateException("Not connected to MCP server")
        return sendRawRequest(method, params)
    }

    private suspend fun sendRawRequest(method: String, params: JsonObject? = null): JsonObject {
        val id = nextId.getAndIncrement()
        val deferred = CompletableDeferred<JsonObject>()
        pendingRequests[id] = deferred

        val request = JsonRpcRequest(
            id = id,
            method = method,
            params = params ?: JsonObject(emptyMap())
        )
        val payload = json.encodeToString(JsonRpcRequest.serializer(), request)
        val ws = webSocket ?: throw IllegalStateException("WebSocket is null")

        val sent = ws.send(payload)
        if (!sent) {
            pendingRequests.remove(id)
            throw IllegalStateException("Failed to send WebSocket message")
        }

        return try {
            withTimeoutOrNull(REQUEST_TIMEOUT_MS) { deferred.await() }
                ?: throw IllegalStateException("Request timed out: $method")
        } finally {
            pendingRequests.remove(id)
        }
    }

    private fun sendNotification(method: String, params: JsonObject? = null) {
        val ws = webSocket ?: return
        val notification = JsonRpcNotification(
            method = method,
            params = params
        )
        val payload = json.encodeToString(JsonRpcNotification.serializer(), notification)
        ws.send(payload)
    }

    private fun handleMessage(text: String) {
        val response = try {
            json.decodeFromString(JsonRpcResponse.serializer(), text)
        } catch (_: Exception) {
            return
        }

        val id = response.id ?: return

        val deferred = pendingRequests.remove(id) ?: return

        if (response.error != null) {
            val error = response.error
            deferred.completeExceptionally(
                McpException(error.code, error.message, error.data)
            )
        } else {
            deferred.complete(response.result ?: JsonObject(emptyMap()))
        }
    }

    internal class McpException(
        val code: Int,
        message: String,
        val data: JsonObject? = null
    ) : Exception("MCP error $code: $message")

    companion object {
        private const val CONNECT_TIMEOUT_MS = 15_000L
        private const val REQUEST_TIMEOUT_MS = 60_000L
        // Bumped from 2024-11-05 to 2025-06-18 (newest stable MCP release).
        // Backwards compatible: servers that only know the older version
        // negotiate down during initialize().
        private const val PROTOCOL_VERSION = "2025-06-18"
        private const val CLIENT_NAME = "OpenAgent"
        private const val CLIENT_VERSION = "2.0.0"
    }
}
