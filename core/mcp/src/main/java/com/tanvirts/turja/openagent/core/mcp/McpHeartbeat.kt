package com.tanvirts.turja.openagent.core.mcp

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Background heartbeat that pings every connected MCP server every
 * [intervalSeconds] seconds. On [maxConsecutiveFailures] consecutive ping
 * failures, attempts reconnection with exponential backoff (1s → 2s → 4s
 * → 8s → 60s capped, max 5 attempts).
 *
 * Ported from `odysseus/src/mcp_manager.py:_start_health_check` and
 * `_reconnect_with_backoff`. Single-server heartbeat → multi-server here.
 */
@Singleton
class McpHeartbeat @Inject constructor(
    private val manager: McpManager,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val failureCounts = ConcurrentHashMap<String, AtomicInteger>()
    private var heartbeatJob: Job? = null

    fun start(intervalSeconds: Long = DEFAULT_INTERVAL_SECONDS) {
        if (heartbeatJob?.isActive == true) return
        heartbeatJob = scope.launch {
            while (true) {
                delay(intervalSeconds * 1000)
                runHealthCheck()
            }
        }
    }

    fun stop() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        failureCounts.clear()
    }

    fun cancel() {
        scope.cancel()
    }

    private suspend fun runHealthCheck() {
        val statuses = manager.status.value
        for (status in statuses) {
            if (!status.connected) continue
            val response = try {
                manager.callTool(
                    serverId = status.serverId,
                    toolName = "__ping__",
                    arguments = kotlinx.serialization.json.JsonObject(emptyMap()),
                    timeoutMs = PING_TIMEOUT_MS,
                )
            } catch (_: Exception) {
                null
            }
            val alive = response != null &&
                !response.content.contains("not connected", ignoreCase = true) &&
                !response.content.contains("timed out", ignoreCase = true)

            if (alive) {
                failureCounts.remove(status.serverId)
            } else {
                val newCount = failureCounts
                    .computeIfAbsent(status.serverId) { AtomicInteger(0) }
                    .incrementAndGet()
                if (newCount >= MAX_CONSECUTIVE_FAILURES) {
                    attemptReconnect(status.serverId, status.url)
                }
            }
        }
    }

    private suspend fun attemptReconnect(serverId: String, url: String) {
        var attempt = 0
        while (attempt < MAX_RECONNECT_ATTEMPTS) {
            val backoffMs = (1000L shl attempt).coerceAtMost(MAX_BACKOFF_MS)
            delay(backoffMs)
            val result = manager.connect(
                serverId = serverId,
                name = serverId,
                url = url,
            )
            if (result.isSuccess) {
                failureCounts.remove(serverId)
                return
            }
            attempt++
        }
    }

    private companion object {
        const val DEFAULT_INTERVAL_SECONDS = 30L
        const val PING_TIMEOUT_MS = 5_000L
        const val MAX_CONSECUTIVE_FAILURES = 3
        const val MAX_RECONNECT_ATTEMPTS = 5
        const val MAX_BACKOFF_MS = 60_000L
    }
}
