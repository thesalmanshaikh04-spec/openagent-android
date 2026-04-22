package com.tanvirts.turja.openagent.core.tools

import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.ToolCallDao
import com.tanvirts.turja.openagent.core.database.dao.ToolPermissionDao
import com.tanvirts.turja.openagent.core.database.entity.ToolCallEntity
import com.tanvirts.turja.openagent.core.database.entity.ToolPermissionEntity
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ToolExecutor @Inject constructor(
    private val registry: ToolRegistry,
    private val toolCallDao: ToolCallDao,
    private val toolPermissionDao: ToolPermissionDao,
    private val dispatchers: DispatcherProvider
) {
    suspend fun execute(
        toolName: String,
        arguments: JsonObject,
        context: ToolContext
    ): ToolResult = withContext(dispatchers.io) {
        val tool = registry.get(toolName)
        if (tool == null) {
            return@withContext ToolResult.Error("Unknown tool: $toolName")
        }

        val permission = toolPermissionDao.getByWorkspaceAndToolKey(
            context.workspaceId, toolName
        )
        if (permission != null && !permission.allowed) {
            return@withContext ToolResult.Error(
                "Tool '$toolName' is not allowed in this workspace",
                isToolError = false
            )
        }

        val startTime = System.currentTimeMillis()
        val result = try {
            tool.execute(context, arguments)
        } catch (e: Exception) {
            ToolResult.Error(e.message ?: "Tool execution failed")
        }
        val elapsed = System.currentTimeMillis() - startTime

        context.messageId?.let { msgId ->
            toolCallDao.insert(
                ToolCallEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    messageId = msgId,
                    toolName = toolName,
                    arguments = arguments.toString(),
                    result = result.toOutput(),
                    isError = result is ToolResult.Error,
                    executionTimeMs = elapsed
                )
            )
        }

        result
    }

    suspend fun grantPermission(workspaceId: String, toolKey: String, allowed: Boolean) =
        withContext(dispatchers.io) {
            val existing = toolPermissionDao.getByWorkspaceAndToolKey(workspaceId, toolKey)
            if (existing != null) {
                toolPermissionDao.update(
                    existing.copy(allowed = allowed, askEveryTime = false)
                )
            } else {
                toolPermissionDao.insert(
                    ToolPermissionEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        workspaceId = workspaceId,
                        toolKey = toolKey,
                        allowed = allowed,
                        askEveryTime = false
                    )
                )
            }
        }

    suspend fun needsPermission(workspaceId: String, toolKey: String): Boolean =
        withContext(dispatchers.io) {
            val perm = toolPermissionDao.getByWorkspaceAndToolKey(workspaceId, toolKey)
            perm == null || perm.askEveryTime
        }
}
