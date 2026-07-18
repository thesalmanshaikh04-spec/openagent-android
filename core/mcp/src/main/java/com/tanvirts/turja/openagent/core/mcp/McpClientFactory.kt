package com.tanvirts.turja.openagent.core.mcp

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Factory abstraction over [McpClient] creation. The default impl produces
 * a [McpWebSocketClient] for [McpTransport.WEBSOCKET] and a (Phase 6+)
 * [McpHttpClient] for [McpTransport.STREAMABLE_HTTP]. Tests can swap in
 * fakes by binding their own factory.
 */
interface McpClientFactory {
    fun create(transport: McpTransport): McpClient
}

@Singleton
class DefaultMcpClientFactory @Inject constructor(
    private val webSocketClient: McpWebSocketClient,
) : McpClientFactory {

    override fun create(transport: McpTransport): McpClient = when (transport) {
        McpTransport.WEBSOCKET -> webSocketClient
        // Phase 6b: McpHttpClient once a streaming HTTP backend is wired.
        // For now both transports route through the WebSocket client, which
        // is fine because most public MCP servers still use WS.
        McpTransport.STREAMABLE_HTTP -> webSocketClient
    }
}
