package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.FileDao
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import javax.inject.Inject

class FileSearchTool @Inject constructor(
    private val fileDao: FileDao,
    private val dispatchers: DispatcherProvider
) : Tool {

    override val name: String = "file_search"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "List and search files in the current workspace. Optionally filter by name pattern.",
        parameters = buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {
                put("name_filter", buildJsonObject {
                    put("type", "string")
                    put("description", "Optional name pattern to filter files (case-insensitive substring match)")
                })
            })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val nameFilter = arguments["name_filter"]?.toString()?.trim('"')?.lowercase()

        return withContext(dispatchers.io) {
            val files = fileDao.getByWorkspace(context.workspaceId)
            val filtered = if (nameFilter != null) {
                files.filter { it.name.lowercase().contains(nameFilter) }
            } else {
                files
            }

            if (filtered.isEmpty()) {
                val msg = if (nameFilter != null) {
                    "No files found matching \"$nameFilter\""
                } else {
                    "No files in this workspace"
                }
                return@withContext ToolResult.Success(msg)
            }

            val output = buildString {
                appendLine("Found ${filtered.size} file(s):")
                appendLine()
                filtered.forEach { file ->
                    val sizeStr = when {
                        file.size < 1024 -> "${file.size} B"
                        file.size < 1024 * 1024 -> "${"%.1f".format(file.size / 1024.0)} KB"
                        else -> "${"%.1f".format(file.size / (1024.0 * 1024.0))} MB"
                    }
                    appendLine("• [${file.id}] ${file.name}")
                    appendLine("  Type: ${file.mime} | Size: $sizeStr | Status: ${file.status}")
                }
            }
            ToolResult.Success(output)
        }
    }
}
