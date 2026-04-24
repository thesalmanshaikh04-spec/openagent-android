package com.tanvirts.turja.openagent.core.tools.builtin

import com.tanvirts.turja.openagent.core.tools.Tool
import com.tanvirts.turja.openagent.core.tools.ToolContext
import com.tanvirts.turja.openagent.core.tools.ToolResult
import com.tanvirts.turja.openagent.core.common.dispatchers.DispatcherProvider
import com.tanvirts.turja.openagent.core.database.dao.NoteDao
import com.tanvirts.turja.openagent.core.database.entity.NoteEntity
import com.tanvirts.turja.openagent.provider.api.model.FunctionTool
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class WorkspaceSearchTool @Inject constructor(
    private val noteDao: NoteDao,
    private val dispatchers: DispatcherProvider
) : Tool {

    override val name: String = "workspace_search"

    override fun definition(): FunctionTool = FunctionTool(
        name = name,
        description = "Search notes in the current workspace by keyword. Returns matching note titles, snippets, and IDs.",
        parameters = buildJsonObject {
            put("type", JsonPrimitive("object"))
            put("properties", buildJsonObject {
                put("query", buildJsonObject {
                    put("type", JsonPrimitive("string"))
                    put("description", JsonPrimitive("Search query to match against note titles and body content"))
                })
            })
            put("required", kotlinx.serialization.json.buildJsonArray { add(JsonPrimitive("query")) })
        }
    )

    override suspend fun execute(context: ToolContext, arguments: JsonObject): ToolResult {
        val query = arguments["query"]?.toString()?.trim('"')
            ?: return ToolResult.Error("Missing required parameter: query")

        return withContext(dispatchers.io) {
            val results = noteDao.search(context.workspaceId, query)
            if (results.isEmpty()) {
                ToolResult.Success("No notes found matching \"$query\"")
            } else {
                val output = buildString {
                    appendLine("Found ${results.size} note(s) matching \"$query\":")
                    appendLine()
                    results.forEach { note ->
                        appendLine("• [${note.id}] ${note.title}")
                        val snippet = if (note.body.length > 150) {
                            note.body.take(150) + "..."
                        } else {
                            note.body
                        }
                        appendLine("  $snippet")
                    }
                }
                ToolResult.Success(output)
            }
        }
    }
}
